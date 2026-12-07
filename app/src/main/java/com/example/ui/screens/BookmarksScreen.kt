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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.QuranViewModel
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalMushafColors

@Composable
fun BookmarksScreen(
    viewModel: QuranViewModel,
    contentPadding: PaddingValues,
    onOpenAyahInMushaf: (page: Int, surah: Int, ayah: Int) -> Unit
) {
    val collections by viewModel.collections.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val allSurahs by viewModel.allSurahs.collectAsStateWithLifecycle()
    val surahProgress by viewModel.surahProgress.collectAsStateWithLifecycle()
    val dailyLogs by viewModel.dailyLogs.collectAsStateWithLifecycle()
    val colors = LocalMushafColors.current

    val surahMap = remember(allSurahs) { allSurahs.associateBy { it.number } }
    var selectedTab by remember { mutableIntStateOf(0) }
    var activeCollectionId by remember { mutableStateOf<Long?>(null) }
    var showNewCollectionDialog by remember { mutableStateOf(false) }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved & Progress",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.emeraldAccent
                )
                if (selectedTab == 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.emeraldAccent.copy(alpha = 0.12f))
                            .clickable { showNewCollectionDialog = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("add_collection_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Collection",
                            tint = colors.emeraldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Collection",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.emeraldAccent
                        )
                    }
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = colors.paperBackground,
                contentColor = colors.emeraldAccent
            ) {
                listOf(
                    "Bookmarks (${bookmarks.size})",
                    "Notes (${notes.size})",
                    "Progress"
                ).forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.testTag("bookmarks_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                // BOOKMARKS & COLLECTIONS
                0 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val allSelected = activeCollectionId == null
                        CollectionChip(
                            label = "All",
                            selected = allSelected,
                            onClick = { activeCollectionId = null }
                        )
                        collections.forEach { col ->
                            CollectionChip(
                                label = col.name,
                                selected = activeCollectionId == col.id,
                                onClick = { activeCollectionId = col.id }
                            )
                        }
                    }

                    val filteredBookmarks = remember(bookmarks, activeCollectionId) {
                        if (activeCollectionId == null) bookmarks
                        else bookmarks.filter { it.collectionId == activeCollectionId }
                    }

                    if (filteredBookmarks.isEmpty()) {
                        EmptySavedPlaceholder(
                            icon = Icons.Default.Bookmark,
                            title = "No Bookmarked Ayahs Yet",
                            subtitle = "Tap any Ayah inside the Mushaf reader to bookmark it into a collection."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = contentPadding.calculateBottomPadding() + 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("bookmarks_list")
                        ) {
                            items(filteredBookmarks, key = { it.id }) { bm ->
                                val surah = surahMap[bm.surahNumber]
                                val colName = collections.firstOrNull { it.id == bm.collectionId }?.name ?: "General"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.paperSurface)
                                        .border(0.8.dp, colors.hairline, RoundedCornerShape(12.dp))
                                        .clickable {
                                            onOpenAyahInMushaf(bm.page, bm.surahNumber, bm.ayahNumber)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = null,
                                        tint = colors.goldAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${surah?.nameEnglish ?: "Surah ${bm.surahNumber}"} · Ayah ${bm.ayahNumber}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.arabicInk
                                        )
                                        Text(
                                            text = "${surah?.nameBengali ?: ""} · Page ${bm.page} · $colName",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedInk
                                        )
                                    }
                                    Text(
                                        text = surah?.nameArabicShort ?: "",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp,
                                        color = colors.emeraldAccent
                                    )
                                    IconButton(onClick = { viewModel.deleteBookmark(bm.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete bookmark",
                                            tint = colors.mutedInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // PERSONAL NOTES
                1 -> {
                    if (notes.isEmpty()) {
                        EmptySavedPlaceholder(
                            icon = Icons.Default.EditNote,
                            title = "No Personal Notes Yet",
                            subtitle = "Tap any Ayah while reading to add personal reflections and study notes."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = contentPadding.calculateBottomPadding() + 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("notes_list")
                        ) {
                            items(notes, key = { it.id }) { note ->
                                val surah = surahMap[note.surahNumber]
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.paperSurface)
                                        .border(0.8.dp, colors.hairline, RoundedCornerShape(12.dp))
                                        .clickable {
                                            onOpenAyahInMushaf(note.page, note.surahNumber, note.ayahNumber)
                                        }
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${surah?.nameEnglish ?: "Surah ${note.surahNumber}"} ${note.surahNumber}:${note.ayahNumber} · Page ${note.page}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.emeraldAccent
                                        )
                                        IconButton(
                                            onClick = { viewModel.deleteNote(note.surahNumber, note.ayahNumber) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete note",
                                                tint = colors.mutedInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = note.noteText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.arabicInk
                                    )
                                }
                            }
                        }
                    }
                }

                // READING PROGRESS & COMPLETED SURAHS
                2 -> {
                    val completedSurahs = remember(surahProgress, surahMap) {
                        surahProgress.filter { it.isCompleted }.mapNotNull { surahMap[it.surahNumber] }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = contentPadding.calculateBottomPadding() + 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = "Completed Surahs (${completedSurahs.size} / 114)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.emeraldAccent
                            )
                        }
                        if (completedSurahs.isEmpty()) {
                            item {
                                Text(
                                    text = "Mark completed Surahs from the Index tab to track your Khatm progress.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedInk
                                )
                            }
                        } else {
                            items(completedSurahs, key = { "comp_${it.number}" }) { s ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.paperSurface)
                                        .border(0.8.dp, colors.hairline, RoundedCornerShape(10.dp))
                                        .clickable { onOpenAyahInMushaf(s.startPage, s.number, 1) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Completed",
                                        tint = colors.emeraldAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "${s.number}. ${s.nameEnglish} · ${s.nameBengali}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.arabicInk,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = s.nameArabicShort,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp,
                                        color = colors.emeraldAccent
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Daily Reading Log",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.emeraldAccent
                            )
                        }
                        if (dailyLogs.isEmpty()) {
                            item {
                                Text(
                                    text = "Your daily pages read will appear here automatically as you read the Mushaf.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedInk
                                )
                            }
                        } else {
                            items(dailyLogs, key = { it.dateKey }) { log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.paperSurface)
                                        .border(0.8.dp, colors.hairline, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = log.dateKey,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.arabicInk
                                    )
                                    Text(
                                        text = "${log.pagesReadCount} pages · ${log.ayahsReadCount} ayahs",
                                        style = MaterialTheme.typography.bodySmall,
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

    if (showNewCollectionDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCollectionDialog = false },
            containerColor = colors.paperBackground,
            title = { Text("New Bookmark Collection", color = colors.emeraldAccent) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Collection Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createBookmarkCollection(name, desc)
                        showNewCollectionDialog = false
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.emeraldAccent)
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewCollectionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun CollectionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalMushafColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.emeraldAccent else colors.paperSurface)
            .border(
                0.8.dp,
                if (selected) colors.emeraldAccent else colors.hairline,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else colors.arabicInk
        )
    }
}

@Composable
private fun EmptySavedPlaceholder(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    val colors = LocalMushafColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.goldAccent,
            modifier = Modifier.size(44.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.arabicInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedInk,
            textAlign = TextAlign.Center
        )
    }
}
