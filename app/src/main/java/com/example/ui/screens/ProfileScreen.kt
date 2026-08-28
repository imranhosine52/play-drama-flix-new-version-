package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.VipCrownVectorIcon
import com.example.ui.theme.*
import com.example.ui.viewmodel.VipUiState

@Composable
fun ProfileScreen(
    vipUiState: VipUiState,
    onNavigateToVip: () -> Unit,
    onNavigateToWatchlist: () -> Unit,
    onCheckUpdate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile = vipUiState.userProfile
    val isVip = vipUiState.isVip || profile?.isVip == true
    val userName = profile?.displayName?.ifBlank { "PlayDramaFlix Fan" } ?: "PlayDramaFlix Fan"
    val userEmail = profile?.email ?: "support@playdramaflix.com"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "My Profile & Settings",
            color = TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Avatar Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceDark)
                .border(1.dp, BorderDark, RoundedCornerShape(20.dp))
                .padding(16.dp)
                .testTag("profile_avatar_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                if (isVip) listOf(GoldVip, Color(0xFFFF9500))
                                else listOf(TealAccent, Color(0xFF00796B))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.take(2).uppercase(),
                        color = BackgroundDark,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = userName,
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isVip) GoldVip.copy(alpha = 0.25f) else SurfaceVariantDark)
                                .border(
                                    width = 0.8.dp,
                                    color = if (isVip) GoldVip else BorderDark,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isVip) "VIP PRO" else "FREE TIER",
                                color = if (isVip) GoldVip else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = if (isVip) "VIP Active • ${vipUiState.daysRemaining} days remaining" else userEmail,
                        color = if (isVip) Color(0xFF00E676) else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (isVip) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // VIP Upgrade / Management Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.horizontalGradient(
                        if (isVip) listOf(Color(0xFF2A2000), Color(0xFF1E1700))
                        else listOf(Color(0xFF251C00), Color(0xFF161922))
                    )
                )
                .border(1.2.dp, GoldVip.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                .clickable { onNavigateToVip() }
                .padding(16.dp)
                .testTag("profile_vip_banner")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.size(36.dp, 26.dp)) {
                        VipCrownVectorIcon(modifier = Modifier.fillMaxSize())
                    }
                    Column {
                        Text(
                            text = if (isVip) "Manage VIP Subscription" else "Upgrade to VIP Membership",
                            color = GoldVip,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isVip) "Plan: ${vipUiState.planName ?: "All-Access"} • Tap to extend" else "100% Ad-free, 1080p Full HD & all episodes",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.5.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = GoldVip
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Settings & Options List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Preferences & Support",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            // Watchlist
            ProfileOptionRow(
                icon = Icons.Outlined.BookmarkBorder,
                title = "My Watchlist",
                subtitle = "Saved dramas & watch later",
                onClick = onNavigateToWatchlist
            )

            // Check Update
            ProfileOptionRow(
                icon = Icons.Default.SystemUpdate,
                title = "Check for Updates",
                subtitle = "Latest v1.2.0 is active",
                onClick = onCheckUpdate
            )

            // Telegram / Community Channel
            ProfileOptionRow(
                icon = Icons.Filled.Send,
                title = "Join Telegram Drama Community",
                subtitle = "Request dramas, report issues & get latest episode alerts",
                onClick = {
                    openExternalLink(context, "https://t.me/playdramaflix")
                }
            )

            // Website
            ProfileOptionRow(
                icon = Icons.Default.Language,
                title = "Official Website",
                subtitle = "https://playdramaflix.com",
                onClick = {
                    openExternalLink(context, "https://playdramaflix.com")
                }
            )

            // Privacy Policy
            ProfileOptionRow(
                icon = Icons.Default.Policy,
                title = "Privacy Policy & Terms",
                subtitle = "Safe and compliant streaming",
                onClick = {
                    openExternalLink(context, "https://playdramaflix.com/privacy-policy")
                }
            )
        }
    }
}

@Composable
private fun ProfileOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceDark)
            .border(0.8.dp, BorderDark, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SurfaceVariantDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TealAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun openExternalLink(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open link: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
