package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.QuranNumberFormatter
import com.example.data.repository.QuranRepository
import com.example.ui.QuranViewModel
import com.example.ui.components.IslamicStarBadge
import com.example.ui.components.MushafGoldDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.NotoSerifBengaliFontFamily

@Composable
fun HomeScreen(
    viewModel: QuranViewModel,
    contentPadding: PaddingValues,
    onOpenMushafPage: (page: Int, surah: Int, ayah: Int) -> Unit,
    onOpenIndexTab: (tabIndex: Int) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val allSurahs by viewModel.allSurahs.collectAsStateWithLifecycle()
    val surahProgress by viewModel.surahProgress.collectAsStateWithLifecycle()
    val dailyLogs by viewModel.dailyLogs.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val colors = LocalMushafColors.current

    val lastSurah = remember(allSurahs, prefs.lastReadSurah) {
        allSurahs.firstOrNull { it.number == prefs.lastReadSurah }
    }
    val todayKey = remember { QuranRepository.todayDateKey() }
    val todayLog = remember(dailyLogs, todayKey) {
        dailyLogs.firstOrNull { it.dateKey == todayKey }
    }
    val todayPages = todayLog?.pagesReadCount ?: 0
    val goalRatio = (todayPages.toFloat() / prefs.dailyPageGoal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val completedSurahsCount = remember(surahProgress) { surahProgress.count { it.isCompleted } }

    val recentSurahs = remember(surahProgress, allSurahs) {
        val map = allSurahs.associateBy { it.number }
        surahProgress
            .filter { it.lastReadAt > 0L }
            .sortedByDescending { it.lastReadAt }
            .take(5)
            .mapNotNull { map[it.surahNumber] }
    }

    val frequentlyReadSurahs = remember(allSurahs) {
        val map = allSurahs.associateBy { it.number }
        listOf(1, 18, 36, 55, 56, 67).mapNotNull { map[it] }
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
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("home_screen_list")
        ) {
            // Editorial Calligraphy Top Greeting
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "القرآن الكريم",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = colors.emeraldAccent
                        )
                        Text(
                            text = "Al-Quran Mushaf · Offline Edition",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.mutedInk
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.paperSurface)
                            .border(0.8.dp, colors.hairline, RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenSearch)
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("home_search_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search Quran",
                                tint = colors.emeraldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.arabicInk
                            )
                        }
                    }
                }
            }

            // Illuminated Continue Reading Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, colors.goldAccent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .clickable {
                            onOpenMushafPage(prefs.lastReadPage, prefs.lastReadSurah, prefs.lastReadAyah)
                        }
                        .testTag("home_continue_reading_card")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home_mushaf_banner_1796568397869),
                        contentDescription = "Illuminated Mushaf Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle scrim for crisp legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0A2E24).copy(alpha = 0.45f))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 22.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = Color(0xFFE5C472),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "CONTINUE READING",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.2.sp,
                                    color = Color(0xFFE5C472)
                                )
                            }
                            Text(
                                text = "Page ${prefs.lastReadPage} / 604",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF6EFE0).copy(alpha = 0.88f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lastSurah?.nameEnglish ?: "Al-Faatiha",
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp,
                                    color = Color(0xFFFDF8EC),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${lastSurah?.nameBengali ?: "আল-ফাতিহা"} · আয়াত ${QuranNumberFormatter.toBengaliDigits(prefs.lastReadAyah)}",
                                    fontFamily = NotoSerifBengaliFontFamily,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFFE8DFC9)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = lastSurah?.nameArabicShort ?: "الفاتحة",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 28.sp,
                                    color = Color(0xFFE5C472)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Open Mushaf",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFDF8EC)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color(0xFFE5C472),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quiet Daily Reading Progress Strip
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.paperSurface)
                        .border(0.8.dp, colors.hairline, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today's Reading",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.arabicInk
                        )
                        Text(
                            text = "$todayPages / ${prefs.dailyPageGoal} pages · $completedSurahsCount/114 Surahs",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.emeraldAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { goalRatio },
                        color = colors.emeraldAccent,
                        trackColor = colors.hairline,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                }
            }

            // 4 Quick Navigation Tiles (Surahs, Juz, Bookmarks, Search)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickActionTile(
                        icon = Icons.Default.FormatListNumbered,
                        title = "All Surahs",
                        subtitle = "114 Surahs",
                        testTag = "home_tile_surahs",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenIndexTab(0) }
                    )
                    HomeQuickActionTile(
                        icon = Icons.Default.GridView,
                        title = "Juz & Hizb",
                        subtitle = "30 Juz · 60 Hizb",
                        testTag = "home_tile_juz",
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenIndexTab(1) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickActionTile(
                        icon = Icons.Default.Bookmark,
                        title = "Bookmarks",
                        subtitle = "${bookmarks.size} saved",
                        testTag = "home_tile_bookmarks",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenBookmarks
                    )
                    HomeQuickActionTile(
                        icon = Icons.Default.Search,
                        title = "Search",
                        subtitle = "Arabic & Bengali",
                        testTag = "home_tile_search",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenSearch
                    )
                }
            }

            // Recently Read Surahs (if user has read any)
            if (recentSurahs.isNotEmpty()) {
                item {
                    MushafGoldDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Recently Read",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.emeraldAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        recentSurahs.forEach { surah ->
                            Column(
                                modifier = Modifier
                                    .width(136.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.paperSurface)
                                    .border(0.8.dp, colors.hairline, RoundedCornerShape(12.dp))
                                    .clickable { onOpenMushafPage(surah.startPage, surah.number, 1) }
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = surah.nameArabicShort,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    color = colors.emeraldAccent,
                                    maxLines = 1
                                )
                                Text(
                                    text = surah.nameEnglish,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.arabicInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${surah.nameBengali} · P.${surah.startPage}",
                                    fontFamily = NotoSerifBengaliFontFamily,
                                    fontSize = 11.sp,
                                    color = colors.mutedInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Frequently Read Surahs (Quick access for daily Sunnah reading)
            if (frequentlyReadSurahs.isNotEmpty()) {
                item {
                    MushafGoldDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Essential Surahs",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.emeraldAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        frequentlyReadSurahs.forEach { surah ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.paperSurface)
                                    .border(0.8.dp, colors.hairline, RoundedCornerShape(12.dp))
                                    .clickable { onOpenMushafPage(surah.startPage, surah.number, 1) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IslamicStarBadge(label = surah.number.toString())
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${surah.nameEnglish} · ${surah.nameBengali}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.arabicInk
                                    )
                                    Text(
                                        text = "${surah.revelationLabelBengali} · ${surah.ayahCount} Ayahs · Page ${surah.startPage}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedInk
                                    )
                                }
                                Text(
                                    text = surah.nameArabicShort,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    color = colors.emeraldAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeQuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalMushafColors.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.paperSurface)
            .border(0.8.dp, colors.hairline, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.emeraldAccent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = colors.emeraldAccent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.arabicInk,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedInk,
                maxLines = 1
            )
        }
    }
}
