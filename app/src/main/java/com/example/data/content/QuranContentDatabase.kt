package com.example.data.content

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranContentDao {

    @Query("SELECT * FROM surahs ORDER BY number ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs ORDER BY number ASC")
    suspend fun getAllSurahs(): List<SurahEntity>

    @Query("SELECT * FROM surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurahByNumber(surahNumber: Int): SurahEntity?

    @Query("SELECT * FROM ayahs WHERE page = :page ORDER BY id ASC")
    suspend fun getAyahsByPage(page: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    suspend fun getAyahsBySurah(surahNumber: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getAyah(surahNumber: Int, ayahNumber: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE id = :id LIMIT 1")
    suspend fun getAyahById(id: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE juz = :juz ORDER BY id ASC LIMIT 1")
    suspend fun getFirstAyahOfJuz(juz: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE hizb = :hizb ORDER BY id ASC LIMIT 1")
    suspend fun getFirstAyahOfHizb(hizb: Int): AyahEntity?

    @Query(
        """
        SELECT juz,
               MIN(page) AS startPage,
               (SELECT a2.surahNumber FROM ayahs a2 WHERE a2.juz = ayahs.juz ORDER BY a2.id ASC LIMIT 1) AS startSurah,
               (SELECT a3.ayahNumber FROM ayahs a3 WHERE a3.juz = ayahs.juz ORDER BY a3.id ASC LIMIT 1) AS startAyah,
               COUNT(*) AS ayahCount
        FROM ayahs
        GROUP BY juz
        ORDER BY juz ASC
        """
    )
    suspend fun getJuzSummaries(): List<JuzSummaryRow>

    @Query(
        """
        SELECT hizb,
               MIN(juz) AS juz,
               MIN(page) AS startPage,
               (SELECT a2.surahNumber FROM ayahs a2 WHERE a2.hizb = ayahs.hizb ORDER BY a2.id ASC LIMIT 1) AS startSurah,
               (SELECT a3.ayahNumber FROM ayahs a3 WHERE a3.hizb = ayahs.hizb ORDER BY a3.id ASC LIMIT 1) AS startAyah,
               COUNT(*) AS ayahCount
        FROM ayahs
        GROUP BY hizb
        ORDER BY hizb ASC
        """
    )
    suspend fun getHizbSummaries(): List<HizbSummaryRow>

    @Query(
        """
        SELECT * FROM ayahs
        WHERE textCleanArabic LIKE '%' || :normalizedArabic || '%'
           OR textUthmani LIKE '%' || :rawQuery || '%'
           OR translationMuhiuddin LIKE '%' || :rawQuery || '%'
           OR translationHoque LIKE '%' || :rawQuery || '%'
        ORDER BY id ASC
        LIMIT :limit
        """
    )
    suspend fun searchAyahs(rawQuery: String, normalizedArabic: String, limit: Int = 80): List<AyahEntity>

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun getSurahCount(): Int

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun getAyahCount(): Int

    @Query("SELECT COUNT(DISTINCT page) FROM ayahs")
    suspend fun getPageCount(): Int
}

@Database(
    entities = [SurahEntity::class, AyahEntity::class],
    version = 1,
    exportSchema = false
)
abstract class QuranContentDatabase : RoomDatabase() {
    abstract fun quranContentDao(): QuranContentDao

    companion object {
        @Volatile
        private var INSTANCE: QuranContentDatabase? = null

        fun getInstance(context: Context): QuranContentDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuranContentDatabase::class.java,
                    "quran_content_v1.db"
                )
                    .createFromAsset("quran_content.db")
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
