package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.firebase.DEFAULT_RW_OFFICIALS
import com.example.data.firebase.OfficialItem
import com.example.data.firebase.RW_ADDRESS
import com.example.data.firebase.RW_CHAIR_NAME
import com.example.data.firebase.RW_FULL_ADDRESS
import com.example.data.firebase.RW_TITLE
import com.example.data.firebase.RtUnitItem
import com.example.data.firebase.normalizeImageUrl
import com.example.ui.components.AduanPemdaShortcutCard
import com.example.ui.components.BpjsKesehatanShortcutCard
import com.example.ui.components.CekBansosShortcutCard
import com.example.ui.components.OfficialDetailSheet
import com.example.ui.components.PbbKlatenShortcutCard
import com.example.ui.components.ResidentStatsChartCard
import com.example.ui.components.RtLocationsCard
import com.example.ui.components.RwVisionMissionCard
import com.example.ui.components.copyToClipboard
import com.example.ui.components.shareText
import com.example.ui.viewmodel.OfficialsUiState
import com.example.ui.viewmodel.RtUnitsUiState
import com.example.ui.viewmodel.RwProfileUiState

@Composable
fun InfoDesaScreen(
    isSignedIn: Boolean,
    displayName: String?,
    email: String?,
    photoUrl: String?,
    isAdmin: Boolean,
    isAuthLoading: Boolean,
    authError: String?,
    isSeeding: Boolean,
    articleCount: Int,
    announcementCount: Int,
    galleryCount: Int,
    savedCount: Int,
    officialsState: OfficialsUiState,
    rwProfileState: RwProfileUiState,
    rtUnitsState: RtUnitsUiState,
    onOpenSaved: () -> Unit,
    onOpenKasRt: () -> Unit,
    onOpenLetters: () -> Unit,
    onOpenLapak: () -> Unit,
    onOpenComplaints: () -> Unit,
    onEditRwProfile: () -> Unit,
    onAddRtUnit: () -> Unit,
    onEditRtUnit: (RtUnitItem) -> Unit,
    onDeleteRtUnit: (String) -> Unit,
    onAddOfficial: () -> Unit,
    onEditOfficial: (OfficialItem) -> Unit,
    onDeleteOfficial: (String) -> Unit,
    onSeedKetuaRw: () -> Unit,
    onShowMessage: (String) -> Unit,
    onAdminSignIn: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedOfficial by remember { mutableStateOf<Pair<OfficialItem, Boolean>?>(null) }
    var officialFilter by remember { mutableStateOf("Semua") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "info_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Info RW & Pengurus",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$RW_TITLE • $RW_ADDRESS",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            // Complete RW Profile: Visi, Misi, Sejarah & Peta RW
            item(key = "rw_vision_mission") {
                RwVisionMissionCard(
                    profileState = rwProfileState,
                    isAdmin = isAdmin,
                    onEditProfile = onEditRwProfile,
                    onShowMessage = onShowMessage
                )
            }

            // Priority 1: Struktur Pengurus RW & RT
            item(key = "officials_structure") {
                InfoSectionCard(
                    icon = Icons.Outlined.Groups,
                    title = "Struktur Pengurus RW & RT"
                ) {
                    val existingIds = officialsState.officials.map { it.id }.toSet()
                    val existingKeys = officialsState.officials.map {
                        it.name.trim().lowercase() to it.roleTitle.trim().lowercase()
                    }.toSet()
                    val pendingDefaults = DEFAULT_RW_OFFICIALS.filterNot { spec ->
                        spec.docId in existingIds ||
                            (spec.name.trim().lowercase() to spec.roleTitle.trim().lowercase()) in existingKeys
                    }

                    val allOfficials = remember(officialsState.officials, pendingDefaults) {
                        officialsState.officials.map { it to true } +
                            pendingDefaults.map { spec ->
                                OfficialItem(
                                    id = spec.docId,
                                    authorUid = "",
                                    name = spec.name,
                                    roleTitle = spec.roleTitle,
                                    scopeLevel = spec.scopeLevel,
                                    unitLabel = spec.unitLabel,
                                    notes = spec.notes,
                                    sortOrder = spec.sortOrder,
                                    createdAt = null
                                ) to false
                            }
                    }

                    val filterOptions = listOf("Semua", "RW 007", "RT 014", "RT 013")
                    val filteredOfficials = remember(allOfficials, officialFilter) {
                        when (officialFilter) {
                            "RW 007" -> allOfficials.filter { (o, _) -> o.scopeLevel == "RW" || o.unitLabel.contains("RW", ignoreCase = true) }
                            "RT 014" -> allOfficials.filter { (o, _) -> o.unitLabel.contains("014") || o.unitLabel.contains("Gondangan", ignoreCase = true) }
                            "RT 013" -> allOfficials.filter { (o, _) -> o.unitLabel.contains("013") || o.unitLabel.contains("Moyogan", ignoreCase = true) }
                            else -> allOfficials
                        }
                    }

                    Text(
                        text = "Ketuk kartu pengurus untuk melihat foto profil & detailnya.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filterOptions) { option ->
                            FilterChip(
                                selected = officialFilter == option,
                                onClick = { officialFilter = option },
                                label = { Text(option) },
                                modifier = Modifier.testTag("official_filter_${option.replace(" ", "_").lowercase()}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    if (filteredOfficials.isEmpty()) {
                        Text(
                            text = "Belum ada data pengurus pada filter $officialFilter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredOfficials.forEach { (official, isSynced) ->
                                OfficialRowCard(
                                    official = official,
                                    canModify = isAdmin && isSynced,
                                    onClick = { selectedOfficial = official to isSynced },
                                    onEdit = { onEditOfficial(official) },
                                    onDelete = { onDeleteOfficial(official.id) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Catatan: Untuk RT 013 Moyogan saat ini baru tercantum Ketua RT (Bpk. Heru); pengurus RT 013 Moyogan lainnya akan menyusul setelah perubahan kepengurusan selesai.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (officialsState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = officialsState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (pendingDefaults.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = onSeedKetuaRw,
                                    enabled = !isSeeding,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("info_seed_ketua_rw_button")
                                ) {
                                    Text(
                                        if (isSeeding) "Menyimpan…" else "Simpan Daftar Pengurus ke Cloud (${pendingDefaults.size})"
                                    )
                                }
                            }
                            Button(
                                onClick = onAddOfficial,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("info_add_official_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tambah Pengurus RT / RW")
                            }
                        }
                    }
                }
            }

            // Priority 2: Direct shortcut to Kas RT Transparency
            item(key = "kas_rt_shortcut") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = onOpenKasRt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("info_open_kas_rt_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Transparansi Kas RT",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = "Lihat saldo, pemasukan & pengeluaran kas terbuka",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Buka Kas RT",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            // Shortcut to Citizen Letter Requests & Proposals
            item(key = "layanan_surat_shortcut") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onOpenLetters,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("info_open_letters_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Layanan Surat & Proposal",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Pengantar Berobat, KK, KTP, Nikah, SKTM & Proposal Dana",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Buka Layanan Surat",
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            // Shortcut to Lapak Warga (UMKM)
            item(key = "lapak_warga_shortcut") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onOpenLapak,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("info_open_lapak_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Storefront,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lapak Warga (UMKM)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Promosi kuliner, jasa & produk lokal RT 013 dan RT 014",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Buka Lapak Warga",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Shortcut to Cek Pajak PBB Klaten
            item(key = "pbb_klaten_shortcut") {
                PbbKlatenShortcutCard(
                    onFallbackCopy = {
                        onShowMessage("Tautan pbb-klaten.id disalin ke clipboard.")
                    }
                )
            }

            // Shortcut to Cek BPJS Kesehatan
            item(key = "bpjs_kesehatan_shortcut") {
                BpjsKesehatanShortcutCard(
                    onFallbackCopy = {
                        onShowMessage("Tautan pasti.bpjs-kesehatan.go.id disalin ke clipboard.")
                    }
                )
            }

            // Shortcut to Cek Bansos Kemensos
            item(key = "cek_bansos_shortcut") {
                CekBansosShortcutCard(
                    onFallbackCopy = {
                        onShowMessage("Tautan cekbansos.kemensos.go.id disalin ke clipboard.")
                    }
                )
            }

            // Shortcut to Aduan Pemda Klaten
            item(key = "aduan_pemda_shortcut") {
                AduanPemdaShortcutCard(
                    onFallbackCopy = {
                        onShowMessage("Tautan prokopim.klaten.go.id/contact disalin ke clipboard.")
                    }
                )
            }

            // Shortcut to Citizen Complaints & Aspirations
            item(key = "pengaduan_shortcut") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onOpenComplaints,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("info_open_complaints_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Forum,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pengaduan & Aspirasi Warga",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Kirim laporan lingkungan & pantau tindak lanjut RW",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Buka Pengaduan Warga",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Dynamic resident statistics chart (auto-activates once real numbers per RT are entered)
            item(key = "resident_stats_chart") {
                ResidentStatsChartCard(
                    rtUnitsState = rtUnitsState,
                    isAdmin = isAdmin,
                    onAddUnit = onAddRtUnit
                )
            }

            // RT map / location directory
            item(key = "rt_locations_card") {
                RtLocationsCard(
                    rtUnitsState = rtUnitsState,
                    isAdmin = isAdmin,
                    onAddUnit = onAddRtUnit,
                    onEditUnit = onEditRtUnit,
                    onDeleteUnit = onDeleteRtUnit,
                    onShowMessage = onShowMessage
                )
            }

            item(key = "account_card") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (!isSignedIn) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.AdminPanelSettings,
                                            contentDescription = null,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Mode Baca Publik",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Warga dapat langsung membaca berita, pengumuman, galeri, struktur pengurus, dan kas RT tanpa login.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatPill(count = articleCount, label = "Berita")
                                StatPill(count = announcementCount, label = "Pengumuman")
                                StatPill(count = galleryCount, label = "Foto")
                                StatPill(count = savedCount, label = "Tersimpan")
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = onOpenSaved,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("info_saved_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Berita Tersimpan di HP")
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            if (!authError.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                ) {
                                    Text(
                                        text = authError,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            Button(
                                onClick = onAdminSignIn,
                                enabled = !isAuthLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("info_admin_sign_in_button")
                            ) {
                                if (isAuthLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Menghubungkan…")
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Login,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Masuk Admin Portal (Google)")
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Khusus admin portal RW untuk mengelola berita, pengumuman, galeri, pengurus, dan kas RT.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val initials = (displayName ?: email ?: "WW")
                                    .split(" ", "@")
                                    .filter { it.isNotBlank() }
                                    .take(2)
                                    .map { it.first().uppercaseChar() }
                                    .joinToString("")
                                if (!photoUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = photoUrl,
                                        contentDescription = "Foto profil akun",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = initials.ifEmpty { "WW" },
                                                style = MaterialTheme.typography.titleLarge
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayName?.takeIf { it.isNotBlank() } ?: "Pengguna Google",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = email.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isAdmin) {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.primaryContainer
                                        },
                                        contentColor = if (isAdmin) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.VerifiedUser,
                                                contentDescription = null,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isAdmin) "Admin Portal RW" else "Pembaca (Akun Google)",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }

                            if (!isAdmin) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Akun ini memiliki akses baca & marka buku tersinkron. Hanya akun admin resmi yang dapat mengelola konten dan kas RT.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatPill(count = articleCount, label = "Berita")
                                StatPill(count = announcementCount, label = "Pengumuman")
                                StatPill(count = galleryCount, label = "Foto")
                                StatPill(count = savedCount, label = "Tersimpan")
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenSaved,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("info_saved_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Tersimpan")
                                }
                                OutlinedButton(
                                    onClick = onSignOut,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.secondary
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("info_sign_out_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isAdmin) "Keluar Admin" else "Keluar")
                                }
                            }
                        }
                    }
                }
            }

            item(key = "rw_profile") {
                InfoSectionCard(
                    icon = Icons.Outlined.LocationOn,
                    title = "Tentang Portal $RW_TITLE"
                ) {
                    Text(
                        text = "Warta Warga adalah portal informasi lingkungan $RW_FULL_ADDRESS yang dipimpin oleh $RW_CHAIR_NAME untuk berita, pengumuman, layanan surat, pengaduan, galeri, dan transparansi kas RT.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Terhubung ke Cloud Firestore • Sinkronisasi Real-Time",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(
                                    context,
                                    "Info Portal $RW_TITLE",
                                    "Portal Warta Warga — $RW_FULL_ADDRESS\nKetua RW: $RW_CHAIR_NAME\nAkses baca publik untuk berita, pengumuman, galeri, struktur pengurus & kas RT."
                                )
                                onShowMessage("Info & alamat portal RW berhasil disalin.")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salin Info")
                        }
                        OutlinedButton(
                            onClick = {
                                shareText(
                                    context,
                                    "Warta Warga $RW_TITLE",
                                    "Portal Resmi $RW_FULL_ADDRESS (Ketua RW: $RW_CHAIR_NAME) — pantau berita, pengumuman warga, layanan surat, pengaduan & kas RT."
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bagikan")
                        }
                    }
                }
            }
        }
    }

    selectedOfficial?.let { (official, isSynced) ->
        OfficialDetailSheet(
            official = official,
            isSyncedToCloud = isSynced,
            isAdmin = isAdmin,
            isSeeding = isSeeding,
            onDismiss = { selectedOfficial = null },
            onEdit = {
                selectedOfficial = null
                onEditOfficial(official)
            },
            onDelete = {
                selectedOfficial = null
                onDeleteOfficial(official.id)
            },
            onSyncDefaults = onSeedKetuaRw,
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun OfficialRowCard(
    official: OfficialItem,
    canModify: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isRw = official.scopeLevel == "RW"
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isRw) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            1.dp,
            if (isRw) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("official_card_${official.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val normalizedPhoto = normalizeImageUrl(official.photoUrl)
            Surface(
                shape = CircleShape,
                color = if (isRw) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (isRw) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                border = BorderStroke(
                    1.dp,
                    if (isRw) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    if (normalizedPhoto.isNotEmpty()) {
                        AsyncImage(
                            model = normalizedPhoto,
                            contentDescription = "Foto profil ${official.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isRw) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (isRw) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = official.scopeLevel,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = "${official.roleTitle} • ${official.unitLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = official.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (official.notes.isNotBlank()) {
                    Text(
                        text = official.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (canModify) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("official_edit_${official.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit pengurus",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("official_delete_${official.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Hapus pengurus",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Lihat detail ${official.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun StatPill(count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
