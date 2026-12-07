package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.content.HizbSummaryRow
import com.example.data.content.JuzSummaryRow
import com.example.data.content.SurahEntity
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalMushafColors

@Composable
fun QuickJumpDialog(
    currentPage: Int,
    surahs: List<SurahEntity>,
    juzSummaries: List<JuzSummaryRow>,
    hizbSummaries: List<HizbSummaryRow>,
    onDismiss: () -> Unit,
    onJumpToPage: (Int) -> Unit
) {
    val colors = LocalMushafColors.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var pageInput by remember { mutableStateOf(currentPage.toString()) }
    var surahFilter by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.paperBackground,
        title = { Text("Quick Mushaf Navigation", style = MaterialTheme.typography.titleLarge, color = colors.emeraldAccent) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TabRow(selectedTabIndex = selectedTab, containerColor = colors.paperSurface, contentColor = colors.emeraldAccent) {
                    listOf("Page", "Surah", "Juz", "Hizb").forEachIndexed { idx, title ->
                        Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title, style = MaterialTheme.typography.labelMedium) })
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                when (selectedTab) {
                    0 -> {
                        Text("Enter Madani Mushaf Page (1 – 604)", style = MaterialTheme.typography.bodySmall, color = colors.mutedInk)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = pageInput,
                            onValueChange = { if (it.all(Char::isDigit) && it.length <= 3) pageInput = it },
                            label = { Text("Page Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("quick_jump_page_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val parsed = pageInput.toIntOrNull()
                        Button(
                            onClick = { if (parsed != null && parsed in 1..604) onJumpToPage(parsed) },
                            enabled = parsed != null && parsed in 1..604,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.emeraldAccent),
                            modifier = Modifier.fillMaxWidth().testTag("quick_jump_go_button")
                        ) { Text("Open Page ${parsed?.coerceIn(1, 604) ?: ""}") }
                    }
                    1 -> {
                        OutlinedTextField(value = surahFilter, onValueChange = { surahFilter = it }, placeholder = { Text("Filter Surah…") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        val filtered = remember(surahs, surahFilter) {
                            val q = surahFilter.trim()
                            if (q.isEmpty()) surahs else surahs.filter {
                                it.number.toString() == q || it.nameEnglish.contains(q, true) || it.nameBengali.contains(q, true) || it.nameArabic.contains(q)
                            }
                        }
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(filtered, key = { it.number }) { s ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(colors.paperSurface).clickable { onJumpToPage(s.startPage) }.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${s.number}. ${s.nameEnglish} · ${s.nameBengali}", style = MaterialTheme.typography.labelLarge, color = colors.arabicInk)
                                        Text("Page ${s.startPage} · ${s.ayahCount} Ayahs", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk)
                                    }
                                    Text(s.nameArabicShort, fontFamily = AmiriFontFamily, color = colors.emeraldAccent)
                                }
                            }
                        }
                    }
                    2 -> {
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(juzSummaries, key = { it.juz }) { j ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(colors.paperSurface).clickable { onJumpToPage(j.startPage) }.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Juz ${j.juz} (পারা ${j.juz})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.arabicInk)
                                    Text("Page ${j.startPage} · ${j.startSurah}:${j.startAyah}", style = MaterialTheme.typography.labelSmall, color = colors.emeraldAccent)
                                }
                            }
                        }
                    }
                    3 -> {
                        LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(hizbSummaries, key = { it.hizb }) { h ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(colors.paperSurface).clickable { onJumpToPage(h.startPage) }.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Hizb ${h.hizb} (Juz ${h.juz})", style = MaterialTheme.typography.titleSmall, color = colors.arabicInk)
                                    Text("Page ${h.startPage} · ${h.startSurah}:${h.startAyah}", style = MaterialTheme.typography.labelSmall, color = colors.emeraldAccent)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
