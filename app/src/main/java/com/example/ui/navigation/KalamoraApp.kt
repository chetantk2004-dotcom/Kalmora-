package com.example.ui.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.KalamoraViewModel
import com.example.ui.screens.BookDetailScreen
import com.example.ui.screens.BookPreviewScreen
import com.example.ui.screens.ChapterEditorScreen
import com.example.ui.screens.DiaryEditorScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyWritingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShayariEditorScreen

object KalamoraRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_MY_WRITING = "my_writing"
    const val ROUTE_EXPLORE_BASE = "explore"
    const val ROUTE_EXPLORE = "explore?category={category}"
    const val ROUTE_FAVORITES = "favorites"
    const val ROUTE_SETTINGS = "settings"

    const val ROUTE_SHAYARI_EDITOR = "shayari_editor/{shayariId}?category={category}&language={language}"
    const val ROUTE_DIARY_EDITOR = "diary_editor/{diaryId}"
    const val ROUTE_BOOK_DETAIL = "book_detail/{bookId}"
    const val ROUTE_CHAPTER_EDITOR = "chapter_editor/{bookId}/{chapterId}"
    const val ROUTE_BOOK_PREVIEW = "book_preview/{bookId}"

    fun explore(category: String? = null): String {
        return if (category.isNullOrBlank()) ROUTE_EXPLORE_BASE
        else "$ROUTE_EXPLORE_BASE?category=${Uri.encode(category)}"
    }

    fun shayariEditor(
        shayariId: Long = 0L,
        category: String? = null,
        language: String? = null
    ): String {
        val catPart = Uri.encode(category.orEmpty())
        val langPart = Uri.encode(language.orEmpty())
        return "shayari_editor/$shayariId?category=$catPart&language=$langPart"
    }

    fun diaryEditor(diaryId: Long = 0L): String = "diary_editor/$diaryId"
    fun bookDetail(bookId: Long = 0L): String = "book_detail/$bookId"
    fun chapterEditor(bookId: Long, chapterId: Long = 0L): String = "chapter_editor/$bookId/$chapterId"
    fun bookPreview(bookId: Long): String = "book_preview/$bookId"
}

private data class TopLevelDestination(
    val route: String,
    val baseRoute: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = KalamoraRoutes.ROUTE_HOME,
        baseRoute = KalamoraRoutes.ROUTE_HOME,
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = KalamoraRoutes.ROUTE_MY_WRITING,
        baseRoute = KalamoraRoutes.ROUTE_MY_WRITING,
        label = "My Writing",
        selectedIcon = Icons.AutoMirrored.Filled.LibraryBooks,
        unselectedIcon = Icons.AutoMirrored.Outlined.LibraryBooks,
        testTag = "nav_my_writing"
    ),
    TopLevelDestination(
        route = KalamoraRoutes.ROUTE_EXPLORE_BASE,
        baseRoute = KalamoraRoutes.ROUTE_EXPLORE_BASE,
        label = "Explore",
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_explore"
    ),
    TopLevelDestination(
        route = KalamoraRoutes.ROUTE_FAVORITES,
        baseRoute = KalamoraRoutes.ROUTE_FAVORITES,
        label = "Favorites",
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_favorites"
    ),
    TopLevelDestination(
        route = KalamoraRoutes.ROUTE_SETTINGS,
        baseRoute = KalamoraRoutes.ROUTE_SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
fun KalamoraApp(viewModel: KalamoraViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showChrome = currentRoute == KalamoraRoutes.ROUTE_HOME ||
        currentRoute == KalamoraRoutes.ROUTE_MY_WRITING ||
        currentRoute == KalamoraRoutes.ROUTE_EXPLORE ||
        currentRoute == KalamoraRoutes.ROUTE_EXPLORE_BASE ||
        currentRoute == KalamoraRoutes.ROUTE_FAVORITES ||
        currentRoute == KalamoraRoutes.ROUTE_SETTINGS

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        val navHostContent: @Composable (Modifier) -> Unit = { hostModifier ->
            NavHost(
                navController = navController,
                startDestination = KalamoraRoutes.ROUTE_HOME,
                modifier = hostModifier,
                enterTransition = { fadeIn(animationSpec = tween(220)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) }
            ) {
                composable(KalamoraRoutes.ROUTE_HOME) {
                    HomeScreen(
                        viewModel = viewModel,
                        onCreateShayari = { category ->
                            navController.navigate(KalamoraRoutes.shayariEditor(0L, category = category))
                        },
                        onCreateDiary = {
                            navController.navigate(KalamoraRoutes.diaryEditor(0L))
                        },
                        onCreateBook = {
                            navController.navigate(KalamoraRoutes.bookDetail(0L))
                        },
                        onOpenShayari = { id ->
                            navController.navigate(KalamoraRoutes.shayariEditor(id))
                        },
                        onOpenDiary = { id ->
                            navController.navigate(KalamoraRoutes.diaryEditor(id))
                        },
                        onOpenBook = { id ->
                            navController.navigate(KalamoraRoutes.bookDetail(id))
                        },
                        onExploreCategory = { category ->
                            navController.navigate(KalamoraRoutes.explore(category)) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                            }
                        },
                        onOpenMyWriting = {
                            navigateTopLevel(KalamoraRoutes.ROUTE_MY_WRITING)
                        }
                    )
                }

                composable(KalamoraRoutes.ROUTE_MY_WRITING) {
                    MyWritingScreen(
                        viewModel = viewModel,
                        onCreateShayari = { navController.navigate(KalamoraRoutes.shayariEditor(0L)) },
                        onCreateDiary = { navController.navigate(KalamoraRoutes.diaryEditor(0L)) },
                        onCreateBook = { navController.navigate(KalamoraRoutes.bookDetail(0L)) },
                        onEditShayari = { id -> navController.navigate(KalamoraRoutes.shayariEditor(id)) },
                        onEditDiary = { id -> navController.navigate(KalamoraRoutes.diaryEditor(id)) },
                        onOpenBook = { id -> navController.navigate(KalamoraRoutes.bookDetail(id)) },
                        onPreviewBook = { id -> navController.navigate(KalamoraRoutes.bookPreview(id)) }
                    )
                }

                composable(
                    route = KalamoraRoutes.ROUTE_EXPLORE,
                    arguments = listOf(
                        navArgument("category") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { entry ->
                    val category = entry.arguments?.getString("category")
                    ExploreScreen(
                        initialCategory = category,
                        viewModel = viewModel,
                        onWriteSimilar = { cat, lang ->
                            navController.navigate(
                                KalamoraRoutes.shayariEditor(0L, category = cat, language = lang)
                            )
                        }
                    )
                }

                composable(KalamoraRoutes.ROUTE_FAVORITES) {
                    FavoritesScreen(
                        viewModel = viewModel,
                        onOpenShayari = { id -> navController.navigate(KalamoraRoutes.shayariEditor(id)) },
                        onOpenDiary = { id -> navController.navigate(KalamoraRoutes.diaryEditor(id)) },
                        onOpenBook = { id -> navController.navigate(KalamoraRoutes.bookDetail(id)) },
                        onWriteSimilar = { cat, lang ->
                            navController.navigate(
                                KalamoraRoutes.shayariEditor(0L, category = cat, language = lang)
                            )
                        },
                        onExploreSamples = {
                            navigateTopLevel(KalamoraRoutes.ROUTE_EXPLORE_BASE)
                        }
                    )
                }

                composable(KalamoraRoutes.ROUTE_SETTINGS) {
                    SettingsScreen(viewModel = viewModel)
                }

                composable(
                    route = KalamoraRoutes.ROUTE_SHAYARI_EDITOR,
                    arguments = listOf(
                        navArgument("shayariId") { type = NavType.LongType },
                        navArgument("category") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("language") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { entry ->
                    val id = entry.arguments?.getLong("shayariId") ?: 0L
                    val cat = entry.arguments?.getString("category")
                    val lang = entry.arguments?.getString("language")
                    ShayariEditorScreen(
                        shayariId = id,
                        initialCategory = cat,
                        initialLanguage = lang,
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = KalamoraRoutes.ROUTE_DIARY_EDITOR,
                    arguments = listOf(navArgument("diaryId") { type = NavType.LongType })
                ) { entry ->
                    val id = entry.arguments?.getLong("diaryId") ?: 0L
                    DiaryEditorScreen(
                        diaryId = id,
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = KalamoraRoutes.ROUTE_BOOK_DETAIL,
                    arguments = listOf(navArgument("bookId") { type = NavType.LongType })
                ) { entry ->
                    val id = entry.arguments?.getLong("bookId") ?: 0L
                    BookDetailScreen(
                        bookId = id,
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onOpenChapter = { bId, cId ->
                            navController.navigate(KalamoraRoutes.chapterEditor(bId, cId))
                        },
                        onOpenPreview = { bId ->
                            navController.navigate(KalamoraRoutes.bookPreview(bId))
                        }
                    )
                }

                composable(
                    route = KalamoraRoutes.ROUTE_CHAPTER_EDITOR,
                    arguments = listOf(
                        navArgument("bookId") { type = NavType.LongType },
                        navArgument("chapterId") { type = NavType.LongType }
                    )
                ) { entry ->
                    val bId = entry.arguments?.getLong("bookId") ?: 0L
                    val cId = entry.arguments?.getLong("chapterId") ?: 0L
                    ChapterEditorScreen(
                        bookId = bId,
                        chapterId = cId,
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = KalamoraRoutes.ROUTE_BOOK_PREVIEW,
                    arguments = listOf(navArgument("bookId") { type = NavType.LongType })
                ) { entry ->
                    val bId = entry.arguments?.getLong("bookId") ?: 0L
                    BookPreviewScreen(
                        bookId = bId,
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }

        if (useNavigationRail) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showChrome) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute?.startsWith(dest.baseRoute) == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                    navHostContent(Modifier.weight(1f).fillMaxSize())
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showChrome) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            topLevelDestinations.forEach { dest ->
                                val selected = currentRoute?.startsWith(dest.baseRoute) == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                navHostContent(
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}
