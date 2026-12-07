package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.util.LruCache
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.OfflineAudioPlayerEngine
import com.example.audio.OfflineAudioScanner
import com.example.data.content.AyahEntity
import com.example.data.content.HizbSummaryRow
import com.example.data.content.JuzSummaryRow
import com.example.data.content.SurahEntity
import com.example.data.preferences.ArabicFontChoice
import com.example.data.preferences.AudioRepeatMode
import com.example.data.preferences.BengaliFontChoice
import com.example.data.preferences.MushafLayoutStyle
import com.example.data.preferences.QuranReadingPreferences
import com.example.data.preferences.ReadingDisplayMode
import com.example.data.preferences.ReadingTheme
import com.example.data.preferences.TafsirEdition
import com.example.data.preferences.TranslationEdition
import com.example.data.repository.DatasetIntegrityInfo
import com.example.data.repository.MushafPageData
import com.example.data.repository.QuranRepository
import com.example.data.repository.SearchResultBundle
import com.example.data.user.AyahNoteEntity
import com.example.data.user.BookmarkCollectionEntity
import com.example.data.user.BookmarkEntity
import com.example.data.user.DailyReadingLogEntity
import com.example.data.user.OfflineAudioMappingEntity
import com.example.data.user.SurahProgressEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SelectedAyahDetail(
    val ayah: AyahEntity,
    val surah: SurahEntity,
    val openFullTafsirImmediately: Boolean = false
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {

    val repository: QuranRepository = QuranRepository.create(application.applicationContext)

    val preferences: StateFlow<QuranReadingPreferences> = repository.preferencesFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, QuranReadingPreferences()
    )
    val allSurahs: StateFlow<List<SurahEntity>> = repository.allSurahsFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )
    val collections: StateFlow<List<BookmarkCollectionEntity>> = repository.collectionsFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarksFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val notes: StateFlow<List<AyahNoteEntity>> = repository.notesFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val surahProgress: StateFlow<List<SurahProgressEntity>> = repository.surahProgressFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val dailyLogs: StateFlow<List<DailyReadingLogEntity>> = repository.dailyLogsFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val audioMappings: StateFlow<List<OfflineAudioMappingEntity>> = repository.audioMappingsFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val audioState: StateFlow<AudioPlaybackState> = OfflineAudioPlayerEngine.state

    private val _juzSummaries = MutableStateFlow<List<JuzSummaryRow>>(emptyList())
    val juzSummaries: StateFlow<List<JuzSummaryRow>> = _juzSummaries.asStateFlow()

    private val _hizbSummaries = MutableStateFlow<List<HizbSummaryRow>>(emptyList())
    val hizbSummaries: StateFlow<List<HizbSummaryRow>> = _hizbSummaries.asStateFlow()

    private val _datasetInfo = MutableStateFlow<DatasetIntegrityInfo?>(null)
    val datasetInfo: StateFlow<DatasetIntegrityInfo?> = _datasetInfo.asStateFlow()

    private val pageCache = LruCache<Int, MushafPageData>(24)
    private val _loadedPages = MutableStateFlow<Map<Int, MushafPageData>>(emptyMap())
    val loadedPages: StateFlow<Map<Int, MushafPageData>> = _loadedPages.asStateFlow()

    private val _selectedAyah = MutableStateFlow<SelectedAyahDetail?>(null)
    val selectedAyah: StateFlow<SelectedAyahDetail?> = _selectedAyah.asStateFlow()

    private val _highlightedAyahId = MutableStateFlow<Int?>(null)
    val highlightedAyahId: StateFlow<Int?> = _highlightedAyahId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow(SearchResultBundle(emptyList(), emptyList()))
    val searchResults: StateFlow<SearchResultBundle> = _searchResults.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureDefaultCollection()
            _juzSummaries.value = repository.getJuzSummaries()
            _hizbSummaries.value = repository.getHizbSummaries()
            refreshDatasetInfo()
        }
        OfflineAudioPlayerEngine.setNavigationCallbacks(
            onPrev = { navigateAudioRelative(-1) },
            onNext = { navigateAudioRelative(+1) }
        )
    }

    fun clearStatusMessage() { _statusMessage.value = null }
    fun postStatusMessage(message: String) { _statusMessage.value = message }

    fun refreshDatasetInfo() {
        viewModelScope.launch {
            val base = repository.getDatasetIntegrityInfo()
            _datasetInfo.value = base.copy(audioFilesMappedCount = audioMappings.value.size)
        }
    }

    fun loadMushafPage(pageNumber: Int) {
        val safePage = pageNumber.coerceIn(1, 604)
        pageCache.get(safePage)?.let { cached ->
            if (!_loadedPages.value.containsKey(safePage)) _loadedPages.update { it + (safePage to cached) }
            return
        }
        viewModelScope.launch {
            val data = repository.getMushafPage(safePage) ?: return@launch
            pageCache.put(safePage, data)
            _loadedPages.update { current ->
                val trimmed = if (current.size > 28) current.filterKeys { kotlin.math.abs(it - safePage) <= 10 } else current
                trimmed + (safePage to data)
            }
        }
    }

    fun prefetchAroundPage(pageNumber: Int) {
        loadMushafPage(pageNumber)
        if (pageNumber > 1) loadMushafPage(pageNumber - 1)
        if (pageNumber < 604) loadMushafPage(pageNumber + 1)
    }

    fun recordCurrentPageRead(pageNumber: Int) {
        viewModelScope.launch {
            val pageData = pageCache.get(pageNumber) ?: repository.getMushafPage(pageNumber) ?: return@launch
            val firstAyah = pageData.allAyahs.firstOrNull() ?: return@launch
            repository.recordPageVisit(pageData.pageNumber, firstAyah.surahNumber, firstAyah.ayahNumber, pageData.allAyahs.size)
        }
    }

    fun selectAyahById(ayahId: Int, openFullTafsir: Boolean = false) {
        viewModelScope.launch {
            val ayah = repository.getAyahById(ayahId) ?: return@launch
            val surah = repository.getSurahByNumber(ayah.surahNumber) ?: return@launch
            _highlightedAyahId.value = ayah.id
            _selectedAyah.value = SelectedAyahDetail(ayah, surah, openFullTafsir)
        }
    }

    fun navigateSelectedAyah(delta: Int, onPageChanged: ((Int) -> Unit)? = null) {
        val current = _selectedAyah.value ?: return
        viewModelScope.launch {
            val adjacent = repository.getAdjacentAyah(current.ayah.id, delta) ?: return@launch
            val surah = repository.getSurahByNumber(adjacent.surahNumber) ?: return@launch
            _highlightedAyahId.value = adjacent.id
            _selectedAyah.value = SelectedAyahDetail(adjacent, surah, current.openFullTafsirImmediately)
            if (adjacent.page != current.ayah.page) onPageChanged?.invoke(adjacent.page)
        }
    }

    fun dismissSelectedAyah() { _selectedAyah.value = null }
    fun setHighlightedAyah(ayahId: Int?) { _highlightedAyahId.value = ayahId }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchResults.value = SearchResultBundle(emptyList(), emptyList())
            _isSearching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(180L)
            _searchResults.value = repository.searchOffline(query)
            _isSearching.value = false
        }
    }

    fun toggleBookmark(surahNumber: Int, ayahNumber: Int, page: Int, collectionId: Long = 1L) {
        viewModelScope.launch {
            val added = repository.toggleBookmark(surahNumber, ayahNumber, page, collectionId)
            _statusMessage.value = if (added) "Bookmarked $surahNumber:$ayahNumber" else "Removed bookmark $surahNumber:$ayahNumber"
            refreshDatasetInfo()
        }
    }

    fun deleteBookmark(id: Long) { viewModelScope.launch { repository.deleteBookmark(id); refreshDatasetInfo() } }

    fun createBookmarkCollection(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createCollection(name, description)
            _statusMessage.value = "Created collection \"$name\""
        }
    }

    fun saveNote(surahNumber: Int, ayahNumber: Int, page: Int, text: String) {
        viewModelScope.launch {
            repository.saveAyahNote(surahNumber, ayahNumber, page, text)
            _statusMessage.value = if (text.isBlank()) "Note deleted" else "Note saved for $surahNumber:$ayahNumber"
            refreshDatasetInfo()
        }
    }

    fun deleteNote(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { repository.deleteAyahNote(surahNumber, ayahNumber); _statusMessage.value = "Note deleted"; refreshDatasetInfo() }
    }

    fun toggleFavoriteSurah(surahNumber: Int) = viewModelScope.launch { repository.toggleFavoriteSurah(surahNumber) }
    fun toggleCompletedSurah(surahNumber: Int) = viewModelScope.launch { repository.toggleCompletedSurah(surahNumber) }

    fun setArabicFontSize(sizeSp: Float) = viewModelScope.launch { repository.preferencesRepository.setArabicFontSize(sizeSp) }
    fun setBengaliFontSize(sizeSp: Float) = viewModelScope.launch { repository.preferencesRepository.setBengaliFontSize(sizeSp) }
    fun setArabicLineSpacing(mult: Float) = viewModelScope.launch { repository.preferencesRepository.setArabicLineSpacing(mult) }
    fun setReadingTheme(theme: ReadingTheme) = viewModelScope.launch { repository.preferencesRepository.setReadingTheme(theme) }
    fun setDisplayMode(mode: ReadingDisplayMode) = viewModelScope.launch { repository.preferencesRepository.setDisplayMode(mode) }
    fun setMushafLayoutStyle(style: MushafLayoutStyle) = viewModelScope.launch { repository.preferencesRepository.setMushafLayoutStyle(style) }
    fun setArabicFontChoice(choice: ArabicFontChoice) = viewModelScope.launch { repository.preferencesRepository.setArabicFontChoice(choice) }
    fun setBengaliFontChoice(choice: BengaliFontChoice) = viewModelScope.launch { repository.preferencesRepository.setBengaliFontChoice(choice) }
    fun setTranslationEdition(ed: TranslationEdition) = viewModelScope.launch { repository.preferencesRepository.setTranslationEdition(ed) }
    fun setTafsirEdition(ed: TafsirEdition) = viewModelScope.launch { repository.preferencesRepository.setTafsirEdition(ed) }
    fun setKeepScreenAwake(keep: Boolean) = viewModelScope.launch { repository.preferencesRepository.setKeepScreenAwake(keep) }
    fun setDailyPageGoal(pages: Int) = viewModelScope.launch { repository.preferencesRepository.setDailyPageGoal(pages) }

    fun setAudioSpeed(speed: Float) = viewModelScope.launch {
        repository.preferencesRepository.setAudioSpeed(speed)
        OfflineAudioPlayerEngine.setSpeed(speed)
    }

    fun setAudioRepeatMode(mode: AudioRepeatMode) = viewModelScope.launch {
        repository.preferencesRepository.setAudioRepeatMode(mode)
        OfflineAudioPlayerEngine.setRepeatMode(mode)
    }

    fun resetReadingPreferences() = viewModelScope.launch {
        repository.preferencesRepository.resetReadingPreferences()
        _statusMessage.value = "Reading preferences restored to defaults"
    }

    fun importAudioFolder(treeUri: Uri) {
        val ctx = getApplication<Application>().applicationContext
        runCatching { ctx.contentResolver.takePersistableUriPermission(treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        viewModelScope.launch {
            val mappings = OfflineAudioScanner.scanFolderUri(ctx, treeUri)
            if (mappings.isEmpty()) {
                _statusMessage.value = "No recognized Quran audio files found (use 001001.mp3, 1_1.mp3, or 001.mp3 naming)."
            } else {
                repository.saveAudioMappings(mappings)
                _statusMessage.value = "Imported ${mappings.size} offline recitation files."
                refreshDatasetInfo()
            }
        }
    }

    fun clearOfflineAudioLibrary() {
        viewModelScope.launch {
            OfflineAudioPlayerEngine.stopAndRelease()
            repository.clearAllAudioMappings()
            _statusMessage.value = "Cleared offline audio library links"
            refreshDatasetInfo()
        }
    }

    fun playOfflineAudioForAyah(surahNumber: Int, ayahNumber: Int, onMissingAudio: () -> Unit) {
        viewModelScope.launch {
            val mapping = repository.getAudioForAyahOrSurah(surahNumber, ayahNumber)
            if (mapping == null) { onMissingAudio(); return@launch }
            val surah = repository.getSurahByNumber(surahNumber)
            val title = if (mapping.ayahNumber > 0) "${surah?.nameEnglish ?: "Surah $surahNumber"} · Ayah ${mapping.ayahNumber}"
            else "${surah?.nameEnglish ?: "Surah $surahNumber"} (Full Surah)"
            val prefs = preferences.value
            OfflineAudioPlayerEngine.playOfflineFile(
                getApplication<Application>().applicationContext,
                mapping.uriString, mapping.surahNumber, mapping.ayahNumber,
                title, "${surah?.nameBengali ?: ""} · Offline Audio",
                prefs.audioSpeed, prefs.audioRepeatMode
            )
        }
    }

    private fun navigateAudioRelative(delta: Int) {
        val cur = audioState.value
        if (!cur.isLoaded || cur.surahNumber <= 0) return
        viewModelScope.launch {
            if (cur.ayahNumber > 0) {
                val currentAyah = repository.getAyah(cur.surahNumber, cur.ayahNumber) ?: return@launch
                val nextAyah = repository.getAdjacentAyah(currentAyah.id, delta) ?: return@launch
                val mapping = repository.getAudioForAyahOrSurah(nextAyah.surahNumber, nextAyah.ayahNumber) ?: return@launch
                val surah = repository.getSurahByNumber(nextAyah.surahNumber)
                val prefs = preferences.value
                OfflineAudioPlayerEngine.playOfflineFile(
                    getApplication<Application>().applicationContext,
                    mapping.uriString, mapping.surahNumber, mapping.ayahNumber,
                    "${surah?.nameEnglish ?: "Surah ${nextAyah.surahNumber}"} · Ayah ${nextAyah.ayahNumber}",
                    "${surah?.nameBengali ?: ""} · Offline Audio", prefs.audioSpeed, prefs.audioRepeatMode
                )
            } else {
                val targetSurah = (cur.surahNumber + delta).coerceIn(1, 114)
                val mapping = repository.getAudioForAyahOrSurah(targetSurah, 0) ?: return@launch
                val surah = repository.getSurahByNumber(targetSurah)
                val prefs = preferences.value
                OfflineAudioPlayerEngine.playOfflineFile(
                    getApplication<Application>().applicationContext,
                    mapping.uriString, targetSurah, 0,
                    "${surah?.nameEnglish ?: "Surah $targetSurah"} (Full Surah)",
                    "${surah?.nameBengali ?: ""} · Offline Audio", prefs.audioSpeed, prefs.audioRepeatMode
                )
            }
        }
    }

    fun exportBackupToUri(uri: Uri, includeBookmarks: Boolean, includeNotes: Boolean) {
        val ctx = getApplication<Application>().applicationContext
        viewModelScope.launch {
            runCatching {
                val json = repository.exportBackupJson(includeBookmarks, includeNotes)
                withContext(Dispatchers.IO) {
                    ctx.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                }
            }.onSuccess { _statusMessage.value = "Backup exported successfully" }
                .onFailure { _statusMessage.value = "Export failed: ${it.localizedMessage}" }
        }
    }

    fun importBackupFromUri(uri: Uri) {
        val ctx = getApplication<Application>().applicationContext
        viewModelScope.launch {
            runCatching {
                val text = withContext(Dispatchers.IO) {
                    ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: error("Could not read file")
                }
                repository.importBackupJson(text)
            }.onSuccess { (bmCount, noteCount) ->
                _statusMessage.value = "Restored $bmCount bookmarks and $noteCount notes"
                refreshDatasetInfo()
            }.onFailure { _statusMessage.value = "Import failed: ${it.localizedMessage}" }
        }
    }
}
