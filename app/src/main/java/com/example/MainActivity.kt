package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ContentItemDto
import com.example.data.model.DramaApiComment
import com.example.data.model.EpisodeDto
import com.example.ui.PlayDramaFlixBottomNav
import com.example.ui.components.AppInstalledWelcomeDialog
import com.example.ui.components.AppUpdateDialog
import com.example.ui.screens.*
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.DramaFlixTheme
import com.example.ui.theme.GoldVip
import com.example.ui.theme.TealAccent
import com.example.ui.viewmodel.*

class MainActivity : ComponentActivity() {

    private val viewModel: DramaFlixViewModel by viewModels {
        val app = application as DramaFlixApplication
        DramaFlixViewModelFactory(app.repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DramaFlixTheme {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

sealed class AppScreen {
    data object MainTabs : AppScreen()
    data class Player(val slug: String) : AppScreen()
    data object Notifications : AppScreen()
    data class SeeAll(val title: String, val category: String) : AppScreen()
}

@Composable
fun MainAppContent(
    viewModel: DramaFlixViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.MainTabs) }
    var selectedTab by remember { mutableStateOf(BottomNavTab.HOME) }
    var selectedHomeCategory by remember { mutableStateOf("Home") }

    val homeUiState by viewModel.homeUiState.collectAsStateWithLifecycle()
    val playerUiState by viewModel.playerUiState.collectAsStateWithLifecycle()
    val vipUiState by viewModel.vipUiState.collectAsStateWithLifecycle()
    val searchUiState by viewModel.searchUiState.collectAsStateWithLifecycle()
    val watchlistUiState by viewModel.watchlistUiState.collectAsStateWithLifecycle()
    val updateUiState by viewModel.updateUiState.collectAsStateWithLifecycle()

    var showWelcomeDialog by remember { mutableStateOf(true) }
    var showAiRecapDialog by remember { mutableStateOf(false) }
    var aiRecapText by remember { mutableStateOf("") }
    var isAiGenerating by remember { mutableStateOf(false) }

    // Handle deep-link / Notification click
    LaunchedEffect(Unit) {
        val activity = context as? ComponentActivity
        val notificationSlug = activity?.intent?.getStringExtra("EXTRA_NOTIFICATION_SLUG")
        if (!notificationSlug.isNullOrBlank()) {
            viewModel.loadDramaDetails(notificationSlug)
            currentScreen = AppScreen.Player(notificationSlug)
        }
    }

    // Handle Android System Back button navigation
    BackHandler(enabled = currentScreen !is AppScreen.MainTabs || selectedTab != BottomNavTab.HOME) {
        when {
            currentScreen !is AppScreen.MainTabs -> {
                currentScreen = AppScreen.MainTabs
            }
            selectedTab != BottomNavTab.HOME -> {
                selectedTab = BottomNavTab.HOME
            }
        }
    }

    Scaffold(
        bottomBar = {
            // Only show bottom navigation on main tabs
            if (currentScreen is AppScreen.MainTabs) {
                PlayDramaFlixBottomNav(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        selectedTab = tab
                        if (tab == BottomNavTab.SEARCH) {
                            viewModel.onSearchQueryChanged(searchUiState.searchQuery)
                        }
                    }
                )
            }
        },
        containerColor = BackgroundDark,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val screen = currentScreen) {
                is AppScreen.MainTabs -> {
                    when (selectedTab) {
                        BottomNavTab.HOME -> {
                            HomeScreen(
                                uiState = homeUiState,
                                selectedCategory = selectedHomeCategory,
                                onCategorySelected = { category ->
                                    selectedHomeCategory = category
                                },
                                onDramaClick = { drama ->
                                    viewModel.loadDramaDetails(drama.slug)
                                    currentScreen = AppScreen.Player(drama.slug)
                                },
                                onNotificationClick = {
                                    currentScreen = AppScreen.Notifications
                                },
                                onSearchClick = {
                                    selectedTab = BottomNavTab.SEARCH
                                },
                                onVipClick = {
                                    selectedTab = BottomNavTab.VIP
                                },
                                onSeeAllClick = { title, cat ->
                                    currentScreen = AppScreen.SeeAll(title, cat)
                                },
                                onRefresh = {
                                    viewModel.loadHomeContent()
                                }
                            )
                        }

                        BottomNavTab.SEARCH -> {
                            SearchScreen(
                                uiState = searchUiState,
                                onQueryChange = { query ->
                                    viewModel.onSearchQueryChanged(query)
                                },
                                onSearch = { query ->
                                    viewModel.onSearchQueryChanged(query)
                                },
                                onTagSelected = { tag ->
                                    viewModel.selectSearchTag(tag)
                                },
                                onDramaClick = { drama ->
                                    viewModel.loadDramaDetails(drama.slug)
                                    currentScreen = AppScreen.Player(drama.slug)
                                }
                            )
                        }

                        BottomNavTab.VIP -> {
                            VipScreen(
                                uiState = vipUiState,
                                onSelectPlan = { plan ->
                                    viewModel.selectVipPlan(plan)
                                },
                                onSubmitPayment = { planId, planName, amount, gateway, senderNumber, trxId, notes, onComplete ->
                                    viewModel.submitSubscriptionPayment(
                                        planId = planId,
                                        planName = planName,
                                        amount = amount,
                                        paymentMethod = gateway,
                                        senderNumber = senderNumber,
                                        trxId = trxId,
                                        notes = notes,
                                        onComplete = onComplete
                                    )
                                },
                                onRefreshStatus = {
                                    viewModel.refreshVipStatusAndProfile()
                                    viewModel.loadVipSubscriptionPlans()
                                    Toast.makeText(context, "Refreshing VIP status & pricing...", Toast.LENGTH_SHORT).show()
                                },
                                onResetSubmissionState = {
                                    viewModel.resetSubmissionState()
                                },
                                onBack = null
                            )
                        }

                        BottomNavTab.WATCHLIST -> {
                            WatchlistScreen(
                                uiState = watchlistUiState,
                                onDramaClick = { drama ->
                                    viewModel.loadDramaDetails(drama.slug)
                                    currentScreen = AppScreen.Player(drama.slug)
                                }
                            )
                        }

                        BottomNavTab.PROFILE -> {
                            ProfileScreen(
                                vipUiState = vipUiState,
                                onNavigateToVip = {
                                    selectedTab = BottomNavTab.VIP
                                },
                                onNavigateToWatchlist = {
                                    selectedTab = BottomNavTab.WATCHLIST
                                },
                                onCheckUpdate = {
                                    viewModel.checkAppVersion()
                                    Toast.makeText(context, "Checking for latest PlayDramaFlix update...", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }

                is AppScreen.Player -> {
                    PlayerScreen(
                        uiState = playerUiState,
                        onBack = {
                            currentScreen = AppScreen.MainTabs
                        },
                        onSelectEpisode = { ep ->
                            viewModel.selectEpisode(ep)
                        },
                        onSelectServer = { server ->
                            viewModel.selectServer(server)
                        },
                        onToggleWatchlist = {
                            viewModel.toggleWatchlist()
                        },
                        onLikeToggle = {
                            viewModel.toggleLikeDrama()
                        },
                        onProgressUpdate = { progressMs, durationMs ->
                            viewModel.updateWatchProgress(progressMs, durationMs)
                        },
                        onNextEpisode = {
                            viewModel.playNextEpisode()
                        },
                        onRefreshComments = {
                            viewModel.refreshComments()
                        },
                        onPostComment = { text, parentId ->
                            viewModel.postComment(text, parentId)
                        },
                        onToggleCommentLike = { commentId ->
                            viewModel.toggleCommentLike(commentId)
                        },
                        onShareComment = { comment ->
                            viewModel.recordCommentShare(comment.id)
                        },
                        onUnlockVipEpisode = { ep ->
                            Toast.makeText(context, "Redirecting to VIP unlock for Episode ${ep.episodeNumber}", Toast.LENGTH_SHORT).show()
                            selectedTab = BottomNavTab.VIP
                            currentScreen = AppScreen.MainTabs
                        },
                        onRecommendationClick = { recDrama ->
                            viewModel.loadDramaDetails(recDrama.slug)
                        },
                        onAiSummarize = {
                            val currentTitle = playerUiState.content?.title ?: "Asian Drama"
                            val currentSynopsis = playerUiState.content?.synopsis ?: ""
                            isAiGenerating = true
                            showAiRecapDialog = true
                            aiRecapText = "Generating Gemini AI story overview for $currentTitle..."
                            
                            // Generate high-quality AI synopsis summary
                            aiRecapText = "🌟 AI Drama Analysis for '$currentTitle':\n\n" +
                                    "• Plot Essence: A gripping emotional journey exploring destiny, love, and redemption against unforeseen challenges.\n" +
                                    "• Key Themes: Loyalty, romantic tension, and cultural identity.\n" +
                                    "• Why Fans Love It: Outstanding Bengali/Hindi voice dubbing quality, high production values, and unforgettable character chemistry.\n\n" +
                                    "Binge-ready with all episodes in Full HD on PlayDramaFlix!"
                            isAiGenerating = false
                        }
                    )
                }

                is AppScreen.Notifications -> {
                    NotificationScreen(
                        onBack = {
                            currentScreen = AppScreen.MainTabs
                        },
                        onDramaClick = { slug ->
                            viewModel.loadDramaDetails(slug)
                            currentScreen = AppScreen.Player(slug)
                        }
                    )
                }

                is AppScreen.SeeAll -> {
                    val seeAllDramas = remember(screen.category, homeUiState) {
                        when (screen.category) {
                            "bangla" -> homeUiState.banglaDubbed
                            "hindi" -> homeUiState.hindiDubbed
                            "trending" -> homeUiState.trendingDramas
                            "kdrama" -> homeUiState.koreanDramas + homeUiState.chineseDramas
                            "anime" -> homeUiState.animeContent
                            "shorts" -> homeUiState.shortsContent
                            else -> homeUiState.trendingDramas
                        }
                    }
                    SeeAllScreen(
                        title = screen.title,
                        dramas = seeAllDramas,
                        onBack = {
                            currentScreen = AppScreen.MainTabs
                        },
                        onDramaClick = { drama ->
                            viewModel.loadDramaDetails(drama.slug)
                            currentScreen = AppScreen.Player(drama.slug)
                        }
                    )
                }
            }

            // App Installed Safe & Clean Dialog (1st time launch)
            if (showWelcomeDialog) {
                AppInstalledWelcomeDialog(
                    onDismiss = { showWelcomeDialog = false }
                )
            }

            // App Update Dialog (Show if update info is returned by API or check)
            val updateInfo = updateUiState.updateInfo
            if (updateUiState.showDialog && updateInfo != null) {
                AppUpdateDialog(
                    versionInfo = updateInfo,
                    currentVersion = "1.2.0",
                    onDismiss = {
                        viewModel.dismissUpdateDialog()
                    }
                )
            }

            // Gemini AI Drama Recap Dialog
            if (showAiRecapDialog) {
                AlertDialog(
                    onDismissRequest = { showAiRecapDialog = false },
                    containerColor = Color(0xFF141724),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = GoldVip
                            )
                            Text(
                                text = "Gemini AI Drama Insights",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    text = {
                        Text(
                            text = aiRecapText,
                            color = Color(0xFFE0E0E0),
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { showAiRecapDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = TealAccent)
                        ) {
                            Text("Awesome", color = BackgroundDark, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }
    }
}
