package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppVersionCheckResponse
import com.example.ui.theme.*
import com.example.util.InAppUpdateManager
import com.example.util.UpdateDownloadState

@Composable
fun AppUpdateDialog(
    versionInfo: AppVersionCheckResponse,
    currentVersion: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isForceUpdate = versionInfo.forceUpdate
    val downloadState by InAppUpdateManager.downloadState.collectAsStateWithLifecycle()

    // Disable Back button if it is a force update or downloading
    val isDownloading = downloadState is UpdateDownloadState.Downloading
    BackHandler(enabled = isForceUpdate || isDownloading) {
        // Prevent accidental dismissal while downloading
    }

    // Animation for Rocket Icon Breathing / Pulse
    val infiniteTransition = rememberInfiniteTransition(label = "update_pulse_transition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rocket_pulse"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Dialog(
        onDismissRequest = {
            if (!isForceUpdate && !isDownloading) {
                onDismiss()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isForceUpdate && !isDownloading,
            dismissOnClickOutside = !isForceUpdate && !isDownloading,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.82f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Glassmorphism Container Card
            Card(
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = if (isForceUpdate) SectionRed else GoldVip,
                        spotColor = if (isForceUpdate) SectionRed else TealAccent
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.verticalGradient(
                            colors = if (isForceUpdate) {
                                listOf(
                                    SectionRed.copy(alpha = 0.9f),
                                    GoldVip.copy(alpha = 0.6f),
                                    SectionRed.copy(alpha = 0.3f)
                                )
                            } else {
                                listOf(
                                    GoldVip.copy(alpha = 0.9f),
                                    TealAccent.copy(alpha = 0.7f),
                                    BorderDark.copy(alpha = 0.4f)
                                )
                            }
                        ),
                        shape = RoundedCornerShape(28.dp)
                    ),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceDark.copy(alpha = 0.96f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Header / Dismiss for optional update
                    if (!isForceUpdate && !isDownloading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceVariantDark)
                                    .testTag("update_dialog_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close update prompt",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Floating Glowing Icon Badge
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .scale(pulseScale),
                        contentAlignment = Alignment.Center
                    ) {
                        // Ambient Radial Glow
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = if (isForceUpdate) {
                                            listOf(
                                                SectionRed.copy(alpha = 0.45f * glowAlpha),
                                                GoldVip.copy(alpha = 0.25f * glowAlpha),
                                                Color.Transparent
                                            )
                                        } else {
                                            listOf(
                                                GoldVip.copy(alpha = 0.5f * glowAlpha),
                                                TealAccent.copy(alpha = 0.3f * glowAlpha),
                                                Color.Transparent
                                            )
                                        }
                                    )
                                )
                        )

                        // Icon Center Surface
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = if (isForceUpdate) {
                                            listOf(Color(0xFF8B0000), SectionRed)
                                        } else {
                                            listOf(Color(0xFF2A1E00), SurfaceVariantDark)
                                        }
                                    )
                                )
                                .border(
                                    width = 1.8.dp,
                                    color = if (isForceUpdate) SectionRed else GoldVip,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isForceUpdate) Icons.Default.SystemUpdate else Icons.Default.RocketLaunch,
                                contentDescription = "Update Icon",
                                tint = if (isForceUpdate) Color.White else GoldVip,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Mandatory / Recommended Badge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isForceUpdate) SectionRed.copy(alpha = 0.2f) else TealAccent.copy(alpha = 0.18f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isForceUpdate) SectionRed.copy(alpha = 0.7f) else TealAccent.copy(alpha = 0.6f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isForceUpdate) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = SectionRed,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = if (isForceUpdate) "CRITICAL FORCE UPDATE REQUIRED" else "NEW VERSION AVAILABLE",
                                color = if (isForceUpdate) SectionRed else TealAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Title
                    Text(
                        text = versionInfo.displayTitle,
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        lineHeight = 26.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Version Compare Pill Box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceVariantDark.copy(alpha = 0.7f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Current",
                                    fontSize = 10.sp,
                                    color = TextMuted,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "v$currentVersion",
                                    fontSize = 13.sp,
                                    color = TextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Text(
                                text = "➜",
                                color = GoldVip,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Latest",
                                    fontSize = 10.sp,
                                    color = TextMuted,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "v${versionInfo.latestVersion}",
                                    fontSize = 13.sp,
                                    color = GoldVip,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Update Message
                    Text(
                        text = versionInfo.displayMessage,
                        color = TextSecondary,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // Changelog if provided
                    if (!versionInfo.changelog.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceDark.copy(alpha = 0.8f))
                                .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "What's New:",
                                color = GoldVip,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            versionInfo.changelog.forEach { logItem ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(text = "•", color = TealAccent, fontSize = 13.sp)
                                    Text(
                                        text = logItem,
                                        color = TextSecondary,
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }

                    // DOWNLOAD PROGRESS BAR / ACTIONS
                    Spacer(modifier = Modifier.height(20.dp))

                    when (val state = downloadState) {
                        is UpdateDownloadState.Downloading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SurfaceVariantDark)
                                    .border(1.dp, TealAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Downloading APK...",
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${state.progressPercent}%",
                                        color = TealAccent,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { state.progressPercent / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = TealAccent,
                                    trackColor = Color.Black.copy(alpha = 0.4f)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = String.format("%.1f MB / %.1f MB", state.downloadedMb, state.totalMb),
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = "Auto-installing when done",
                                        color = TealAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        is UpdateDownloadState.ReadyToInstall -> {
                            Button(
                                onClick = {
                                    InAppUpdateManager.installApk(context, state.apkFile)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("update_dialog_install_now_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealAccent)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.InstallMobile,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "Install Update Now",
                                        color = Color.Black,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        is UpdateDownloadState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SectionRed.copy(alpha = 0.15f))
                                    .border(1.dp, SectionRed.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "In-app download failed: ${state.message}",
                                    color = SectionRed,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = {
                                        InAppUpdateManager.startInAppDownload(
                                            context,
                                            versionInfo.targetDownloadUrl,
                                            versionInfo.latestVersion
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SectionRed),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Retry Download", color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }

                        is UpdateDownloadState.Idle -> {
                            // "Update Now (Auto-Download & Install)" Action Button
                            Button(
                                onClick = {
                                    val url = versionInfo.targetDownloadUrl
                                    if (url.endsWith(".apk", ignoreCase = true) || url.contains("apk", ignoreCase = true)) {
                                        // In-app seamless auto-download & install
                                        InAppUpdateManager.startInAppDownload(
                                            context,
                                            url,
                                            versionInfo.latestVersion
                                        )
                                    } else {
                                        // Open external link
                                        openUpdateLink(context, url)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("update_dialog_update_now_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = if (isForceUpdate) {
                                                    listOf(SectionRed, Color(0xFFFF5E3A))
                                                } else {
                                                    listOf(GoldVip, Color(0xFFFF9500))
                                                }
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Download,
                                            contentDescription = null,
                                            tint = if (isForceUpdate) Color.White else GoldButtonText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Auto-Download & Install",
                                            color = if (isForceUpdate) Color.White else GoldButtonText,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Direct Browser fallback button
                    if (!isDownloading) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                openUpdateLink(context, versionInfo.targetDownloadUrl)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInBrowser,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Open Link in Browser",
                                    color = TextSecondary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Optional Dismiss Button for non-forced update
                    if (!isForceUpdate && !isDownloading) {
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .testTag("update_dialog_later_button")
                        ) {
                            Text(
                                text = "Later / Maybe Next Time",
                                color = TextMuted,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else if (isForceUpdate) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Streaming is disabled until app update is completed.",
                            color = TextMuted,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

private fun openUpdateLink(context: Context, url: String) {
    try {
        val parsedUri = Uri.parse(url)
        val intent = Intent(Intent.ACTION_VIEW, parsedUri).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(
            context,
            "Could not open update link directly: ${e.message}",
            Toast.LENGTH_LONG
        ).show()
    }
}
