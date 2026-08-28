package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.data.model.ContentItemDto
import com.example.data.model.DramaApiComment
import com.example.data.model.EpisodeDto
import com.example.data.model.ServerDto
import com.example.ui.EqualizerWaveform
import com.example.ui.components.YouTubeCommentsBottomSheet
import com.example.ui.player.ShortsReelsPlayer
import com.example.ui.player.VideoPlayerContainer
import com.example.ui.theme.*
import com.example.ui.viewmodel.PlayerUiState

@Composable
fun PlayerScreen(
    uiState: PlayerUiState,
    onBack: () -> Unit,
    onSelectEpisode: (EpisodeDto) -> Unit,
    onSelectServer: (ServerDto) -> Unit,
    onToggleWatchlist: () -> Unit,
    onLikeToggle: () -> Unit,
    onProgressUpdate: (progressMs: Long, durationMs: Long) -> Unit,
    onNextEpisode: () -> Unit,
    onRefreshComments: () -> Unit,
    onPostComment: (commentText: String, parentId: String?) -> Unit,
    onToggleCommentLike: (commentId: String) -> Unit = {},
    onShareComment: (DramaApiComment) -> Unit = {},
    onUnlockVipEpisode: (EpisodeDto) -> Unit,
    onRecommendationClick: (ContentItemDto) -> Unit,
    onAiSummarize: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var isFullscreen by remember { mutableStateOf(false) }
    var showCommentsSheet by remember { mutableStateOf(false) }

    val content = uiState.content

    // Lock screen orientation to Landscape on Fullscreen, Portrait on normal
    DisposableEffect(isFullscreen) {
        activity?.let { act ->
            val window = act.window
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            if (isFullscreen) {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                insetsController.hide(WindowInsetsCompat.Type.systemBars())
                insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    BackHandler {
        if (isFullscreen) {
            isFullscreen = false
        } else {
            onBack()
        }
    }

    if (uiState.isLoading || content == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(BackgroundDark),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = TealAccent)
        }
        return
    }

    // Shorts / Reel Style UI if type is short / vertical video
    val isShortDrama = content.type.equals("short", ignoreCase = true) ||
            content.type.equals("reel", ignoreCase = true) ||
            content.categories.any { it.contains("short", ignoreCase = true) }

    if (isShortDrama && !isFullscreen) {
        ShortsReelsPlayer(
            content = content,
            episodes = uiState.episodes,
            initialEpisodeIndex = uiState.episodes.indexOfFirst { it.episodeNumber == uiState.currentEpisode?.episodeNumber }.coerceAtLeast(0),
            onClose = onBack,
            onToggleWatchlist = onToggleWatchlist,
            isInWatchlist = uiState.isInWatchlist,
            onProgressUpdate = onProgressUpdate,
            onEpisodeLocked = onUnlockVipEpisode,
            modifier = modifier
        )
        return
    }

    // Standard Landscape & Portrait Player Screen
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        if (isFullscreen) {
            // Pure Fullscreen Player
            uiState.currentEpisode?.let { currentEp ->
                VideoPlayerContainer(
                    content = content,
                    episode = currentEp,
                    servers = uiState.servers,
                    selectedServer = uiState.selectedServer,
                    isFullscreen = true,
                    onToggleFullscreen = { isFullscreen = false },
                    onSelectServer = onSelectServer,
                    onProgressUpdate = onProgressUpdate,
                    onNextEpisode = onNextEpisode,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // Portrait Screen Layout (Player on Top, Scrollable Details & Episode Grid Below)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // Top Navigation Bar when not playing in fullscreen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D0F14))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("player_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = content.title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = {
                        shareContent(context, content.title, content.slug)
                    }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 16:9 Video Player View
                uiState.currentEpisode?.let { currentEp ->
                    VideoPlayerContainer(
                        content = content,
                        episode = currentEp,
                        servers = uiState.servers,
                        selectedServer = uiState.selectedServer,
                        isFullscreen = false,
                        onToggleFullscreen = { isFullscreen = true },
                        onSelectServer = onSelectServer,
                        onProgressUpdate = onProgressUpdate,
                        onNextEpisode = onNextEpisode,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Scrollable Content & Episode Selector
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Drama Title, Badges & Metas
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = content.title,
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GoldVip)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = content.dubBadge.ifBlank { "Bangla Dubbed" },
                                        color = GoldButtonText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SurfaceVariantDark)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${content.releaseYear} • ${content.country}",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF282415))
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = null,
                                            tint = GoldVip,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = if (content.rating > 0) content.rating.toString() else "8.5",
                                            color = GoldVip,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                // Total Views Pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF131D2D))
                                        .border(0.8.dp, Color(0xFF1E2D44), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.Visibility,
                                            contentDescription = "Views",
                                            tint = Color(0xFF00E5FF),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = formatViewCount(if (uiState.viewsCount > 0) uiState.viewsCount else content.viewsCount),
                                            color = Color(0xFFE2E8F0),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Action Buttons Row: Like, Share, Comments, Watchlist, AI Recap
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF111827))
                                .border(0.8.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp))
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 👍 Like Pill
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { onLikeToggle() }
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                    .testTag("like_action_pill")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isLiked) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                                    contentDescription = "Like",
                                    tint = if (uiState.isLiked) Color(0xFF00E5FF) else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (uiState.likesCount > 0) "${uiState.likesCount}" else "Like",
                                    color = if (uiState.isLiked) Color(0xFF00E5FF) else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (uiState.isLiked) FontWeight.Bold else FontWeight.Normal
                                )
                            }

                            // 💬 Comment Pill
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { showCommentsSheet = true }
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                    .testTag("open_comments_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = "Comments",
                                    tint = if (uiState.comments.isNotEmpty()) TealAccent else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (uiState.comments.isNotEmpty()) "${uiState.comments.size}" else "Comment",
                                    color = if (uiState.comments.isNotEmpty()) TealAccent else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            // 🔗 Share Pill (Native OS share dialog: https://playdramaflix.com/{slug})
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable {
                                        shareContent(context, content.title, content.slug)
                                    }
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                    .testTag("share_action_pill")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Share",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Share",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            // 🔖 Watchlist Toggle
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { onToggleWatchlist() }
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                    .testTag("watchlist_action_pill")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isInWatchlist) Icons.Default.BookmarkAdded else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Watchlist",
                                    tint = if (uiState.isInWatchlist) GoldVip else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = if (uiState.isInWatchlist) "Saved" else "Save",
                                    color = if (uiState.isInWatchlist) GoldVip else TextSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            // 🤖 AI Gemini Insights Pill
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { onAiSummarize() }
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                    .testTag("ai_summarize_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Recap",
                                    tint = Color(0xFF818CF8),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Recap",
                                    color = Color(0xFF818CF8),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Multi-Server Selection Row
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Select Streaming Server:",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val currentServerName = uiState.selectedServer?.name
                                listOf(
                                    ServerDto("1", "Server 1 (Byse HD)", "https://byse.sx/e/${content.slug}", "embed", ""),
                                    ServerDto("2", "Server 2 (Fast Stream)", "", "mp4", ""),
                                    ServerDto("3", "Server 3 (VIP Direct)", "", "hls", ""),
                                    ServerDto("4", "Server 4 (Backup)", "", "mp4", "")
                                ).forEach { srv ->
                                    val isSelected = currentServerName == srv.name || (currentServerName == null && srv.name.startsWith("Server 1"))
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) TealAccent.copy(alpha = 0.2f) else SurfaceVariantDark)
                                                .border(
                                                    1.dp,
                                                    if (isSelected) TealAccent else BorderDark,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { onSelectServer(srv) }
                                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = srv.name,
                                                color = if (isSelected) TealAccent else TextPrimary,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Synopsis / Description
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Storyline & Synopsis",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = content.synopsis.ifBlank { "Exciting Asian drama series available in full HD Bengali & Hindi Dubbed audio." },
                                color = TextSecondary,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // Episode Grid / List
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Episodes (${uiState.episodes.size})",
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap to switch",
                                    color = TextMuted,
                                    fontSize = 11.5.sp
                                )
                            }

                            // Episode Selection Buttons
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(uiState.episodes) { index, ep ->
                                    val isCurrent = ep.episodeNumber == uiState.currentEpisode?.episodeNumber
                                    Box(
                                        modifier = Modifier
                                            .width(80.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isCurrent) TealAccent.copy(alpha = 0.25f)
                                                else if (ep.isLocked) Color(0xFF201B15)
                                                else SurfaceVariantDark
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isCurrent) TealAccent else if (ep.isLocked) GoldVip.copy(alpha = 0.6f) else BorderDark,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                if (ep.isLocked) {
                                                    onUnlockVipEpisode(ep)
                                                } else {
                                                    onSelectEpisode(ep)
                                                }
                                            }
                                            .padding(vertical = 10.dp, horizontal = 6.dp)
                                            .testTag("episode_btn_${ep.episodeNumber}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                if (isCurrent) {
                                                    EqualizerWaveform(modifier = Modifier.size(12.dp))
                                                }
                                                Text(
                                                    text = "EP ${ep.episodeNumber}",
                                                    color = if (isCurrent) TealAccent else if (ep.isLocked) GoldVip else TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            if (ep.isLocked) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Lock,
                                                        contentDescription = "VIP Lock",
                                                        tint = GoldVip,
                                                        modifier = Modifier.size(10.dp)
                                                    )
                                                    Text(
                                                        text = "VIP",
                                                        color = GoldVip,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = ep.duration,
                                                    color = TextMuted,
                                                    fontSize = 9.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Recommended / You May Also Like
                    if (uiState.recommendations.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "You May Also Like",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(uiState.recommendations) { recDrama ->
                                    com.example.ui.DramaPosterCardHorizontal(
                                        drama = recDrama,
                                        onClick = { onRecommendationClick(recDrama) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // YouTube-style BottomSheet for Public Live Comments
        if (showCommentsSheet) {
            YouTubeCommentsBottomSheet(
                comments = uiState.comments,
                totalCommentsCount = uiState.comments.size,
                isLoading = uiState.isCommentsLoading,
                isPosting = uiState.isPostingComment,
                contentTitle = content?.title ?: "Asian Drama",
                contentSlug = content?.slug ?: "drama",
                contentPosterUrl = content?.posterUrl,
                onDismiss = { showCommentsSheet = false },
                onRefresh = onRefreshComments,
                onPostComment = onPostComment,
                onToggleCommentLike = onToggleCommentLike,
                onShareComment = onShareComment
            )
        }
    }
}

private fun shareContent(context: Context, title: String, slug: String) {
    val cleanSlug = slug.ifBlank { "drama" }
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(
            Intent.EXTRA_TEXT,
            "Watch '$title' in Bangla & Hindi Dubbed HD on PlayDramaFlix!\nhttps://playdramaflix.com/$cleanSlug"
        )
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Drama with friends"))
}

private fun formatViewCount(views: Long): String {
    return when {
        views >= 1_000_000 -> String.format(java.util.Locale.US, "%.1fM", views / 1_000_000.0)
        views >= 1_000 -> String.format(java.util.Locale.US, "%.1fK", views / 1_000.0)
        else -> views.toString()
    }
}
