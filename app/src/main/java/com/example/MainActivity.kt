package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.OfflineAudioPlayerEngine
import com.example.ui.QuranViewModel
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MushafReaderScreen
import com.example.ui.screens.OfflineSearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahJuzIndexScreen
import com.example.ui.theme.AlQuranMushafTheme
import com.example.ui.theme.LocalMushafColors

object AppRoutes {
    const val HOME = "home"
    const val MUSHAF = "mushaf/{page}?surah={surah}&ayah={ayah}"
    const val INDEX = "index?tab={tab}"
    const val BOOKMARKS = "bookmarks"
    const val SETTINGS = "settings"
    const val SEARCH = "search"

    fun mushaf(page: Int, surah: Int = 0, ayah: Int = 0): String =
        "mushaf/${page.coerceIn(1, 604)}?surah=$surah&ayah=$ayah"

    fun index(tab: Int = 0): String = "index?tab=$tab"
}

private data class TopNavItem(
    val routeBase: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopNavItems = listOf(
    TopNavItem("home", "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TopNavItem("mushaf", "Mushaf", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_mushaf"),
    TopNavItem("index", "Index", Icons.Filled.FormatListBulleted, Icons.Outlined.FormatListBulleted, "nav_index"),
    TopNavItem("bookmarks", "Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_bookmarks"),
    TopNavItem("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: QuranViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            AlQuranMushafTheme(readingTheme = prefs.readingTheme) {
                val isDark = LocalMushafColors.current.isDark
                LaunchedEffect(isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(Color.Transparent.toArgb())
                        } else {
                            SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(Color.Transparent.toArgb())
                        } else {
                            SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                        }
                    )
                }
                AlQuranAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AlQuranAppRoot(viewModel: QuranViewModel) {
    val navController = rememberNavController()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val colors = LocalMushafColors.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showMissingAudioDialog by remember { mutableStateOf(false) }

    val audioFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            viewModel.importAudioFolder(uri)
        }
    }

    val exportBookmarksLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackupToUri(uri, includeBookmarks = true, includeNotes = false)
    }

    val exportNotesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackupToUri(uri, includeBookmarks = false, includeNotes = true)
    }

    val exportFullBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackupToUri(uri, includeBookmarks = true, includeNotes = true)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackupFromUri(uri)
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(audioState.errorMessage) {
        audioState.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
            OfflineAudioPlayerEngine.clearError()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AppRoutes.HOME
    val isFullScreenRoute = currentRoute.startsWith("mushaf/") || currentRoute == AppRoutes.SEARCH

    fun navigateTopTab(routeBase: String) {
        val target = when (routeBase) {
            "home" -> AppRoutes.HOME
            "mushaf" -> AppRoutes.mushaf(prefs.lastReadPage, prefs.lastReadSurah, prefs.lastReadAyah)
            "index" -> AppRoutes.index(0)
            "bookmarks" -> AppRoutes.BOOKMARKS
            "settings" -> AppRoutes.SETTINGS
            else -> AppRoutes.HOME
        }
        navController.navigate(target) {
            launchSingleTop = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 720.dp && !isFullScreenRoute

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = colors.paperSurface,
                    contentColor = colors.emeraldAccent
                ) {
                    TopNavItems.forEach { item ->
                        val selected = currentRoute.startsWith(item.routeBase)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopTab(item.routeBase) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }

            Scaffold(
                containerColor = colors.paperBackground,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.navigationBarsPadding()
                    )
                },
                bottomBar = {
                    if (!isFullScreenRoute && !useNavigationRail) {
                        NavigationBar(
                            containerColor = colors.paperSurface,
                            tonalElevation = 2.dp
                        ) {
                            TopNavItems.forEach { item ->
                                val selected = currentRoute.startsWith(item.routeBase)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(item.routeBase) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.emeraldAccent,
                                        selectedTextColor = colors.emeraldAccent,
                                        indicatorColor = colors.emeraldAccent.copy(alpha = 0.14f),
                                        unselectedIconColor = colors.mutedInk,
                                        unselectedTextColor = colors.mutedInk
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            viewModel = viewModel,
                            contentPadding = innerPadding,
                            onOpenMushafPage = { page, surah, ayah ->
                                navController.navigate(AppRoutes.mushaf(page, surah, ayah))
                            },
                            onOpenIndexTab = { tab ->
                                navController.navigate(AppRoutes.index(tab))
                            },
                            onOpenSearch = {
                                navController.navigate(AppRoutes.SEARCH)
                            },
                            onOpenBookmarks = {
                                navController.navigate(AppRoutes.BOOKMARKS)
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.MUSHAF,
                        arguments = listOf(
                            navArgument("page") { type = NavType.IntType; defaultValue = 1 },
                            navArgument("surah") { type = NavType.IntType; defaultValue = 0 },
                            navArgument("ayah") { type = NavType.IntType; defaultValue = 0 }
                        )
                    ) { entry ->
                        val page = entry.arguments?.getInt("page") ?: 1
                        val surah = entry.arguments?.getInt("surah") ?: 0
                        val ayah = entry.arguments?.getInt("ayah") ?: 0
                        MushafReaderScreen(
                            viewModel = viewModel,
                            initialPage = page,
                            initialHighlightSurah = surah,
                            initialHighlightAyah = ayah,
                            onNavigateBack = {
                                if (!navController.popBackStack()) {
                                    navController.navigate(AppRoutes.HOME)
                                }
                            },
                            onOpenSearch = { navController.navigate(AppRoutes.SEARCH) },
                            onOpenSettings = { navController.navigate(AppRoutes.SETTINGS) },
                            onRequestImportAudio = { showMissingAudioDialog = true }
                        )
                    }

                    composable(
                        route = AppRoutes.INDEX,
                        arguments = listOf(
                            navArgument("tab") { type = NavType.IntType; defaultValue = 0 }
                        )
                    ) { entry ->
                        val tab = entry.arguments?.getInt("tab") ?: 0
                        SurahJuzIndexScreen(
                            viewModel = viewModel,
                            initialTab = tab,
                            contentPadding = innerPadding,
                            onOpenMushafPage = { page, surah, ayah ->
                                navController.navigate(AppRoutes.mushaf(page, surah, ayah))
                            }
                        )
                    }

                    composable(AppRoutes.BOOKMARKS) {
                        BookmarksScreen(
                            viewModel = viewModel,
                            contentPadding = innerPadding,
                            onOpenAyahInMushaf = { page, surah, ayah ->
                                navController.navigate(AppRoutes.mushaf(page, surah, ayah))
                            }
                        )
                    }

                    composable(AppRoutes.SETTINGS) {
                        SettingsScreen(
                            viewModel = viewModel,
                            contentPadding = innerPadding,
                            onImportAudioFolder = { audioFolderLauncher.launch(null) },
                            onExportBookmarks = { exportBookmarksLauncher.launch("alquran_bookmarks.json") },
                            onExportNotes = { exportNotesLauncher.launch("alquran_notes.json") },
                            onExportFullBackup = { exportFullBackupLauncher.launch("alquran_full_backup.json") },
                            onImportBackup = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) }
                        )
                    }

                    composable(AppRoutes.SEARCH) {
                        OfflineSearchScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenAyahInMushaf = { page, surah, ayah ->
                                navController.navigate(AppRoutes.mushaf(page, surah, ayah))
                            }
                        )
                    }
                }
            }
        }
    }

    if (showMissingAudioDialog) {
        AlertDialog(
            onDismissRequest = { showMissingAudioDialog = false },
            containerColor = colors.paperBackground,
            title = {
                Text(
                    text = "Offline Audio Not Imported Yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.emeraldAccent
                )
            },
            text = {
                Text(
                    text = "To preserve 100% offline operation and keep the app compact, recitation audio files are not streamed online. Select a folder on your device containing offline Quran MP3/M4A/OGG files (named e.g. 001001.mp3, 1_1.mp3, or 001.mp3) to enable offline playback with lock-screen controls.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.bengaliInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMissingAudioDialog = false
                        audioFolderLauncher.launch(null)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.emeraldAccent)
                ) {
                    Text("Import Audio Folder")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMissingAudioDialog = false }) {
                    Text("Later")
                }
            }
        )
    }
}
