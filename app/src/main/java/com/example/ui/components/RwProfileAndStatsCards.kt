package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.firebase.RtUnitItem
import com.example.ui.viewmodel.RtUnitsUiState
import com.example.ui.viewmodel.RwProfileUiState

@Composable
fun RwVisionMissionCard(
    profileState: RwProfileUiState,
    isAdmin: Boolean,
    onEditProfile: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val profile = profileState.profile
    val missionLines = remember(profile.mission) {
        profile.mission
            .lines()
            .map { it.trim().removePrefix("-").removePrefix("•").trim() }
            .filter { it.isNotEmpty() }
    }
    val hasAnyContent = profile.vision.isNotBlank() ||
        missionLines.isNotEmpty() ||
        profile.history.isNotBlank() ||
        profile.areaNote.isNotBlank() ||
        profile.mapsUrl.isNotBlank()

    ProfileCardContainer(
        icon = Icons.Outlined.MenuBook,
        title = "Visi, Misi & Profil RW",
        trailingAction = if (isAdmin) {
            {
                IconButton(
                    onClick = onEditProfile,
                    modifier = Modifier.testTag("info_edit_rw_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit profil lengkap RW",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            null
        }
    ) {
        if (!hasAnyContent) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Visi, misi & sejarah singkat RW belum diisi.",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isAdmin) {
                            "Ketuk tombol di bawah untuk melengkapi visi, misi, sejarah singkat, batas wilayah, dan tautan Google Maps RW."
                        } else {
                            "Profil lengkap RW akan tampil di sini setelah dilengkapi oleh admin portal."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            if (profile.vision.isNotBlank()) {
                Text(
                    text = "Visi",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "“${profile.vision}”",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (missionLines.isNotEmpty()) {
                if (profile.vision.isNotBlank()) Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Misi",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    missionLines.forEachIndexed { idx, line ->
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = (idx + 1).toString(),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (profile.history.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Sejarah Singkat",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = profile.history,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (profile.areaNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = profile.areaNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (profile.mapsUrl.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        if (!openExternalUrl(context, profile.mapsUrl)) {
                            onShowMessage("Tidak dapat membuka tautan peta.")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("info_open_rw_maps_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Buka Peta Wilayah RW")
                }
            }
        }

        if (isAdmin) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onEditProfile,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("info_edit_rw_profile_cta")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (hasAnyContent) "Perbarui Profil RW" else "Lengkapi Visi, Misi & Peta RW")
            }
        }
    }
}

@Composable
fun ResidentStatsChartCard(
    rtUnitsState: RtUnitsUiState,
    isAdmin: Boolean,
    onAddUnit: () -> Unit
) {
    var selectedMetric by remember { mutableStateOf("RESIDENTS") } // "RESIDENTS" | "KK"

    ProfileCardContainer(
        icon = Icons.Outlined.BarChart,
        title = "Statistik Warga per RT"
    ) {
        if (!rtUnitsState.hasAnyPopulationData) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Dalam Tahap Pendataan",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Angka pasti jumlah KK dan warga per RT belum ditampilkan agar tetap akurat. Begitu admin mengisi angka resmi di daftar RT, grafik batang akan muncul otomatis di sini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isAdmin) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onAddUnit,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("stats_add_rt_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Input Data / Statistik RT")
                }
            }
        } else {
            // Summary KPI pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMiniCard(
                    value = rtUnitsState.totalResidents.toString(),
                    label = "Total Warga",
                    modifier = Modifier.weight(1f)
                )
                KpiMiniCard(
                    value = rtUnitsState.totalKk.toString(),
                    label = "Total KK",
                    modifier = Modifier.weight(1f)
                )
                if (rtUnitsState.totalMale > 0 || rtUnitsState.totalFemale > 0) {
                    KpiMiniCard(
                        value = rtUnitsState.totalMale.toString(),
                        label = "Laki-laki",
                        modifier = Modifier.weight(1f)
                    )
                    KpiMiniCard(
                        value = rtUnitsState.totalFemale.toString(),
                        label = "Perempuan",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Gender ratio bar when L/P data is available
            if (rtUnitsState.totalMale > 0 || rtUnitsState.totalFemale > 0) {
                val genderSum = (rtUnitsState.totalMale + rtUnitsState.totalFemale).coerceAtLeast(1)
                val maleRatio = (rtUnitsState.totalMale.toFloat() / genderSum.toFloat()).coerceIn(0f, 1f)
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(maleRatio)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val malePct = (maleRatio * 100).toInt()
                    Text(
                        text = "Laki-laki $malePct%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Perempuan ${100 - malePct}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedMetric == "RESIDENTS",
                    onClick = { selectedMetric = "RESIDENTS" },
                    label = { Text("Warga") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("stats_metric_residents")
                )
                FilterChip(
                    selected = selectedMetric == "KK",
                    onClick = { selectedMetric = "KK" },
                    label = { Text("Kepala Keluarga (KK)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("stats_metric_kk")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            val chartUnits = rtUnitsState.units.filter { it.hasPopulationStats }
            val maxValue = chartUnits.maxOfOrNull { unit ->
                if (selectedMetric == "KK") {
                    unit.kkCount
                } else {
                    if (unit.residentCount > 0) unit.residentCount else (unit.maleCount + unit.femaleCount)
                }
            }?.coerceAtLeast(1) ?: 1

            val barColor = if (selectedMetric == "KK") {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.primary
            }
            val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                chartUnits.forEach { unit ->
                    val value = if (selectedMetric == "KK") {
                        unit.kkCount
                    } else {
                        if (unit.residentCount > 0) unit.residentCount else (unit.maleCount + unit.femaleCount)
                    }
                    val fraction = (value.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = unit.unitName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedMetric == "KK") "$value KK" else "$value jiwa",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = barColor
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                        ) {
                            val corner = CornerRadius(size.height / 2f, size.height / 2f)
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset.Zero,
                                size = size,
                                cornerRadius = corner
                            )
                            if (fraction > 0f) {
                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset.Zero,
                                    size = Size(width = size.width * fraction, height = size.height),
                                    cornerRadius = corner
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
fun RtLocationsCard(
    rtUnitsState: RtUnitsUiState,
    isAdmin: Boolean,
    onAddUnit: () -> Unit,
    onEditUnit: (RtUnitItem) -> Unit,
    onDeleteUnit: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    ProfileCardContainer(
        icon = Icons.Outlined.Map,
        title = "Peta & Titik Lokasi RT"
    ) {
        if (rtUnitsState.units.isEmpty()) {
            Text(
                text = if (isAdmin) {
                    "Belum ada titik lokasi RT. Tambahkan RT beserta tautan Google Maps (dan angka KK/warga jika sudah siap)."
                } else {
                    "Daftar titik lokasi RT akan ditampilkan di sini setelah ditambahkan oleh admin."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rtUnitsState.units.forEach { unit ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocationOn,
                                            contentDescription = null,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = unit.unitName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (unit.locationNote.isNotBlank()) {
                                        Text(
                                            text = unit.locationNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val statsLabel = if (unit.hasPopulationStats) {
                                        val total = if (unit.residentCount > 0) unit.residentCount else (unit.maleCount + unit.femaleCount)
                                        buildString {
                                            if (unit.kkCount > 0) append("${unit.kkCount} KK")
                                            if (unit.kkCount > 0 && total > 0) append(" • ")
                                            if (total > 0) append("$total jiwa")
                                        }
                                    } else {
                                        "Statistik: masih pendataan"
                                    }
                                    Text(
                                        text = statsLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (isAdmin) {
                                    IconButton(
                                        onClick = { onEditUnit(unit) },
                                        modifier = Modifier.testTag("rt_unit_edit_${unit.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Edit data RT",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteUnit(unit.id) },
                                        modifier = Modifier.testTag("rt_unit_delete_${unit.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Hapus data RT",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }

                            if (unit.mapsUrl.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        if (!openExternalUrl(context, unit.mapsUrl)) {
                                            onShowMessage("Tidak dapat membuka Google Maps.")
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("rt_unit_maps_${unit.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Buka Peta ${unit.unitName}")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onAddUnit,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("info_add_rt_unit_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tambah Titik / Data RT")
            }
        }
    }
}

@Composable
private fun KpiMiniCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileCardContainer(
    icon: ImageVector,
    title: String,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                trailingAction?.invoke()
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
