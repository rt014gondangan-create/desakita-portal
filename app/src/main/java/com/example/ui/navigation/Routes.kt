package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object Routes {
    const val ROUTE_NEWS = "news"
    const val ROUTE_ANNOUNCEMENTS = "announcements"
    const val ROUTE_GALLERY = "gallery"
    const val ROUTE_CASH = "kas_rt"
    const val ROUTE_INFO = "info"
    const val ROUTE_SAVED = "saved"
    const val ROUTE_COMPLAINTS = "pengaduan"
    const val ROUTE_LETTERS = "layanan_surat"
    const val ROUTE_LAPAK = "lapak_warga"
    const val ROUTE_ARTICLE_DETAIL = "article_detail/{articleId}"

    fun articleDetail(articleId: String): String = "article_detail/$articleId"
}

enum class TopLevelDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    NEWS(
        route = Routes.ROUTE_NEWS,
        labelRes = R.string.nav_news,
        selectedIcon = Icons.Filled.Newspaper,
        unselectedIcon = Icons.Outlined.Newspaper,
        testTag = "nav_tab_news"
    ),
    ANNOUNCEMENTS(
        route = Routes.ROUTE_ANNOUNCEMENTS,
        labelRes = R.string.nav_announcements,
        selectedIcon = Icons.Filled.Campaign,
        unselectedIcon = Icons.Outlined.Campaign,
        testTag = "nav_tab_announcements"
    ),
    GALLERY(
        route = Routes.ROUTE_GALLERY,
        labelRes = R.string.nav_gallery,
        selectedIcon = Icons.Filled.PhotoLibrary,
        unselectedIcon = Icons.Outlined.PhotoLibrary,
        testTag = "nav_tab_gallery"
    ),
    CASH(
        route = Routes.ROUTE_CASH,
        labelRes = R.string.nav_cash,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_tab_cash"
    ),
    INFO(
        route = Routes.ROUTE_INFO,
        labelRes = R.string.nav_info,
        selectedIcon = Icons.Filled.AccountBalance,
        unselectedIcon = Icons.Outlined.AccountBalance,
        testTag = "nav_tab_info"
    )
}
