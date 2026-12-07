package com.example.data.repository

import android.content.Context
import com.example.data.QuranNumberFormatter
import com.example.data.content.AyahEntity
import com.example.data.content.HizbSummaryRow
import com.example.data.content.JuzSummaryRow
import com.example.data.content.QuranContentDao
import com.example.data.content.SurahEntity
import com.example.data.preferences.QuranReadingPreferences
import com.example.data.preferences.ReadingPreferencesRepository
import com.example.data.user.AyahNoteEntity
import com.example.data.user.BookmarkCollectionEntity
import com.example.data.user.BookmarkEntity
import com.example.data.user.DailyReadingLogEntity
import com.example.data.user.OfflineAudioMappingEntity
import com.example.data.user.SurahProgressEntity
import com.example.data.user.UserDataDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MushafPageData(
    val pageNumber: Int,
    val juzNumber: Int,
    val hizbNumber: Int,
    val hizbQuarter: Int,
    val primarySurah: SurahEntity,
    val sections: List<MushafSurahSection>,
    val allAyahs: List<AyahEntity>
)

data class MushafSurahSection(
    val surah: SurahEntity,
    val startsOnThisPage: Boolean,
    val showBismillah: Boolean,
    val ayahs: List<AyahEntity>
)

data class SearchResultBundle(
    val matchingSurahs: List<SurahEntity>,
    val matchingAyahs: List<SearchAyahItem>,
    val directJumpPage: Int? = null,
    val directJumpLabel: String? = null
)

data class SearchAyahItem(
    val ayah: AyahEntity,
    val surah: SurahEntity
)

data class DatasetIntegrityInfo(
    val surahCount: Int,
    val ayahCount: Int,
    val pageCount: Int,
    val juzCount: Int,
    val hizbCount: Int,
    val bookmarkCount: Int,
    val noteCount: Int,
    val audioFilesMappedCount: Int
)

class QuranRepository(
    private val contentDao: QuranContentDao,
    private val userDao: UserDataDao,
    val preferencesRepository: ReadingPreferencesRepository
) {
    val preferencesFlow: Flow<QuranReadingPreferences> = preferencesRepository.preferencesFlow
    val allSurahsFlow: Flow<List<SurahEntity>> = contentDao.observeAllSurahs()
    val collectionsFlow: Flow<List<BookmarkCollectionEntity>> = userDao.observeCollections()
    val bookmarksFlow: Flow<List<BookmarkEntity>> = userDao.observeAllBookmarks()
    val notesFlow: Flow<List<AyahNoteEntity>> = userDao.observeAllNotes()
    val surahProgressFlow: Flow<List<SurahProgressEntity>> = userDao.observeAllSurahProgress()
    val dailyLogsFlow: Flow<List<DailyReadingLogEntity>> = userDao.observeRecentDailyLogs()
    val audioMappingsFlow: Flow<List<OfflineAudioMappingEntity>> = userDao.observeOfflineAudioMappings()

    @Volatile
    private var cachedSurahsMap: Map<Int, SurahEntity>? = null

    suspend fun ensureDefaultCollection() = withContext(Dispatchers.IO) {
        if (userDao.getCollectionsSync().isEmpty()) {
            userDao.insertCollection(BookmarkCollectionEntity(1L, "General Bookmarks", "Saved Ayahs for daily recitation"))
            userDao.insertCollection(BookmarkCollectionEntity(2L, "Hifz & Memorization", "Verses being memorized or reviewed"))
            userDao.insertCollection(BookmarkCollectionEntity(3L, "Duas & Reflections", "Quranic supplications and meaningful verses"))
        }
    }

    suspend fun getSurahsMap(): Map<Int, SurahEntity> = withContext(Dispatchers.IO) {
        cachedSurahsMap ?: contentDao.getAllSurahs().associateBy { it.number }.also { cachedSurahsMap = it }
    }

    suspend fun getSurahByNumber(number: Int): SurahEntity? = withContext(Dispatchers.IO) {
        getSurahsMap()[number] ?: contentDao.getSurahByNumber(number)
    }

    suspend fun getMushafPage(pageNumber: Int): MushafPageData? = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, 604)
        val ayahs = contentDao.getAyahsByPage(safePage)
        if (ayahs.isEmpty()) return@withContext null
        val surahsMap = getSurahsMap()
        val sections = mutableListOf<MushafSurahSection>()

        var currentSurahNum = -1
        var currentList = mutableListOf<AyahEntity>()

        fun flushSection() {
            if (currentList.isNotEmpty() && currentSurahNum > 0) {
                val surah = surahsMap[currentSurahNum] ?: return
                val startsHere = currentList.first().ayahNumber == 1
                val showBismillah = startsHere && surah.number != 1 && surah.number != 9
                sections.add(MushafSurahSection(surah, startsHere, showBismillah, currentList.toList()))
            }
        }

        for (ayah in ayahs) {
            if (ayah.surahNumber != currentSurahNum) {
                flushSection()
                currentSurahNum = ayah.surahNumber
                currentList = mutableListOf(ayah)
            } else {
                currentList.add(ayah)
            }
        }
        flushSection()

        val firstAyah = ayahs.first()
        val primarySurah = surahsMap[firstAyah.surahNumber] ?: return@withContext null
        MushafPageData(
            pageNumber = safePage,
            juzNumber = firstAyah.juz,
            hizbNumber = firstAyah.hizb,
            hizbQuarter = firstAyah.hizbQuarter,
            primarySurah = primarySurah,
            sections = sections,
            allAyahs = ayahs
        )
    }

    suspend fun getAyah(surahNumber: Int, ayahNumber: Int): AyahEntity? =
        withContext(Dispatchers.IO) { contentDao.getAyah(surahNumber, ayahNumber) }

    suspend fun getAyahById(id: Int): AyahEntity? =
        withContext(Dispatchers.IO) { contentDao.getAyahById(id) }

    suspend fun getAdjacentAyah(currentId: Int, delta: Int): AyahEntity? = withContext(Dispatchers.IO) {
        val targetId = (currentId + delta).coerceIn(1, 6236)
        if (targetId == currentId) return@withContext null
        contentDao.getAyahById(targetId)
    }

    suspend fun getJuzSummaries(): List<JuzSummaryRow> = withContext(Dispatchers.IO) { contentDao.getJuzSummaries() }
    suspend fun getHizbSummaries(): List<HizbSummaryRow> = withContext(Dispatchers.IO) { contentDao.getHizbSummaries() }

    suspend fun searchOffline(query: String): SearchResultBundle = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext SearchResultBundle(emptyList(), emptyList())

        val asciiDigitsQuery = QuranNumberFormatter.normalizeDigitsToAscii(trimmed)
        val surahsMap = getSurahsMap()
        val allSurahs = surahsMap.values.sortedBy { it.number }

        var directJumpPage: Int? = null
        var directJumpLabel: String? = null
        val directAyahs = mutableListOf<AyahEntity>()

        Regex("^(\\d{1,3})\\s*[:\\-.]\\s*(\\d{1,3})$").matchEntire(asciiDigitsQuery)?.let { match ->
            val sNum = match.groupValues[1].toIntOrNull()
            val aNum = match.groupValues[2].toIntOrNull()
            if (sNum != null && aNum != null) {
                contentDao.getAyah(sNum, aNum)?.let { found ->
                    directAyahs.add(found)
                    directJumpPage = found.page
                    directJumpLabel = "${surahsMap[sNum]?.nameEnglish ?: "Surah $sNum"} $sNum:$aNum · Page ${found.page}"
                }
            }
        }

        Regex("^(?:juz|para|পারা|জুজ)\\s*(\\d{1,2})$", RegexOption.IGNORE_CASE).matchEntire(asciiDigitsQuery)?.let { match ->
            val juzNum = match.groupValues[1].toIntOrNull()
            if (juzNum in 1..30) {
                contentDao.getFirstAyahOfJuz(juzNum!!)?.let { first ->
                    directJumpPage = first.page
                    directJumpLabel = "Juz $juzNum · Page ${first.page}"
                    directAyahs.add(first)
                }
            }
        }

        Regex("^(?:page|p|পৃষ্ঠা)\\s*(\\d{1,3})$", RegexOption.IGNORE_CASE).matchEntire(asciiDigitsQuery)?.let { match ->
            val pageNum = match.groupValues[1].toIntOrNull()
            if (pageNum in 1..604) {
                directJumpPage = pageNum
                directJumpLabel = "Mushaf Page $pageNum"
            }
        }

        val pureNumber = asciiDigitsQuery.toIntOrNull()
        val matchingSurahs = allSurahs.filter { surah ->
            (pureNumber != null && surah.number == pureNumber) ||
                surah.nameEnglish.contains(trimmed, ignoreCase = true) ||
                surah.nameEnglishMeaning.contains(trimmed, ignoreCase = true) ||
                surah.nameBengali.contains(trimmed, ignoreCase = true) ||
                surah.meaningBengali.contains(trimmed, ignoreCase = true) ||
                surah.nameArabic.contains(trimmed) ||
                QuranNumberFormatter.normalizeArabicForSearch(surah.nameArabic)
                    .contains(QuranNumberFormatter.normalizeArabicForSearch(trimmed))
        }

        if (pureNumber != null && directJumpPage == null && pureNumber in 1..604) {
            directJumpPage = pureNumber
            directJumpLabel = "Jump to Mushaf Page $pureNumber"
        }

        val normalizedArabic = QuranNumberFormatter.normalizeArabicForSearch(trimmed)
        val textHits = if (trimmed.length >= 2 && pureNumber == null) {
            contentDao.searchAyahs(
                rawQuery = trimmed,
                normalizedArabic = normalizedArabic.ifEmpty { trimmed },
                limit = 80
            )
        } else emptyList()

        val combinedAyahs = (directAyahs + textHits)
            .distinctBy { it.id }
            .mapNotNull { ayah -> surahsMap[ayah.surahNumber]?.let { SearchAyahItem(ayah, it) } }

        SearchResultBundle(matchingSurahs, combinedAyahs, directJumpPage, directJumpLabel)
    }

    suspend fun recordPageVisit(page: Int, surahNumber: Int, ayahNumber: Int, ayahsOnPageCount: Int) =
        withContext(Dispatchers.IO) {
            preferencesRepository.saveLastReadPosition(page, surahNumber, ayahNumber)
            val now = System.currentTimeMillis()
            val existingSurah = userDao.getSurahProgress(surahNumber)
            userDao.upsertSurahProgress(
                SurahProgressEntity(
                    surahNumber = surahNumber,
                    isFavorite = existingSurah?.isFavorite ?: false,
                    isCompleted = existingSurah?.isCompleted ?: false,
                    lastReadAt = now,
                    lastReadAyah = ayahNumber
                )
            )
            val todayKey = todayDateKey()
            val existingDaily = userDao.getDailyLog(todayKey)
            val pagesRead = when {
                existingDaily == null -> 1
                existingDaily.lastPage != page -> existingDaily.pagesReadCount + 1
                else -> existingDaily.pagesReadCount
            }
            val ayahsRead = when {
                existingDaily == null -> ayahsOnPageCount
                existingDaily.lastPage != page -> existingDaily.ayahsReadCount + ayahsOnPageCount
                else -> existingDaily.ayahsReadCount
            }
            userDao.upsertDailyLog(DailyReadingLogEntity(todayKey, pagesRead, ayahsRead, page, now))
        }

    suspend fun toggleFavoriteSurah(surahNumber: Int) = withContext(Dispatchers.IO) {
        val existing = userDao.getSurahProgress(surahNumber)
        userDao.upsertSurahProgress(
            SurahProgressEntity(
                surahNumber = surahNumber,
                isFavorite = !(existing?.isFavorite ?: false),
                isCompleted = existing?.isCompleted ?: false,
                lastReadAt = existing?.lastReadAt ?: 0L,
                lastReadAyah = existing?.lastReadAyah ?: 1
            )
        )
    }

    suspend fun toggleCompletedSurah(surahNumber: Int) = withContext(Dispatchers.IO) {
        val existing = userDao.getSurahProgress(surahNumber)
        userDao.upsertSurahProgress(
            SurahProgressEntity(
                surahNumber = surahNumber,
                isFavorite = existing?.isFavorite ?: false,
                isCompleted = !(existing?.isCompleted ?: false),
                lastReadAt = existing?.lastReadAt ?: System.currentTimeMillis(),
                lastReadAyah = existing?.lastReadAyah ?: 1
            )
        )
    }

    suspend fun createCollection(name: String, description: String = ""): Long = withContext(Dispatchers.IO) {
        userDao.insertCollection(BookmarkCollectionEntity(name = name.trim(), description = description.trim()))
    }

    suspend fun deleteCollection(collectionId: Long) = withContext(Dispatchers.IO) {
        if (collectionId == 1L) return@withContext
        userDao.deleteBookmarksInCollection(collectionId)
        userDao.deleteCollection(collectionId)
    }

    suspend fun toggleBookmark(surahNumber: Int, ayahNumber: Int, page: Int, collectionId: Long = 1L): Boolean =
        withContext(Dispatchers.IO) {
            ensureDefaultCollection()
            val existing = userDao.getBookmarksForAyah(surahNumber, ayahNumber).firstOrNull { it.collectionId == collectionId }
            if (existing != null) {
                userDao.deleteBookmarkById(existing.id)
                false
            } else {
                userDao.insertBookmark(BookmarkEntity(surahNumber = surahNumber, ayahNumber = ayahNumber, page = page, collectionId = collectionId))
                true
            }
        }

    suspend fun deleteBookmark(id: Long) = withContext(Dispatchers.IO) { userDao.deleteBookmarkById(id) }

    suspend fun saveAyahNote(surahNumber: Int, ayahNumber: Int, page: Int, noteText: String) =
        withContext(Dispatchers.IO) {
            val cleaned = noteText.trim()
            if (cleaned.isEmpty()) {
                userDao.deleteNoteForAyah(surahNumber, ayahNumber)
            } else {
                val existing = userDao.getNoteForAyah(surahNumber, ayahNumber)
                userDao.upsertNote(
                    AyahNoteEntity(existing?.id ?: 0, surahNumber, ayahNumber, page, cleaned, System.currentTimeMillis())
                )
            }
        }

    suspend fun deleteAyahNote(surahNumber: Int, ayahNumber: Int) =
        withContext(Dispatchers.IO) { userDao.deleteNoteForAyah(surahNumber, ayahNumber) }

    suspend fun saveAudioMappings(mappings: List<OfflineAudioMappingEntity>) =
        withContext(Dispatchers.IO) { userDao.upsertAudioMappings(mappings) }

    suspend fun getAudioForAyahOrSurah(surahNumber: Int, ayahNumber: Int): OfflineAudioMappingEntity? =
        withContext(Dispatchers.IO) {
            userDao.getAudioMapping("ayah:$surahNumber:$ayahNumber") ?: userDao.getAudioMapping("surah:$surahNumber")
        }

    suspend fun clearAllAudioMappings() = withContext(Dispatchers.IO) { userDao.clearAllAudioMappings() }

    suspend fun getDatasetIntegrityInfo(): DatasetIntegrityInfo = withContext(Dispatchers.IO) {
        DatasetIntegrityInfo(
            surahCount = contentDao.getSurahCount(),
            ayahCount = contentDao.getAyahCount(),
            pageCount = contentDao.getPageCount(),
            juzCount = 30,
            hizbCount = 60,
            bookmarkCount = userDao.getAllBookmarksSync().size,
            noteCount = userDao.getAllNotesSync().size,
            audioFilesMappedCount = 0
        )
    }

    suspend fun exportBackupJson(includeBookmarks: Boolean = true, includeNotes: Boolean = true): String =
        withContext(Dispatchers.IO) {
            val root = JSONObject().put("format", "al_quran_mushaf_backup_v1").put("exportedAt", System.currentTimeMillis())
            if (includeBookmarks) {
                val colArr = JSONArray()
                userDao.getCollectionsSync().forEach { c ->
                    colArr.put(JSONObject().put("id", c.id).put("name", c.name).put("description", c.description).put("createdAt", c.createdAt))
                }
                root.put("collections", colArr)

                val bmArr = JSONArray()
                userDao.getAllBookmarksSync().forEach { b ->
                    bmArr.put(JSONObject().put("surahNumber", b.surahNumber).put("ayahNumber", b.ayahNumber).put("page", b.page).put("collectionId", b.collectionId).put("createdAt", b.createdAt))
                }
                root.put("bookmarks", bmArr)
            }
            if (includeNotes) {
                val nArr = JSONArray()
                userDao.getAllNotesSync().forEach { n ->
                    nArr.put(JSONObject().put("surahNumber", n.surahNumber).put("ayahNumber", n.ayahNumber).put("page", n.page).put("noteText", n.noteText).put("updatedAt", n.updatedAt))
                }
                root.put("notes", nArr)
            }
            root.toString(2)
        }

    suspend fun importBackupJson(jsonText: String): Pair<Int, Int> = withContext(Dispatchers.IO) {
        ensureDefaultCollection()
        val root = JSONObject(jsonText)
        val colIdMap = mutableMapOf<Long, Long>()
        val existingCols = userDao.getCollectionsSync().associateBy { it.name.lowercase(Locale.ROOT) }
        root.optJSONArray("collections")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val oldId = o.optLong("id", 1L)
                val name = o.optString("name", "Imported")
                val existing = existingCols[name.lowercase(Locale.ROOT)]
                colIdMap[oldId] = existing?.id ?: userDao.insertCollection(BookmarkCollectionEntity(name = name, description = o.optString("description", "")))
            }
        }
        var bmCount = 0
        root.optJSONArray("bookmarks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val s = o.optInt("surahNumber", 0)
                val a = o.optInt("ayahNumber", 0)
                if (s in 1..114 && a >= 1) {
                    val pg = o.optInt("page", contentDao.getAyah(s, a)?.page ?: 1)
                    val colId = colIdMap[o.optLong("collectionId", 1L)] ?: 1L
                    userDao.insertBookmark(BookmarkEntity(surahNumber = s, ayahNumber = a, page = pg, collectionId = colId))
                    bmCount++
                }
            }
        }
        var noteCount = 0
        root.optJSONArray("notes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val s = o.optInt("surahNumber", 0)
                val a = o.optInt("ayahNumber", 0)
                val txt = o.optString("noteText", "").trim()
                if (s in 1..114 && a >= 1 && txt.isNotEmpty()) {
                    val pg = o.optInt("page", contentDao.getAyah(s, a)?.page ?: 1)
                    val existing = userDao.getNoteForAyah(s, a)
                    userDao.upsertNote(AyahNoteEntity(existing?.id ?: 0, s, a, pg, txt, o.optLong("updatedAt", System.currentTimeMillis())))
                    noteCount++
                }
            }
        }
        bmCount to noteCount
    }

    companion object {
        fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun create(context: Context): QuranRepository {
            val contentDb = com.example.data.content.QuranContentDatabase.getInstance(context)
            val userDb = com.example.data.user.UserQuranDatabase.getInstance(context)
            return QuranRepository(contentDb.quranContentDao(), userDb.userDataDao(), ReadingPreferencesRepository(context))
        }
    }
}
