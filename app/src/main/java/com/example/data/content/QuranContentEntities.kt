package com.example.data.content

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val nameArabic: String,
    val nameArabicShort: String,
    val nameEnglish: String,
    val nameEnglishMeaning: String,
    val nameBengali: String,
    val meaningBengali: String,
    val ayahCount: Int,
    val revelationType: String,
    val startPage: Int,
    val startJuz: Int
) {
    val isMakki: Boolean
        get() = revelationType.equals("Meccan", ignoreCase = true)

    val revelationLabelBengali: String
        get() = if (isMakki) "মাক্কী" else "মাদানী"
}

@Entity(
    tableName = "ayahs",
    indices = [
        Index(value = ["surahNumber", "ayahNumber"]),
        Index(value = ["page"]),
        Index(value = ["juz"]),
        Index(value = ["hizb"])
    ]
)
data class AyahEntity(
    @PrimaryKey val id: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val textUthmani: String,
    val textCleanArabic: String,
    val translationMuhiuddin: String,
    val translationHoque: String,
    val tafsirMokhtasar: String,
    val tafsirAhsanulBayaan: String,
    val page: Int,
    val juz: Int,
    val hizbQuarter: Int,
    val hizb: Int,
    val ruku: Int,
    val sajdaType: String
)

data class JuzSummaryRow(
    val juz: Int,
    val startPage: Int,
    val startSurah: Int,
    val startAyah: Int,
    val ayahCount: Int
)

data class HizbSummaryRow(
    val hizb: Int,
    val juz: Int,
    val startPage: Int,
    val startSurah: Int,
    val startAyah: Int,
    val ayahCount: Int
)
