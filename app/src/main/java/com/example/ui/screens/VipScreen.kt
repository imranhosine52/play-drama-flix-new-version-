package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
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
import androidx.compose.material.icons.outlined.*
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
import com.example.data.model.GatewayItemDto
import com.example.data.model.InvoiceItemDto
import com.example.data.model.SubscriptionPlanDto
import com.example.ui.VipCrownVectorIcon
import com.example.ui.components.VipCheckoutDialog
import com.example.ui.components.VipSubmissionSuccessDialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.VipUiState

@Composable
fun VipScreen(
    uiState: VipUiState,
    onSelectPlan: (SubscriptionPlanDto) -> Unit,
    onSubmitPayment: (
        planId: Any,
        planName: String,
        amount: Double,
        gateway: String,
        senderNumber: String,
        trxId: String,
        notes: String?,
        onComplete: (Boolean, String?) -> Unit
    ) -> Unit,
    onRefreshStatus: () -> Unit,
    onResetSubmissionState: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCheckoutDialog by remember { mutableStateOf(false) }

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

    val plans = uiState.plans.ifEmpty {
        listOf(
            SubscriptionPlanDto(
                rawId = 1,
                name = "Monthly Pass (1 Month)",
                banglaName = "মাসিক প্যাকেজ",
                rawPrice = "99.00",
                durationDays = 30,
                isPopular = false
            ),
            SubscriptionPlanDto(
                rawId = 2,
                name = "Super Saver (3 Months)",
                banglaName = "৩ মাসের সেভার প্যাক",
                rawPrice = "249.00",
                durationDays = 90,
                isPopular = true,
                badgeText = "Most Popular"
            ),
            SubscriptionPlanDto(
                rawId = 3,
                name = "Annual Ultimate VIP (1 Year)",
                banglaName = "বাৎসরিক আনলিমিটেড প্যাক",
                rawPrice = "699.00",
                durationDays = 365,
                isPopular = false,
                badgeText = "Best Value • 40% OFF"
            )
        )
    }

    val selectedPlan = uiState.selectedPlan ?: plans.firstOrNull { it.isPopular } ?: plans.first()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 36.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                    text = "PlayDramaFlix VIP",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = if (onBack == null) 4.dp else 0.dp)
                )
            }

            IconButton(onClick = onRefreshStatus) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh VIP Status",
                    tint = TealAccent
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Active VIP Status Card (if user is currently VIP)
        if (uiState.isVip) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF2E2300), Color(0xFF1E1700), Color(0xFF0F172A))
                        )
                    )
                    .border(1.5.dp, GoldVip, RoundedCornerShape(20.dp))
                    .padding(18.dp)
                    .testTag("active_vip_status_banner")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(GoldVip),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = BackgroundDark,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "VIP ACTIVE",
                                    color = GoldVip,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = uiState.planName ?: "PlayDramaFlix All-Access Pass",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Days Left Chip
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(GoldVip.copy(alpha = 0.2f))
                                .border(1.dp, GoldVip, RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${uiState.daysRemaining} Days Left",
                                color = GoldVip,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider(color = BorderDark, thickness = 0.8.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Status: Unlimited HD & Ad-Free",
                            color = Color(0xFF00E676),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (!uiState.expiresAt.isNullOrBlank()) {
                            Text(
                                text = "Expires: ${uiState.expiresAt}",
                                color = TextMuted,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        } else {
            // VIP Hero Presentation Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF2E2200),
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
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Unlock all locked episodes, watch 100% ad-free in 1080p Full HD with ultra-fast direct streaming servers.",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // VIP Privileges / Features List
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "VIP Exclusive Privileges",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            val benefits = listOf(
                Pair(Icons.Default.Block, "100% Ad-Free Smooth Streaming"),
                Pair(Icons.Default.HighQuality, "1080p Full HD & 4K Ultra HD Streaming"),
                Pair(Icons.Default.LockOpen, "Unlock All Episodes of All Asian Dramas & Anime"),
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

        // Subscription Plans Options matching playdramaflix.com/pricing
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.isVip) "Extend or Change VIP Plan" else "Choose Your VIP Plan",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Live Prices",
                    color = TealAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            plans.forEach { plan ->
                val isSelected = selectedPlan.id == plan.id
                val badgeText = plan.badgeText ?: if (plan.isPopular) "Most Popular" else if (plan.durationDays >= 365) "Best Value • 40% OFF" else null

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) Color(0xFF261E08) else SurfaceVariantDark)
                        .border(
                            width = if (isSelected) 1.6.dp else 0.8.dp,
                            color = if (isSelected) GoldVip else BorderDark,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectPlan(plan) }
                        .padding(16.dp)
                        .testTag("plan_card_${plan.id}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { onSelectPlan(plan) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = GoldVip,
                                        unselectedColor = TextSecondary
                                    )
                                )
                                Column {
                                    Text(
                                        text = plan.name,
                                        color = if (isSelected) GoldVip else TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!plan.banglaName.isNullOrBlank()) {
                                        Text(
                                            text = plan.banglaName,
                                            color = TextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "৳ ${plan.priceFormatted}",
                                    color = if (isSelected) GoldVip else TextPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "${plan.durationDays} Days",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        if (!badgeText.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (badgeText.contains("40%")) Color(0xFF00E676).copy(alpha = 0.2f) else GoldVip.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = badgeText,
                                    color = if (badgeText.contains("40%")) Color(0xFF00E676) else GoldVip,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Supported Payment Methods Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Instant Mobile Payment Gateways:",
                color = TextSecondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Pair("bKash", Color(0xFFE2136E)),
                    Pair("Nagad", Color(0xFFF7941D)),
                    Pair("Rocket", Color(0xFF8C3494)),
                    Pair("Upay", Color(0xFF00A79D))
                ).forEach { (gwName, gwColor) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(gwColor.copy(alpha = 0.15f))
                            .border(0.8.dp, gwColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = gwName,
                            color = gwColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Continue to Checkout Button
        Button(
            onClick = { showCheckoutDialog = true },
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
                        text = "Pay ৳${selectedPlan.priceFormatted} & Activate VIP",
                        color = GoldButtonText,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Instant VIP activation via bKash, Nagad & Rocket manual TrxID verification.",
            color = TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        // Invoice History Section
        if (uiState.invoiceHistory.isNotEmpty()) {
            Spacer(modifier = Modifier.height(28.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Payment & Submission History",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                uiState.invoiceHistory.forEach { inv ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceVariantDark)
                            .border(0.8.dp, BorderDark, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = inv.planName,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "TrxID: ${inv.trxId} • ${inv.paymentMethod}",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = inv.displayDate,
                                    color = TextMuted,
                                    fontSize = 10.5.sp
                                )
                            }

                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = inv.displayAmount,
                                    color = GoldVip,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                val statusColor = when (inv.status) {
                                    "active", "approved", "completed", "success" -> Color(0xFF00E676)
                                    "rejected", "failed" -> Color(0xFFFF5252)
                                    else -> Color(0xFFFFB300)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(statusColor.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = inv.status.uppercase(),
                                        color = statusColor,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive VIP Checkout Dialog
    if (showCheckoutDialog) {
        VipCheckoutDialog(
            plan = selectedPlan,
            gateways = uiState.paymentGateways,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showCheckoutDialog = false },
            onSubmitPayment = { planId, planName, amount, gateway, senderNumber, trxId, notes ->
                onSubmitPayment(planId, planName, amount, gateway, senderNumber, trxId, notes) { success, msg ->
                    if (success) {
                        showCheckoutDialog = false
                    } else {
                        Toast.makeText(context, msg ?: "Submission failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    // Success Invoice Confirmation Dialog
    if (uiState.submissionSuccess && !uiState.lastSubmittedInvoiceId.isNullOrBlank()) {
        VipSubmissionSuccessDialog(
            invoiceId = uiState.lastSubmittedInvoiceId!!,
            planName = selectedPlan.name,
            message = uiState.submissionMessage,
            onDismiss = { onResetSubmissionState() }
        )
    }
}
