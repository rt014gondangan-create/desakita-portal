package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R

private val HeroBannerScrimDeep = Color(0xFF0C261B)
private val HeroBannerScrimMid = Color(0xFF143828)
private val HeroAccentGold = Color(0xFFE9C46A)

@Composable
fun BerandaHeroHeader(
    rwTitle: String,
    chairName: String,
    savedCount: Int,
    unreadAnnouncementsCount: Int,
    resolvedComplaintsCount: Int,
    isSearchActive: Boolean,
    onSearchToggle: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenLetters: () -> Unit,
    onOpenLapak: () -> Unit,
    onOpenComplaints: () -> Unit,
    onOpenKasRt: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayRwTitle = rwTitle.trim().ifEmpty { stringResource(R.string.village_masthead) }
    val displayChair = chairName.trim()

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_rw_hero_banner_1798593428529)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxWidth()) {
        // Panoramic rounded-bottom civic banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 44.dp)
                .height(268.dp)
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(HeroBannerScrimDeep)
        ) {
            AsyncImage(
                model = R.drawable.img_rw_hero_banner_1798593428529,
                contentDescription = stringResource(R.string.beranda_hero_cd, displayRwTitle),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier.fillMaxSize()
            )

            // Directional emerald gradient scrim keeping the pendopo glowing on the right
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to HeroBannerScrimDeep.copy(alpha = 0.90f),
                                0.48f to HeroBannerScrimMid.copy(alpha = 0.72f),
                                0.78f to HeroBannerScrimMid.copy(alpha = 0.34f),
                                1.0f to Color.Black.copy(alpha = 0.18f)
                            )
                        )
                    )
            )

            // Subtle vertical vignette for top actions and bottom contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.38f),
                                0.35f to Color.Transparent,
                                0.72f to HeroBannerScrimDeep.copy(alpha = 0.32f),
                                1.0f to HeroBannerScrimDeep.copy(alpha = 0.86f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 52.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top official crest bar & search/bookmark controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.36f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(HeroAccentGold.copy(alpha = 0.22f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalance,
                                    contentDescription = null,
                                    tint = HeroAccentGold,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.beranda_portal_badge),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.3.sp
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.34f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                        ) {
                            IconButton(
                                onClick = onSearchToggle,
                                modifier = Modifier.testTag("news_search_button")
                            ) {
                                Icon(
                                    imageVector = if (isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                                    contentDescription = stringResource(R.string.news_search_cd),
                                    tint = Color.White
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.34f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                        ) {
                            IconButton(
                                onClick = onOpenSaved,
                                modifier = Modifier.testTag("news_saved_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (savedCount > 0) {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.secondary,
                                                contentColor = MaterialTheme.colorScheme.onSecondary
                                            ) {
                                                Text(text = savedCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (savedCount > 0) {
                                            Icons.Rounded.Bookmark
                                        } else {
                                            Icons.Outlined.BookmarkBorder
                                        },
                                        contentDescription = stringResource(R.string.news_saved_cd),
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Greeting, official title, leadership line & live status chip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(HeroAccentGold)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.beranda_welcome_kicker),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            ),
                            color = HeroAccentGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = displayRwTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 23.sp,
                            lineHeight = 27.sp
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = if (displayChair.isNotEmpty()) {
                            stringResource(R.string.beranda_chair_subtitle, displayChair)
                        } else {
                            stringResource(R.string.village_subtitle)
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White.copy(alpha = 0.90f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LiveCivicStatusPill(
                        unreadAnnouncementsCount = unreadAnnouncementsCount,
                        resolvedComplaintsCount = resolvedComplaintsCount,
                        onClick = {
                            when {
                                unreadAnnouncementsCount > 0 -> onOpenAnnouncements()
                                resolvedComplaintsCount > 0 -> onOpenComplaints()
                                else -> onOpenInfo()
                            }
                        }
                    )
                }
            }
        }

        // Overlapping Quick-Access Service Strip (Menu Cepat)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickServiceTile(
                    icon = Icons.Rounded.Description,
                    label = stringResource(R.string.beranda_menu_letters),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onOpenLetters,
                    testTag = "beranda_quick_letters",
                    modifier = Modifier.weight(1f)
                )
                QuickServiceTile(
                    icon = Icons.Rounded.Storefront,
                    label = stringResource(R.string.beranda_menu_lapak),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = onOpenLapak,
                    testTag = "beranda_quick_lapak",
                    modifier = Modifier.weight(1f)
                )
                QuickServiceTile(
                    icon = Icons.Rounded.Campaign,
                    label = stringResource(R.string.beranda_menu_complaints),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onOpenComplaints,
                    testTag = "beranda_quick_complaints",
                    modifier = Modifier.weight(1f)
                )
                QuickServiceTile(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    label = stringResource(R.string.beranda_menu_cash),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onOpenKasRt,
                    testTag = "beranda_quick_cash",
                    modifier = Modifier.weight(1f)
                )
                QuickServiceTile(
                    icon = Icons.Rounded.LocationCity,
                    label = stringResource(R.string.beranda_menu_info),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = onOpenInfo,
                    testTag = "beranda_quick_info",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LiveCivicStatusPill(
    unreadAnnouncementsCount: Int,
    resolvedComplaintsCount: Int,
    onClick: () -> Unit
) {
    val (icon, tint, label) = when {
        unreadAnnouncementsCount > 0 -> Triple(
            Icons.Rounded.NotificationsActive,
            HeroAccentGold,
            stringResource(R.string.beranda_status_unread, unreadAnnouncementsCount)
        )
        resolvedComplaintsCount > 0 -> Triple(
            Icons.Rounded.CheckCircle,
            Color(0xFF9DE2B7),
            stringResource(R.string.beranda_status_resolved, resolvedComplaintsCount)
        )
        else -> Triple(
            Icons.Rounded.Verified,
            Color(0xFF9DE2B7),
            stringResource(R.string.beranda_status_public_live)
        )
    }

    Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.34f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("beranda_status_pill")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .heightIn(min = 32.dp)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickServiceTile(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0
) {
    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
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
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(containerColor)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
