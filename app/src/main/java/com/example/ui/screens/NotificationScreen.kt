package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class AppNotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val timeAgo: String,
    val isUnread: Boolean = false,
    val type: String = "drama"
)

@Composable
fun NotificationScreen(
    onBack: () -> Unit,
    onDramaClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val sampleNotifications = listOf(
        AppNotificationItem(
            id = "1",
            title = "New Episode Released! 🎬",
            message = "Episode 12 of 'True Beauty (বাংলা ডাবিং)' is now live with full HD streaming!",
            timeAgo = "10 mins ago",
            isUnread = true
        ),
        AppNotificationItem(
            id = "2",
            title = "New Trending Korean Drama Added",
            message = "Watch 'Queen of Tears' in Bengali Dubbed now on PlayDramaFlix.",
            timeAgo = "2 hours ago",
            isUnread = true
        ),
        AppNotificationItem(
            id = "3",
            title = "App Performance Update v1.2.0",
            message = "Superfast video playback with ExoPlayer 3 and zero buffer streaming enabled.",
            timeAgo = "1 day ago",
            isUnread = false
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Notifications",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sampleNotifications) { notif ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (notif.isUnread) SurfaceVariantDark else SurfaceDark)
                        .border(
                            width = 0.8.dp,
                            color = if (notif.isUnread) TealAccent.copy(alpha = 0.5f) else BorderDark,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onDramaClick("true-beauty") }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (notif.isUnread) TealAccent.copy(alpha = 0.2f) else SurfaceVariantDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (notif.type == "drama") Icons.Default.Movie else Icons.Default.Notifications,
                            contentDescription = null,
                            tint = if (notif.isUnread) TealAccent else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = notif.title,
                                color = TextPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = notif.timeAgo,
                                color = TextMuted,
                                fontSize = 10.5.sp
                            )
                        }
                        Text(
                            text = notif.message,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
