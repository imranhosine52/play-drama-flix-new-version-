package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.PlayDramaFlixRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class BottomNavTab(val label: String) {
    HOME("Home"),
    SEARCH("Search"),
    VIP("VIP"),
    WATCHLIST("Watchlist"),
    PROFILE("Profile")
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val categories: List<String> = listOf("Home", "Shorts", "Drama", "Anime", "Movie", "Variety", "Kids", "Doc"),
    val spotlightDramas: List<ContentItemDto> = emptyList(),
    val banglaDubbed: List<ContentItemDto> = emptyList(),
    val hindiDubbed: List<ContentItemDto> = emptyList(),
    val trendingDramas: List<ContentItemDto> = emptyList(),
    val popularDramas: List<ContentItemDto> = emptyList(),
    val koreanDramas: List<ContentItemDto> = emptyList(),
    val chineseDramas: List<ContentItemDto> = emptyList(),
    val animeContent: List<ContentItemDto> = emptyList(),
    val shortsContent: List<ContentItemDto> = emptyList(),
    val vipPlans: List<SubscriptionPlanDto> = emptyList()
)

data class PlayerUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val content: ContentItemDto? = null,
    val episodes: List<EpisodeDto> = emptyList(),
    val currentEpisode: EpisodeDto? = null,
    val servers: List<ServerDto> = emptyList(),
    val selectedServer: ServerDto? = null,
    val isInWatchlist: Boolean = false,
    val isLiked: Boolean = false,
    val likesCount: Int = 0,
    val viewsCount: Long = 0L,
    val comments: List<DramaApiComment> = emptyList(),
    val isCommentsLoading: Boolean = false,
    val isPostingComment: Boolean = false,
    val recommendations: List<ContentItemDto> = emptyList()
)

data class SearchUiState(
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val selectedFilterTag: String? = null,
    val searchResults: List<ContentItemDto> = emptyList(),
    val allDramas: List<ContentItemDto> = emptyList()
)

data class WatchlistUiState(
    val savedDramas: List<ContentItemDto> = emptyList(),
    val isLoading: Boolean = false
)

data class UpdateUiState(
    val showDialog: Boolean = false,
    val updateInfo: AppVersionCheckResponse? = null
)

class DramaFlixViewModel(
    private val repository: PlayDramaFlixRepository
) : ViewModel() {

    private val _homeUiState = MutableStateFlow(HomeUiState(isLoading = true))
    val homeUiState: StateFlow<HomeUiState> = _homeUiState.asStateFlow()

    private val _playerUiState = MutableStateFlow(PlayerUiState())
    val playerUiState: StateFlow<PlayerUiState> = _playerUiState.asStateFlow()

    private val _searchUiState = MutableStateFlow(SearchUiState())
    val searchUiState: StateFlow<SearchUiState> = _searchUiState.asStateFlow()

    private val _watchlistUiState = MutableStateFlow(WatchlistUiState())
    val watchlistUiState: StateFlow<WatchlistUiState> = _watchlistUiState.asStateFlow()

    private val _updateUiState = MutableStateFlow(UpdateUiState())
    val updateUiState: StateFlow<UpdateUiState> = _updateUiState.asStateFlow()

    init {
        loadHomeContent()
        observeWatchlist()
        checkAppVersion()
    }

    fun loadHomeContent() {
        viewModelScope.launch {
            _homeUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val contentsResult = repository.getContents()
            val plansResult = repository.getSubscriptionPlans()

            val contents = contentsResult.getOrDefault(repository.getFallbackContents())
            val plans = plansResult.getOrNull()?.plans ?: repository.getFallbackSubscriptionPlans().plans

            val bangla = contents.filter {
                it.language.contains("Bangla", ignoreCase = true) ||
                        it.dubBadge.contains("Bangla", ignoreCase = true) ||
                        it.title.contains("Bangla", ignoreCase = true)
            }
            val hindi = contents.filter {
                it.language.contains("Hindi", ignoreCase = true) ||
                        it.dubBadge.contains("Hindi", ignoreCase = true) ||
                        it.title.contains("Hindi", ignoreCase = true)
            }
            val shorts = contents.filter {
                it.type.equals("shorts", ignoreCase = true) ||
                        it.type.equals("short", ignoreCase = true) ||
                        it.categories.any { cat -> cat.contains("short", ignoreCase = true) }
            }
            val anime = contents.filter {
                it.type.equals("anime", ignoreCase = true) ||
                        it.categories.any { cat -> cat.contains("anime", ignoreCase = true) }
            }
            val korean = contents.filter {
                it.country.contains("Korea", ignoreCase = true) ||
                        it.categories.any { cat -> cat.contains("k-drama", ignoreCase = true) || cat.contains("korean", ignoreCase = true) }
            }
            val chinese = contents.filter {
                it.country.contains("China", ignoreCase = true) ||
                        it.categories.any { cat -> cat.contains("c-drama", ignoreCase = true) || cat.contains("chinese", ignoreCase = true) }
            }
            val spotlight = contents.filter { it.isFeatured || it.isHot }.ifEmpty { contents.take(5) }
            val trending = contents.filter { it.isHot || it.viewsCount > 1000 }.ifEmpty { contents }

            _homeUiState.update {
                it.copy(
                    isLoading = false,
                    spotlightDramas = spotlight,
                    banglaDubbed = bangla,
                    hindiDubbed = hindi,
                    trendingDramas = trending,
                    popularDramas = contents,
                    koreanDramas = korean,
                    chineseDramas = chinese,
                    animeContent = anime,
                    shortsContent = shorts,
                    vipPlans = plans
                )
            }

            _searchUiState.update {
                it.copy(
                    allDramas = contents,
                    searchResults = contents
                )
            }
        }
    }

    private fun observeWatchlist() {
        viewModelScope.launch {
            repository.watchlistFlow.collect { entities ->
                val allDramas = _homeUiState.value.popularDramas.ifEmpty { repository.getFallbackContents() }
                val savedList = entities.mapNotNull { entity ->
                    allDramas.find { it.slug == entity.id } ?: ContentItemDto(
                        rawId = entity.id,
                        title = entity.title,
                        slug = entity.id,
                        posterUrl = entity.posterUrl,
                        customDubBadge = entity.dubBadge,
                        rawRating = entity.rating.toString(),
                        rawCategories = entity.category,
                        rawTotalEpisodes = entity.totalEpisodes
                    )
                }
                _watchlistUiState.update { it.copy(savedDramas = savedList) }
            }
        }
    }

    fun loadDramaDetails(slug: String) {
        viewModelScope.launch {
            _playerUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val fallbackContent = _homeUiState.value.popularDramas.find { it.slug == slug }
            val detailsResult = repository.getWatchDetails(slug, fallbackContent)

            if (detailsResult.isSuccess) {
                val detail = detailsResult.getOrNull()
                val contentItem = detail?.content ?: fallbackContent
                val eps = detail?.episodes ?: emptyList()
                val srvs = detail?.servers ?: emptyList()
                val initialEp = eps.firstOrNull()
                val initialSrv = srvs.firstOrNull()

                // Check watchlist and stats
                val stats = contentItem?.let { repository.getOrCreateDramaStats(it.slug, 120, 1500) }

                _playerUiState.update {
                    it.copy(
                        isLoading = false,
                        content = contentItem,
                        episodes = eps,
                        currentEpisode = initialEp,
                        servers = srvs,
                        selectedServer = initialSrv,
                        likesCount = stats?.likesCount ?: 120,
                        isLiked = stats?.isLiked ?: false,
                        viewsCount = stats?.viewsCount ?: 1500L,
                        recommendations = _homeUiState.value.trendingDramas.filter { rec -> rec.slug != slug }.take(8)
                    )
                }

                // Record view
                contentItem?.let {
                    repository.recordOrganicView(it.slug, it.viewsCount)
                }

                refreshComments()
            } else {
                _playerUiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Could not load drama details"
                    )
                }
            }
        }
    }

    fun selectEpisode(episode: EpisodeDto) {
        _playerUiState.update { it.copy(currentEpisode = episode) }
    }

    fun selectServer(server: ServerDto) {
        _playerUiState.update { it.copy(selectedServer = server) }
    }

    fun playNextEpisode() {
        val currentState = _playerUiState.value
        val currentIndex = currentState.episodes.indexOfFirst { it.episodeNumber == currentState.currentEpisode?.episodeNumber }
        if (currentIndex in 0 until currentState.episodes.size - 1) {
            val nextEp = currentState.episodes[currentIndex + 1]
            selectEpisode(nextEp)
        }
    }

    fun updateWatchProgress(progressMs: Long, durationMs: Long) {
        val content = _playerUiState.value.content ?: return
        val episode = _playerUiState.value.currentEpisode ?: return
        viewModelScope.launch {
            repository.saveWatchProgress(content, episode, progressMs, durationMs)
        }
    }

    fun toggleWatchlist() {
        val content = _playerUiState.value.content ?: return
        val currentlySaved = _playerUiState.value.isInWatchlist
        viewModelScope.launch {
            repository.toggleWatchlist(content, currentlySaved)
            _playerUiState.update { it.copy(isInWatchlist = !currentlySaved) }
        }
    }

    fun toggleLikeDrama() {
        val content = _playerUiState.value.content ?: return
        viewModelScope.launch {
            val updated = repository.toggleOrganicLike(content.slug, _playerUiState.value.likesCount)
            _playerUiState.update {
                it.copy(
                    isLiked = updated.isLiked,
                    likesCount = updated.likesCount
                )
            }
        }
    }

    fun refreshComments() {
        val content = _playerUiState.value.content ?: return
        viewModelScope.launch {
            _playerUiState.update { it.copy(isCommentsLoading = true) }
            val commentsResult = repository.fetchCommentsList(content.id, _playerUiState.value.currentEpisode?.episodeId)
            val list = commentsResult.getOrDefault(emptyList())
            _playerUiState.update {
                it.copy(
                    isCommentsLoading = false,
                    comments = list
                )
            }
        }
    }

    fun postComment(commentText: String, parentId: String? = null) {
        val content = _playerUiState.value.content ?: return
        val currentComments = _playerUiState.value.comments
        viewModelScope.launch {
            _playerUiState.update { it.copy(isPostingComment = true) }
            val result = repository.postNewComment(
                contentId = content.id,
                episodeId = _playerUiState.value.currentEpisode?.episodeId,
                parentId = parentId,
                commentText = commentText
            )
            val newComment = result.getOrNull()
            if (newComment != null) {
                if (parentId == null) {
                    // Added root comment
                    _playerUiState.update {
                        it.copy(
                            isPostingComment = false,
                            comments = listOf(newComment) + it.comments
                        )
                    }
                } else {
                    // Added threaded reply to a parent comment
                    val updatedList = currentComments.map { rootComment ->
                        if (rootComment.id == parentId) {
                            val updatedReplies = rootComment.repliesList + newComment
                            rootComment.copy(
                                replies = updatedReplies,
                                rawRepliesCount = updatedReplies.size
                            )
                        } else {
                            rootComment
                        }
                    }
                    _playerUiState.update {
                        it.copy(
                            isPostingComment = false,
                            comments = updatedList
                        )
                    }
                }
            } else {
                _playerUiState.update { it.copy(isPostingComment = false) }
            }
        }
    }

    fun toggleCommentLike(commentId: String) {
        val currentComments = _playerUiState.value.comments
        // Optimistically toggle like in state (either root comment or nested reply)
        val updatedComments = currentComments.map { root ->
            if (root.id == commentId) {
                val newLiked = !root.isLiked
                val newCount = if (newLiked) root.likesCount + 1 else maxOf(0, root.likesCount - 1)
                root.copy(isLikedVal = newLiked, rawLikesCount = newCount)
            } else {
                val updatedReplies = root.repliesList.map { reply ->
                    if (reply.id == commentId) {
                        val newLiked = !reply.isLiked
                        val newCount = if (newLiked) reply.likesCount + 1 else maxOf(0, reply.likesCount - 1)
                        reply.copy(isLikedVal = newLiked, rawLikesCount = newCount)
                    } else {
                        reply
                    }
                }
                root.copy(replies = updatedReplies)
            }
        }
        _playerUiState.update { it.copy(comments = updatedComments) }

        viewModelScope.launch {
            repository.toggleCommentLike(commentId)
        }
    }

    fun recordCommentShare(commentId: String) {
        viewModelScope.launch {
            repository.recordCommentShare(commentId)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchUiState.update {
            val filtered = if (query.isBlank()) {
                it.allDramas
            } else {
                it.allDramas.filter { drama ->
                    drama.title.contains(query, ignoreCase = true) ||
                            drama.categories.any { cat -> cat.contains(query, ignoreCase = true) } ||
                            drama.dubBadge.contains(query, ignoreCase = true) ||
                            drama.country.contains(query, ignoreCase = true)
                }
            }
            it.copy(searchQuery = query, searchResults = filtered)
        }
    }

    fun selectSearchTag(tag: String) {
        _searchUiState.update {
            val isSame = it.selectedFilterTag == tag
            val newTag = if (isSame) null else tag
            val filtered = if (newTag == null) {
                it.allDramas
            } else {
                it.allDramas.filter { drama ->
                    drama.categories.any { cat -> cat.contains(tag, ignoreCase = true) } ||
                            drama.dubBadge.contains(tag, ignoreCase = true) ||
                            drama.title.contains(tag, ignoreCase = true) ||
                            drama.type.contains(tag, ignoreCase = true)
                }
            }
            it.copy(selectedFilterTag = newTag, searchResults = filtered)
        }
    }

    fun checkAppVersion() {
        viewModelScope.launch {
            val versionResult = repository.checkAppVersion()
            if (versionResult.isSuccess) {
                val info = versionResult.getOrNull()
                if (info?.updateAvailable == true) {
                    _updateUiState.update {
                        it.copy(showDialog = true, updateInfo = info)
                    }
                }
            }
        }
    }

    fun dismissUpdateDialog() {
        _updateUiState.update { it.copy(showDialog = false) }
    }
}

class DramaFlixViewModelFactory(
    private val repository: PlayDramaFlixRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DramaFlixViewModel::class.java)) {
            return DramaFlixViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
