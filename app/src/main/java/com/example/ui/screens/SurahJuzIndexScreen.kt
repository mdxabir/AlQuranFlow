package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.QuranNumberFormatter
import com.example.data.content.SurahEntity
import com.example.ui.QuranViewModel
import com.example.ui.components.IslamicStarBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.NotoSerifBengaliFontFamily

private enum class SurahFilterMode(val label: String) {
    ALL("All (114)"),
    RECENT("Recent"),
    FAVORITES("Favorites"),
    COMPLETED("Completed")
}

@Composable
fun SurahJuzIndexScreen(
    viewModel: QuranViewModel,
    initialTab: Int = 0,
    contentPadding: PaddingValues,
    onOpenMushafPage: (page: Int, surah: Int, ayah: Int) -> Unit
) {
    val allSurahs by viewModel.allSurahs.collectAsStateWithLifecycle()
    val surahProgressList by viewModel.surahProgress.collectAsStateWithLifecycle()
    val juzSummaries by viewModel.juzSummaries.collectAsStateWithLifecycle()
    val hizbSummaries by viewModel.hizbSummaries.collectAsStateWithLifecycle()
    val colors = LocalMushafColors.current

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var searchQuery by remember { mutableStateOf("") }
    var surahFilter by remember { mutableStateOf(SurahFilterMode.ALL) }
    var pageInput by remember { mutableStateOf("1") }

    val progressMap = remember(surahProgressList) {
        surahProgressList.associateBy { it.surahNumber }
    }
    val surahMap = remember(allSurahs) { allSurahs.associateBy { it.number } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(top = contentPadding.calculateTopPadding())
        ) {
            Text(
                text = "Quran Index",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.emeraldAccent,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = colors.paperBackground,
                contentColor = colors.emeraldAccent
            ) {
                listOf("Surahs", "Juz (30)", "Hizb (60)", "Page").forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.testTag("index_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                // 114 SURAHS TAB
                0 -> {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search Surah by name, Bengali, or number…") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("surah_index_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SurahFilterMode.entries.forEach { mode ->
                            val selected = surahFilter == mode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) colors.emeraldAccent else colors.paperSurface)
                                    .border(
                                        0.8.dp,
                                        if (selected) colors.emeraldAccent else colors.hairline,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { surahFilter = mode }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("surah_filter_${mode.name.lowercase()}")
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else colors.arabicInk
                                )
                            }
                        }
                    }

                    val displayedSurahs = remember(allSurahs, progressMap, searchQuery, surahFilter) {
                        val base = when (surahFilter) {
                            SurahFilterMode.ALL -> allSurahs
                            SurahFilterMode.RECENT -> allSurahs
                                .filter { (progressMap[it.number]?.lastReadAt ?: 0L) > 0L }
                                .sortedByDescending { progressMap[it.number]?.lastReadAt ?: 0L }
                            SurahFilterMode.FAVORITES -> allSurahs
                                .filter { progressMap[it.number]?.isFavorite == true }
                            SurahFilterMode.COMPLETED -> allSurahs
                                .filter { progressMap[it.number]?.isCompleted == true }
                        }
                        val q = QuranNumberFormatter.normalizeDigitsToAscii(searchQuery.trim())
                        if (q.isEmpty()) base
                        else base.filter { s ->
                            s.number.toString() == q ||
                                s.nameEnglish.contains(q, ignoreCase = true) ||
                                s.nameEnglishMeaning.contains(q, ignoreCase = true) ||
                                s.nameBengali.contains(searchQuery.trim(), ignoreCase = true) ||
                                s.meaningBengali.contains(searchQuery.trim(), ignoreCase = true) ||
                                s.nameArabic.contains(searchQuery.trim())
                        }
                    }

                    if (displayedSurahs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No matching Surahs in this filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedInk
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = contentPadding.calculateBottomPadding() + 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("surah_list")
                        ) {
                            items(displayedSurahs, key = { it.number }) { surah ->
                                val prog = progressMap[surah.number]
                                SurahIndexRow(
                                    surah = surah,
                                    isFavorite = prog?.isFavorite == true,
                                    isCompleted = prog?.isCompleted == true,
                                    onClick = { onOpenMushafPage(surah.startPage, surah.number, 1) },
                                    onToggleFavorite = { viewModel.toggleFavoriteSurah(surah.number) },
                                    onToggleCompleted = { viewModel.toggleCompletedSurah(surah.number) }
                                )
                            }
                        }
                    }
                }

                // 30 JUZ TAB
                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = contentPadding.calculateBottomPadding() + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("juz_list")
                    ) {
                        items(juzSummaries, key = { it.juz }) { juz ->
                            val startSurah = surahMap[juz.startSurah]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.paperSurface)
                                    .border(0.8.dp, colors.hairline, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onOpenMushafPage(juz.startPage, juz.startSurah, juz.startAyah)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IslamicStarBadge(label = juz.juz.toString())
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Juz ${juz.juz} · পারা ${QuranNumberFormatter.toBengaliDigits(juz.juz)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.arabicInk
                                    )
                                    Text(
                                        text = "Starts: ${startSurah?.nameEnglish ?: "Surah ${juz.startSurah}"} ${juz.startSurah}:${juz.startAyah} · ${juz.ayahCount} Ayahs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedInk
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "الجزء ${QuranNumberFormatter.toArabicIndic(juz.juz)}",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 16.sp,
                                        color = colors.emeraldAccent
                                    )
                                    Text(
                                        text = "Page ${juz.startPage}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.goldAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // 60 HIZB TAB
                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = contentPadding.calculateBottomPadding() + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("hizb_list")
                    ) {
                        items(hizbSummaries, key = { it.hizb }) { hizb ->
                            val startSurah = surahMap[hizb.startSurah]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.paperSurface)
                                    .border(0.8.dp, colors.hairline, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onOpenMushafPage(hizb.startPage, hizb.startSurah, hizb.startAyah)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IslamicStarBadge(label = hizb.hizb.toString())
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Hizb ${hizb.hizb} · Juz ${hizb.juz}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.arabicInk
                                    )
                                    Text(
                                        text = "Starts: ${startSurah?.nameEnglish ?: "Surah ${hizb.startSurah}"} ${hizb.startSurah}:${hizb.startAyah}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedInk
                                    )
                                }
                                Text(
                                    text = "Page ${hizb.startPage}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.emeraldAccent
                                )
                            }
                        }
                    }
                }

                // DIRECT PAGE JUMP (1-604)
                3 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Jump to Madani Mushaf Page",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.emeraldAccent
                        )
                        Text(
                            text = "Enter any page number from 1 to 604 to open that exact page of the printed Madani Mushaf.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedInk
                        )
                        OutlinedTextField(
                            value = pageInput,
                            onValueChange = { v ->
                                if (v.all { it.isDigit() } && v.length <= 3) pageInput = v
                            },
                            label = { Text("Mushaf Page (1 – 604)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("index_page_jump_input")
                        )
                        val parsedPage = pageInput.toIntOrNull()
                        Button(
                            onClick = {
                                if (parsedPage != null && parsedPage in 1..604) {
                                    onOpenMushafPage(parsedPage, 0, 0)
                                }
                            },
                            enabled = parsedPage != null && parsedPage in 1..604,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.emeraldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("index_page_jump_button")
                        ) {
                            Text("Open Page ${parsedPage ?: ""}")
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Quick Landmarks",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.mutedInk
                        )
                        val landmarks = listOf(
                            Triple("Al-Fatihah", "Page 1", 1),
                            Triple("Al-Baqarah", "Page 2", 2),
                            Triple("Ayat al-Kursi", "Page 42", 42),
                            Triple("Al-Kahf", "Page 293", 293),
                            Triple("Ya-Sin", "Page 440", 440),
                            Triple("Juz Amma (Juz 30)", "Page 582", 582),
                            Triple("Final Page (An-Nas)", "Page 604", 604)
                        )
                        landmarks.forEach { (title, sub, pg) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.paperSurface)
                                    .border(0.8.dp, colors.hairline, RoundedCornerShape(10.dp))
                                    .clickable { onOpenMushafPage(pg, 0, 0) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(title, style = MaterialTheme.typography.titleSmall, color = colors.arabicInk)
                                Text(sub, style = MaterialTheme.typography.labelMedium, color = colors.emeraldAccent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahIndexRow(
    surah: SurahEntity,
    isFavorite: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    val colors = LocalMushafColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.paperSurface)
            .border(0.8.dp, colors.hairline, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
            .testTag("surah_row_${surah.number}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IslamicStarBadge(label = surah.number.toString())
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${surah.nameEnglish} · ${surah.nameBengali}",
                fontFamily = NotoSerifBengaliFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                color = colors.arabicInk
            )
            Text(
                text = "${surah.meaningBengali} · ${surah.revelationLabelBengali} · ${surah.ayahCount} Ayahs · P.${surah.startPage}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedInk
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = surah.nameArabicShort,
                fontFamily = AmiriFontFamily,
                fontSize = 20.sp,
                color = colors.emeraldAccent
            )
            Row {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (isFavorite) "Remove favorite" else "Favorite Surah",
                        tint = if (isFavorite) colors.goldAccent else colors.mutedInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onToggleCompleted,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = if (isCompleted) "Mark unread" else "Mark Surah completed",
                        tint = if (isCompleted) colors.emeraldAccent else colors.mutedInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
