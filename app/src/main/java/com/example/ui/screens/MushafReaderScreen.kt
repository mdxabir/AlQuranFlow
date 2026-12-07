package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.AudioPlaybackState
import com.example.audio.OfflineAudioPlayerEngine
import com.example.data.QuranNumberFormatter
import com.example.data.content.AyahEntity
import com.example.data.preferences.AudioRepeatMode
import com.example.data.preferences.MushafLayoutStyle
import com.example.data.preferences.QuranReadingPreferences
import com.example.data.preferences.ReadingDisplayMode
import com.example.data.preferences.ReadingTheme
import com.example.data.preferences.TafsirEdition
import com.example.data.preferences.TranslationEdition
import com.example.data.repository.MushafPageData
import com.example.data.repository.MushafSurahSection
import com.example.ui.QuranViewModel
import com.example.ui.components.MushafGoldDivider
import com.example.ui.components.MushafPageFrame
import com.example.ui.components.TraditionalBismillahBanner
import com.example.ui.components.TraditionalSurahHeaderBanner
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.toFontFamily
import kotlinx.coroutines.launch

@Composable
fun MushafReaderScreen(
    viewModel: QuranViewModel,
    initialPage: Int,
    initialHighlightSurah: Int = 0,
    initialHighlightAyah: Int = 0,
    onNavigateBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestImportAudio: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val loadedPages by viewModel.loadedPages.collectAsStateWithLifecycle()
    val selectedAyah by viewModel.selectedAyah.collectAsStateWithLifecycle()
    val highlightedAyahId by viewModel.highlightedAyahId.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    val allSurahs by viewModel.allSurahs.collectAsStateWithLifecycle()
    val juzSummaries by viewModel.juzSummaries.collectAsStateWithLifecycle()
    val hizbSummaries by viewModel.hizbSummaries.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()

    val colors = LocalMushafColors.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    DisposableEffect(prefs.keepScreenAwake) {
        val window = (context as? Activity)?.window
        if (prefs.keepScreenAwake) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    val pagerState = rememberPagerState(initialPage = initialPage.coerceIn(1, 604) - 1, pageCount = { 604 })
    var showOverlayControls by remember { mutableStateOf(true) }
    var showQuickJumpDialog by remember { mutableStateOf(false) }

    LaunchedEffect(initialHighlightSurah, initialHighlightAyah) {
        if (initialHighlightSurah in 1..114 && initialHighlightAyah >= 1) {
            viewModel.repository.getAyah(initialHighlightSurah, initialHighlightAyah)?.let { ayah ->
                viewModel.setHighlightedAyah(ayah.id)
                if (ayah.page != pagerState.currentPage + 1) pagerState.scrollToPage(ayah.page - 1)
            }
        }
    }

    val currentPageNumber = pagerState.currentPage + 1
    LaunchedEffect(currentPageNumber) {
        viewModel.prefetchAroundPage(currentPageNumber)
        viewModel.recordCurrentPageRead(currentPageNumber)
    }

    val bookmarkedKeys = remember(bookmarks) { bookmarks.map { "${it.surahNumber}:${it.ayahNumber}" }.toSet() }
    val notedKeys = remember(notes) { notes.map { "${it.surahNumber}:${it.ayahNumber}" }.toSet() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paperBackground)
            .testTag("mushaf_reader_root")
    ) {
        HorizontalPager(
            state = pagerState,
            reverseLayout = true,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("mushaf_pager")
        ) { pageIndex ->
            val pageNum = pageIndex + 1
            val pageData = loadedPages[pageNum]
            LaunchedEffect(pageNum) { if (pageData == null) viewModel.loadMushafPage(pageNum) }

            if (pageData == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.emeraldAccent, strokeWidth = 2.dp)
                }
            } else {
                MushafSinglePageView(
                    pageData = pageData,
                    prefs = prefs,
                    highlightedAyahId = highlightedAyahId,
                    bookmarkedKeys = bookmarkedKeys,
                    notedKeys = notedKeys,
                    topBarPadding = if (showOverlayControls) 56.dp else 0.dp,
                    bottomBarPadding = if (showOverlayControls || audioState.isLoaded) 92.dp else 0.dp,
                    onAyahTapped = { ayah -> viewModel.selectAyahById(ayah.id) },
                    onBackgroundTapped = { showOverlayControls = !showOverlayControls }
                )
            }
        }

        AnimatedVisibility(
            visible = showOverlayControls,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            val activePage = loadedPages[currentPageNumber]
            MushafTopOverlayBar(
                pageNumber = currentPageNumber,
                surahTitle = activePage?.primarySurah?.let { "${it.nameEnglish} · ${it.nameBengali}" } ?: "Page $currentPageNumber",
                juzNumber = activePage?.juzNumber ?: 1,
                hizbNumber = activePage?.hizbNumber ?: 1,
                isDark = colors.isDark,
                onBack = onNavigateBack,
                onQuickJump = { showQuickJumpDialog = true },
                onSearch = onOpenSearch,
                onToggleTheme = {
                    viewModel.setReadingTheme(if (colors.isDark) ReadingTheme.LIGHT_PAPER else ReadingTheme.DARK_READING)
                },
                onOpenSettings = onOpenSettings
            )
        }

        Column(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            if (audioState.isLoaded) {
                OfflineAudioMiniPlayer(
                    audioState = audioState,
                    onTogglePlayPause = { OfflineAudioPlayerEngine.togglePlayPause() },
                    onPrev = { OfflineAudioPlayerEngine.skipPrevious() },
                    onNext = { OfflineAudioPlayerEngine.skipNext() },
                    onCycleRepeat = {
                        val next = when (audioState.repeatMode) {
                            AudioRepeatMode.NONE -> AudioRepeatMode.REPEAT_AYAH
                            AudioRepeatMode.REPEAT_AYAH -> AudioRepeatMode.REPEAT_SURAH
                            AudioRepeatMode.REPEAT_SURAH -> AudioRepeatMode.NONE
                        }
                        viewModel.setAudioRepeatMode(next)
                    },
                    onCycleSpeed = {
                        val nextSpeed = when {
                            audioState.speed < 0.9f -> 1.0f
                            audioState.speed < 1.15f -> 1.25f
                            audioState.speed < 1.4f -> 1.5f
                            else -> 0.75f
                        }
                        viewModel.setAudioSpeed(nextSpeed)
                    },
                    onClose = { OfflineAudioPlayerEngine.stopAndRelease() }
                )
            }

            AnimatedVisibility(
                visible = showOverlayControls,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                MushafBottomOverlayBar(
                    currentPage = currentPageNumber,
                    displayMode = prefs.displayMode,
                    onSelectDisplayMode = { viewModel.setDisplayMode(it) },
                    onPreviousPage = {
                        if (currentPageNumber > 1) scope.launch { pagerState.animateScrollToPage(currentPageNumber - 2) }
                    },
                    onNextPage = {
                        if (currentPageNumber < 604) scope.launch { pagerState.animateScrollToPage(currentPageNumber) }
                    },
                    onQuickJump = { showQuickJumpDialog = true },
                    onPlayPageAudio = {
                        loadedPages[currentPageNumber]?.allAyahs?.firstOrNull()?.let { firstAyah ->
                            viewModel.playOfflineAudioForAyah(firstAyah.surahNumber, firstAyah.ayahNumber, onRequestImportAudio)
                        }
                    }
                )
            }
        }
    }

    selectedAyah?.let { detail ->
        val isBookmarked = bookmarkedKeys.contains("${detail.ayah.surahNumber}:${detail.ayah.ayahNumber}")
        val existingNote = notes.firstOrNull { it.surahNumber == detail.ayah.surahNumber && it.ayahNumber == detail.ayah.ayahNumber }
        AyahDetailBottomSheet(
            detail = detail,
            prefs = prefs,
            isBookmarked = isBookmarked,
            existingNoteText = existingNote?.noteText ?: "",
            collections = collections,
            onDismiss = { viewModel.dismissSelectedAyah() },
            onNavigateAyah = { delta ->
                viewModel.navigateSelectedAyah(delta) { newPage ->
                    scope.launch { pagerState.animateScrollToPage((newPage - 1).coerceIn(0, 603)) }
                }
            },
            onToggleBookmark = { colId -> viewModel.toggleBookmark(detail.ayah.surahNumber, detail.ayah.ayahNumber, detail.ayah.page, colId) },
            onSaveNote = { noteText -> viewModel.saveNote(detail.ayah.surahNumber, detail.ayah.ayahNumber, detail.ayah.page, noteText) },
            onPlayAudio = { viewModel.playOfflineAudioForAyah(detail.ayah.surahNumber, detail.ayah.ayahNumber, onRequestImportAudio) },
            onSwitchTafsirEdition = { viewModel.setTafsirEdition(it) },
            onSwitchTranslationEdition = { viewModel.setTranslationEdition(it) },
            onNotifyCopied = { viewModel.postStatusMessage(it) }
        )
    }

    if (showQuickJumpDialog) {
        QuickJumpDialog(
            currentPage = currentPageNumber,
            surahs = allSurahs,
            juzSummaries = juzSummaries,
            hizbSummaries = hizbSummaries,
            onDismiss = { showQuickJumpDialog = false },
            onJumpToPage = { page ->
                showQuickJumpDialog = false
                scope.launch { pagerState.scrollToPage((page - 1).coerceIn(0, 603)) }
            }
        )
    }
}

@Composable
private fun MushafSinglePageView(
    pageData: MushafPageData,
    prefs: QuranReadingPreferences,
    highlightedAyahId: Int?,
    bookmarkedKeys: Set<String>,
    notedKeys: Set<String>,
    topBarPadding: Dp,
    bottomBarPadding: Dp,
    onAyahTapped: (AyahEntity) -> Unit,
    onBackgroundTapped: () -> Unit
) {
    val colors = LocalMushafColors.current
    val scrollState = rememberScrollState()
    val showFrame = prefs.mushafLayoutStyle == MushafLayoutStyle.TRADITIONAL_FRAMED

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures(onTap = { onBackgroundTapped() }) },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(start = 6.dp, end = 6.dp, top = topBarPadding + 2.dp, bottom = bottomBarPadding + 2.dp)
        ) {
            MushafPageFrame(showFrame = showFrame, modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الجزء ${QuranNumberFormatter.toArabicIndic(pageData.juzNumber)} · الحزب ${QuranNumberFormatter.toArabicIndic(pageData.hizbNumber)}",
                            fontFamily = AmiriFontFamily,
                            fontSize = 14.sp,
                            color = colors.emeraldAccent,
                            maxLines = 1
                        )
                        Text(
                            text = pageData.primarySurah.nameArabic,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.emeraldAccent,
                            maxLines = 1
                        )
                    }

                    MushafGoldDivider(modifier = Modifier.padding(bottom = 4.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 4.dp)
                    ) {
                        val isOpeningIlluminatedPage = pageData.pageNumber <= 2 && prefs.displayMode == ReadingDisplayMode.ARABIC_ONLY
                        if (isOpeningIlluminatedPage) Spacer(modifier = Modifier.height(14.dp))

                        pageData.sections.forEachIndexed { sectionIndex, section ->
                            if (sectionIndex > 0) Spacer(modifier = Modifier.height(12.dp))
                            if (section.startsOnThisPage) TraditionalSurahHeaderBanner(section.surah, Modifier.padding(vertical = 4.dp))
                            if (section.showBismillah) TraditionalBismillahBanner()

                            when (prefs.displayMode) {
                                ReadingDisplayMode.ARABIC_ONLY -> {
                                    ContinuousMushafArabicBlock(
                                        section, prefs, highlightedAyahId, bookmarkedKeys, notedKeys,
                                        isOpeningIlluminatedPage, onAyahTapped, onBackgroundTapped
                                    )
                                }
                                ReadingDisplayMode.ARABIC_AND_BENGALI,
                                ReadingDisplayMode.BENGALI_ONLY,
                                ReadingDisplayMode.ARABIC_BENGALI_TAFSIR -> {
                                    TranslationStudyBlock(section, prefs, highlightedAyahId, bookmarkedKeys, notedKeys, onAyahTapped)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    MushafGoldDivider(modifier = Modifier.padding(top = 2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "﴿ ${QuranNumberFormatter.toArabicIndic(pageData.pageNumber)} ﴾",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.emeraldAccent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Page ${pageData.pageNumber} · পারা ${QuranNumberFormatter.toBengaliDigits(pageData.juzNumber)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinuousMushafArabicBlock(
    section: MushafSurahSection,
    prefs: QuranReadingPreferences,
    highlightedAyahId: Int?,
    bookmarkedKeys: Set<String>,
    notedKeys: Set<String>,
    centerAligned: Boolean,
    onAyahTapped: (AyahEntity) -> Unit,
    onEmptyAreaTapped: () -> Unit
) {
    val colors = LocalMushafColors.current
    val arabicFont = prefs.arabicFontChoice.toFontFamily()
    val ayahById = remember(section.ayahs) { section.ayahs.associateBy { it.id } }

    val annotatedText = remember(section.ayahs, highlightedAyahId, bookmarkedKeys, notedKeys, colors) {
        buildAnnotatedString {
            section.ayahs.forEachIndexed { idx, ayah ->
                val isSelected = highlightedAyahId == ayah.id
                val key = "${ayah.surahNumber}:${ayah.ayahNumber}"
                val isBookmarked = bookmarkedKeys.contains(key)
                val hasNote = notedKeys.contains(key)
                val spanBg = if (isSelected) colors.ayahHighlight else Color.Unspecified

                pushStringAnnotation(tag = "AYAH", annotation = ayah.id.toString())
                withStyle(SpanStyle(color = colors.arabicInk, background = spanBg)) { append(ayah.textUthmani) }
                if (ayah.sajdaType.isNotEmpty()) {
                    withStyle(SpanStyle(color = colors.emeraldAccent, background = spanBg)) { append("\u00A0۩") }
                }
                withStyle(
                    SpanStyle(
                        color = if (isBookmarked) colors.emeraldAccent else colors.ayahNumberColor,
                        fontWeight = if (isBookmarked || hasNote) FontWeight.Bold else FontWeight.Normal,
                        background = spanBg
                    )
                ) { append(QuranNumberFormatter.toAyahEndOrnament(ayah.ayahNumber)) }
                pop()
                if (idx < section.ayahs.lastIndex) append(" ")
            }
        }
    }

    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BasicText(
            text = annotatedText,
            style = TextStyle(
                fontFamily = arabicFont,
                fontSize = prefs.arabicFontSizeSp.sp,
                lineHeight = (prefs.arabicFontSizeSp * prefs.arabicLineHeightMultiplier).sp,
                color = colors.arabicInk,
                textAlign = if (centerAligned) TextAlign.Center else TextAlign.Justify,
                lineBreak = LineBreak.Paragraph
            ),
            onTextLayout = { textLayoutResult = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .pointerInput(section.ayahs) {
                    detectTapGestures { tapOffset ->
                        val layout = textLayoutResult
                        if (layout != null) {
                            val charOffset = layout.getOffsetForPosition(tapOffset)
                            val hit = annotatedText.getStringAnnotations("AYAH", charOffset, charOffset).firstOrNull()
                            val tappedAyah = hit?.item?.toIntOrNull()?.let { ayahById[it] }
                            if (tappedAyah != null) onAyahTapped(tappedAyah) else onEmptyAreaTapped()
                        } else {
                            onEmptyAreaTapped()
                        }
                    }
                }
                .testTag("mushaf_continuous_block_${section.surah.number}")
        )
    }
}

@Composable
private fun TranslationStudyBlock(
    section: MushafSurahSection,
    prefs: QuranReadingPreferences,
    highlightedAyahId: Int?,
    bookmarkedKeys: Set<String>,
    notedKeys: Set<String>,
    onAyahTapped: (AyahEntity) -> Unit
) {
    val colors = LocalMushafColors.current
    val arabicFont = prefs.arabicFontChoice.toFontFamily()
    val bengaliFont = prefs.bengaliFontChoice.toFontFamily()
    val expandedTafsirIds = remember { mutableStateMapOf<Int, Boolean>() }

    Column(modifier = Modifier.fillMaxWidth()) {
        section.ayahs.forEach { ayah ->
            val key = "${ayah.surahNumber}:${ayah.ayahNumber}"
            val isHighlighted = highlightedAyahId == ayah.id
            val isBookmarked = bookmarkedKeys.contains(key)
            val hasNote = notedKeys.contains(key)
            val translation = when (prefs.translationEdition) {
                TranslationEdition.MUHIUDDIN_KHAN -> ayah.translationMuhiuddin
                TranslationEdition.ZOHURUL_HOQUE -> ayah.translationHoque
            }
            val tafsirText = when (prefs.tafsirEdition) {
                TafsirEdition.MOKHTASAR -> ayah.tafsirMokhtasar
                TafsirEdition.AHSANUL_BAYAAN -> ayah.tafsirAhsanulBayaan
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isHighlighted) colors.ayahHighlight else Color.Transparent)
                    .clickable { onAyahTapped(ayah) }
                    .padding(horizontal = 6.dp, vertical = 10.dp)
                    .testTag("study_ayah_${ayah.surahNumber}_${ayah.ayahNumber}")
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${QuranNumberFormatter.toBengaliDigits(ayah.surahNumber)}:${QuranNumberFormatter.toBengaliDigits(ayah.ayahNumber)}",
                        fontFamily = bengaliFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.emeraldAccent
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (ayah.sajdaType.isNotEmpty()) Text("সিজদা ۩", fontFamily = bengaliFont, fontSize = 11.sp, color = colors.goldAccent)
                        if (isBookmarked) Icon(Icons.Default.Bookmark, "Bookmarked", tint = colors.emeraldAccent, modifier = Modifier.size(14.dp))
                        if (hasNote) Text("Note", style = MaterialTheme.typography.labelSmall, color = colors.goldAccent)
                    }
                }

                if (prefs.displayMode != ReadingDisplayMode.BENGALI_ONLY) {
                    Spacer(modifier = Modifier.height(6.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "${ayah.textUthmani}${QuranNumberFormatter.toAyahEndOrnament(ayah.ayahNumber)}",
                            fontFamily = arabicFont,
                            fontSize = prefs.arabicFontSizeSp.sp,
                            lineHeight = (prefs.arabicFontSizeSp * prefs.arabicLineHeightMultiplier).sp,
                            color = colors.arabicInk,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = translation,
                    fontFamily = bengaliFont,
                    fontSize = prefs.bengaliFontSizeSp.sp,
                    lineHeight = (prefs.bengaliFontSizeSp * 1.65f).sp,
                    color = colors.bengaliInk,
                    modifier = Modifier.fillMaxWidth()
                )

                if (prefs.displayMode == ReadingDisplayMode.ARABIC_BENGALI_TAFSIR) {
                    val isExpanded = expandedTafsirIds[ayah.id] ?: true
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.paperSurface.copy(alpha = 0.85f))
                            .border(0.8.dp, colors.hairline, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { expandedTafsirIds[ayah.id] = !isExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(prefs.tafsirEdition.titleBengali, fontFamily = bengaliFont, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, color = colors.emeraldAccent)
                            Icon(if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, if (isExpanded) "Collapse Tafsir" else "Expand Tafsir", tint = colors.mutedInk, modifier = Modifier.size(18.dp))
                        }
                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tafsirText,
                                fontFamily = bengaliFont,
                                fontSize = (prefs.bengaliFontSizeSp - 0.5f).coerceAtLeast(12f).sp,
                                lineHeight = (prefs.bengaliFontSizeSp * 1.6f).sp,
                                color = colors.bengaliInk
                            )
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 0.6.dp, color = colors.hairline.copy(alpha = 0.7f), modifier = Modifier.padding(horizontal = 4.dp))
        }
    }
}

@Composable
private fun MushafTopOverlayBar(
    pageNumber: Int,
    surahTitle: String,
    juzNumber: Int,
    hizbNumber: Int,
    isDark: Boolean,
    onBack: () -> Unit,
    onQuickJump: () -> Unit,
    onSearch: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalMushafColors.current
    Surface(color = colors.paperSurface.copy(alpha = 0.96f), tonalElevation = 2.dp, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("mushaf_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = colors.emeraldAccent)
            }
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable(onClick = onQuickJump).padding(horizontal = 6.dp, vertical = 4.dp).testTag("mushaf_header_jump_button")
            ) {
                Text(surahTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.arabicInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Page $pageNumber · Juz $juzNumber · Hizb $hizbNumber", style = MaterialTheme.typography.labelSmall, color = colors.mutedInk, maxLines = 1)
            }
            IconButton(onClick = onSearch, modifier = Modifier.testTag("mushaf_search_button")) { Icon(Icons.Default.Search, "Search Quran", tint = colors.emeraldAccent) }
            IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("mushaf_theme_toggle")) { Icon(if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode, "Toggle Theme", tint = colors.goldAccent) }
            IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("mushaf_settings_button")) { Icon(Icons.Default.Tune, "Reading Settings", tint = colors.emeraldAccent) }
        }
    }
}

@Composable
private fun MushafBottomOverlayBar(
    currentPage: Int,
    displayMode: ReadingDisplayMode,
    onSelectDisplayMode: (ReadingDisplayMode) -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onQuickJump: () -> Unit,
    onPlayPageAudio: () -> Unit
) {
    val colors = LocalMushafColors.current
    Surface(color = colors.paperSurface.copy(alpha = 0.96f), tonalElevation = 4.dp, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ReadingDisplayMode.entries.forEach { mode ->
                    val selected = mode == displayMode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) colors.emeraldAccent else colors.paperBackground)
                            .border(0.8.dp, if (selected) colors.emeraldAccent else colors.hairline, RoundedCornerShape(16.dp))
                            .clickable { onSelectDisplayMode(mode) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("display_mode_${mode.name.lowercase()}")
                    ) {
                        Text(mode.shortLabel, style = MaterialTheme.typography.labelMedium, color = if (selected) MaterialTheme.colorScheme.onPrimary else colors.arabicInk)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = currentPage < 604, onClick = onNextPage).padding(horizontal = 8.dp, vertical = 6.dp).testTag("mushaf_next_page_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Next Page", tint = if (currentPage < 604) colors.emeraldAccent else colors.mutedInk)
                    Text("Next", style = MaterialTheme.typography.labelMedium, color = if (currentPage < 604) colors.emeraldAccent else colors.mutedInk)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(colors.goldSoftContainer).clickable(onClick = onQuickJump).padding(horizontal = 12.dp, vertical = 6.dp).testTag("mushaf_bottom_jump_pill")
                    ) {
                        Icon(Icons.Default.MenuBook, "Jump to Page", tint = colors.emeraldAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("$currentPage / 604", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.arabicInk)
                    }
                    IconButton(
                        onClick = onPlayPageAudio,
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.emeraldAccent.copy(alpha = 0.14f)).testTag("mushaf_play_audio_button")
                    ) {
                        Icon(Icons.Default.GraphicEq, "Play Offline Recitation", tint = colors.emeraldAccent, modifier = Modifier.size(18.dp))
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = currentPage > 1, onClick = onPreviousPage).padding(horizontal = 8.dp, vertical = 6.dp).testTag("mushaf_prev_page_button")
                ) {
                    Text("Prev", style = MaterialTheme.typography.labelMedium, color = if (currentPage > 1) colors.emeraldAccent else colors.mutedInk)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Previous Page", tint = if (currentPage > 1) colors.emeraldAccent else colors.mutedInk)
                }
            }
        }
    }
}

@Composable
private fun OfflineAudioMiniPlayer(
    audioState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalMushafColors.current
    val progress = if (audioState.durationMs > 0) (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    Surface(color = colors.emeraldAccent, contentColor = MaterialTheme.colorScheme.onPrimary, tonalElevation = 6.dp, modifier = Modifier.fillMaxWidth().testTag("offline_audio_mini_player")) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(progress = { progress }, color = colors.goldAccent, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f), modifier = Modifier.fillMaxWidth().height(3.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(audioState.displayTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${formatDurationMs(audioState.positionMs)} / ${formatDurationMs(audioState.durationMs)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                }
                Text(
                    text = "${audioState.speed}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)).clickable(onClick = onCycleSpeed).padding(horizontal = 7.dp, vertical = 4.dp)
                )
                IconButton(onClick = onCycleRepeat) {
                    Icon(if (audioState.repeatMode == AudioRepeatMode.REPEAT_AYAH) Icons.Default.RepeatOne else Icons.Default.Repeat, "Repeat", tint = if (audioState.repeatMode == AudioRepeatMode.NONE) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.55f) else colors.goldAccent, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onPrev) { Icon(Icons.Default.SkipPrevious, "Previous", tint = MaterialTheme.colorScheme.onPrimary) }
                IconButton(onClick = onTogglePlayPause) { Icon(if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or Pause", tint = MaterialTheme.colorScheme.onPrimary) }
                IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, "Next", tint = MaterialTheme.colorScheme.onPrimary) }
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Stop", tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f), modifier = Modifier.size(18.dp)) }
            }
        }
    }
}

private fun formatDurationMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}
