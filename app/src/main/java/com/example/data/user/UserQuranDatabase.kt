package com.example.data.user

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookmark_collections")
data class BookmarkCollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bookmarks",
    indices = [
        Index(value = ["surahNumber", "ayahNumber", "collectionId"], unique = true),
        Index(value = ["collectionId"])
    ]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val page: Int,
    val collectionId: Long = 1L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "ayah_notes",
    indices = [Index(value = ["surahNumber", "ayahNumber"], unique = true)]
)
data class AyahNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val page: Int,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "surah_progress")
data class SurahProgressEntity(
    @PrimaryKey val surahNumber: Int,
    val isFavorite: Boolean = false,
    val isCompleted: Boolean = false,
    val lastReadAt: Long = 0L,
    val lastReadAyah: Int = 1
)

@Entity(tableName = "daily_reading_log")
data class DailyReadingLogEntity(
    @PrimaryKey val dateKey: String,
    val pagesReadCount: Int = 0,
    val ayahsReadCount: Int = 0,
    val lastPage: Int = 1,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_audio_mappings")
data class OfflineAudioMappingEntity(
    @PrimaryKey val key: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val uriString: String,
    val displayName: String,
    val importedAt: Long = System.currentTimeMillis()
)

@Dao
interface UserDataDao {
    @Query("SELECT * FROM bookmark_collections ORDER BY id ASC")
    fun observeCollections(): Flow<List<BookmarkCollectionEntity>>

    @Query("SELECT * FROM bookmark_collections ORDER BY id ASC")
    suspend fun getCollectionsSync(): List<BookmarkCollectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: BookmarkCollectionEntity): Long

    @Query("DELETE FROM bookmark_collections WHERE id = :id AND id != 1")
    suspend fun deleteCollection(id: Long)

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    suspend fun getAllBookmarksSync(): List<BookmarkEntity>

    @Query("SELECT * FROM bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun getBookmarksForAyah(surahNumber: Int, ayahNumber: Int): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity): Long

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: Long)

    @Query("DELETE FROM bookmarks WHERE collectionId = :collectionId")
    suspend fun deleteBookmarksInCollection(collectionId: Long)

    @Query("SELECT * FROM ayah_notes ORDER BY updatedAt DESC")
    fun observeAllNotes(): Flow<List<AyahNoteEntity>>

    @Query("SELECT * FROM ayah_notes ORDER BY updatedAt DESC")
    suspend fun getAllNotesSync(): List<AyahNoteEntity>

    @Query("SELECT * FROM ayah_notes WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getNoteForAyah(surahNumber: Int, ayahNumber: Int): AyahNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: AyahNoteEntity): Long

    @Query("DELETE FROM ayah_notes WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteNoteForAyah(surahNumber: Int, ayahNumber: Int)

    @Query("SELECT * FROM surah_progress")
    fun observeAllSurahProgress(): Flow<List<SurahProgressEntity>>

    @Query("SELECT * FROM surah_progress WHERE surahNumber = :surahNumber LIMIT 1")
    suspend fun getSurahProgress(surahNumber: Int): SurahProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurahProgress(progress: SurahProgressEntity)

    @Query("SELECT * FROM daily_reading_log ORDER BY dateKey DESC LIMIT 30")
    fun observeRecentDailyLogs(): Flow<List<DailyReadingLogEntity>>

    @Query("SELECT * FROM daily_reading_log WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyLog(dateKey: String): DailyReadingLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: DailyReadingLogEntity)

    @Query("SELECT * FROM offline_audio_mappings ORDER BY surahNumber ASC, ayahNumber ASC")
    fun observeOfflineAudioMappings(): Flow<List<OfflineAudioMappingEntity>>

    @Query("SELECT * FROM offline_audio_mappings WHERE `key` = :key LIMIT 1")
    suspend fun getAudioMapping(key: String): OfflineAudioMappingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAudioMappings(mappings: List<OfflineAudioMappingEntity>)

    @Query("DELETE FROM offline_audio_mappings")
    suspend fun clearAllAudioMappings()
}

@Database(
    entities = [
        BookmarkCollectionEntity::class,
        BookmarkEntity::class,
        AyahNoteEntity::class,
        SurahProgressEntity::class,
        DailyReadingLogEntity::class,
        OfflineAudioMappingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UserQuranDatabase : RoomDatabase() {
    abstract fun userDataDao(): UserDataDao

    companion object {
        @Volatile
        private var INSTANCE: UserQuranDatabase? = null

        fun getInstance(context: Context): UserQuranDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UserQuranDatabase::class.java,
                    "user_quran_v1.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
