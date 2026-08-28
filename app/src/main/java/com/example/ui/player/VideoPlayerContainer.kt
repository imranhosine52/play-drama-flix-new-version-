package com.example.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.data.model.ContentItemDto
import com.example.data.model.EpisodeDto
import com.example.data.model.ServerDto

@Composable
fun VideoPlayerContainer(
    content: ContentItemDto,
    episode: EpisodeDto,
    servers: List<ServerDto>,
    selectedServer: ServerDto?,
    isFullscreen: Boolean = false,
    onToggleFullscreen: () -> Unit = {},
    onSelectServer: (ServerDto) -> Unit,
    onProgressUpdate: (progressMs: Long, durationMs: Long) -> Unit,
    onNextEpisode: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Generate distinct server choices if servers are missing or duplicates
    val displayServers = remember(servers, episode, content) {
        if (servers.isNotEmpty() && servers.map { it.name }.distinct().size > 1) {
            servers
        } else {
            listOf(
                ServerDto(
                    rawId = "srv_1_${episode.episodeId}",
                    serverName = "Server 1 (Byse.sx)",
                    rawUrl = episode.embedUrl ?: "https://byse.sx/e/${content.slug}_ep_${episode.episodeNumber}",
                    embedUrl = episode.embedUrl ?: "https://byse.sx/e/${content.slug}_ep_${episode.episodeNumber}",
                    serverType = "embed",
                    rawEpisodeId = episode.episodeId
                ),
                ServerDto(
                    rawId = "srv_2_${episode.episodeId}",
                    serverName = "Server 2 (Fast HD)",
                    rawUrl = episode.videoUrl ?: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    serverType = "mp4",
                    rawEpisodeId = episode.episodeId
                ),
                ServerDto(
                    rawId = "srv_3_${episode.episodeId}",
                    serverName = "Server 3 (VIP Direct)",
                    rawUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                    serverType = "hls",
                    rawEpisodeId = episode.episodeId
                ),
                ServerDto(
                    rawId = "srv_4_${episode.episodeId}",
                    serverName = "Server 4 (Multi Quality)",
                    rawUrl = episode.videoUrl ?: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    serverType = "mp4",
                    rawEpisodeId = episode.episodeId
                )
            )
        }
    }

    val activeServer = selectedServer ?: displayServers.firstOrNull()
    
    // Resolve dynamic media URL for current episode and selected server
    val mediaUrl = when {
        activeServer?.type == "embed" -> {
            episode.embedUrl?.takeIf { it.isNotBlank() }
                ?: activeServer.url.takeIf { it.isNotBlank() }
                ?: "https://byse.sx/e/${content.slug}_ep_${episode.episodeNumber}"
        }
        activeServer?.type == "hls" -> {
            activeServer.url.takeIf { it.isNotBlank() }
                ?: "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        }
        else -> {
            episode.videoUrl?.takeIf { it.isNotBlank() }
                ?: activeServer?.url?.takeIf { it.isNotBlank() }
                ?: episode.embedUrl?.takeIf { it.isNotBlank() }
                ?: "https://byse.sx/e/${content.slug}_ep_${episode.episodeNumber}"
        }
    }
    
    val isEmbed = activeServer?.type == "embed" || mediaUrl.contains("byse") || mediaUrl.contains("embed") || mediaUrl.contains("/e/") || (!mediaUrl.endsWith(".mp4") && !mediaUrl.endsWith(".m3u8"))

    Box(
        modifier = if (isFullscreen) {
            modifier
                .fillMaxSize()
                .background(Color.Black)
        } else {
            modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        }
    ) {
        if (isEmbed) {
            WebEmbedPlayer(
                embedUrl = mediaUrl,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            ExoPlayerView(
                videoUrl = mediaUrl,
                title = content.title,
                episodeTitle = episode.epTitle,
                isFullscreen = isFullscreen,
                onToggleFullscreen = onToggleFullscreen,
                onProgressUpdate = onProgressUpdate,
                onNextEpisode = onNextEpisode,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
