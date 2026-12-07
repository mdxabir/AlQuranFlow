package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.OfflineAudioScanner
import com.example.data.QuranNumberFormatter
import com.example.data.content.QuranContentDatabase
import com.example.data.preferences.ReadingPreferencesRepository
import com.example.data.repository.QuranRepository
import com.example.data.user.UserQuranDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuranOfflineValidationTest {

    private lateinit var context: Context
    private lateinit var contentDb: QuranContentDatabase
    private lateinit var userDb: UserQuranDatabase
    private lateinit var repository: QuranRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        contentDb = Room.databaseBuilder(
            context,
            QuranContentDatabase::class.java,
            "test_quran_content_${System.nanoTime()}.db"
        )
            .createFromAsset("quran_content.db")
            .allowMainThreadQueries()
            .build()

        userDb = Room.inMemoryDatabaseBuilder(context, UserQuranDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repository = QuranRepository(
            contentDao = contentDb.quranContentDao(),
            userDao = userDb.userDataDao(),
            preferencesRepository = ReadingPreferencesRepository(context)
        )
    }

    @After
    fun tearDown() {
        contentDb.close()
        userDb.close()
    }

    @Test
    fun verifyCompleteOfflineDatasetIntegrity() = runBlocking {
        val dao = contentDb.quranContentDao()
        assertEquals("Must have all 114 Surahs", 114, dao.getSurahCount())
        assertEquals("Must have all 6,236 Ayahs", 6236, dao.getAyahCount())
        assertEquals("Must have all 604 Madani Mushaf pages", 604, dao.getPageCount())

        val juzList = dao.getJuzSummaries()
        val hizbList = dao.getHizbSummaries()
        assertEquals("Must have 30 Juz", 30, juzList.size)
        assertEquals("Must have 60 Hizb", 60, hizbList.size)

        val surahs = dao.getAllSurahs()
        assertEquals("Al-Faatiha", surahs.first().nameEnglish)
        assertEquals("আল-ফাতিহা", surahs.first().nameBengali)
        assertEquals("An-Naas", surahs.last().nameEnglish)
        assertEquals("আন-নাস", surahs.last().nameBengali)
    }

    @Test
    fun verifyUthmaniBismillahAndMushafPages() = runBlocking {
        // Page 1: Surah Al-Fatihah (Ayah 1 is Bismillah, no extra banner above)
        val page1 = repository.getMushafPage(1)
        assertNotNull(page1)
        assertEquals(1, page1!!.sections.size)
        assertFalse(page1.sections[0].showBismillah)
        assertEquals(7, page1.allAyahs.size)

        // Page 2: Surah Al-Baqarah starts with Bismillah banner and Ayah 1 = Alif-Lam-Meem
        val page2 = repository.getMushafPage(2)
        assertNotNull(page2)
        assertTrue(page2!!.sections[0].showBismillah)
        assertEquals("الٓمٓ", page2.sections[0].ayahs.first().textUthmani)

        // Surah 9 (At-Tawbah) starts on page 187 with NO Bismillah
        val tawbahPage = repository.getMushafPage(187)
        assertNotNull(tawbahPage)
        val tawbahSection = tawbahPage!!.sections.first { it.surah.number == 9 }
        assertFalse("Surah At-Tawbah must never show Bismillah", tawbahSection.showBismillah)

        // Surah 95 (At-Tin) must not duplicate Bismillah inside Ayah 1
        val tinAyah1 = repository.getAyah(95, 1)
        assertNotNull(tinAyah1)
        assertFalse(tinAyah1!!.textUthmani.contains("بِسْمِ"))
        assertTrue(tinAyah1.translationMuhiuddin.isNotBlank())
        assertTrue(tinAyah1.translationHoque.isNotBlank())
        assertTrue(tinAyah1.tafsirMokhtasar.isNotBlank())
        assertTrue(tinAyah1.tafsirAhsanulBayaan.isNotBlank())

        // Final Page 604 ends with Surah 114 An-Nas Ayah 6
        val page604 = repository.getMushafPage(604)
        assertNotNull(page604)
        assertEquals(114, page604!!.allAyahs.last().surahNumber)
        assertEquals(6, page604.allAyahs.last().ayahNumber)
    }

    @Test
    fun verifyOfflineSearchArabicBengaliAndReferences() = runBlocking {
        // Direct Surah:Ayah lookup (Ayat al-Kursi)
        val kursi = repository.searchOffline("2:255")
        assertEquals(42, kursi.directJumpPage)
        assertTrue(kursi.matchingAyahs.any { it.ayah.surahNumber == 2 && it.ayah.ayahNumber == 255 })

        // Juz lookup
        val juz30 = repository.searchOffline("Juz 30")
        assertEquals(582, juz30.directJumpPage)

        // Arabic unvoweled search
        val arabicHits = repository.searchOffline("الرحمن")
        assertTrue("Arabic unvoweled search must find matches", arabicHits.matchingAyahs.isNotEmpty())

        // Bengali translation search
        val bengaliHits = repository.searchOffline("আল্লাহ")
        assertTrue("Bengali translation search must find matches", bengaliHits.matchingAyahs.isNotEmpty())
    }

    @Test
    fun verifyBookmarksNotesAndBackupRoundTrip() = runBlocking {
        repository.ensureDefaultCollection()
        val added = repository.toggleBookmark(2, 255, 42, 1L)
        assertTrue(added)
        repository.saveAyahNote(2, 255, 42, "Ayat al-Kursi reflection")

        val backupJson = repository.exportBackupJson(includeBookmarks = true, includeNotes = true)
        assertTrue(backupJson.contains("Ayat al-Kursi reflection"))

        // Clear and re-import into clean user DB
        val userDb2 = Room.inMemoryDatabaseBuilder(context, UserQuranDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo2 = QuranRepository(
            contentDao = contentDb.quranContentDao(),
            userDao = userDb2.userDataDao(),
            preferencesRepository = ReadingPreferencesRepository(context)
        )
        val (bmCount, noteCount) = repo2.importBackupJson(backupJson)
        assertEquals(1, bmCount)
        assertEquals(1, noteCount)
        userDb2.close()
    }

    @Test
    fun verifyOfflineAudioFilenameParserAndNumerals() {
        val m1 = OfflineAudioScanner.parseFilename("001001.mp3", "content://test/1")
        assertNotNull(m1)
        assertEquals("ayah:1:1", m1!!.key)

        val m2 = OfflineAudioScanner.parseFilename("2_255.m4a", "content://test/2")
        assertNotNull(m2)
        assertEquals("ayah:2:255", m2!!.key)

        val m3 = OfflineAudioScanner.parseFilename("036.mp3", "content://test/3")
        assertNotNull(m3)
        assertEquals("surah:36", m3!!.key)

        assertEquals("٦٠٤", QuranNumberFormatter.toArabicIndic(604))
        assertEquals("৬০৪", QuranNumberFormatter.toBengaliDigits(604))
    }
}
