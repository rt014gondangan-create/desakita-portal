package com.example.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.AnnouncementItem
import com.example.data.firebase.ComplaintItem
import com.example.data.firebase.GalleryItem
import com.example.data.firebase.LetterRequestItem
import com.example.data.firebase.NewsArticleItem
import com.example.data.firebase.LapakItem
import com.example.data.firebase.OfficialItem
import com.example.data.firebase.RtCashEntryItem
import com.example.data.firebase.RtUnitItem
import com.example.data.local.ReadyNewsDraft
import com.example.data.local.VillageSeedData
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.CreateAnnouncementSheet
import com.example.ui.components.CreateArticleSheet
import com.example.ui.components.CreateCashEntrySheet
import com.example.ui.components.CreateGallerySheet
import com.example.ui.components.CreateOfficialSheet
import com.example.ui.components.CreateRtUnitSheet
import com.example.ui.components.EditRwProfileSheet
import com.example.ui.components.LapakDetailSheet
import com.example.ui.components.LapakItemFormSheet
import com.example.ui.components.ModerateComplaintSheet
import com.example.ui.components.ProcessLetterRequestSheet
import com.example.ui.components.SubmitComplaintSheet
import com.example.ui.components.SubmitLetterRequestSheet
import com.example.ui.navigation.Routes
import com.example.ui.navigation.TopLevelDestination
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.InfoDesaScreen
import com.example.ui.screens.KasRtScreen
import com.example.ui.screens.LapakWargaScreen
import com.example.ui.screens.LayananSuratScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.PengaduanScreen
import com.example.ui.screens.SavedNewsScreen
import com.example.ui.viewmodel.PortalViewModel
import kotlinx.coroutines.launch

private sealed interface PendingDelete {
    data class Article(val id: String, val popAfter: Boolean) : PendingDelete
    data class Announcement(val id: String) : PendingDelete
    data class Gallery(val id: String) : PendingDelete
    data class CashEntry(val id: String) : PendingDelete
    data class Official(val id: String) : PendingDelete
    data class RtUnit(val id: String) : PendingDelete
    data class Complaint(val id: String) : PendingDelete
    data class LetterRequest(val id: String) : PendingDelete
    data class Lapak(val id: String) : PendingDelete
}

@Composable
fun WartaDesaApp(
    viewModel: PortalViewModel,
    isAuthLoading: Boolean,
    authError: String?,
    onAdminSignIn: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val newsState by viewModel.newsUiState.collectAsStateWithLifecycle()
    val allArticles by viewModel.allArticles.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsUiState.collectAsStateWithLifecycle()
    val galleryState by viewModel.galleryUiState.collectAsStateWithLifecycle()
    val officialsState by viewModel.officialsUiState.collectAsStateWithLifecycle()
    val kasRtState by viewModel.kasRtUiState.collectAsStateWithLifecycle()
    val rwProfileState by viewModel.rwProfileUiState.collectAsStateWithLifecycle()
    val rtUnitsState by viewModel.rtUnitsUiState.collectAsStateWithLifecycle()
    val complaintsState by viewModel.complaintsUiState.collectAsStateWithLifecycle()
    val letterRequestsState by viewModel.letterRequestsUiState.collectAsStateWithLifecycle()
    val lapakState by viewModel.lapakUiState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val formError by viewModel.formError.collectAsStateWithLifecycle()
    val isSeeding by viewModel.isSeeding.collectAsStateWithLifecycle()

    var showCreateArticle by remember { mutableStateOf(false) }
    var editingArticle by remember { mutableStateOf<NewsArticleItem?>(null) }
    var pendingArticleDraft by remember { mutableStateOf<ReadyNewsDraft?>(null) }
    val unpublishedArticleDrafts = if (viewModel.isAdmin && !newsState.isLoading) {
        VillageSeedData.adminReadyDrafts.filterNot { draft ->
            draft.title.trim().lowercase() in newsState.allArticleTitles
        }
    } else {
        emptyList()
    }
    var showCreateAnnouncement by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<AnnouncementItem?>(null) }
    var showCreateGallery by remember { mutableStateOf(false) }
    var editingGalleryItem by remember { mutableStateOf<GalleryItem?>(null) }
    var showCreateCashEntry by remember { mutableStateOf(false) }
    var editingCashEntry by remember { mutableStateOf<RtCashEntryItem?>(null) }
    var showCreateOfficial by remember { mutableStateOf(false) }
    var editingOfficial by remember { mutableStateOf<OfficialItem?>(null) }
    var showEditRwProfile by remember { mutableStateOf(false) }
    var showCreateRtUnit by remember { mutableStateOf(false) }
    var editingRtUnit by remember { mutableStateOf<RtUnitItem?>(null) }
    var showSubmitComplaint by remember { mutableStateOf(false) }
    var moderatingComplaint by remember { mutableStateOf<ComplaintItem?>(null) }
    var showSubmitLetter by remember { mutableStateOf(false) }
    var processingLetter by remember { mutableStateOf<LetterRequestItem?>(null) }
    var showLapakForm by remember { mutableStateOf(false) }
    var editingLapakItem by remember { mutableStateOf<LapakItem?>(null) }
    var selectedLapakItem by remember { mutableStateOf<LapakItem?>(null) }
    var pendingDelete by remember { mutableStateOf<PendingDelete?>(null) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevelRoute = TopLevelDestination.entries.any { it.route == currentRoute }

    val showToast: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val navigateTopLevel: (TopLevelDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val handleBookmarkToggle: (NewsArticleItem) -> Unit = { article ->
        viewModel.toggleBookmark(article, onResult = showToast)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = if (isTopLevelRoute) WindowInsets.safeDrawing else WindowInsets(0),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (viewModel.isAdmin && isTopLevelRoute && currentRoute != Routes.ROUTE_INFO) {
                    FloatingActionButton(
                        onClick = {
                            viewModel.clearFormError()
                            when (currentRoute) {
                                Routes.ROUTE_ANNOUNCEMENTS -> {
                                    editingAnnouncement = null
                                    showCreateAnnouncement = true
                                }
                                Routes.ROUTE_GALLERY -> {
                                    editingGalleryItem = null
                                    showCreateGallery = true
                                }
                                Routes.ROUTE_CASH -> {
                                    editingCashEntry = null
                                    showCreateCashEntry = true
                                }
                                else -> {
                                    editingArticle = null
                                    pendingArticleDraft = null
                                    showCreateArticle = true
                                }
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("portal_fab_create")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = when (currentRoute) {
                                Routes.ROUTE_ANNOUNCEMENTS -> "Buat pengumuman"
                                Routes.ROUTE_GALLERY -> "Tambah foto galeri"
                                Routes.ROUTE_CASH -> "Catat transaksi kas RT"
                                else -> "Tulis berita"
                            }
                        )
                    }
                }
            },
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 2.dp
                    ) {
                        TopLevelDestination.entries.forEach { destination ->
                            val selected = currentRoute == destination.route
                            val badgeCount = if (destination == TopLevelDestination.ANNOUNCEMENTS) {
                                announcementsState.unreadCount
                            } else {
                                0
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(destination) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge(
                                                    containerColor = MaterialTheme.colorScheme.secondary,
                                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                                ) {
                                                    Text(text = badgeCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                            contentDescription = stringResource(destination.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(destination.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        TopLevelDestination.entries.forEach { destination ->
                            val selected = currentRoute == destination.route
                            val badgeCount = if (destination == TopLevelDestination.ANNOUNCEMENTS) {
                                announcementsState.unreadCount
                            } else {
                                0
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(destination) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge(
                                                    containerColor = MaterialTheme.colorScheme.secondary,
                                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                                ) {
                                                    Text(text = badgeCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                            contentDescription = stringResource(destination.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(destination.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.ROUTE_NEWS,
                        enterTransition = { fadeIn() },
                        exitTransition = { fadeOut() }
                    ) {
                        composable(Routes.ROUTE_NEWS) {
                            NewsScreen(
                                uiState = newsState,
                                isSeeding = isSeeding,
                                rwTitle = rwProfileState.profile.rwTitle,
                                chairName = rwProfileState.profile.chairName,
                                unreadAnnouncementsCount = announcementsState.unreadCount,
                                resolvedComplaintsCount = complaintsState.resolvedCount,
                                onSelectCategory = viewModel::selectNewsCategory,
                                onSearchActiveChange = viewModel::setSearchActive,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onResetFilters = viewModel::resetNewsFilters,
                                onArticleClick = { id ->
                                    navController.navigate(Routes.articleDetail(id))
                                },
                                onBookmarkToggle = handleBookmarkToggle,
                                onOpenSaved = {
                                    navController.navigate(Routes.ROUTE_SAVED)
                                },
                                onOpenLetters = {
                                    navController.navigate(Routes.ROUTE_LETTERS)
                                },
                                onOpenLapak = {
                                    navController.navigate(Routes.ROUTE_LAPAK)
                                },
                                onOpenComplaints = {
                                    navController.navigate(Routes.ROUTE_COMPLAINTS)
                                },
                                onOpenKasRt = {
                                    navigateTopLevel(TopLevelDestination.CASH)
                                },
                                onOpenAnnouncements = {
                                    navigateTopLevel(TopLevelDestination.ANNOUNCEMENTS)
                                },
                                onOpenInfo = {
                                    navigateTopLevel(TopLevelDestination.INFO)
                                },
                                onSeedData = if (viewModel.isAdmin) ({ viewModel.seedStarterData(showToast) }) else null,
                                readyDrafts = unpublishedArticleDrafts,
                                onOpenDraft = { draft ->
                                    viewModel.clearFormError()
                                    editingArticle = null
                                    pendingArticleDraft = draft
                                    showCreateArticle = true
                                }
                            )
                        }

                        composable(Routes.ROUTE_ANNOUNCEMENTS) {
                            AnnouncementsScreen(
                                uiState = announcementsState,
                                isSeeding = isSeeding,
                                canModify = viewModel::canModify,
                                onSelectCategory = viewModel::selectAnnouncementCategory,
                                onMarkRead = viewModel::markAnnouncementRead,
                                onEdit = { notice ->
                                    viewModel.clearFormError()
                                    editingAnnouncement = notice
                                    showCreateAnnouncement = true
                                },
                                onDelete = { id ->
                                    pendingDelete = PendingDelete.Announcement(id)
                                },
                                onSeedData = if (viewModel.isAdmin) ({ viewModel.seedStarterData(showToast) }) else null,
                                onOpenComplaints = { navController.navigate(Routes.ROUTE_COMPLAINTS) },
                                onShowMessage = showToast
                            )
                        }

                        composable(Routes.ROUTE_GALLERY) {
                            GalleryScreen(
                                uiState = galleryState,
                                isSeeding = isSeeding,
                                canModify = viewModel::canModify,
                                onSelectCategory = viewModel::selectGalleryCategory,
                                onEdit = { item ->
                                    viewModel.clearFormError()
                                    editingGalleryItem = item
                                    showCreateGallery = true
                                },
                                onDelete = { id ->
                                    pendingDelete = PendingDelete.Gallery(id)
                                },
                                onSeedData = if (viewModel.isAdmin) ({ viewModel.seedStarterData(showToast) }) else null
                            )
                        }

                        composable(Routes.ROUTE_CASH) {
                            KasRtScreen(
                                uiState = kasRtState,
                                isAdmin = viewModel.isAdmin,
                                onSelectFilter = viewModel::selectCashFilter,
                                onAddEntry = if (viewModel.isAdmin) {
                                    {
                                        viewModel.clearFormError()
                                        editingCashEntry = null
                                        showCreateCashEntry = true
                                    }
                                } else {
                                    null
                                },
                                onEditEntry = { entry ->
                                    viewModel.clearFormError()
                                    editingCashEntry = entry
                                    showCreateCashEntry = true
                                },
                                onDeleteEntry = { id ->
                                    pendingDelete = PendingDelete.CashEntry(id)
                                }
                            )
                        }

                        composable(Routes.ROUTE_INFO) {
                            InfoDesaScreen(
                                isSignedIn = viewModel.isSignedIn,
                                displayName = viewModel.currentUserDisplayName,
                                email = viewModel.currentUserEmail,
                                photoUrl = viewModel.currentUserPhotoUrl,
                                isAdmin = viewModel.isAdmin,
                                isAuthLoading = isAuthLoading,
                                authError = authError,
                                isSeeding = isSeeding,
                                articleCount = allArticles.size,
                                announcementCount = announcementsState.pinnedAnnouncements.size + announcementsState.announcements.size,
                                galleryCount = galleryState.items.size,
                                savedCount = newsState.bookmarkedArticles.size,
                                officialsState = officialsState,
                                rwProfileState = rwProfileState,
                                rtUnitsState = rtUnitsState,
                                onOpenSaved = { navController.navigate(Routes.ROUTE_SAVED) },
                                onOpenKasRt = { navigateTopLevel(TopLevelDestination.CASH) },
                                onOpenLetters = { navController.navigate(Routes.ROUTE_LETTERS) },
                                onOpenLapak = { navController.navigate(Routes.ROUTE_LAPAK) },
                                onOpenComplaints = { navController.navigate(Routes.ROUTE_COMPLAINTS) },
                                onEditRwProfile = {
                                    viewModel.clearFormError()
                                    showEditRwProfile = true
                                },
                                onAddRtUnit = {
                                    viewModel.clearFormError()
                                    editingRtUnit = null
                                    showCreateRtUnit = true
                                },
                                onEditRtUnit = { unit ->
                                    viewModel.clearFormError()
                                    editingRtUnit = unit
                                    showCreateRtUnit = true
                                },
                                onDeleteRtUnit = { id ->
                                    pendingDelete = PendingDelete.RtUnit(id)
                                },
                                onAddOfficial = {
                                    viewModel.clearFormError()
                                    editingOfficial = null
                                    showCreateOfficial = true
                                },
                                onEditOfficial = { official ->
                                    viewModel.clearFormError()
                                    editingOfficial = official
                                    showCreateOfficial = true
                                },
                                onDeleteOfficial = { id ->
                                    pendingDelete = PendingDelete.Official(id)
                                },
                                onSeedKetuaRw = { viewModel.seedKetuaRw(showToast) },
                                onShowMessage = showToast,
                                onAdminSignIn = onAdminSignIn,
                                onSignOut = onSignOut
                            )
                        }

                        composable(Routes.ROUTE_SAVED) {
                            SavedNewsScreen(
                                bookmarkedArticles = newsState.bookmarkedArticles,
                                onBack = { navController.popBackStack() },
                                onArticleClick = { id ->
                                    navController.navigate(Routes.articleDetail(id))
                                },
                                onBookmarkToggle = handleBookmarkToggle
                            )
                        }

                        composable(Routes.ROUTE_COMPLAINTS) {
                            PengaduanScreen(
                                uiState = complaintsState,
                                isSignedIn = viewModel.isSignedIn,
                                isAdmin = viewModel.isAdmin,
                                currentUserId = viewModel.currentUserId,
                                onBack = { navController.popBackStack() },
                                onSelectFilter = viewModel::selectComplaintFilter,
                                onOpenSubmitSheet = {
                                    viewModel.clearFormError()
                                    showSubmitComplaint = true
                                },
                                onRequestSignIn = onAdminSignIn,
                                onModerate = { item ->
                                    viewModel.clearFormError()
                                    moderatingComplaint = item
                                },
                                onDelete = { id ->
                                    pendingDelete = PendingDelete.Complaint(id)
                                }
                            )
                        }

                        composable(Routes.ROUTE_LETTERS) {
                            LayananSuratScreen(
                                uiState = letterRequestsState,
                                isSignedIn = viewModel.isSignedIn,
                                isAdmin = viewModel.isAdmin,
                                currentUserId = viewModel.currentUserId,
                                onBack = { navController.popBackStack() },
                                onSelectFilter = viewModel::selectLetterFilter,
                                onOpenSubmitSheet = {
                                    viewModel.clearFormError()
                                    showSubmitLetter = true
                                },
                                onRequestSignIn = onAdminSignIn,
                                onProcessRequest = { item ->
                                    viewModel.clearFormError()
                                    processingLetter = item
                                },
                                onDeleteRequest = { id ->
                                    pendingDelete = PendingDelete.LetterRequest(id)
                                },
                                onShowMessage = showToast
                            )
                        }

                        composable(Routes.ROUTE_LAPAK) {
                            LapakWargaScreen(
                                uiState = lapakState,
                                isSignedIn = viewModel.isSignedIn,
                                isAdmin = viewModel.isAdmin,
                                onBack = { navController.popBackStack() },
                                onSelectCategory = viewModel::selectLapakCategory,
                                onSelectTab = viewModel::selectLapakTab,
                                onSearchQueryChange = viewModel::updateLapakSearchQuery,
                                onOpenSubmit = {
                                    if (!viewModel.isSignedIn) {
                                        showToast("Silakan masuk dengan akun Google untuk mempromosikan usaha.")
                                        onAdminSignIn()
                                    } else {
                                        viewModel.clearFormError()
                                        editingLapakItem = null
                                        showLapakForm = true
                                    }
                                },
                                onItemClick = { item -> selectedLapakItem = item }
                            )
                        }

                        composable(
                            route = Routes.ROUTE_ARTICLE_DETAIL,
                            arguments = listOf(navArgument("articleId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val articleId = backStackEntry.arguments?.getString("articleId").orEmpty()
                            val article = allArticles.firstOrNull { it.id == articleId }
                            val related = allArticles.filterNot { it.id == articleId }
                            ArticleDetailScreen(
                                article = article,
                                relatedArticles = related,
                                canDelete = article != null && viewModel.canModify(article.authorUid),
                                onBack = { navController.popBackStack() },
                                onBookmarkToggle = handleBookmarkToggle,
                                onEdit = { target ->
                                    viewModel.clearFormError()
                                    editingArticle = target
                                    pendingArticleDraft = null
                                    showCreateArticle = true
                                },
                                onDelete = { id ->
                                    pendingDelete = PendingDelete.Article(id, popAfter = true)
                                },
                                onRelatedClick = { relatedId ->
                                    navController.navigate(Routes.articleDetail(relatedId))
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateArticle) {
        val currentEdit = editingArticle
        CreateArticleSheet(
            defaultAuthorName = viewModel.currentUserDisplayName ?: "Redaksi Warta Desa",
            isSubmitting = isSubmitting,
            errorMessage = formError,
            editingArticle = currentEdit,
            initialDraft = if (currentEdit == null) pendingArticleDraft else null,
            availableDrafts = if (currentEdit == null) unpublishedArticleDrafts else emptyList(),
            onDismiss = {
                showCreateArticle = false
                editingArticle = null
                pendingArticleDraft = null
            },
            onSubmit = { title, summary, content, category, author, role, preset, imageUrl, featured ->
                if (currentEdit != null) {
                    viewModel.updateArticle(
                        articleId = currentEdit.id,
                        title = title,
                        summary = summary,
                        content = content,
                        category = category,
                        authorName = author,
                        authorRole = role,
                        drawableKey = preset,
                        imageUrl = imageUrl,
                        featured = featured,
                        onSuccess = {
                            showCreateArticle = false
                            editingArticle = null
                            pendingArticleDraft = null
                            showToast("Perubahan berita berhasil disimpan!")
                        }
                    )
                } else {
                    viewModel.publishArticle(
                        title = title,
                        summary = summary,
                        content = content,
                        category = category,
                        authorName = author,
                        authorRole = role,
                        drawableKey = preset,
                        imageUrl = imageUrl,
                        featured = featured,
                        onSuccess = {
                            showCreateArticle = false
                            pendingArticleDraft = null
                            showToast("Berita berhasil dipublikasikan ke Firestore!")
                        }
                    )
                }
            }
        )
    }

    if (showCreateAnnouncement) {
        val currentEdit = editingAnnouncement
        CreateAnnouncementSheet(
            isSubmitting = isSubmitting,
            errorMessage = formError,
            editingAnnouncement = currentEdit,
            onDismiss = {
                showCreateAnnouncement = false
                editingAnnouncement = null
            },
            onSubmit = { title, body, category, priority, issuer, eventDate, location, pinned ->
                if (currentEdit != null) {
                    viewModel.updateAnnouncement(
                        id = currentEdit.id,
                        title = title,
                        body = body,
                        category = category,
                        priority = priority,
                        issuer = issuer,
                        eventDate = eventDate,
                        location = location,
                        pinned = pinned,
                        onSuccess = {
                            showCreateAnnouncement = false
                            editingAnnouncement = null
                            showToast("Perubahan pengumuman disimpan!")
                        }
                    )
                } else {
                    viewModel.publishAnnouncement(
                        title = title,
                        body = body,
                        category = category,
                        priority = priority,
                        issuer = issuer,
                        eventDate = eventDate,
                        location = location,
                        pinned = pinned,
                        onSuccess = {
                            showCreateAnnouncement = false
                            showToast("Pengumuman berhasil dikirim ke warga!")
                        }
                    )
                }
            }
        )
    }

    if (showCreateGallery) {
        val currentEdit = editingGalleryItem
        CreateGallerySheet(
            defaultPhotographer = viewModel.currentUserDisplayName ?: "Tim Dokumentasi Desa",
            isSubmitting = isSubmitting,
            errorMessage = formError,
            editingGalleryItem = currentEdit,
            onDismiss = {
                showCreateGallery = false
                editingGalleryItem = null
            },
            onSubmit = { title, caption, category, photographer, location, preset, imageUrl ->
                if (currentEdit != null) {
                    viewModel.updateGalleryItem(
                        id = currentEdit.id,
                        title = title,
                        caption = caption,
                        category = category,
                        photographer = photographer,
                        location = location,
                        drawableKey = preset,
                        imageUrl = imageUrl,
                        onSuccess = {
                            showCreateGallery = false
                            editingGalleryItem = null
                            showToast("Perubahan dokumentasi disimpan!")
                        }
                    )
                } else {
                    viewModel.publishGalleryItem(
                        title = title,
                        caption = caption,
                        category = category,
                        photographer = photographer,
                        location = location,
                        drawableKey = preset,
                        imageUrl = imageUrl,
                        onSuccess = {
                            showCreateGallery = false
                            showToast("Dokumentasi ditambahkan ke galeri cloud!")
                        }
                    )
                }
            }
        )
    }

    if (showCreateCashEntry) {
        val currentEdit = editingCashEntry
        CreateCashEntrySheet(
            isSubmitting = isSubmitting,
            errorMessage = formError,
            editingEntry = currentEdit,
            onDismiss = {
                showCreateCashEntry = false
                editingCashEntry = null
            },
            onSubmit = { title, entryType, category, amount, dateLabel, unitLabel, note ->
                if (currentEdit != null) {
                    viewModel.updateCashEntry(
                        id = currentEdit.id,
                        title = title,
                        entryType = entryType,
                        category = category,
                        amount = amount,
                        dateLabel = dateLabel,
                        unitLabel = unitLabel,
                        note = note,
                        onSuccess = {
                            showCreateCashEntry = false
                            editingCashEntry = null
                            showToast("Perubahan transaksi kas disimpan!")
                        }
                    )
                } else {
                    viewModel.createCashEntry(
                        title = title,
                        entryType = entryType,
                        category = category,
                        amount = amount,
                        dateLabel = dateLabel,
                        unitLabel = unitLabel,
                        note = note,
                        onSuccess = {
                            showCreateCashEntry = false
                            showToast("Transaksi kas RT berhasil dicatat!")
                        }
                    )
                }
            }
        )
    }

    if (showCreateOfficial) {
        val currentEdit = editingOfficial
        CreateOfficialSheet(
            isSubmitting = isSubmitting,
            errorMessage = formError,
            editingOfficial = currentEdit,
            onDismiss = {
                showCreateOfficial = false
                editingOfficial = null
            },
            onSubmit = { name, roleTitle, scopeLevel, unitLabel, notes, sortOrder, photoUrl ->
                if (currentEdit != null) {
                    viewModel.updateOfficial(
                        id = currentEdit.id,
                        name = name,
                        roleTitle = roleTitle,
                        scopeLevel = scopeLevel,
                        unitLabel = unitLabel,
                        notes = notes,
                        sortOrder = sortOrder,
                        photoUrl = photoUrl,
                        onSuccess = {
                            showCreateOfficial = false
                            editingOfficial = null
                            showToast("Data pengurus berhasil diperbarui!")
                        }
                    )
                } else {
                    viewModel.createOfficial(
                        name = name,
                        roleTitle = roleTitle,
                        scopeLevel = scopeLevel,
                        unitLabel = unitLabel,
                        notes = notes,
                        sortOrder = sortOrder,
                        photoUrl = photoUrl,
                        onSuccess = {
                            showCreateOfficial = false
                            showToast("Data pengurus berhasil ditambahkan!")
                        }
                    )
                }
            }
        )
    }

    if (showEditRwProfile) {
        EditRwProfileSheet(
            currentProfile = rwProfileState.profile,
            isSubmitting = isSubmitting,
            errorMessage = formError,
            onDismiss = { showEditRwProfile = false },
            onSubmit = { rwTitle, chairName, vision, mission, history, areaNote, mapsUrl ->
                viewModel.saveRwProfile(
                    rwTitle = rwTitle,
                    chairName = chairName,
                    vision = vision,
                    mission = mission,
                    history = history,
                    areaNote = areaNote,
                    mapsUrl = mapsUrl,
                    onSuccess = {
                        showEditRwProfile = false
                        showToast("Profil lengkap RW berhasil disimpan!")
                    }
                )
            }
        )
    }

    if (showCreateRtUnit) {
        val currentEdit = editingRtUnit
        CreateRtUnitSheet(
            isSubmitting = isSubmitting,
            errorMessage = formError,
            editingUnit = currentEdit,
            onDismiss = {
                showCreateRtUnit = false
                editingRtUnit = null
            },
            onSubmit = { unitName, locationNote, mapsUrl, kk, male, female, total, sortOrder ->
                if (currentEdit != null) {
                    viewModel.updateRtUnit(
                        id = currentEdit.id,
                        unitName = unitName,
                        locationNote = locationNote,
                        mapsUrl = mapsUrl,
                        kkCount = kk,
                        maleCount = male,
                        femaleCount = female,
                        residentCount = total,
                        sortOrder = sortOrder,
                        onSuccess = {
                            showCreateRtUnit = false
                            editingRtUnit = null
                            showToast("Data RT & statistik berhasil diperbarui!")
                        }
                    )
                } else {
                    viewModel.createRtUnit(
                        unitName = unitName,
                        locationNote = locationNote,
                        mapsUrl = mapsUrl,
                        kkCount = kk,
                        maleCount = male,
                        femaleCount = female,
                        residentCount = total,
                        sortOrder = sortOrder,
                        onSuccess = {
                            showCreateRtUnit = false
                            showToast("Titik & data RT berhasil ditambahkan!")
                        }
                    )
                }
            }
        )
    }

    if (showSubmitComplaint) {
        SubmitComplaintSheet(
            defaultReporterName = viewModel.currentUserDisplayName ?: "Warga Gondangan",
            isSubmitting = isSubmitting,
            errorMessage = formError,
            onDismiss = { showSubmitComplaint = false },
            onSubmit = { reporterName, title, desc, category, unitLabel, imageUrl ->
                viewModel.submitComplaint(
                    reporterName = reporterName,
                    title = title,
                    description = desc,
                    category = category,
                    unitLabel = unitLabel,
                    imageUrl = imageUrl,
                    onSuccess = { ticketCode ->
                        showSubmitComplaint = false
                        showToast("Aduan terkirim! Kode tiket: $ticketCode (menunggu verifikasi admin).")
                    }
                )
            }
        )
    }

    val modTarget = moderatingComplaint
    if (modTarget != null) {
        ModerateComplaintSheet(
            complaint = modTarget,
            isSubmitting = isSubmitting,
            errorMessage = formError,
            onDismiss = { moderatingComplaint = null },
            onSubmit = { status, isPublic, reply ->
                viewModel.moderateComplaint(
                    id = modTarget.id,
                    status = status,
                    isPublic = isPublic,
                    adminReply = reply,
                    onSuccess = {
                        moderatingComplaint = null
                        showToast("Status & tanggapan aduan berhasil diperbarui!")
                    }
                )
            }
        )
    }

    val letterTarget = processingLetter
    if (letterTarget != null) {
        ProcessLetterRequestSheet(
            item = letterTarget,
            isSubmitting = isSubmitting,
            errorMessage = formError,
            onDismiss = { processingLetter = null },
            onSave = { status, letterNumber, adminNote ->
                viewModel.updateLetterRequestStatus(
                    id = letterTarget.id,
                    status = status,
                    letterNumber = letterNumber,
                    adminNote = adminNote,
                    onSuccess = {
                        processingLetter = null
                        showToast("Status & nomor surat berhasil diperbarui!")
                    }
                )
            }
        )
    }

    if (showSubmitLetter) {
        SubmitLetterRequestSheet(
            defaultName = viewModel.currentUserDisplayName ?: "",
            isSubmitting = isSubmitting,
            errorMessage = formError,
            onDismiss = { showSubmitLetter = false },
            onSubmit = { name, type, purpose, unit, amount, url ->
                viewModel.submitLetterRequest(
                    requesterName = name,
                    letterType = type,
                    purpose = purpose,
                    unitLabel = unit,
                    requestedAmount = amount,
                    attachmentUrl = url,
                    onSuccess = { ticketCode ->
                        showSubmitLetter = false
                        showToast("Pengajuan terkirim! Kode tiket: $ticketCode")
                    }
                )
            }
        )
    }

    if (showLapakForm) {
        val currentEdit = editingLapakItem
        LapakItemFormSheet(
            defaultSellerName = viewModel.currentUserDisplayName.orEmpty(),
            isAdmin = viewModel.isAdmin,
            isSubmitting = isSubmitting,
            errorMessage = formError,
            editingItem = currentEdit,
            onDismiss = {
                showLapakForm = false
                editingLapakItem = null
            },
            onSubmit = { title, desc, cat, price, unit, seller, wa, imgUrl, available ->
                if (currentEdit != null) {
                    viewModel.updateLapakItem(
                        id = currentEdit.id,
                        title = title,
                        description = desc,
                        category = cat,
                        price = price,
                        unitLabel = unit,
                        sellerName = seller,
                        whatsappNumber = wa,
                        imageUrl = imgUrl,
                        drawableKey = currentEdit.drawableKey,
                        isAvailable = available,
                        isApproved = if (viewModel.isAdmin) currentEdit.isApproved else null,
                        onSuccess = {
                            showLapakForm = false
                            editingLapakItem = null
                            showToast("Produk lapak berhasil diperbarui!")
                        }
                    )
                } else {
                    viewModel.submitLapakItem(
                        title = title,
                        description = desc,
                        category = cat,
                        price = price,
                        unitLabel = unit,
                        sellerName = seller,
                        whatsappNumber = wa,
                        imageUrl = imgUrl,
                        drawableKey = "posyandu_warga",
                        isAvailable = available,
                        onSuccess = { autoApproved ->
                            showLapakForm = false
                            showToast(
                                if (autoApproved) "Produk berhasil tayang di Lapak Warga!"
                                else "Produk terkirim & menunggu persetujuan admin."
                            )
                        }
                    )
                }
            }
        )
    }

    selectedLapakItem?.let { item ->
        val latest = lapakState.allItems.firstOrNull { it.id == item.id } ?: item
        LapakDetailSheet(
            item = latest,
            isAdmin = viewModel.isAdmin,
            isOwner = viewModel.currentUserId != null && latest.ownerUid == viewModel.currentUserId,
            onDismiss = { selectedLapakItem = null },
            onEdit = {
                selectedLapakItem = null
                viewModel.clearFormError()
                editingLapakItem = latest
                showLapakForm = true
            },
            onToggleApproval = { approve ->
                viewModel.setLapakApproval(latest.id, approve, latest.isAvailable) { msg ->
                    selectedLapakItem = null
                    showToast(msg)
                }
            },
            onDelete = {
                selectedLapakItem = null
                pendingDelete = PendingDelete.Lapak(latest.id)
            },
            onShowMessage = showToast
        )
    }

    val deleteTarget = pendingDelete
    if (deleteTarget != null) {
        val (title, message) = when (deleteTarget) {
            is PendingDelete.Article -> "Hapus Berita?" to "Berita ini akan dihapus permanen dari portal warga dan tidak dapat dikembalikan."
            is PendingDelete.Announcement -> "Hapus Pengumuman?" to "Pengumuman ini akan dihapus permanen dari papan informasi RW."
            is PendingDelete.Gallery -> "Hapus Dokumentasi?" to "Foto kegiatan ini akan dihapus permanen dari galeri kegiatan."
            is PendingDelete.CashEntry -> "Hapus Transaksi Kas?" to "Catatan transaksi kas RT ini akan dihapus permanen dan saldo akhir akan disesuaikan."
            is PendingDelete.Official -> "Hapus Pengurus?" to "Data pengurus ini akan dihapus dari struktur RW/RT."
            is PendingDelete.RtUnit -> "Hapus Titik RT?" to "Titik lokasi peta dan data statistik RT ini akan dihapus permanen."
            is PendingDelete.Complaint -> "Hapus Aduan?" to "Laporan pengaduan ini akan dihapus permanen."
            is PendingDelete.LetterRequest -> "Hapus Pengajuan Surat?" to "Pengajuan surat ini akan dihapus permanen."
            is PendingDelete.Lapak -> "Hapus Produk Lapak?" to "Produk ini akan dihapus permanen dari etalase Lapak Warga."
        }
        ConfirmDeleteDialog(
            title = title,
            message = message,
            onDismiss = { pendingDelete = null },
            onConfirm = {
                pendingDelete = null
                when (deleteTarget) {
                    is PendingDelete.Article -> viewModel.deleteArticle(deleteTarget.id) { msg ->
                        showToast(msg)
                        if (deleteTarget.popAfter) {
                            navController.popBackStack()
                        }
                    }
                    is PendingDelete.Announcement -> viewModel.deleteAnnouncement(deleteTarget.id, showToast)
                    is PendingDelete.Gallery -> viewModel.deleteGalleryItem(deleteTarget.id, showToast)
                    is PendingDelete.CashEntry -> viewModel.deleteCashEntry(deleteTarget.id, showToast)
                    is PendingDelete.Official -> viewModel.deleteOfficial(deleteTarget.id, showToast)
                    is PendingDelete.RtUnit -> viewModel.deleteRtUnit(deleteTarget.id, showToast)
                    is PendingDelete.Complaint -> viewModel.deleteComplaint(deleteTarget.id, showToast)
                    is PendingDelete.LetterRequest -> viewModel.deleteLetterRequest(deleteTarget.id, showToast)
                    is PendingDelete.Lapak -> viewModel.deleteLapakItem(deleteTarget.id, showToast)
                }
            }
        )
    }
}
