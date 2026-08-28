package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubscriptionPlanDto
import com.example.ui.VipCrownVectorIcon
import com.example.ui.theme.*

@Composable
fun VipScreen(
    plans: List<SubscriptionPlanDto>,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedPlanId by remember { mutableStateOf("plan_monthly") }

    val infiniteTransition = rememberInfiniteTransition(label = "vip_glow_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        // Header Row with optional Back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
            Text(
                text = "PlayDramaFlix VIP Membership",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = if (onBack == null) 4.dp else 0.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // VIP Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF2A2000),
                            Color(0xFF161922)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(GoldVip, TealAccent, GoldVip)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp, 50.dp)
                        .scale(pulseScale),
                    contentAlignment = Alignment.Center
                ) {
                    VipCrownVectorIcon(modifier = Modifier.fillMaxSize())
                }

                Text(
                    text = "Upgrade to VIP",
                    color = GoldVip,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Unlock all locked episodes, watch ad-free in crystal-clear 1080p Full HD with ultra-fast servers.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // VIP Feature List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "VIP Exclusive Privileges",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            val benefits = listOf(
                Pair(Icons.Default.Block, "100% Ad-Free Smooth Streaming"),
                Pair(Icons.Default.HighQuality, "1080p Full HD & 4K Ultra HD Quality"),
                Pair(Icons.Default.LockOpen, "Instant Unlock to All VIP Asian Dramas & Anime"),
                Pair(Icons.Default.Speed, "VIP Dedicated Ultra-Fast Direct Server Streams"),
                Pair(Icons.Default.Download, "Unlimited Offline Downloads")
            )

            benefits.forEach { (icon, desc) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceVariantDark)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(GoldVip.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = GoldVip,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = desc,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Subscription Plans Options
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Choose Your VIP Plan",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            val displayPlans = listOf(
                Triple("plan_monthly", "Monthly Pass (1 Month)", "৳ 99 / $0.99"),
                Triple("plan_quarterly", "Super Saver (3 Months)", "৳ 249 / $2.49"),
                Triple("plan_annual", "Annual Ultimate VIP (1 Year)", "৳ 699 / $6.99")
            )

            displayPlans.forEach { (id, name, price) ->
                val isSelected = selectedPlanId == id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) GoldVip.copy(alpha = 0.15f) else SurfaceVariantDark)
                        .border(
                            width = if (isSelected) 1.5.dp else 0.8.dp,
                            color = if (isSelected) GoldVip else BorderDark,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedPlanId = id }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("plan_item_$id"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedPlanId = id },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = GoldVip,
                                unselectedColor = TextSecondary
                            )
                        )
                        Column {
                            Text(
                                text = name,
                                color = if (isSelected) GoldVip else TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (id == "plan_annual") {
                                Text(
                                    text = "Best Value • 40% OFF",
                                    color = Color(0xFF00E676),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = price,
                        color = if (isSelected) GoldVip else TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Upgrade Button (bKash / Nagad / Card / Google Play)
        Button(
            onClick = {
                val paymentUrl = "https://playdramaflix.com/subscribe?plan=$selectedPlanId"
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(paymentUrl)).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "Redirecting to VIP payment gateway...", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(52.dp)
                .testTag("vip_subscribe_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(GoldVip, Color(0xFFFF9500))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = GoldButtonText,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Subscribe to VIP Now",
                        color = GoldButtonText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Supports bKash, Nagad, Rocket, Cards & Google Play In-App Billing",
            color = TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
