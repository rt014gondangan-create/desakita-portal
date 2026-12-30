package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.ADMIN_EMAIL
import com.example.data.firebase.AnnouncementItem
import com.example.data.firebase.ComplaintItem
import com.example.data.firebase.FirestoreVillageRepository
import com.example.data.firebase.GalleryItem
import com.example.data.firebase.LapakItem
import com.example.data.firebase.LetterRequestItem
import com.example.data.firebase.NewsArticleItem
import com.example.data.firebase.OfficialItem
import com.example.data.firebase.RW_CHAIR_NAME
import com.example.data.firebase.RW_FULL_ADDRESS
import com.example.data.firebase.RW_TITLE
import com.example.data.firebase.RtCashEntryItem
import com.example.data.firebase.RtUnitItem
import com.example.data.firebase.RwProfileItem
import com.example.data.local.LocalReadingPrefs
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NewsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val featuredArticle: NewsArticleItem? = null,
    val articles: List<NewsArticleItem> = emptyList(),
    val bookmarkedArticles: List<NewsArticleItem> = emptyList(),
    val categories: List<String> = listOf("Semua"),
    val selectedCategory: String = "Semua",
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val isCloudEmpty: Boolean = false,
    val allArticleTitles: Set<String> = emptySet()
)

data class AnnouncementsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val pinnedAnnouncements: List<AnnouncementItem> = emptyList(),
    val announcements: List<AnnouncementItem> = emptyList(),
    val unreadCount: Int = 0,
    val categories: List<String> = listOf("Semua"),
    val selectedCategory: String = "Semua",
    val isCloudEmpty: Boolean = false
)

data class GalleryUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val items: List<GalleryItem> = emptyList(),
    val categories: List<String> = listOf("Semua"),
    val selectedCategory: String = "Semua",
    val isCloudEmpty: Boolean = false
)

data class OfficialsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val officials: List<OfficialItem> = emptyList(),
    val isCloudEmpty: Boolean = false
)

data class KasRtUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val allEntries: List<RtCashEntryItem> = emptyList(),
    val entries: List<RtCashEntryItem> = emptyList(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val balance: Long = 0L,
    val selectedFilter: String = "ALL", // "ALL" | "INCOME" | "EXPENSE"
    val isCloudEmpty: Boolean = false
)

data class RwProfileUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val profile: RwProfileItem = RwProfileItem(),
    val isSavedInCloud: Boolean = false
)

data class RtUnitsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val units: List<RtUnitItem> = emptyList(),
    val totalKk: Int = 0,
    val totalMale: Int = 0,
    val totalFemale: Int = 0,
    val totalResidents: Int = 0,
    val hasAnyPopulationData: Boolean = false,
    val isCloudEmpty: Boolean = false
)

data class ComplaintsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val allItems: List<ComplaintItem> = emptyList(),
    val filteredItems: List<ComplaintItem> = emptyList(),
    val selectedFilter: String = "ALL", // "ALL" | "RECEIVED" | "IN_PROGRESS" | "RESOLVED" | "PENDING" | "MINE"
    val pendingCount: Int = 0,
    val inProgressCount: Int = 0,
    val resolvedCount: Int = 0,
    val publicCount: Int = 0
)

data class LetterRequestsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val allItems: List<LetterRequestItem> = emptyList(),
    val filteredItems: List<LetterRequestItem> = emptyList(),
    val selectedFilter: String = "ALL", // "ALL" | "RECEIVED" | "IN_PROGRESS" | "READY" | "COMPLETED" | "REJECTED"
    val receivedCount: Int = 0,
    val inProgressCount: Int = 0,
    val readyCount: Int = 0,
    val completedCount: Int = 0
)

data class LapakUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val allItems: List<LapakItem> = emptyList(),
    val filteredItems: List<LapakItem> = emptyList(),
    val selectedCategory: String = "Semua",
    val selectedTab: String = "ALL", // "ALL" | "PENDING" | "MINE"
    val searchQuery: String = "",
    val approvedCount: Int = 0,
    val pendingCount: Int = 0,
    val mineCount: Int = 0
)

private sealed interface StreamState<out T> {
    data object Loading : StreamState<Nothing>
    data class Success<T>(val data: T) : StreamState<T>
    data class Error(val message: String) : StreamState<Nothing>
}

class PortalViewModel(
    private val repository: FirestoreVillageRepository,
    val currentUserId: String?,
    val currentUserEmail: String?,
    val currentUserDisplayName: String?,
    val currentUserPhotoUrl: String? = null,
    private val localPrefs: LocalReadingPrefs? = null
) : ViewModel() {

    val isSignedIn: Boolean = !currentUserId.isNullOrBlank()
    val isAdmin: Boolean = isSignedIn && currentUserEmail.equals(ADMIN_EMAIL, ignoreCase = true)

    private val selectedNewsCategory = MutableStateFlow("Semua")
    private val newsSearchQuery = MutableStateFlow("")
    private val newsSearchActive = MutableStateFlow(false)
    private val selectedAnnouncementCategory = MutableStateFlow("Semua")
    private val selectedGalleryCategory = MutableStateFlow("Semua")
    private val selectedCashFilter = MutableStateFlow("ALL")
    private val selectedComplaintFilter = MutableStateFlow("ALL")
    private val selectedLetterFilter = MutableStateFlow("ALL")
    private val selectedLapakCategory = MutableStateFlow("Semua")
    private val selectedLapakTab = MutableStateFlow("ALL")
    private val lapakSearchQuery = MutableStateFlow("")

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _formError = MutableStateFlow<String?>(null)
    val formError: StateFlow<String?> = _formError.asStateFlow()

    private val _isSeeding = MutableStateFlow(false)
    val isSeeding: StateFlow<Boolean> = _isSeeding.asStateFlow()

    private val bookmarkedIdsFlow: Flow<Set<String>> = if (isSignedIn) {
        repository.observeBookmarkedIds()
    } else {
        localPrefs?.bookmarkedIds ?: flowOf(emptySet())
    }

    private val readAnnouncementIdsFlow: Flow<Set<String>> = if (isSignedIn) {
        repository.observeReadAnnouncementIds()
    } else {
        localPrefs?.readAnnouncementIds ?: flowOf(emptySet())
    }

    private val articlesStream: StateFlow<StreamState<List<NewsArticleItem>>> = combine(
        repository.observeArticles(),
        bookmarkedIdsFlow
    ) { docs, bookmarkedIds ->
        StreamState.Success(
            docs.map { doc ->
                NewsArticleItem(
                    id = doc.id,
                    authorUid = doc.authorUid,
                    title = doc.title,
                    summary = doc.summary,
                    content = doc.content,
                    category = doc.category,
                    author = doc.author,
                    authorRole = doc.authorRole,
                    publishedDate = doc.publishedDate,
                    readTimeMinutes = doc.readTimeMinutes.toInt().coerceAtLeast(1),
                    drawableKey = doc.drawableKey,
                    imageUrl = doc.imageUrl,
                    isFeatured = doc.featured,
                    isBookmarked = doc.id in bookmarkedIds,
                    createdAt = doc.createdAt
                )
            }
        ) as StreamState<List<NewsArticleItem>>
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing news articles", rootError)
        emit(StreamState.Error(rootError.message ?: "Gagal memuat berita dari cloud."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = StreamState.Loading
    )

    val allArticles: StateFlow<List<NewsArticleItem>> = combine(
        articlesStream,
        MutableStateFlow(Unit)
    ) { stream, _ ->
        when (stream) {
            is StreamState.Success -> stream.data
            else -> emptyList()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val newsUiState: StateFlow<NewsUiState> = combine(
        articlesStream,
        selectedNewsCategory,
        newsSearchQuery,
        newsSearchActive
    ) { stream, category, query, searchActive ->
        when (stream) {
            StreamState.Loading -> NewsUiState(isLoading = true)
            is StreamState.Error -> NewsUiState(isLoading = false, errorMessage = stream.message)
            is StreamState.Success -> {
                val allItems = stream.data
                val bookmarked = allItems.filter { it.isBookmarked }
                val categories = buildList {
                    add("Semua")
                    addAll(allItems.map { it.category }.distinct())
                }
                val filtered = allItems.filter { article ->
                    val matchesCat = category == "Semua" || article.category == category
                    val trimmed = query.trim()
                    val matchesQuery = trimmed.isEmpty() ||
                        article.title.contains(trimmed, ignoreCase = true) ||
                        article.summary.contains(trimmed, ignoreCase = true) ||
                        article.category.contains(trimmed, ignoreCase = true) ||
                        article.author.contains(trimmed, ignoreCase = true)
                    matchesCat && matchesQuery
                }
                val showHero = category == "Semua" && query.isBlank()
                val featured = if (showHero) {
                    filtered.firstOrNull { it.isFeatured } ?: filtered.firstOrNull()
                } else {
                    null
                }
                val listItems = if (featured != null) filtered.filterNot { it.id == featured.id } else filtered
                NewsUiState(
                    isLoading = false,
                    featuredArticle = featured,
                    articles = listItems,
                    bookmarkedArticles = bookmarked,
                    categories = categories,
                    selectedCategory = category,
                    searchQuery = query,
                    isSearchActive = searchActive,
                    isCloudEmpty = allItems.isEmpty(),
                    allArticleTitles = allItems.map { it.title.trim().lowercase() }.toSet()
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = NewsUiState()
    )

    private val announcementsStream: StateFlow<StreamState<List<AnnouncementItem>>> = combine(
        repository.observeAnnouncements(),
        readAnnouncementIdsFlow
    ) { docs, readIds ->
        StreamState.Success(
            docs.map { doc ->
                AnnouncementItem(
                    id = doc.id,
                    authorUid = doc.authorUid,
                    title = doc.title,
                    body = doc.body,
                    category = doc.category,
                    priority = doc.priority,
                    issuer = doc.issuer,
                    eventDate = doc.eventDate,
                    location = doc.location,
                    isPinned = doc.pinned,
                    isRead = doc.id in readIds,
                    createdAt = doc.createdAt
                )
            }
        ) as StreamState<List<AnnouncementItem>>
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing announcements", rootError)
        emit(StreamState.Error(rootError.message ?: "Gagal memuat pengumuman dari cloud."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = StreamState.Loading
    )

    val announcementsUiState: StateFlow<AnnouncementsUiState> = combine(
        announcementsStream,
        selectedAnnouncementCategory
    ) { stream, category ->
        when (stream) {
            StreamState.Loading -> AnnouncementsUiState(isLoading = true)
            is StreamState.Error -> AnnouncementsUiState(isLoading = false, errorMessage = stream.message)
            is StreamState.Success -> {
                val allItems = stream.data
                val categories = buildList {
                    add("Semua")
                    addAll(allItems.map { it.category }.distinct())
                }
                val filtered = if (category == "Semua") allItems else allItems.filter { it.category == category }
                val pinned = if (category == "Semua") filtered.filter { it.isPinned } else emptyList()
                val regular = if (category == "Semua") filtered.filterNot { it.isPinned } else filtered
                AnnouncementsUiState(
                    isLoading = false,
                    pinnedAnnouncements = pinned,
                    announcements = regular,
                    unreadCount = allItems.count { !it.isRead },
                    categories = categories,
                    selectedCategory = category,
                    isCloudEmpty = allItems.isEmpty()
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = AnnouncementsUiState()
    )

    private val galleryStream: StateFlow<StreamState<List<GalleryItem>>> = repository.observeGalleryItems()
        .combine(MutableStateFlow(Unit)) { docs, _ ->
            StreamState.Success(
                docs.map { doc ->
                    GalleryItem(
                        id = doc.id,
                        authorUid = doc.authorUid,
                        title = doc.title,
                        caption = doc.caption,
                        category = doc.category,
                        photographer = doc.photographer,
                        dateTaken = doc.dateTaken,
                        location = doc.location,
                        drawableKey = doc.drawableKey,
                        imageUrl = doc.imageUrl,
                        aspectRatioHint = doc.aspectRatioHint.toFloat().coerceIn(0.6f, 2.0f),
                        createdAt = doc.createdAt
                    )
                }
            ) as StreamState<List<GalleryItem>>
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing gallery items", rootError)
            emit(StreamState.Error(rootError.message ?: "Gagal memuat galeri dari cloud."))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StreamState.Loading
        )

    val galleryUiState: StateFlow<GalleryUiState> = combine(
        galleryStream,
        selectedGalleryCategory
    ) { stream, category ->
        when (stream) {
            StreamState.Loading -> GalleryUiState(isLoading = true)
            is StreamState.Error -> GalleryUiState(isLoading = false, errorMessage = stream.message)
            is StreamState.Success -> {
                val allItems = stream.data
                val categories = buildList {
                    add("Semua")
                    addAll(allItems.map { it.category }.distinct())
                }
                val filtered = if (category == "Semua") allItems else allItems.filter { it.category == category }
                GalleryUiState(
                    isLoading = false,
                    items = filtered,
                    categories = categories,
                    selectedCategory = category,
                    isCloudEmpty = allItems.isEmpty()
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = GalleryUiState()
    )

    private val officialsStream: StateFlow<StreamState<List<OfficialItem>>> = repository.observeOfficials()
        .combine(MutableStateFlow(Unit)) { docs, _ ->
            StreamState.Success(
                docs.map { doc ->
                    OfficialItem(
                        id = doc.id,
                        authorUid = doc.authorUid,
                        name = doc.name,
                        roleTitle = doc.roleTitle,
                        scopeLevel = doc.scopeLevel,
                        unitLabel = doc.unitLabel,
                        notes = doc.notes,
                        photoUrl = doc.photoUrl,
                        sortOrder = doc.sortOrder.toInt().coerceIn(1, 999),
                        createdAt = doc.createdAt
                    )
                }
            ) as StreamState<List<OfficialItem>>
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing officials", rootError)
            emit(StreamState.Error(rootError.message ?: "Gagal memuat struktur pengurus."))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StreamState.Loading
        )

    val officialsUiState: StateFlow<OfficialsUiState> = officialsStream
        .combine(MutableStateFlow(Unit)) { stream, _ ->
            when (stream) {
                StreamState.Loading -> OfficialsUiState(isLoading = true)
                is StreamState.Error -> OfficialsUiState(isLoading = false, errorMessage = stream.message)
                is StreamState.Success -> OfficialsUiState(
                    isLoading = false,
                    officials = stream.data,
                    isCloudEmpty = stream.data.isEmpty()
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = OfficialsUiState()
        )

    private val cashEntriesStream: StateFlow<StreamState<List<RtCashEntryItem>>> = repository.observeRtCashEntries()
        .combine(MutableStateFlow(Unit)) { docs, _ ->
            StreamState.Success(
                docs.map { doc ->
                    RtCashEntryItem(
                        id = doc.id,
                        authorUid = doc.authorUid,
                        title = doc.title,
                        entryType = doc.entryType,
                        category = doc.category,
                        amount = doc.amount,
                        dateLabel = doc.dateLabel,
                        unitLabel = doc.unitLabel,
                        note = doc.note,
                        createdAt = doc.createdAt
                    )
                }
            ) as StreamState<List<RtCashEntryItem>>
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing RT cash entries", rootError)
            emit(StreamState.Error(rootError.message ?: "Gagal memuat data kas RT."))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StreamState.Loading
        )

    val kasRtUiState: StateFlow<KasRtUiState> = combine(
        cashEntriesStream,
        selectedCashFilter
    ) { stream, filter ->
        when (stream) {
            StreamState.Loading -> KasRtUiState(isLoading = true, selectedFilter = filter)
            is StreamState.Error -> KasRtUiState(
                isLoading = false,
                errorMessage = stream.message,
                selectedFilter = filter
            )
            is StreamState.Success -> {
                val allItems = stream.data
                val totalIncome = allItems.filter { it.entryType == "INCOME" }.sumOf { it.amount }
                val totalExpense = allItems.filter { it.entryType == "EXPENSE" }.sumOf { it.amount }
                val filtered = when (filter) {
                    "INCOME" -> allItems.filter { it.entryType == "INCOME" }
                    "EXPENSE" -> allItems.filter { it.entryType == "EXPENSE" }
                    else -> allItems
                }
                KasRtUiState(
                    isLoading = false,
                    allEntries = allItems,
                    entries = filtered,
                    totalIncome = totalIncome,
                    totalExpense = totalExpense,
                    balance = totalIncome - totalExpense,
                    selectedFilter = filter,
                    isCloudEmpty = allItems.isEmpty()
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = KasRtUiState()
    )

    private val rwProfileStream: StateFlow<StreamState<RwProfileItem?>> = repository.observeRwProfile()
        .combine(MutableStateFlow(Unit)) { doc, _ ->
            StreamState.Success(
                doc?.let {
                    RwProfileItem(
                        id = it.id.ifBlank { "desa-gondangan" },
                        rwTitle = it.rwTitle.ifBlank { RW_TITLE },
                        chairName = it.chairName.ifBlank { RW_CHAIR_NAME },
                        vision = it.vision,
                        mission = it.mission,
                        history = it.history,
                        areaNote = it.areaNote.ifBlank { RW_FULL_ADDRESS },
                        mapsUrl = it.mapsUrl,
                        updatedAt = it.updatedAt
                    )
                }
            ) as StreamState<RwProfileItem?>
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing RW profile", rootError)
            emit(StreamState.Error(rootError.message ?: "Gagal memuat profil RW."))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StreamState.Loading
        )

    val rwProfileUiState: StateFlow<RwProfileUiState> = rwProfileStream
        .combine(MutableStateFlow(Unit)) { stream, _ ->
            when (stream) {
                StreamState.Loading -> RwProfileUiState(isLoading = true)
                is StreamState.Error -> RwProfileUiState(isLoading = false, errorMessage = stream.message)
                is StreamState.Success -> RwProfileUiState(
                    isLoading = false,
                    profile = stream.data ?: RwProfileItem(),
                    isSavedInCloud = stream.data != null
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = RwProfileUiState()
        )

    private val rtUnitsStream: StateFlow<StreamState<List<RtUnitItem>>> = repository.observeRtUnits()
        .combine(MutableStateFlow(Unit)) { docs, _ ->
            StreamState.Success(
                docs.map { doc ->
                    RtUnitItem(
                        id = doc.id,
                        authorUid = doc.authorUid,
                        unitName = doc.unitName,
                        locationNote = doc.locationNote,
                        mapsUrl = doc.mapsUrl,
                        kkCount = doc.kkCount.toInt().coerceAtLeast(0),
                        maleCount = doc.maleCount.toInt().coerceAtLeast(0),
                        femaleCount = doc.femaleCount.toInt().coerceAtLeast(0),
                        residentCount = doc.residentCount.toInt().coerceAtLeast(0),
                        sortOrder = doc.sortOrder.toInt().coerceIn(1, 999),
                        createdAt = doc.createdAt
                    )
                }
            ) as StreamState<List<RtUnitItem>>
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing RT units", rootError)
            emit(StreamState.Error(rootError.message ?: "Gagal memuat data RT."))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StreamState.Loading
        )

    val rtUnitsUiState: StateFlow<RtUnitsUiState> = rtUnitsStream
        .combine(MutableStateFlow(Unit)) { stream, _ ->
            when (stream) {
                StreamState.Loading -> RtUnitsUiState(isLoading = true)
                is StreamState.Error -> RtUnitsUiState(isLoading = false, errorMessage = stream.message)
                is StreamState.Success -> {
                    val items = stream.data
                    val totalKk = items.sumOf { it.kkCount }
                    val totalMale = items.sumOf { it.maleCount }
                    val totalFemale = items.sumOf { it.femaleCount }
                    val totalResidents = items.sumOf {
                        if (it.residentCount > 0) it.residentCount else (it.maleCount + it.femaleCount)
                    }
                    RtUnitsUiState(
                        isLoading = false,
                        units = items,
                        totalKk = totalKk,
                        totalMale = totalMale,
                        totalFemale = totalFemale,
                        totalResidents = totalResidents,
                        hasAnyPopulationData = items.any { it.hasPopulationStats },
                        isCloudEmpty = items.isEmpty()
                    )
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = RtUnitsUiState()
        )

    private val complaintsSourceFlow = when {
        isAdmin -> repository.observeAllComplaints()
        isSignedIn -> combine(
            repository.observePublicComplaints(),
            repository.observeMyComplaints(currentUserId.orEmpty())
        ) { publicDocs, myDocs ->
            (myDocs + publicDocs)
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        else -> repository.observePublicComplaints()
    }

    private val complaintsStream: StateFlow<StreamState<List<ComplaintItem>>> = complaintsSourceFlow
        .combine(MutableStateFlow(Unit)) { docs, _ ->
            StreamState.Success(
                docs.map { doc ->
                    ComplaintItem(
                        id = doc.id,
                        reporterUid = doc.reporterUid,
                        reporterName = doc.reporterName,
                        ticketCode = doc.ticketCode,
                        title = doc.title,
                        description = doc.description,
                        category = doc.category,
                        unitLabel = doc.unitLabel,
                        imageUrl = doc.imageUrl,
                        status = doc.status,
                        isPublic = doc.isPublic,
                        adminReply = doc.adminReply,
                        createdAt = doc.createdAt
                    )
                }
            ) as StreamState<List<ComplaintItem>>
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing complaints", rootError)
            emit(StreamState.Error(rootError.message ?: "Gagal memuat pengaduan warga."))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StreamState.Loading
        )

    val complaintsUiState: StateFlow<ComplaintsUiState> = combine(
        complaintsStream,
        selectedComplaintFilter
    ) { stream, filter ->
        when (stream) {
            StreamState.Loading -> ComplaintsUiState(isLoading = true, selectedFilter = filter)
            is StreamState.Error -> ComplaintsUiState(
                isLoading = false,
                errorMessage = stream.message,
                selectedFilter = filter
            )
            is StreamState.Success -> {
                val all = stream.data
                val filtered = when (filter) {
                    "RECEIVED" -> all.filter { it.status == "RECEIVED" }
                    "IN_PROGRESS" -> all.filter { it.status == "IN_PROGRESS" }
                    "RESOLVED" -> all.filter { it.status == "RESOLVED" }
                    "PENDING" -> all.filter { !it.isPublic }
                    "MINE" -> all.filter { it.reporterUid == currentUserId }
                    else -> all
                }
                ComplaintsUiState(
                    isLoading = false,
                    allItems = all,
                    filteredItems = filtered,
                    selectedFilter = filter,
                    pendingCount = all.count { !it.isPublic },
                    inProgressCount = all.count { it.status == "IN_PROGRESS" },
                    resolvedCount = all.count { it.status == "RESOLVED" },
                    publicCount = all.count { it.isPublic }
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ComplaintsUiState()
    )

    private val letterRequestsSourceFlow = when {
        isAdmin -> repository.observeAllLetterRequests()
        isSignedIn -> repository.observeMyLetterRequests(currentUserId.orEmpty())
        else -> flowOf(emptyList())
    }

    private val letterRequestsStream: StateFlow<StreamState<List<LetterRequestItem>>> = letterRequestsSourceFlow
        .combine(MutableStateFlow(Unit)) { docs, _ ->
            StreamState.Success(
                docs.map { doc ->
                    LetterRequestItem(
                        id = doc.id,
                        requesterUid = doc.requesterUid,
                        requesterName = doc.requesterName,
                        ticketCode = doc.ticketCode,
                        letterType = doc.letterType,
                        purpose = doc.purpose,
                        unitLabel = doc.unitLabel,
                        requestedAmount = doc.requestedAmount,
                        attachmentUrl = doc.attachmentUrl,
                        status = doc.status,
                        letterNumber = doc.letterNumber,
                        adminNote = doc.adminNote,
                        createdAt = doc.createdAt
                    )
                }
            ) as StreamState<List<LetterRequestItem>>
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing letter requests", rootError)
            emit(StreamState.Error(rootError.message ?: "Gagal memuat pengajuan surat."))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = if (isSignedIn) StreamState.Loading else StreamState.Success(emptyList())
        )

    val letterRequestsUiState: StateFlow<LetterRequestsUiState> = combine(
        letterRequestsStream,
        selectedLetterFilter
    ) { stream, filter ->
        when (stream) {
            StreamState.Loading -> LetterRequestsUiState(isLoading = true, selectedFilter = filter)
            is StreamState.Error -> LetterRequestsUiState(
                isLoading = false,
                errorMessage = stream.message,
                selectedFilter = filter
            )
            is StreamState.Success -> {
                val all = stream.data
                val filtered = if (filter == "ALL") all else all.filter { it.status == filter }
                LetterRequestsUiState(
                    isLoading = false,
                    allItems = all,
                    filteredItems = filtered,
                    selectedFilter = filter,
                    receivedCount = all.count { it.status == "RECEIVED" },
                    inProgressCount = all.count { it.status == "IN_PROGRESS" },
                    readyCount = all.count { it.status == "READY" },
                    completedCount = all.count { it.status == "COMPLETED" }
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (isSignedIn) LetterRequestsUiState() else LetterRequestsUiState(isLoading = false)
    )

    private val lapakSourceFlow = when {
        isAdmin -> repository.observeAllLapakItemsAdmin()
        isSignedIn -> combine(
            repository.observePublicLapakItems(),
            repository.observeMyLapakItems(currentUserId.orEmpty())
        ) { pub, mine ->
            (mine + pub).distinctBy { it.id }
        }
        else -> repository.observePublicLapakItems()
    }

    private val lapakStream: StateFlow<StreamState<List<LapakItem>>> = lapakSourceFlow
        .combine(MutableStateFlow(Unit)) { docs, _ ->
            StreamState.Success(
                docs.map { doc ->
                    LapakItem(
                        id = doc.id,
                        ownerUid = doc.ownerUid,
                        title = doc.title,
                        description = doc.description,
                        category = doc.category,
                        price = doc.price,
                        unitLabel = doc.unitLabel,
                        sellerName = doc.sellerName,
                        whatsappNumber = doc.whatsappNumber,
                        imageUrl = doc.imageUrl,
                        drawableKey = doc.drawableKey,
                        isAvailable = doc.isAvailable,
                        isApproved = doc.isApproved,
                        createdAt = doc.createdAt
                    )
                }
            ) as StreamState<List<LapakItem>>
        }.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing lapak items", rootError)
            emit(StreamState.Error(rootError.message ?: "Gagal memuat etalase Lapak Warga."))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StreamState.Loading
        )

    val lapakUiState: StateFlow<LapakUiState> = combine(
        lapakStream,
        selectedLapakCategory,
        selectedLapakTab,
        lapakSearchQuery
    ) { stream, category, tab, query ->
        when (stream) {
            StreamState.Loading -> LapakUiState(
                isLoading = true,
                selectedCategory = category,
                selectedTab = tab,
                searchQuery = query
            )
            is StreamState.Error -> LapakUiState(
                isLoading = false,
                errorMessage = stream.message,
                selectedCategory = category,
                selectedTab = tab,
                searchQuery = query
            )
            is StreamState.Success -> {
                val all = stream.data
                val q = query.trim().lowercase()
                val scoped = when (tab) {
                    "PENDING" -> all.filter { !it.isApproved }
                    "MINE" -> all.filter { currentUserId != null && it.ownerUid == currentUserId }
                    else -> if (isAdmin) all else all.filter { it.isApproved }
                }
                val filtered = scoped
                    .filter { category == "Semua" || it.category == category }
                    .filter { item ->
                        q.isEmpty() ||
                            item.title.lowercase().contains(q) ||
                            item.description.lowercase().contains(q) ||
                            item.sellerName.lowercase().contains(q) ||
                            item.unitLabel.lowercase().contains(q) ||
                            item.category.lowercase().contains(q)
                    }
                    .sortedWith(
                        compareByDescending<LapakItem> { it.isApproved }
                            .thenByDescending { it.isAvailable }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                LapakUiState(
                    isLoading = false,
                    allItems = all,
                    filteredItems = filtered,
                    selectedCategory = category,
                    selectedTab = tab,
                    searchQuery = query,
                    approvedCount = all.count { it.isApproved },
                    pendingCount = all.count { !it.isApproved },
                    mineCount = all.count { currentUserId != null && it.ownerUid == currentUserId }
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = LapakUiState()
    )

    fun canModify(@Suppress("UNUSED_PARAMETER") authorUid: String): Boolean = isAdmin

    fun clearFormError() {
        _formError.value = null
    }

    fun selectNewsCategory(category: String) {
        selectedNewsCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        newsSearchQuery.value = query
    }

    fun setSearchActive(active: Boolean) {
        newsSearchActive.value = active
        if (!active) newsSearchQuery.value = ""
    }

    fun resetNewsFilters() {
        selectedNewsCategory.value = "Semua"
        newsSearchQuery.value = ""
        newsSearchActive.value = false
    }

    fun selectAnnouncementCategory(category: String) {
        selectedAnnouncementCategory.value = category
    }

    fun selectGalleryCategory(category: String) {
        selectedGalleryCategory.value = category
    }

    fun selectCashFilter(filter: String) {
        selectedCashFilter.value = filter
    }

    fun selectComplaintFilter(filter: String) {
        selectedComplaintFilter.value = filter
    }

    fun selectLetterFilter(filter: String) {
        selectedLetterFilter.value = filter
    }

    fun toggleBookmark(article: NewsArticleItem, onResult: (String) -> Unit) {
        val target = !article.isBookmarked
        if (!isSignedIn) {
            localPrefs?.setBookmarked(article.id, target)
            onResult(
                if (target) "Berita disimpan di perangkat" else "Berita dihapus dari simpanan"
            )
            return
        }
        viewModelScope.launch {
            val result = repository.setBookmarked(article.id, target)
            if (result.isSuccess) {
                onResult(
                    if (target) "Berita disimpan ke akun Anda" else "Berita dihapus dari simpanan"
                )
            } else {
                onResult("Gagal memperbarui marka buku.")
            }
        }
    }

    fun markAnnouncementRead(id: String) {
        if (!isSignedIn) {
            localPrefs?.markAnnouncementRead(id)
            return
        }
        viewModelScope.launch {
            repository.markAnnouncementRead(id)
        }
    }

    fun seedStarterData(onMessage: (String) -> Unit) {
        if (_isSeeding.value) return
        viewModelScope.launch {
            _isSeeding.value = true
            val result = repository.seedStarterDataIfEmpty()
            _isSeeding.value = false
            if (result.isSuccess) {
                onMessage("Data awal Desa Gondangan berhasil dimuat ke Firestore.")
            } else {
                onMessage(result.exceptionOrNull()?.localizedMessage ?: "Gagal memuat data awal.")
            }
        }
    }

    fun publishArticle(
        title: String,
        summary: String,
        content: String,
        category: String,
        authorName: String,
        authorRole: String,
        drawableKey: String,
        imageUrl: String,
        featured: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.createArticle(
                title, summary, content, category,
                authorName, authorRole, drawableKey, imageUrl, featured
            )
            _isSubmitting.value = false
            if (result.isSuccess) {
                onSuccess()
            } else {
                _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menerbitkan berita."
            }
        }
    }

    fun updateArticle(
        articleId: String,
        title: String,
        summary: String,
        content: String,
        category: String,
        authorName: String,
        authorRole: String,
        drawableKey: String,
        imageUrl: String,
        featured: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.updateArticle(
                articleId, title, summary, content, category,
                authorName, authorRole, drawableKey, imageUrl, featured
            )
            _isSubmitting.value = false
            if (result.isSuccess) {
                onSuccess()
            } else {
                _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui berita."
            }
        }
    }

    fun deleteArticle(articleId: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteArticle(articleId)
            if (result.isSuccess) onDone("Berita dihapus.")
            else onDone("Gagal menghapus berita.")
        }
    }

    fun publishAnnouncement(
        title: String,
        body: String,
        category: String,
        priority: String,
        issuer: String,
        eventDate: String,
        location: String,
        pinned: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.createAnnouncement(
                title, body, category, priority, issuer, eventDate, location, pinned
            )
            _isSubmitting.value = false
            if (result.isSuccess) {
                onSuccess()
            } else {
                _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal mengirim pengumuman."
            }
        }
    }

    fun updateAnnouncement(
        id: String,
        title: String,
        body: String,
        category: String,
        priority: String,
        issuer: String,
        eventDate: String,
        location: String,
        pinned: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.updateAnnouncement(
                id, title, body, category, priority, issuer, eventDate, location, pinned
            )
            _isSubmitting.value = false
            if (result.isSuccess) {
                onSuccess()
            } else {
                _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui pengumuman."
            }
        }
    }

    fun deleteAnnouncement(id: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteAnnouncement(id)
            if (result.isSuccess) onDone("Pengumuman dihapus.")
            else onDone("Gagal menghapus pengumuman.")
        }
    }

    fun publishGalleryItem(
        title: String,
        caption: String,
        category: String,
        photographer: String,
        location: String,
        drawableKey: String,
        imageUrl: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.createGalleryItem(
                title, caption, category, photographer, location, drawableKey, imageUrl
            )
            _isSubmitting.value = false
            if (result.isSuccess) {
                onSuccess()
            } else {
                _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menambahkan foto."
            }
        }
    }

    fun updateGalleryItem(
        id: String,
        title: String,
        caption: String,
        category: String,
        photographer: String,
        location: String,
        drawableKey: String,
        imageUrl: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.updateGalleryItem(
                id, title, caption, category, photographer, location, drawableKey, imageUrl
            )
            _isSubmitting.value = false
            if (result.isSuccess) {
                onSuccess()
            } else {
                _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui foto."
            }
        }
    }

    fun deleteGalleryItem(id: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteGalleryItem(id)
            if (result.isSuccess) onDone("Dokumentasi dihapus.")
            else onDone("Gagal menghapus dokumentasi.")
        }
    }

    fun seedKetuaRw(onDone: (String) -> Unit) {
        if (_isSeeding.value) return
        viewModelScope.launch {
            _isSeeding.value = true
            val result = repository.seedKetuaRwIfEmpty()
            _isSeeding.value = false
            if (result.isSuccess) onDone("Daftar pengurus RW 007, RT 014 Gondangan & RT 013 Moyogan disimpan ke cloud.")
            else onDone(result.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan daftar pengurus.")
        }
    }

    fun createOfficial(
        name: String,
        roleTitle: String,
        scopeLevel: String,
        unitLabel: String,
        notes: String,
        sortOrder: Int,
        photoUrl: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.createOfficial(name, roleTitle, scopeLevel, unitLabel, notes, sortOrder, photoUrl)
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menambah pengurus."
        }
    }

    fun updateOfficial(
        id: String,
        name: String,
        roleTitle: String,
        scopeLevel: String,
        unitLabel: String,
        notes: String,
        sortOrder: Int,
        photoUrl: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.updateOfficial(id, name, roleTitle, scopeLevel, unitLabel, notes, sortOrder, photoUrl)
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui pengurus."
        }
    }

    fun deleteOfficial(id: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteOfficial(id)
            if (result.isSuccess) onDone("Data pengurus dihapus.")
            else onDone("Gagal menghapus data pengurus.")
        }
    }

    fun createCashEntry(
        title: String,
        entryType: String,
        category: String,
        amount: Long,
        dateLabel: String,
        unitLabel: String,
        note: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.createCashEntry(title, entryType, category, amount, dateLabel, unitLabel, note)
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal mencatat transaksi kas."
        }
    }

    fun updateCashEntry(
        id: String,
        title: String,
        entryType: String,
        category: String,
        amount: Long,
        dateLabel: String,
        unitLabel: String,
        note: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.updateCashEntry(id, title, entryType, category, amount, dateLabel, unitLabel, note)
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui transaksi kas."
        }
    }

    fun deleteCashEntry(id: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteCashEntry(id)
            if (result.isSuccess) onDone("Transaksi kas dihapus.")
            else onDone("Gagal menghapus transaksi kas.")
        }
    }

    fun saveRwProfile(
        rwTitle: String,
        chairName: String,
        vision: String,
        mission: String,
        history: String,
        areaNote: String,
        mapsUrl: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.saveRwProfile(
                rwTitle, chairName, vision, mission, history, areaNote, mapsUrl
            )
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan profil RW."
        }
    }

    fun createRtUnit(
        unitName: String,
        locationNote: String,
        mapsUrl: String,
        kkCount: Int,
        maleCount: Int,
        femaleCount: Int,
        residentCount: Int,
        sortOrder: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.createRtUnit(
                unitName, locationNote, mapsUrl, kkCount, maleCount, femaleCount, residentCount, sortOrder
            )
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menambahkan titik RT."
        }
    }

    fun updateRtUnit(
        id: String,
        unitName: String,
        locationNote: String,
        mapsUrl: String,
        kkCount: Int,
        maleCount: Int,
        femaleCount: Int,
        residentCount: Int,
        sortOrder: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.updateRtUnit(
                id, unitName, locationNote, mapsUrl, kkCount, maleCount, femaleCount, residentCount, sortOrder
            )
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui data RT."
        }
    }

    fun deleteRtUnit(id: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteRtUnit(id)
            if (result.isSuccess) onDone("Data titik RT dihapus.")
            else onDone("Gagal menghapus data titik RT.")
        }
    }

    fun submitComplaint(
        reporterName: String,
        title: String,
        description: String,
        category: String,
        unitLabel: String,
        imageUrl: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.createComplaint(
                reporterName, title, description, category, unitLabel, imageUrl
            )
            _isSubmitting.value = false
            val ticket = result.getOrNull()
            if (ticket != null) {
                onSuccess(ticket)
            } else {
                _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal mengirim aduan."
            }
        }
    }

    fun moderateComplaint(
        id: String,
        status: String,
        isPublic: Boolean,
        adminReply: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.moderateComplaint(id, status, isPublic, adminReply)
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui status aduan."
        }
    }

    fun deleteComplaint(id: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteComplaint(id)
            if (result.isSuccess) onDone("Laporan aduan dihapus.")
            else onDone("Gagal menghapus laporan aduan.")
        }
    }

    fun submitLetterRequest(
        requesterName: String,
        letterType: String,
        purpose: String,
        unitLabel: String,
        requestedAmount: Long,
        attachmentUrl: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.createLetterRequest(
                requesterName, letterType, purpose, unitLabel, requestedAmount, attachmentUrl
            )
            _isSubmitting.value = false
            val ticket = result.getOrNull()
            if (ticket != null) {
                onSuccess(ticket)
            } else {
                _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal mengirim pengajuan surat."
            }
        }
    }

    fun updateLetterRequestStatus(
        id: String,
        status: String,
        letterNumber: String,
        adminNote: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.updateLetterRequestStatus(id, status, letterNumber, adminNote)
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui status surat."
        }
    }

    fun deleteLetterRequest(id: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteLetterRequest(id)
            if (result.isSuccess) onDone("Pengajuan surat dihapus.")
            else onDone("Gagal menghapus pengajuan surat.")
        }
    }

    fun selectLapakCategory(category: String) {
        selectedLapakCategory.value = category
    }

    fun selectLapakTab(tab: String) {
        selectedLapakTab.value = tab
    }

    fun updateLapakSearchQuery(query: String) {
        lapakSearchQuery.value = query
    }

    fun submitLapakItem(
        title: String,
        description: String,
        category: String,
        price: Long,
        unitLabel: String,
        sellerName: String,
        whatsappNumber: String,
        imageUrl: String,
        drawableKey: String,
        isAvailable: Boolean,
        onSuccess: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val autoApprove = isAdmin
            val result = repository.createLapakItem(
                title = title,
                description = description,
                category = category,
                price = price,
                unitLabel = unitLabel,
                sellerName = sellerName,
                whatsappRaw = whatsappNumber,
                imageUrlRaw = imageUrl,
                drawableKey = drawableKey,
                isAvailable = isAvailable,
                publishApproved = autoApprove
            )
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess(autoApprove)
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan produk lapak."
        }
    }

    fun updateLapakItem(
        id: String,
        title: String,
        description: String,
        category: String,
        price: Long,
        unitLabel: String,
        sellerName: String,
        whatsappNumber: String,
        imageUrl: String,
        drawableKey: String,
        isAvailable: Boolean,
        isApproved: Boolean? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _formError.value = null
            val result = repository.updateLapakItem(
                itemId = id,
                title = title,
                description = description,
                category = category,
                price = price,
                unitLabel = unitLabel,
                sellerName = sellerName,
                whatsappRaw = whatsappNumber,
                imageUrlRaw = imageUrl,
                drawableKey = drawableKey,
                isAvailable = isAvailable,
                isApproved = if (isAdmin) isApproved else null
            )
            _isSubmitting.value = false
            if (result.isSuccess) onSuccess()
            else _formError.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui produk lapak."
        }
    }

    fun setLapakApproval(
        id: String,
        isApproved: Boolean,
        isAvailable: Boolean,
        onDone: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.setLapakApproval(id, isApproved, isAvailable)
            if (result.isSuccess) {
                onDone(if (isApproved) "Produk disetujui & tayang di Lapak Warga!" else "Produk disembunyikan dari publik.")
            } else {
                onDone("Gagal memperbarui status produk.")
            }
        }
    }

    fun deleteLapakItem(id: String, onDone: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteLapakItem(id)
            if (result.isSuccess) onDone("Produk lapak dihapus.")
            else onDone("Gagal menghapus produk lapak.")
        }
    }

    private companion object {
        const val TAG = "PortalVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

class PortalViewModelFactory(
    private val repository: FirestoreVillageRepository,
    private val currentUserId: String,
    private val currentUserEmail: String?,
    private val currentUserDisplayName: String?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PortalViewModel::class.java)) {
            return PortalViewModel(repository, currentUserId, currentUserEmail, currentUserDisplayName) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
