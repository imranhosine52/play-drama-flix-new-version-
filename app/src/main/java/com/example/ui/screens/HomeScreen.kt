package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.ContentItemDto
import com.example.ui.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.HomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onDramaClick: (ContentItemDto) -> Unit,
    onNotificationClick: () -> Unit,
    onSearchClick: () -> Unit,
    onVipClick: () -> Unit,
    onSeeAllClick: (title: String, category: String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pullRefreshState = rememberPullToRefreshState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
    ) {
        // Sticky Top Navigation Bar
        TopNavigationBar(
            categories = uiState.categories,
            selectedCategory = selectedCategory,
            notificationCount = 2,
            onCategorySelected = onCategorySelected,
            onNotificationClick = onNotificationClick,
            onSearchClick = onSearchClick,
            onVipClick = onVipClick
        )

        // Pull to refresh container
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = onRefresh,
            state = pullRefreshState,
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                uiState.isLoading && uiState.spotlightDramas.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TealAccent)
                    }
                }

                uiState.errorMessage != null && uiState.spotlightDramas.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(containerColor = TealAccent)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = BackgroundDark)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry", color = BackgroundDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                selectedCategory != "Home" && selectedCategory != "All" -> {
                    // Category Grid View (Shorts, Anime, Drama, Movie, etc.)
                    val filteredDramas = remember(uiState, selectedCategory) {
                        when (selectedCategory.lowercase()) {
                            "shorts" -> uiState.shortsContent
                            "anime" -> uiState.animeContent
                            "drama" -> uiState.koreanDramas + uiState.chineseDramas
                            "movie" -> uiState.popularDramas.filter { it.type.equals("movie", ignoreCase = true) }
                            "bengali", "bangla" -> uiState.banglaDubbed
                            "hindi" -> uiState.hindiDubbed
                            else -> uiState.trendingDramas.filter { drama ->
                                drama.categories.any { it.contains(selectedCategory, ignoreCase = true) } ||
                                        drama.type.contains(selectedCategory, ignoreCase = true)
                            }.ifEmpty { uiState.trendingDramas }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredDramas) { drama ->
                            DramaGridCard(
                                drama = drama,
                                onClick = { onDramaClick(drama) }
                            )
                        }
                    }
                }

                else -> {
                    // Standard Home Layout with Spotlight Banner + Sections
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 1. Hot Spotlight Hero Carousel
                        item {
                            HotSpotlightHeroCard(
                                spotlightDramas = uiState.spotlightDramas,
                                onWatchClick = onDramaClick,
                                onDetailsClick = onDramaClick,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }

                        // 2. Bangla Dubbed Hits
                        if (uiState.banglaDubbed.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "বাংলা ডাবিং ড্রামা (Bangla Dubbed)",
                                    onSeeAllClick = { onSeeAllClick("বাংলা ডাবিং ড্রামা", "bangla") }
                                )
                                HorizontalDramaRow(
                                    dramas = uiState.banglaDubbed,
                                    onDramaClick = onDramaClick
                                )
                            }
                        }

                        // 3. Trending Now
                        if (uiState.trendingDramas.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Trending Now 🔥",
                                    onSeeAllClick = { onSeeAllClick("Trending Now", "trending") }
                                )
                                HorizontalDramaRow(
                                    dramas = uiState.trendingDramas,
                                    onDramaClick = onDramaClick
                                )
                            }
                        }

                        // 4. Hindi Dubbed Series
                        if (uiState.hindiDubbed.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Hindi Dubbed Asian Dramas",
                                    onSeeAllClick = { onSeeAllClick("Hindi Dubbed Dramas", "hindi") }
                                )
                                HorizontalDramaRow(
                                    dramas = uiState.hindiDubbed,
                                    onDramaClick = onDramaClick
                                )
                            }
                        }

                        // 5. Popular K-Dramas & C-Dramas
                        if (uiState.koreanDramas.isNotEmpty() || uiState.chineseDramas.isNotEmpty()) {
                            val asianDramas = (uiState.koreanDramas + uiState.chineseDramas).distinctBy { it.id }
                            item {
                                SectionHeader(
                                    title = "Popular K-Drama & C-Drama",
                                    onSeeAllClick = { onSeeAllClick("Popular Asian Dramas", "kdrama") }
                                )
                                HorizontalDramaRow(
                                    dramas = asianDramas,
                                    onDramaClick = onDramaClick
                                )
                            }
                        }

                        // 6. Anime Collection
                        if (uiState.animeContent.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Anime Series & Movies",
                                    onSeeAllClick = { onSeeAllClick("Anime Series", "anime") }
                                )
                                HorizontalDramaRow(
                                    dramas = uiState.animeContent,
                                    onDramaClick = onDramaClick
                                )
                            }
                        }

                        // 7. Shorts & Mini Series
                        if (uiState.shortsContent.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Shorts & Mini Dramas ⚡",
                                    onSeeAllClick = { onSeeAllClick("Shorts & Mini Dramas", "shorts") }
                                )
                                HorizontalDramaRow(
                                    dramas = uiState.shortsContent,
                                    onDramaClick = onDramaClick
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DramaGridCard(
    drama: ContentItemDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val episodesLabel = when {
        drama.type.equals("movie", ignoreCase = true) -> "Movie"
        drama.totalEpisodes > 0 -> "${drama.totalEpisodes} Eps"
        else -> "1 Ep"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("grid_item_${drama.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(10.dp))
                .background(CardBackgroundDark)
                .border(
                    width = 0.8.dp,
                    color = BorderDark,
                    shape = RoundedCornerShape(10.dp)
                )
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(drama.posterUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = drama.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
            LanguageDubBadge(
                dubText = drama.dubBadge.ifBlank { drama.language },
                cornerRadius = 10.dp,
                modifier = Modifier.align(Alignment.TopEnd)
            )
            Text(
                text = episodesLabel,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 5.dp, bottom = 5.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = drama.title,
            color = Color(0xFFDCE0E8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 1.dp)
        )
    }
}
