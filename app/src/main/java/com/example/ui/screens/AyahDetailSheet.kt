package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranNumberFormatter
import com.example.data.preferences.QuranReadingPreferences
import com.example.data.preferences.TafsirEdition
import com.example.data.preferences.TranslationEdition
import com.example.data.user.BookmarkCollectionEntity
import com.example.ui.SelectedAyahDetail
import com.example.ui.components.MushafGoldDivider
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.toFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahDetailBottomSheet(
    detail: SelectedAyahDetail,
    prefs: QuranReadingPreferences,
    isBookmarked: Boolean,
    existingNoteText: String,
    collections: List<BookmarkCollectionEntity>,
    onDismiss: () -> Unit,
    onNavigateAyah: (Int) -> Unit,
    onToggleBookmark: (Long) -> Unit,
    onSaveNote: (String) -> Unit,
    onPlayAudio: () -> Unit,
    onSwitchTafsirEdition: (TafsirEdition) -> Unit,
    onSwitchTranslationEdition: (TranslationEdition) -> Unit,
    onNotifyCopied: (String) -> Unit
) {
    val colors = LocalMushafColors.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = detail.openFullTafsirImmediately)

    var showTafsirExpanded by remember(detail.ayah.id) { mutableStateOf(detail.openFullTafsirImmediately) }
    var showNoteDialog by remember(detail.ayah.id) { mutableStateOf(false) }
    var showCollectionPicker by remember { mutableStateOf(false) }

    val ayah = detail.ayah
    val surah = detail.surah
    val arabicFont = prefs.arabicFontChoice.toFontFamily()
    val bengaliFont = prefs.bengaliFontChoice.toFontFamily()

    val translationText = when (prefs.translationEdition) {
        TranslationEdition.MUHIUDDIN_KHAN -> ayah.translationMuhiuddin
        TranslationEdition.ZOHURUL_HOQUE -> ayah.translationHoque
    }
    val tafsirText = when (prefs.tafsirEdition) {
        TafsirEdition.MOKHTASAR -> ayah.tafsirMokhtasar
        TafsirEdition.AHSANUL_BAYAAN -> ayah.tafsirAhsanulBayaan
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.paperBackground,
        contentColor = colors.arabicInk,
        modifier = Modifier.testTag("ayah_detail_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 4.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onNavigateAyah(-1) }, enabled = ayah.id > 1, modifier = Modifier.testTag("ayah_sheet_prev_button")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous Ayah", tint = if (ayah.id > 1) colors.emeraldAccent else colors.mutedInk)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${surah.nameBengali} (${surah.nameEnglish}) · আয়াত ${QuranNumberFormatter.toBengaliDigits(ayah.ayahNumber)}",
                        fontFamily = bengaliFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = colors.emeraldAccent, textAlign = TextAlign.Center
                    )
                    Text("Surah ${surah.number}:${ayah.ayahNumber} · Page ${ayah.page} · Juz ${ayah.juz}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                }
                IconButton(onClick = { onNavigateAyah(+1) }, enabled = ayah.id < 6236, modifier = Modifier.testTag("ayah_sheet_next_button")) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next Ayah", tint = if (ayah.id < 6236) colors.emeraldAccent else colors.mutedInk)
                }
            }

            MushafGoldDivider(modifier = Modifier.padding(vertical = 6.dp))

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AyahActionChip(
                    if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    if (isBookmarked) "Saved" else "Bookmark", isBookmarked, "ayah_action_bookmark"
                ) {
                    if (collections.size > 1 && !isBookmarked) showCollectionPicker = true else onToggleBookmark(1L)
                }
                AyahActionChip(Icons.Default.PlayArrow, "Play Audio", false, "ayah_action_audio", onPlayAudio)
                AyahActionChip(Icons.AutoMirrored.Filled.MenuBook, if (showTafsirExpanded) "Hide Tafsir" else "Full Tafsir", showTafsirExpanded, "ayah_action_tafsir") {
                    showTafsirExpanded = !showTafsirExpanded
                }
                AyahActionChip(Icons.Default.EditNote, if (existingNoteText.isNotEmpty()) "Edit Note" else "Add Note", existingNoteText.isNotEmpty(), "ayah_action_note") {
                    showNoteDialog = true
                }
                AyahActionChip(Icons.Default.ContentCopy, "Copy Arabic", false, "ayah_action_copy_arabic") {
                    copyText(context, "Quran ${surah.number}:${ayah.ayahNumber}", ayah.textUthmani)
                    onNotifyCopied("Copied Arabic Ayah ${surah.number}:${ayah.ayahNumber}")
                }
                AyahActionChip(Icons.Default.ContentCopy, "Copy Bengali", false, "ayah_action_copy_translation") {
                    copyText(context, "Translation ${surah.number}:${ayah.ayahNumber}", translationText)
                    onNotifyCopied("Copied Bengali translation")
                }
                AyahActionChip(Icons.Default.Share, "Share", false, "ayah_action_share") {
                    val shareText = "${ayah.textUthmani}\n\n$translationText\n\n— ${surah.nameBengali} (${surah.nameEnglish}) ${surah.number}:${ayah.ayahNumber} [${prefs.translationEdition.titleBengali}]"
                    val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText) }
                    context.startActivity(Intent.createChooser(intent, "Share Ayah"))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = "${ayah.textUthmani}${QuranNumberFormatter.toAyahEndOrnament(ayah.ayahNumber)}",
                    fontFamily = arabicFont,
                    fontSize = (prefs.arabicFontSizeSp + 1f).coerceAtMost(36f).sp,
                    lineHeight = ((prefs.arabicFontSizeSp + 1f) * 1.95f).sp,
                    color = colors.arabicInk,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(colors.paperSurface).border(0.8.dp, colors.hairline, RoundedCornerShape(10.dp)).padding(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("বাংলা অনুবাদ · ${prefs.translationEdition.titleBengali}", fontFamily = bengaliFont, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = colors.emeraldAccent)
                Text(
                    text = "Switch",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.goldAccent,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable {
                        onSwitchTranslationEdition(if (prefs.translationEdition == TranslationEdition.MUHIUDDIN_KHAN) TranslationEdition.ZOHURUL_HOQUE else TranslationEdition.MUHIUDDIN_KHAN)
                    }.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(translationText, fontFamily = bengaliFont, fontSize = prefs.bengaliFontSizeSp.sp, lineHeight = (prefs.bengaliFontSizeSp * 1.65f).sp, color = colors.bengaliInk)
            Text("Source: ${prefs.translationEdition.attribution}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk, modifier = Modifier.padding(top = 4.dp))

            if (existingNoteText.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(colors.goldSoftContainer.copy(alpha = 0.65f))
                        .border(0.8.dp, colors.goldAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp)).clickable { showNoteDialog = true }.padding(12.dp)
                ) {
                    Text("Personal Note", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.emeraldAccent)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(existingNoteText, style = MaterialTheme.typography.bodyMedium, color = colors.arabicInk)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = colors.hairline)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { showTafsirExpanded = !showTafsirExpanded }.padding(vertical = 6.dp).testTag("tafsir_expand_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(prefs.tafsirEdition.titleBengali, fontFamily = bengaliFont, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = colors.emeraldAccent)
                    Text("${prefs.tafsirEdition.titleEnglish} · ${surah.nameBengali} ${QuranNumberFormatter.toBengaliDigits(surah.number)}:${QuranNumberFormatter.toBengaliDigits(ayah.ayahNumber)}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                }
                Icon(if (showTafsirExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, "Toggle Tafsir", tint = colors.emeraldAccent)
            }

            AnimatedVisibility(visible = showTafsirExpanded) {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                        TafsirEdition.entries.forEach { edition ->
                            val selected = edition == prefs.tafsirEdition
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(if (selected) colors.emeraldAccent else colors.paperSurface)
                                    .border(0.8.dp, if (selected) colors.emeraldAccent else colors.hairline, RoundedCornerShape(14.dp))
                                    .clickable { onSwitchTafsirEdition(edition) }.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(edition.titleBengali, fontFamily = bengaliFont, fontSize = 11.5.sp, color = if (selected) MaterialTheme.colorScheme.onPrimary else colors.arabicInk)
                            }
                        }
                    }

                    val paragraphs = remember(tafsirText) { tafsirText.split(Regex("\\n+")).filter { it.isNotBlank() } }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(colors.paperSurface).border(0.8.dp, colors.hairline, RoundedCornerShape(10.dp)).padding(14.dp)
                    ) {
                        paragraphs.forEach { para ->
                            Text(para.trim(), fontFamily = bengaliFont, fontSize = prefs.bengaliFontSizeSp.sp, lineHeight = (prefs.bengaliFontSizeSp * 1.7f).sp, color = colors.bengaliInk)
                        }
                        Text("Attribution: ${prefs.tafsirEdition.attribution}", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(onClick = { onNavigateAyah(-1) }, enabled = ayah.id > 1) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Previous Ayah")
                        }
                        OutlinedButton(onClick = { onNavigateAyah(+1) }, enabled = ayah.id < 6236) {
                            Text("Next Ayah")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showNoteDialog) {
        var draftNote by remember(existingNoteText) { mutableStateOf(existingNoteText) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            containerColor = colors.paperBackground,
            title = { Text("Note · ${surah.nameEnglish} ${surah.number}:${ayah.ayahNumber}", style = MaterialTheme.typography.titleMedium, color = colors.emeraldAccent) },
            text = {
                OutlinedTextField(
                    value = draftNote, onValueChange = { draftNote = it },
                    placeholder = { Text("Write a reflection or study note…") },
                    minLines = 4, maxLines = 8, modifier = Modifier.fillMaxWidth().testTag("ayah_note_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = { onSaveNote(draftNote); showNoteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.emeraldAccent),
                    modifier = Modifier.testTag("ayah_note_save_button")
                ) { Text("Save Note") }
            },
            dismissButton = { TextButton(onClick = { showNoteDialog = false }) { Text("Cancel") } }
        )
    }

    if (showCollectionPicker) {
        AlertDialog(
            onDismissRequest = { showCollectionPicker = false },
            containerColor = colors.paperBackground,
            title = { Text("Save to Collection", style = MaterialTheme.typography.titleMedium, color = colors.emeraldAccent) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    collections.forEach { col ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(colors.paperSurface)
                                .clickable { onToggleBookmark(col.id); showCollectionPicker = false }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Bookmark, null, tint = colors.goldAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(col.name, style = MaterialTheme.typography.titleSmall, color = colors.arabicInk)
                                if (col.description.isNotBlank()) Text(col.description, style = MaterialTheme.typography.bodySmall, color = colors.mutedInk)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCollectionPicker = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun AyahActionChip(icon: ImageVector, label: String, highlighted: Boolean, testTag: String, onClick: () -> Unit) {
    val colors = LocalMushafColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (highlighted) colors.emeraldAccent else colors.paperSurface)
            .border(0.8.dp, if (highlighted) colors.emeraldAccent else colors.hairline, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(testTag)
    ) {
        Icon(icon, label, tint = if (highlighted) MaterialTheme.colorScheme.onPrimary else colors.emeraldAccent, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = if (highlighted) MaterialTheme.colorScheme.onPrimary else colors.arabicInk)
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
