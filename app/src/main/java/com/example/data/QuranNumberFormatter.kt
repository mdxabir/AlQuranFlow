package com.example.data

object QuranNumberFormatter {
    private val ARABIC_INDIC_DIGITS = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    private val BENGALI_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toArabicIndic(number: Int): String =
        number.toString().map { ch -> if (ch in '0'..'9') ARABIC_INDIC_DIGITS[ch - '0'] else ch }.joinToString("")

    fun toBengaliDigits(number: Int): String =
        number.toString().map { ch -> if (ch in '0'..'9') BENGALI_DIGITS[ch - '0'] else ch }.joinToString("")

    fun toAyahEndOrnament(ayahNumber: Int): String = "\u00A0\uFD3F${toArabicIndic(ayahNumber)}\uFD3E"

    fun normalizeArabicForSearch(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '\u0610'..'\u061A',
                in '\u064B'..'\u065F',
                '\u0640',
                '\u0670',
                in '\u06D6'..'\u06ED' -> continue
                '\u0622', '\u0623', '\u0625', '\u0671' -> sb.append('\u0627')
                '\u0649' -> sb.append('\u064A')
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }

    fun normalizeDigitsToAscii(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '০'..'৯' -> sb.append(('0'.code + (ch - '০')).toChar())
                in '٠'..'٩' -> sb.append(('0'.code + (ch - '٠')).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
