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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.QuranNumberFormatter
import com.example.data.preferences.TranslationEdition
import com.example.ui.QuranViewModel
import com.example.ui.components.IslamicStarBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.toFontFamily

@Composable
fun OfflineSearchScreen(
    viewModel: QuranViewModel,
    onBack: () -> Unit,
    onOpenAyahInMushaf: (page: Int, surah: Int, ayah: Int) -> Unit
) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val results by viewModel.searchResults.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val colors = LocalMushafColors.current
    val arabicFont = prefs.arabicFontChoice.toFontFamily()
    val bengaliFont = prefs.bengaliFontChoice.toFontFamily()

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
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("search_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.emeraldAccent
                    )
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = {
                        Text(
                            "Arabic, Bengali, Surah, 2:255, Juz 30…",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .testTag("offline_search_input")
                )
            }

            if (isSearching) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colors.emeraldAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else if (query.isBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "100% Offline Quran Search",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.emeraldAccent
                    )
                    Text(
                        text = "Search across all 114 Surahs and 6,236 Ayahs without internet:",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedInk
                    )
                    val suggestions = listOf(
                        "2:255" to "Ayat al-Kursi by Surah:Ayah",
                        "الرحمن" to "Arabic word (harakat optional)",
                        "নামায" to "Bengali translation keyword",
                        "ইয়াসীন" to "Surah name in Bengali or English",
                        "Juz 30" to "Jump directly to Juz or Page"
                    )
                    suggestions.forEach { (term, hint) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.paperSurface)
                                .border(0.8.dp, colors.hairline, RoundedCornerShape(10.dp))
                                .clickable { viewModel.updateSearchQuery(term) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = term,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.emeraldAccent
                            )
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedInk
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("offline_search_results")
                ) {
                    results.directJumpPage?.let { jumpPage ->
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.emeraldAccent)
                                    .clickable { onOpenAyahInMushaf(jumpPage, 0, 0) }
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = results.directJumpLabel ?: "Jump to Page $jumpPage",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    text = "Open →",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }

                    if (results.matchingSurahs.isNotEmpty()) {
                        item {
                            Text(
                                text = "Surahs (${results.matchingSurahs.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.emeraldAccent
                            )
                        }
                        items(results.matchingSurahs, key = { "surah_${it.number}" }) { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.paperSurface)
                                    .border(0.8.dp, colors.hairline, RoundedCornerShape(12.dp))
                                    .clickable { onOpenAyahInMushaf(s.startPage, s.number, 1) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IslamicStarBadge(label = s.number.toString())
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${s.nameEnglish} · ${s.nameBengali}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.arabicInk
                                    )
                                    Text(
                                        text = "${s.ayahCount} Ayahs · Page ${s.startPage}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedInk
                                    )
                                }
                                Text(
                                    text = s.nameArabicShort,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    color = colors.emeraldAccent
                                )
                            }
                        }
                    }

                    if (results.matchingAyahs.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ayah Matches (${results.matchingAyahs.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.emeraldAccent
                            )
                        }
                        items(results.matchingAyahs, key = { "ayah_${it.ayah.id}" }) { item ->
                            val tr = when (prefs.translationEdition) {
                                TranslationEdition.MUHIUDDIN_KHAN -> item.ayah.translationMuhiuddin
                                TranslationEdition.ZOHURUL_HOQUE -> item.ayah.translationHoque
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.paperSurface)
                                    .border(0.8.dp, colors.hairline, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onOpenAyahInMushaf(item.ayah.page, item.ayah.surahNumber, item.ayah.ayahNumber)
                                    }
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${item.surah.nameBengali} (${item.surah.nameEnglish}) ${item.ayah.surahNumber}:${item.ayah.ayahNumber}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.emeraldAccent
                                    )
                                    Text(
                                        text = "Page ${item.ayah.page} · Juz ${item.ayah.juz}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedInk
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = "${item.ayah.textUthmani}${QuranNumberFormatter.toAyahEndOrnament(item.ayah.ayahNumber)}",
                                        fontFamily = arabicFont,
                                        fontSize = 21.sp,
                                        lineHeight = 38.sp,
                                        color = colors.arabicInk,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = tr,
                                    fontFamily = bengaliFont,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    color = colors.bengaliInk
                                )
                            }
                        }
                    }

                    if (results.matchingSurahs.isEmpty() && results.matchingAyahs.isEmpty() && results.directJumpPage == null) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No results found for \"$query\". Try an Arabic root word, Bengali word, or reference like 2:255.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.mutedInk,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
