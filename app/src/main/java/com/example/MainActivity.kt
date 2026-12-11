package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LawGatTheme
import com.example.ui.screens.*
import com.example.data.model.AppThemeMode
import com.example.ui.viewmodel.LawGatViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {
    private val viewModel: LawGatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val isDarkTheme = when (themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            LawGatTheme(darkTheme = isDarkTheme) {
                MainAppScaffold(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppScaffold(
    viewModel: LawGatViewModel
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
    }

    // Handle system back button clicking
    BackHandler {
        val handled = viewModel.navigateBack()
        if (!handled) {
            // Reaches home or list stack tail, normal minimizations
        }
    }

    // Determine bottom nav visibility. Hide it while taking full Exams/Quizzes for intense focus sandboxing!
    val showBottomBar = when (currentScreen) {
        is Screen.ActiveQuizRun -> false
        else -> true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent, // Let our custom background gradient shine through!
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("app_navigation_bar"),
                    containerColor = if (isDarkTheme) Color(0xCC0F172A) else Color(0xFFFFFFFF),
                    tonalElevation = 0.dp
                ) {
                    val currentDest = currentScreen

                    // 1. Home Column Curriculum
                    NavigationBarItem(
                        selected = currentDest is Screen.Home || currentDest is Screen.SubjectDetails || currentDest is Screen.TopicDetails,
                        onClick = { viewModel.navigateTo(Screen.Home) },
                        icon = {
                            Icon(
                                imageVector = if (currentDest is Screen.Home) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = { Text("Curriculum", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDarkTheme) Color(0xFF818CF8) else MaterialTheme.colorScheme.primary,
                            selectedTextColor = if (isDarkTheme) Color(0xFF818CF8) else MaterialTheme.colorScheme.primary,
                            indicatorColor = if (isDarkTheme) Color(0x334F46E5) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            unselectedIconColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
                            unselectedTextColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.testTag("nav_btn_curriculum")
                    )

                    // 2. Global Statute Search
                    NavigationBarItem(
                        selected = currentDest is Screen.SearchScreen,
                        onClick = { viewModel.navigateTo(Screen.SearchScreen) },
                        icon = {
                            Icon(
                                imageVector = if (currentDest is Screen.SearchScreen) Icons.Filled.Search else Icons.Outlined.Search,
                                contentDescription = "Search Statutes"
                            )
                        },
                        label = { Text("Search", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDarkTheme) Color(0xFF818CF8) else MaterialTheme.colorScheme.primary,
                            selectedTextColor = if (isDarkTheme) Color(0xFF818CF8) else MaterialTheme.colorScheme.primary,
                            indicatorColor = if (isDarkTheme) Color(0x334F46E5) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            unselectedIconColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
                            unselectedTextColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.testTag("nav_btn_search")
                    )

                    // 3. Bookmarks Vault
                    NavigationBarItem(
                        selected = currentDest is Screen.SavedBookmarks,
                        onClick = { viewModel.navigateTo(Screen.SavedBookmarks) },
                        icon = {
                            Icon(
                                imageVector = if (currentDest is Screen.SavedBookmarks) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Saved Bookmarks"
                            )
                        },
                        label = { Text("Bookmarks", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDarkTheme) Color(0xFF818CF8) else MaterialTheme.colorScheme.primary,
                            selectedTextColor = if (isDarkTheme) Color(0xFF818CF8) else MaterialTheme.colorScheme.primary,
                            indicatorColor = if (isDarkTheme) Color(0x334F46E5) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            unselectedIconColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
                            unselectedTextColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.testTag("nav_btn_bookmarks")
                    )

                    // 4. Statistics diagnostics lab
                    NavigationBarItem(
                        selected = currentDest is Screen.Statistics,
                        onClick = { viewModel.navigateTo(Screen.Statistics) },
                        icon = {
                            Icon(
                                imageVector = if (currentDest is Screen.Statistics) Icons.Filled.Analytics else Icons.Outlined.Analytics,
                                contentDescription = "Diagnostics Lab"
                            )
                        },
                        label = { Text("Analytics", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDarkTheme) Color(0xFF818CF8) else MaterialTheme.colorScheme.primary,
                            selectedTextColor = if (isDarkTheme) Color(0xFF818CF8) else MaterialTheme.colorScheme.primary,
                            indicatorColor = if (isDarkTheme) Color(0x334F46E5) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            unselectedIconColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
                            unselectedTextColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8)
                        ),
                        modifier = Modifier.testTag("nav_btn_analytics")
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing // Mandated Edge-to-Edge window inset handling
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    if (isDarkTheme) {
                        // Base color background (#0F172A)
                        drawRect(color = Color(0xFF0F172A))
                        // Gradient glow at top right (Indigo - #4338CA with low opacity)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF4338CA).copy(alpha = 0.35f), Color.Transparent),
                                center = Offset(size.width, 0f),
                                radius = size.width * 0.9f
                            ),
                            radius = size.width * 0.9f,
                            center = Offset(size.width, 0f)
                        )
                        // Gradient glow at bottom left (Black/Slate shadow glow)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF020617).copy(alpha = 0.5f), Color.Transparent),
                                center = Offset(0f, size.height),
                                radius = size.height * 0.8f
                            ),
                            radius = size.height * 0.8f,
                            center = Offset(0f, size.height)
                        )
                    } else {
                        // Light background grey (#F8FAFC)
                        drawRect(color = Color(0xFFF8FAFC))
                    }
                }
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "screen_navigation_animation"
            ) { screen ->
                when (screen) {
                    is Screen.Home -> HomeScreen(viewModel = viewModel)
                    is Screen.SubjectDetails -> SubjectDetailsScreen(subjectId = screen.subjectId, viewModel = viewModel)
                    is Screen.TopicDetails -> TopicDetailsScreen(subjectId = screen.subjectId, topicId = screen.topicId, viewModel = viewModel)
                    is Screen.MockTestSetup -> MockTestSetupScreen(subjectId = screen.subjectId, viewModel = viewModel)
                    is Screen.ActiveQuizRun -> QuizScreen(viewModel = viewModel)
                    is Screen.SavedBookmarks -> BookmarksScreen(viewModel = viewModel)
                    is Screen.Statistics -> StatsScreen(viewModel = viewModel)
                    is Screen.SearchScreen -> SearchScreen(viewModel = viewModel)
                }
            }
        }
    }
}
