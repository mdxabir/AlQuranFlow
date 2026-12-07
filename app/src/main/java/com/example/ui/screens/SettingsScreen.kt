package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.ArabicFontChoice
import com.example.data.preferences.AudioRepeatMode
import com.example.data.preferences.BengaliFontChoice
import com.example.data.preferences.MushafLayoutStyle
import com.example.data.preferences.ReadingDisplayMode
import com.example.data.preferences.ReadingTheme
import com.example.data.preferences.TafsirEdition
import com.example.data.preferences.TranslationEdition
import com.example.ui.QuranViewModel
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.toFontFamily
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: QuranViewModel,
    contentPadding: PaddingValues,
    onImportAudioFolder: () -> Unit,
    onExportBookmarks: () -> Unit,
    onExportNotes: () -> Unit,
    onExportFullBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val datasetInfo by viewModel.datasetInfo.collectAsStateWithLifecycle()
    val audioMappings by viewModel.audioMappings.collectAsStateWithLifecycle()
    val colors = LocalMushafColors.current

    LaunchedEffect(Unit) {
        viewModel.refreshDatasetInfo()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("settings_screen_list")
        ) {
            item {
                Text(
                    text = "Reading & App Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.emeraldAccent
                )
            }

            // Live Typography Preview Box
            item {
                SettingsSectionCard(title = "Live Mushaf Preview") {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ\u00A0\uFD3F٢\uFD3E",
                            fontFamily = prefs.arabicFontChoice.toFontFamily(),
                            fontSize = prefs.arabicFontSizeSp.sp,
                            lineHeight = (prefs.arabicFontSizeSp * prefs.arabicLineHeightMultiplier).sp,
                            color = colors.arabicInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "যাবতীয় প্রশংসা আল্লাহ তা’আলার যিনি সকল সৃষ্টি জগতের পালনকর্তা।",
                        fontFamily = prefs.bengaliFontChoice.toFontFamily(),
                        fontSize = prefs.bengaliFontSizeSp.sp,
                        lineHeight = (prefs.bengaliFontSizeSp * 1.6f).sp,
                        color = colors.bengaliInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 1. READING SETTINGS
            item {
                SettingsSectionCard(title = "Reading Settings") {
                    SliderSettingRow(
                        label = "Arabic Font Size",
                        valueText = "${prefs.arabicFontSizeSp.roundToInt()} sp",
                        value = prefs.arabicFontSizeSp,
                        valueRange = 18f..42f,
                        onValueChange = { viewModel.setArabicFontSize(it) }
                    )
                    SliderSettingRow(
                        label = "Arabic Line Spacing",
                        valueText = String.format("%.2fx", prefs.arabicLineHeightMultiplier),
                        value = prefs.arabicLineHeightMultiplier,
                        valueRange = 1.5f..2.6f,
                        onValueChange = { viewModel.setArabicLineSpacing(it) }
                    )
                    SliderSettingRow(
                        label = "Bengali Font Size",
                        valueText = "${prefs.bengaliFontSizeSp.roundToInt()} sp",
                        value = prefs.bengaliFontSizeSp,
                        valueRange = 12f..26f,
                        onValueChange = { viewModel.setBengaliFontSize(it) }
                    )
                    SliderSettingRow(
                        label = "Daily Reading Goal",
                        valueText = "${prefs.dailyPageGoal} pages / day",
                        value = prefs.dailyPageGoal.toFloat(),
                        valueRange = 1f..30f,
                        onValueChange = { viewModel.setDailyPageGoal(it.roundToInt()) }
                    )

                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "Default Reading Display Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.emeraldAccent
                    )
                    ReadingDisplayMode.entries.forEach { mode ->
                        RadioOptionRow(
                            title = mode.label,
                            selected = prefs.displayMode == mode,
                            onClick = { viewModel.setDisplayMode(mode) }
                        )
                    }

                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "Mushaf Page Layout",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.emeraldAccent
                    )
                    MushafLayoutStyle.entries.forEach { style ->
                        RadioOptionRow(
                            title = style.label,
                            selected = prefs.mushafLayoutStyle == style,
                            onClick = { viewModel.setMushafLayoutStyle(style) }
                        )
                    }

                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Keep Screen Awake",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.arabicInk
                            )
                            Text(
                                text = "Prevent display sleep while reading Mushaf",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedInk
                            )
                        }
                        Switch(
                            checked = prefs.keepScreenAwake,
                            onCheckedChange = { viewModel.setKeepScreenAwake(it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = colors.emeraldAccent),
                            modifier = Modifier.testTag("settings_keep_awake_switch")
                        )
                    }
                }
            }

            // 2. APPEARANCE
            item {
                SettingsSectionCard(title = "Appearance & Fonts") {
                    Text(
                        text = "Reading Theme",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.emeraldAccent
                    )
                    ReadingTheme.entries.forEach { theme ->
                        RadioOptionRow(
                            title = theme.label,
                            selected = prefs.readingTheme == theme,
                            onClick = { viewModel.setReadingTheme(theme) }
                        )
                    }

                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "Arabic Quran Script Font",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.emeraldAccent
                    )
                    ArabicFontChoice.entries.forEach { font ->
                        RadioOptionRow(
                            title = font.label,
                            subtitle = font.subtitle,
                            selected = prefs.arabicFontChoice == font,
                            onClick = { viewModel.setArabicFontChoice(font) }
                        )
                    }

                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "Bengali Typography Font",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.emeraldAccent
                    )
                    BengaliFontChoice.entries.forEach { font ->
                        RadioOptionRow(
                            title = font.label,
                            subtitle = font.subtitle,
                            selected = prefs.bengaliFontChoice == font,
                            onClick = { viewModel.setBengaliFontChoice(font) }
                        )
                    }
                }
            }

            // 3. QURAN CONTENT & OFFLINE RECITATION
            item {
                SettingsSectionCard(title = "Quran Translation & Tafsir") {
                    Text(
                        text = "Bengali Translation Edition",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.emeraldAccent
                    )
                    TranslationEdition.entries.forEach { ed ->
                        RadioOptionRow(
                            title = "${ed.titleBengali} (${ed.titleEnglish})",
                            subtitle = ed.attribution,
                            selected = prefs.translationEdition == ed,
                            onClick = { viewModel.setTranslationEdition(ed) }
                        )
                    }

                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "Bengali Tafsir Source",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.emeraldAccent
                    )
                    TafsirEdition.entries.forEach { ed ->
                        RadioOptionRow(
                            title = "${ed.titleBengali} (${ed.titleEnglish})",
                            subtitle = ed.attribution,
                            selected = prefs.tafsirEdition == ed,
                            onClick = { viewModel.setTafsirEdition(ed) }
                        )
                    }
                }
            }

            // OFFLINE AUDIO RECITATION
            item {
                SettingsSectionCard(title = "Offline Audio Recitation") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AudioFile,
                            contentDescription = null,
                            tint = colors.emeraldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (audioMappings.isEmpty()) {
                                "No offline audio files imported yet."
                            } else {
                                "${audioMappings.size} offline recitation audio files linked."
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.arabicInk
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "This app never streams audio online. Import your own offline Quran MP3/M4A/OGG folder using standard naming (e.g. 001001.mp3 for Surah 1 Ayah 1, 1_1.mp3, or 001.mp3 for full Surah).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedInk
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = onImportAudioFolder,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.emeraldAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_import_audio_folder")
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Import Offline Audio Folder")
                    }

                    if (audioMappings.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { viewModel.clearOfflineAudioLibrary() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Clear Linked Audio Files")
                        }
                    }

                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 10.dp))

                    Text(
                        text = "Playback Speed",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.emeraldAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { sp ->
                            val selected = kotlin.math.abs(prefs.audioSpeed - sp) < 0.05f
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) colors.emeraldAccent else colors.paperBackground)
                                    .border(0.8.dp, colors.hairline, RoundedCornerShape(10.dp))
                                    .clickable { viewModel.setAudioSpeed(sp) }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${sp}x",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else colors.arabicInk
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Repeat Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.emeraldAccent
                    )
                    AudioRepeatMode.entries.forEach { mode ->
                        RadioOptionRow(
                            title = mode.label,
                            selected = prefs.audioRepeatMode == mode,
                            onClick = { viewModel.setAudioRepeatMode(mode) }
                        )
                    }
                }
            }

            // 4. DATA, LOCAL DATABASE INFO & BACKUP
            item {
                SettingsSectionCard(title = "Offline Database & Backup") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = colors.emeraldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Verified Bundled Offline Dataset",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.arabicInk
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    val info = datasetInfo
                    Text(
                        text = if (info != null) {
                            "• ${info.surahCount} Surahs · ${info.ayahCount} Ayahs · ${info.pageCount} Madani Mushaf Pages\n" +
                                "• ${info.juzCount} Juz · ${info.hizbCount} Hizb (240 Quarters)\n" +
                                "• ${info.bookmarkCount} Bookmarks · ${info.noteCount} Personal Notes · ${audioMappings.size} Audio Links"
                        } else {
                            "Loading local database statistics…"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bengaliInk
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sources & Attribution:\n" +
                            "• Arabic Uthmani Text & Madani Pagination: Tanzil.net / King Fahd Complex via AlQuran.cloud (CC BY 3.0)\n" +
                            "• Bengali Translations: Maulana Muhiuddin Khan (bn.bengali) & Dr. Zohurul Hoque (bn.hoque)\n" +
                            "• Bengali Tafsirs: Tafsir Al-Mukhtasar (Center for Tafsir Studies / QUL) & Tafsir Ahsanul Bayaan (Bayaan Foundation / QUL)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedInk
                    )

                    HorizontalDivider(color = colors.hairline, modifier = Modifier.padding(vertical = 10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onExportBookmarks,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_export_bookmarks")
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export Bookmarks (JSON)")
                        }
                        OutlinedButton(
                            onClick = onExportNotes,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_export_notes")
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export Personal Notes (JSON)")
                        }
                        OutlinedButton(
                            onClick = onExportFullBackup,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_export_full_backup")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Export Full Backup (Bookmarks + Notes)")
                        }
                        Button(
                            onClick = onImportBackup,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.emeraldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_import_backup")
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Import / Restore Backup (JSON)")
                        }
                        OutlinedButton(
                            onClick = { viewModel.resetReadingPreferences() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_reset_preferences")
                        ) {
                            Text("Reset Reading Preferences to Defaults")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val colors = LocalMushafColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.paperSurface)
            .border(0.8.dp, colors.hairline, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.emeraldAccent,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        content()
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val colors = LocalMushafColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.titleSmall, color = colors.arabicInk)
            Text(text = valueText, style = MaterialTheme.typography.labelLarge, color = colors.emeraldAccent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = colors.emeraldAccent,
                activeTrackColor = colors.emeraldAccent,
                inactiveTrackColor = colors.hairline
            )
        )
    }
}

@Composable
private fun RadioOptionRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalMushafColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = colors.emeraldAccent)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = colors.arabicInk
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedInk
                )
            }
        }
    }
}
