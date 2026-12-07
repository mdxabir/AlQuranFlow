package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.quranPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "quran_reading_preferences"
)

enum class ReadingTheme(val label: String) {
    LIGHT_PAPER("Quran Paper (Light)"),
    DARK_READING("Night Mushaf (Dark)"),
    AUTOMATIC("Follow System")
}

enum class ReadingDisplayMode(val label: String, val shortLabel: String) {
    ARABIC_ONLY("Arabic Mushaf Only", "Mushaf"),
    ARABIC_AND_BENGALI("Arabic + Bengali Translation", "Arabic + BN"),
    BENGALI_ONLY("Bengali Translation Only", "Bengali"),
    ARABIC_BENGALI_TAFSIR("Arabic + Translation + Tafsir", "Full Study")
}

enum class MushafLayoutStyle(val label: String) {
    TRADITIONAL_FRAMED("Traditional Framed Mushaf"),
    MINIMAL_OPEN("Clean Open Margins")
}

enum class ArabicFontChoice(val label: String, val subtitle: String) {
    AMIRI_QURAN("Amiri Quran", "Classic Madani Uthmani Naskh"),
    SCHEHERAZADE_NEW("Scheherazade New", "Bold Traditional Naskh"),
    AMIRI("Amiri Classical", "Refined Calligraphic Naskh")
}

enum class BengaliFontChoice(val label: String, val subtitle: String) {
    NOTO_SERIF_BENGALI("Noto Serif Bengali", "Traditional Book Serif"),
    HIND_SILIGURI("Hind Siliguri", "Clean Modern Sans")
}

enum class TranslationEdition(
    val id: String,
    val titleBengali: String,
    val titleEnglish: String,
    val attribution: String
) {
    MUHIUDDIN_KHAN(
        id = "bn.bengali",
        titleBengali = "মাওলানা মুহিউদ্দীন খান",
        titleEnglish = "Muhiuddin Khan",
        attribution = "King Fahd Complex / Tanzil (bn.bengali)"
    ),
    ZOHURUL_HOQUE(
        id = "bn.hoque",
        titleBengali = "ড. জহুরুল হক",
        titleEnglish = "Dr. Zohurul Hoque",
        attribution = "AlQuran.cloud Verified Edition (bn.hoque)"
    )
}

enum class TafsirEdition(
    val id: String,
    val titleBengali: String,
    val titleEnglish: String,
    val attribution: String
) {
    MOKHTASAR(
        id = "bengali-mokhtasar",
        titleBengali = "তাফসীর আল-মুখতাসার",
        titleEnglish = "Tafsir Al-Mukhtasar (Bengali)",
        attribution = "Center for Tafsir Studies · QUL Tarteel (All 6,236 Ayahs)"
    ),
    AHSANUL_BAYAAN(
        id = "bn-tafsir-ahsanul-bayaan",
        titleBengali = "তাফসীর আহসানুল বায়ান",
        titleEnglish = "Tafsir Ahsanul Bayaan (Bengali)",
        attribution = "Bayaan Foundation · QUL Tarteel (All 6,236 Ayahs)"
    )
}

enum class AudioRepeatMode(val label: String) {
    NONE("No Repeat"),
    REPEAT_AYAH("Repeat Ayah"),
    REPEAT_SURAH("Repeat Surah")
}

data class QuranReadingPreferences(
    val arabicFontSizeSp: Float = 26f,
    val bengaliFontSizeSp: Float = 15.5f,
    val arabicLineHeightMultiplier: Float = 2.0f,
    val readingTheme: ReadingTheme = ReadingTheme.LIGHT_PAPER,
    val displayMode: ReadingDisplayMode = ReadingDisplayMode.ARABIC_ONLY,
    val mushafLayoutStyle: MushafLayoutStyle = MushafLayoutStyle.TRADITIONAL_FRAMED,
    val arabicFontChoice: ArabicFontChoice = ArabicFontChoice.AMIRI_QURAN,
    val bengaliFontChoice: BengaliFontChoice = BengaliFontChoice.NOTO_SERIF_BENGALI,
    val translationEdition: TranslationEdition = TranslationEdition.MUHIUDDIN_KHAN,
    val tafsirEdition: TafsirEdition = TafsirEdition.MOKHTASAR,
    val keepScreenAwake: Boolean = true,
    val lastReadPage: Int = 1,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val dailyPageGoal: Int = 4,
    val audioSpeed: Float = 1.0f,
    val audioRepeatMode: AudioRepeatMode = AudioRepeatMode.NONE
)

class ReadingPreferencesRepository(private val context: Context) {

    private object Keys {
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size_sp")
        val BENGALI_FONT_SIZE = floatPreferencesKey("bengali_font_size_sp")
        val ARABIC_LINE_SPACING = floatPreferencesKey("arabic_line_spacing")
        val READING_THEME = stringPreferencesKey("reading_theme")
        val DISPLAY_MODE = stringPreferencesKey("display_mode")
        val MUSHAF_LAYOUT = stringPreferencesKey("mushaf_layout")
        val ARABIC_FONT = stringPreferencesKey("arabic_font")
        val BENGALI_FONT = stringPreferencesKey("bengali_font")
        val TRANSLATION_EDITION = stringPreferencesKey("translation_edition")
        val TAFSIR_EDITION = stringPreferencesKey("tafsir_edition")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val LAST_READ_PAGE = intPreferencesKey("last_read_page")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val DAILY_PAGE_GOAL = intPreferencesKey("daily_page_goal")
        val AUDIO_SPEED = floatPreferencesKey("audio_speed")
        val AUDIO_REPEAT = stringPreferencesKey("audio_repeat")
    }

    val preferencesFlow: Flow<QuranReadingPreferences> = context.quranPreferencesDataStore.data
        .map { prefs ->
            QuranReadingPreferences(
                arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
                bengaliFontSizeSp = prefs[Keys.BENGALI_FONT_SIZE] ?: 15.5f,
                arabicLineHeightMultiplier = prefs[Keys.ARABIC_LINE_SPACING] ?: 2.0f,
                readingTheme = prefs[Keys.READING_THEME]?.let { runCatching { ReadingTheme.valueOf(it) }.getOrNull() }
                    ?: ReadingTheme.LIGHT_PAPER,
                displayMode = prefs[Keys.DISPLAY_MODE]?.let { runCatching { ReadingDisplayMode.valueOf(it) }.getOrNull() }
                    ?: ReadingDisplayMode.ARABIC_ONLY,
                mushafLayoutStyle = prefs[Keys.MUSHAF_LAYOUT]?.let { runCatching { MushafLayoutStyle.valueOf(it) }.getOrNull() }
                    ?: MushafLayoutStyle.TRADITIONAL_FRAMED,
                arabicFontChoice = prefs[Keys.ARABIC_FONT]?.let { runCatching { ArabicFontChoice.valueOf(it) }.getOrNull() }
                    ?: ArabicFontChoice.AMIRI_QURAN,
                bengaliFontChoice = prefs[Keys.BENGALI_FONT]?.let { runCatching { BengaliFontChoice.valueOf(it) }.getOrNull() }
                    ?: BengaliFontChoice.NOTO_SERIF_BENGALI,
                translationEdition = prefs[Keys.TRANSLATION_EDITION]?.let { runCatching { TranslationEdition.valueOf(it) }.getOrNull() }
                    ?: TranslationEdition.MUHIUDDIN_KHAN,
                tafsirEdition = prefs[Keys.TAFSIR_EDITION]?.let { runCatching { TafsirEdition.valueOf(it) }.getOrNull() }
                    ?: TafsirEdition.MOKHTASAR,
                keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: true,
                lastReadPage = (prefs[Keys.LAST_READ_PAGE] ?: 1).coerceIn(1, 604),
                lastReadSurah = (prefs[Keys.LAST_READ_SURAH] ?: 1).coerceIn(1, 114),
                lastReadAyah = (prefs[Keys.LAST_READ_AYAH] ?: 1).coerceAtLeast(1),
                dailyPageGoal = (prefs[Keys.DAILY_PAGE_GOAL] ?: 4).coerceIn(1, 60),
                audioSpeed = (prefs[Keys.AUDIO_SPEED] ?: 1.0f).coerceIn(0.5f, 2.0f),
                audioRepeatMode = prefs[Keys.AUDIO_REPEAT]?.let { runCatching { AudioRepeatMode.valueOf(it) }.getOrNull() }
                    ?: AudioRepeatMode.NONE
            )
        }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.quranPreferencesDataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(18f, 42f) }
    }

    suspend fun setBengaliFontSize(sizeSp: Float) {
        context.quranPreferencesDataStore.edit { it[Keys.BENGALI_FONT_SIZE] = sizeSp.coerceIn(12f, 26f) }
    }

    suspend fun setArabicLineSpacing(multiplier: Float) {
        context.quranPreferencesDataStore.edit { it[Keys.ARABIC_LINE_SPACING] = multiplier.coerceIn(1.5f, 2.6f) }
    }

    suspend fun setReadingTheme(theme: ReadingTheme) {
        context.quranPreferencesDataStore.edit { it[Keys.READING_THEME] = theme.name }
    }

    suspend fun setDisplayMode(mode: ReadingDisplayMode) {
        context.quranPreferencesDataStore.edit { it[Keys.DISPLAY_MODE] = mode.name }
    }

    suspend fun setMushafLayoutStyle(style: MushafLayoutStyle) {
        context.quranPreferencesDataStore.edit { it[Keys.MUSHAF_LAYOUT] = style.name }
    }

    suspend fun setArabicFontChoice(choice: ArabicFontChoice) {
        context.quranPreferencesDataStore.edit { it[Keys.ARABIC_FONT] = choice.name }
    }

    suspend fun setBengaliFontChoice(choice: BengaliFontChoice) {
        context.quranPreferencesDataStore.edit { it[Keys.BENGALI_FONT] = choice.name }
    }

    suspend fun setTranslationEdition(edition: TranslationEdition) {
        context.quranPreferencesDataStore.edit { it[Keys.TRANSLATION_EDITION] = edition.name }
    }

    suspend fun setTafsirEdition(edition: TafsirEdition) {
        context.quranPreferencesDataStore.edit { it[Keys.TAFSIR_EDITION] = edition.name }
    }

    suspend fun setKeepScreenAwake(keepAwake: Boolean) {
        context.quranPreferencesDataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = keepAwake }
    }

    suspend fun setDailyPageGoal(pages: Int) {
        context.quranPreferencesDataStore.edit { it[Keys.DAILY_PAGE_GOAL] = pages.coerceIn(1, 60) }
    }

    suspend fun setAudioSpeed(speed: Float) {
        context.quranPreferencesDataStore.edit { it[Keys.AUDIO_SPEED] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setAudioRepeatMode(mode: AudioRepeatMode) {
        context.quranPreferencesDataStore.edit { it[Keys.AUDIO_REPEAT] = mode.name }
    }

    suspend fun saveLastReadPosition(page: Int, surah: Int, ayah: Int) {
        context.quranPreferencesDataStore.edit {
            it[Keys.LAST_READ_PAGE] = page.coerceIn(1, 604)
            it[Keys.LAST_READ_SURAH] = surah.coerceIn(1, 114)
            it[Keys.LAST_READ_AYAH] = ayah.coerceAtLeast(1)
        }
    }

    suspend fun resetReadingPreferences() {
        context.quranPreferencesDataStore.edit { prefs ->
            val savedPage = prefs[Keys.LAST_READ_PAGE] ?: 1
            val savedSurah = prefs[Keys.LAST_READ_SURAH] ?: 1
            val savedAyah = prefs[Keys.LAST_READ_AYAH] ?: 1
            prefs.clear()
            prefs[Keys.LAST_READ_PAGE] = savedPage
            prefs[Keys.LAST_READ_SURAH] = savedSurah
            prefs[Keys.LAST_READ_AYAH] = savedAyah
        }
    }
}
