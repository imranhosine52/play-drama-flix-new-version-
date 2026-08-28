package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.DramaApiComment
import kotlinx.coroutines.launch

// High-Contrast Luxury Dark Palette matching TikTok / YouTube Shorts style
private val SheetDarkBackground = Color(0xFF080C14)
private val CardDarkBackground = Color(0xFF162032)
private val InputDarkBackground = Color(0xFF0F172A)
private val BorderStrokeDark = Color(0xFF1E293B)
private val TextWhitePrimary = Color(0xFFFFFFFF)
private val TextSlateSecondary = Color(0xFF94A3B8)
private val TextSlateMuted = Color(0xFF64748B)
private val AccentGold = Color(0xFFFACC15)
private val AccentRedHeart = Color(0xFFEF4444)
private val AccentTeal = Color(0xFF00E5FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeCommentsBottomSheet(
    comments: List<DramaApiComment>,
    totalCommentsCount: Int?,
    isLoading: Boolean,
    isPosting: Boolean,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    onPostComment: (commentText: String, parentId: String?) -> Unit,
    onToggleCommentLike: (commentId: String) -> Unit = {},
    onShareComment: (comment: DramaApiComment) -> Unit = {},
    contentTitle: String = "PlayDramaFlix Drama",
    contentSlug: String = "drama",
    contentPosterUrl: String? = null,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Navigation State between Panel A (Main Comments) and Panel B (Dedicated Reply Thread)
    var selectedParentCommentId by remember { mutableStateOf<String?>(null) }
    val activeParentComment = remember(selectedParentCommentId, comments) {
        comments.firstOrNull { it.id == selectedParentCommentId }
    }

    // Intercept hardware / gesture back button when inside Panel B
    BackHandler(enabled = activeParentComment != null) {
        selectedParentCommentId = null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SheetDarkBackground,
        contentColor = TextWhitePrimary,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = TextSlateSecondary.copy(alpha = 0.35f),
                width = 40.dp,
                height = 4.dp
            )
        },
        modifier = modifier.testTag("comments_bottom_sheet")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .navigationBarsPadding()
                .imePadding()
        ) {
            AnimatedContent(
                targetState = activeParentComment,
                transitionSpec = {
                    if (targetState != null) {
                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> -width / 2 } + fadeOut()
                        )
                    } else {
                        (slideInHorizontally { width -> -width / 2 } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> width } + fadeOut()
                        )
                    }
                },
                label = "CommentPanelsTransition"
            ) { parentComment ->
                if (parentComment == null) {
                    // ================= PANEL A: ROOT COMMENTS LIST =================
                    MainCommentsPanel(
                        comments = comments,
                        totalCommentsCount = totalCommentsCount,
                        isLoading = isLoading,
                        isPosting = isPosting,
                        contentTitle = contentTitle,
                        contentPosterUrl = contentPosterUrl,
                        onRefresh = onRefresh,
                        onClose = {
                            coroutineScope.launch {
                                sheetState.hide()
                                onDismiss()
                            }
                        },
                        onOpenReplies = { targetComment ->
                            selectedParentCommentId = targetComment.id
                        },
                        onToggleLike = onToggleCommentLike,
                        onShare = { comment ->
                            shareCommentLink(context, comment, contentTitle, contentSlug)
                            onShareComment(comment)
                        },
                        onPostComment = { text ->
                            onPostComment(text, null)
                        }
                    )
                } else {
                    // ================= PANEL B: DEDICATED REPLY THREAD =================
                    ReplyThreadPanel(
                        parentComment = parentComment,
                        contentTitle = contentTitle,
                        contentPosterUrl = contentPosterUrl,
                        isPosting = isPosting,
                        onBack = { selectedParentCommentId = null },
                        onClose = {
                            coroutineScope.launch {
                                sheetState.hide()
                                onDismiss()
                            }
                        },
                        onToggleLike = onToggleCommentLike,
                        onShare = { comment ->
                            shareCommentLink(context, comment, contentTitle, contentSlug)
                            onShareComment(comment)
                        },
                        onPostReply = { replyText ->
                            onPostComment(replyText, parentComment.id)
                        }
                    )
                }
            }
        }
    }
}

// =================================================================================
// 📱 PANEL A: MAIN COMMENTS SCREEN
// =================================================================================
@Composable
private fun MainCommentsPanel(
    comments: List<DramaApiComment>,
    totalCommentsCount: Int?,
    isLoading: Boolean,
    isPosting: Boolean,
    contentTitle: String,
    contentPosterUrl: String?,
    onRefresh: () -> Unit,
    onClose: () -> Unit,
    onOpenReplies: (DramaApiComment) -> Unit,
    onToggleLike: (commentId: String) -> Unit,
    onShare: (DramaApiComment) -> Unit,
    onPostComment: (String) -> Unit
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var commentInput by remember { mutableStateOf("") }
    val effectiveCount = totalCommentsCount ?: comments.size

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Comments",
                    color = TextWhitePrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                // Badge Count
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentTeal.copy(alpha = 0.15f))
                        .border(0.8.dp, AccentTeal.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = effectiveCount.toString(),
                        color = AccentTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(36.dp).testTag("refresh_comments_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = TextSlateSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(36.dp).testTag("close_comments_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextSlateSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.6f), thickness = 0.8.dp)

        // Scrollable List Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (isLoading && comments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = AccentTeal,
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            } else if (comments.isEmpty()) {
                // Empty State
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = TextSlateSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No comments yet",
                        color = TextWhitePrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Be the first to share your thoughts on '$contentTitle'!",
                        color = TextSlateSecondary,
                        fontSize = 13.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(items = comments, key = { it.id }) { comment ->
                        CommentCard(
                            comment = comment,
                            onToggleLike = { onToggleLike(comment.id) },
                            onOpenReplies = { onOpenReplies(comment) },
                            onShare = { onShare(comment) }
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.6f), thickness = 0.8.dp)

        // Bottom Input Bar
        CommentInputBar(
            inputText = commentInput,
            onInputChange = { commentInput = it },
            placeholder = "Add a public comment...",
            isPosting = isPosting,
            onSend = {
                if (commentInput.isNotBlank() && !isPosting) {
                    val textToSend = commentInput.trim()
                    commentInput = ""
                    onPostComment(textToSend)
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    coroutineScope.launch {
                        listState.animateScrollToItem(0)
                    }
                }
            }
        )
    }
}

// =================================================================================
// 💬 PANEL B: DEDICATED REPLY THREAD SCREEN
// =================================================================================
@Composable
private fun ReplyThreadPanel(
    parentComment: DramaApiComment,
    contentTitle: String,
    contentPosterUrl: String?,
    isPosting: Boolean,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onToggleLike: (commentId: String) -> Unit,
    onShare: (DramaApiComment) -> Unit,
    onPostReply: (String) -> Unit
) {
    val replyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var replyInput by remember { mutableStateOf("") }
    val replies = parentComment.repliesList

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar: Back Button, Title, Close Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(36.dp).testTag("reply_panel_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextWhitePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "Replies",
                    color = TextWhitePrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentGold.copy(alpha = 0.15f))
                        .border(0.8.dp, AccentGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = replies.size.toString(),
                        color = AccentGold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier.size(36.dp).testTag("reply_panel_close_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = TextSlateSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.6f), thickness = 0.8.dp)

        // Pinned Parent Comment Header with Mini Content Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardDarkBackground.copy(alpha = 0.65f))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Mini Drama Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                if (!contentPosterUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = contentPosterUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(24.dp, 32.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .border(0.5.dp, BorderStrokeDark, RoundedCornerShape(4.dp))
                    )
                }
                Text(
                    text = contentTitle,
                    color = AccentGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // The Pinned Parent Comment Item
            CommentCard(
                comment = parentComment,
                isPinned = true,
                onToggleLike = { onToggleLike(parentComment.id) },
                onOpenReplies = {},
                onShare = { onShare(parentComment) }
            )
        }

        // Section Title: "Replies" Divider
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(SheetDarkBackground)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(AccentTeal)
            )
            Text(
                text = if (replies.isNotEmpty()) "${replies.size} Thread Replies" else "Thread Replies",
                color = TextSlateSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.4f), thickness = 0.6.dp)

        // Scrollable Replies List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (replies.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = TextSlateSecondary.copy(alpha = 0.45f),
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No replies yet",
                        color = TextWhitePrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Be the first to reply to @${parentComment.displayName}!",
                        color = TextSlateSecondary,
                        fontSize = 12.5.sp
                    )
                }
            } else {
                LazyColumn(
                    state = replyListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = replies, key = { it.id }) { reply ->
                        CommentCard(
                            comment = reply,
                            isReply = true,
                            onToggleLike = { onToggleLike(reply.id) },
                            onOpenReplies = {},
                            onShare = { onShare(reply) }
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = BorderStrokeDark.copy(alpha = 0.6f), thickness = 0.8.dp)

        // Bottom Reply Input Bar
        CommentInputBar(
            inputText = replyInput,
            onInputChange = { replyInput = it },
            placeholder = "Reply to @${parentComment.displayName}...",
            isPosting = isPosting,
            onSend = {
                if (replyInput.isNotBlank() && !isPosting) {
                    val textToSend = replyInput.trim()
                    replyInput = ""
                    onPostReply(textToSend)
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    coroutineScope.launch {
                        if (replies.isNotEmpty()) {
                            replyListState.animateScrollToItem(replies.size)
                        }
                    }
                }
            }
        )
    }
}

// =================================================================================
// 🎨 SINGLE COMMENT CARD WITH 3 DISTRIBUTED ACTIONS (LIKE / REPLY / SHARE)
// =================================================================================
@Composable
private fun CommentCard(
    comment: DramaApiComment,
    isPinned: Boolean = false,
    isReply: Boolean = false,
    onToggleLike: () -> Unit,
    onOpenReplies: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val avatarBg = remember(comment.displayName) {
        val hues = listOf(
            Brush.linearGradient(listOf(Color(0xFF00ACC1), Color(0xFF00838F))),
            Brush.linearGradient(listOf(Color(0xFFE91E63), Color(0xFFC2185B))),
            Brush.linearGradient(listOf(Color(0xFF8E24AA), Color(0xFF6A1B9A))),
            Brush.linearGradient(listOf(Color(0xFFFF8F00), Color(0xFFEF6C00))),
            Brush.linearGradient(listOf(Color(0xFF43A047), Color(0xFF2E7D32))),
            Brush.linearGradient(listOf(Color(0xFF3949AB), Color(0xFF283593)))
        )
        hues[Math.abs(comment.displayName.hashCode()) % hues.size]
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isPinned) CardDarkBackground else CardDarkBackground.copy(alpha = 0.5f))
            .border(
                width = if (isPinned) 1.2.dp else 0.8.dp,
                color = if (isPinned) AccentGold.copy(alpha = 0.4f) else BorderStrokeDark.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
            .testTag("comment_card_${comment.id}"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Avatar
        if (!comment.avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = comment.avatarUrl,
                contentDescription = "${comment.displayName} avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(if (isReply) 32.dp else 38.dp)
                    .clip(CircleShape)
                    .border(0.8.dp, BorderStrokeDark, CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(if (isReply) 32.dp else 38.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = comment.displayName.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isReply) 13.sp else 15.sp
                )
            }
        }

        // Comment Body
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // User name, verified / pin badge, and date
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = comment.displayName,
                    color = TextWhitePrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (isPinned) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(AccentGold.copy(alpha = 0.2f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "PINNED",
                            color = AccentGold,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "•",
                    color = TextSlateMuted,
                    fontSize = 10.sp
                )

                Text(
                    text = comment.displayDate,
                    color = TextSlateSecondary,
                    fontSize = 11.sp
                )
            }

            // Comment text
            Text(
                text = comment.commentText,
                color = TextWhitePrimary.copy(alpha = 0.95f),
                fontSize = 13.sp,
                lineHeight = 18.5.sp
            )

            // ACTION BAR: Left Like | Middle Reply | Right Share (Distributed across width)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Like Action (Left)
                val isLiked = comment.isLiked
                val likeCount = comment.likesCount
                val heartScale by animateFloatAsState(
                    targetValue = if (isLiked) 1.25f else 1.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "heartScale"
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleLike() }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .testTag("like_btn_${comment.id}")
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) AccentRedHeart else TextSlateSecondary,
                        modifier = Modifier
                            .size(15.dp)
                            .scale(heartScale)
                    )
                    Text(
                        text = if (likeCount > 0) likeCount.toString() else "Like",
                        color = if (isLiked) AccentRedHeart else TextSlateSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = if (isLiked) FontWeight.Bold else FontWeight.Medium
                    )
                }

                // 2. Reply Action (Middle)
                val replyCount = comment.repliesCount
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenReplies() }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .testTag("reply_btn_${comment.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Reply",
                        tint = TextSlateSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (replyCount > 0) "$replyCount Replies" else "Reply",
                        color = TextSlateSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // 3. Share Action (Right)
                val shareCount = comment.sharesCount
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onShare() }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                        .testTag("share_btn_${comment.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Reply,
                        contentDescription = "Share",
                        tint = TextSlateSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (shareCount > 0) shareCount.toString() else "Share",
                        color = TextSlateSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Expandable "View replies" pill for root comments with replies
            if (!isReply && !isPinned && comment.repliesCount > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AccentTeal.copy(alpha = 0.08f))
                        .clickable { onOpenReplies() }
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(1.5.dp)
                            .background(AccentTeal)
                    )
                    Text(
                        text = "View ${comment.repliesCount} ${if (comment.repliesCount == 1) "reply" else "replies"}",
                        color = AccentTeal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// =================================================================================
// ⌨️ BOTTOM COMMENT / REPLY INPUT BAR
// =================================================================================
@Composable
private fun CommentInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    placeholder: String,
    isPosting: Boolean,
    onSend: () -> Unit
) {
    Surface(
        color = InputDarkBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // User Avatar Indicator
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(AccentTeal, AccentGold)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "U",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            // Input TextField
            TextField(
                value = inputText,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = placeholder,
                        color = TextSlateMuted,
                        fontSize = 13.sp
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .border(0.8.dp, BorderStrokeDark, RoundedCornerShape(24.dp))
                    .testTag("comments_input_field"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = SheetDarkBackground,
                    unfocusedContainerColor = SheetDarkBackground,
                    focusedTextColor = TextWhitePrimary,
                    unfocusedTextColor = TextWhitePrimary,
                    cursorColor = AccentTeal,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = false,
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() })
            )

            // Send Button
            val canSend = inputText.isNotBlank() && !isPosting
            IconButton(
                onClick = onSend,
                enabled = canSend,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (canSend) AccentTeal else Color.White.copy(alpha = 0.08f)
                    )
                    .testTag("send_comment_button")
            ) {
                if (isPosting) {
                    CircularProgressIndicator(
                        color = Color.Black,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (canSend) Color.Black else TextSlateMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

// =================================================================================
// 🔗 SHARE COMMENT DEEP-LINK HELPER
// =================================================================================
private fun shareCommentLink(
    context: Context,
    comment: DramaApiComment,
    contentTitle: String,
    contentSlug: String
) {
    val cleanSlug = contentSlug.ifBlank { "drama" }
    val shareUrl = "https://playdramaflix.com/$cleanSlug?comment_id=${comment.id}&ref=share"
    val shareText = "\"${comment.commentText}\" — ${comment.displayName}\n\nJoin the discussion on PlayDramaFlix:\n$shareUrl"

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Comment on $contentTitle")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Comment via"))
}
