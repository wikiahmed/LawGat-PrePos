package com.lawgat.prep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.lawgat.prep.config.AppConfig
import com.lawgat.prep.ui.theme.LawGatTheme
import com.lawgat.prep.ui.screens.*
import com.lawgat.prep.ui.screens.admin.*
import com.lawgat.prep.data.model.AppThemeMode
import com.lawgat.prep.data.model.UserRole
import com.lawgat.prep.ui.viewmodel.LawGatViewModel
import com.lawgat.prep.ui.viewmodel.Screen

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
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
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
    val currentUserRole by viewModel.currentUserRole.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val isDarkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    BackHandler {
        viewModel.navigateBack()
    }

    val showBottomBar = when (currentScreen) {
        is Screen.ActiveQuizRun -> false
        else -> true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        bottomBar = {
            if (showBottomBar) {
                if (AppConfig.ADMIN_UI_ENABLED && currentUserRole == UserRole.ADMIN) {
                    // --- ADMIN NAVIGATION BAR ---
                    NavigationBar(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .testTag("admin_navigation_bar"),
                        containerColor = if (isDarkTheme) Color(0xEE111827) else Color(0xFFF8FAFC),
                        tonalElevation = 4.dp
                    ) {
                        val currentDest = currentScreen

                        // 1. Dashboard
                        NavigationBarItem(
                            selected = currentDest is Screen.AdminDashboard,
                            onClick = { viewModel.navigateTo(Screen.AdminDashboard) },
                            icon = {
                                Icon(
                                    imageVector = if (currentDest is Screen.AdminDashboard) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                                    contentDescription = "Admin Dashboard"
                                )
                            },
                            label = { Text("Dashboard", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF818CF8),
                                selectedTextColor = Color(0xFF818CF8),
                                indicatorColor = Color(0xFF6366F1).copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.testTag("admin_nav_dashboard")
                        )

                        // 2. Topics
                        NavigationBarItem(
                            selected = currentDest is Screen.AdminManageTopics,
                            onClick = { viewModel.navigateTo(Screen.AdminManageTopics()) },
                            icon = {
                                Icon(
                                    imageVector = if (currentDest is Screen.AdminManageTopics) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                                    contentDescription = "Manage Topics"
                                )
                            },
                            label = { Text("Topics", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF818CF8),
                                selectedTextColor = Color(0xFF818CF8),
                                indicatorColor = Color(0xFF6366F1).copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.testTag("admin_nav_topics")
                        )

                        // 3. MCQs
                        NavigationBarItem(
                            selected = currentDest is Screen.AdminManageMcqs,
                            onClick = { viewModel.navigateTo(Screen.AdminManageMcqs()) },
                            icon = {
                                Icon(
                                    imageVector = if (currentDest is Screen.AdminManageMcqs) Icons.Filled.Quiz else Icons.Outlined.Quiz,
                                    contentDescription = "Manage MCQs"
                                )
                            },
                            label = { Text("MCQs", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF38BDF8),
                                selectedTextColor = Color(0xFF38BDF8),
                                indicatorColor = Color(0xFF0EA5E9).copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.testTag("admin_nav_mcqs")
                        )

                        // 4. Past Papers
                        NavigationBarItem(
                            selected = currentDest is Screen.AdminManagePastPapers,
                            onClick = { viewModel.navigateTo(Screen.AdminManagePastPapers()) },
                            icon = {
                                Icon(
                                    imageVector = if (currentDest is Screen.AdminManagePastPapers) Icons.Filled.HistoryEdu else Icons.Outlined.HistoryEdu,
                                    contentDescription = "Manage Past Papers"
                                )
                            },
                            label = { Text("Past Qs", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF34D399),
                                selectedTextColor = Color(0xFF34D399),
                                indicatorColor = Color(0xFF10B981).copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.testTag("admin_nav_past_papers")
                        )

                        // 5. Flashcards
                        NavigationBarItem(
                            selected = currentDest is Screen.AdminManageFlashcards,
                            onClick = { viewModel.navigateTo(Screen.AdminManageFlashcards()) },
                            icon = {
                                Icon(
                                    imageVector = if (currentDest is Screen.AdminManageFlashcards) Icons.Filled.Layers else Icons.Outlined.Layers,
                                    contentDescription = "Manage Flashcards"
                                )
                            },
                            label = { Text("Cards", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFFFBBF24),
                                selectedTextColor = Color(0xFFFBBF24),
                                indicatorColor = Color(0xFFF59E0B).copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.testTag("admin_nav_flashcards")
                        )
                    }
                } else {
                    // --- STUDENT NAVIGATION BAR ---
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
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        DemoBanner()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (isDarkTheme) {
                        drawRect(color = Color(0xFF0F172A))
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF4338CA).copy(alpha = 0.35f), Color.Transparent),
                                center = Offset(size.width, 0f),
                                radius = size.width * 0.9f
                            ),
                            radius = size.width * 0.9f,
                            center = Offset(size.width, 0f)
                        )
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
                        drawRect(color = Color(0xFFF8FAFC))
                    }
                }
                .weight(1f)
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
                    is Screen.FlashcardsDeck -> FlashcardsScreen(initialSubjectId = screen.subjectId, viewModel = viewModel)
                    is Screen.PastPapersArchive -> PastPapersScreen(initialYear = screen.initialYear, initialSubjectId = screen.initialSubjectId, viewModel = viewModel)
                    is Screen.BareActNavigator -> FlashcardsScreen(initialSubjectId = screen.subjectId, viewModel = viewModel)
                    is Screen.StudyPlanOverview -> HomeScreen(viewModel = viewModel)
                    is Screen.HecCurriculumDetail -> HomeScreen(viewModel = viewModel)
                    is Screen.RevisionQueue -> StatsScreen(viewModel = viewModel)
                    is Screen.Login -> LoginScreen(viewModel = viewModel)
                    is Screen.AccessRequest -> AccessRequestScreen(viewModel = viewModel)

                    // Admin Screens
                    is Screen.AdminDashboard -> if (AppConfig.ADMIN_UI_ENABLED) AdminDashboardScreen(viewModel = viewModel) else HomeScreen(viewModel = viewModel)
                    is Screen.AdminManageTopics -> if (AppConfig.ADMIN_UI_ENABLED) AdminManageTopicsScreen(viewModel = viewModel, initialSubjectId = screen.selectedSubjectId) else HomeScreen(viewModel = viewModel)
                    is Screen.AdminManageMcqs -> if (AppConfig.ADMIN_UI_ENABLED) AdminManageMcqsScreen(viewModel = viewModel, initialSubjectId = screen.selectedSubjectId, initialTopicId = screen.selectedTopicId) else HomeScreen(viewModel = viewModel)
                    is Screen.AdminManagePastPapers -> if (AppConfig.ADMIN_UI_ENABLED) AdminManagePastPapersScreen(viewModel = viewModel, initialYear = screen.selectedYear, initialSubjectId = screen.selectedSubjectId) else HomeScreen(viewModel = viewModel)
                    is Screen.AdminManageFlashcards -> if (AppConfig.ADMIN_UI_ENABLED) AdminManageFlashcardsScreen(viewModel = viewModel, initialSubjectId = screen.selectedSubjectId) else HomeScreen(viewModel = viewModel)
                    is Screen.AdminManageLectures -> if (AppConfig.ADMIN_UI_ENABLED) AdminManageLecturesScreen(viewModel = viewModel, initialSubjectId = screen.selectedSubjectId, initialTopicId = screen.selectedTopicId) else HomeScreen(viewModel = viewModel)
                    is Screen.AdminReportedIssues -> if (AppConfig.ADMIN_UI_ENABLED) AdminReportedIssuesScreen(viewModel = viewModel) else HomeScreen(viewModel = viewModel)
                }
            }
        }
        }
    }
}
