package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.firebase.RtUnitItem
import com.example.data.firebase.RwProfileItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRwProfileSheet(
    currentProfile: RwProfileItem,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (
        rwTitle: String,
        chairName: String,
        vision: String,
        mission: String,
        history: String,
        areaNote: String,
        mapsUrl: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var rwTitle by remember(currentProfile.id) { mutableStateOf(currentProfile.rwTitle) }
    var chairName by remember(currentProfile.id) { mutableStateOf(currentProfile.chairName) }
    var vision by remember(currentProfile.id) { mutableStateOf(currentProfile.vision) }
    var mission by remember(currentProfile.id) { mutableStateOf(currentProfile.mission) }
    var history by remember(currentProfile.id) { mutableStateOf(currentProfile.history) }
    var areaNote by remember(currentProfile.id) { mutableStateOf(currentProfile.areaNote) }
    var mapsUrl by remember(currentProfile.id) { mutableStateOf(currentProfile.mapsUrl) }
    var localError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Profil Lengkap RW",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = rwTitle,
                onValueChange = { rwTitle = it; localError = null },
                label = { Text("Nama RW") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("rw_profile_title_input")
            )
            OutlinedTextField(
                value = chairName,
                onValueChange = { chairName = it; localError = null },
                label = { Text("Nama Ketua RW") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("rw_profile_chair_input")
            )
            OutlinedTextField(
                value = vision,
                onValueChange = { vision = it },
                label = { Text("Visi RW") },
                placeholder = { Text("Tuliskan cita-cita / visi lingkungan RW…") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("rw_profile_vision_input")
            )
            OutlinedTextField(
                value = mission,
                onValueChange = { mission = it },
                label = { Text("Misi RW (1 poin per baris)") },
                placeholder = { Text("Menjaga kerukunan warga\nMeningkatkan kebersihan & keamanan") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth().testTag("rw_profile_mission_input")
            )
            OutlinedTextField(
                value = history,
                onValueChange = { history = it },
                label = { Text("Sejarah Singkat RW (opsional)") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = areaNote,
                onValueChange = { areaNote = it },
                label = { Text("Keterangan / Batas Wilayah (opsional)") },
                placeholder = { Text("Mis. RT 013 Moyogan & RT 014 Gondangan, Desa Somokaton, Kec. Karangnongko, Klaten 57483") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = mapsUrl,
                onValueChange = { mapsUrl = it; localError = null },
                label = { Text("Tautan Google Maps RW (HTTPS, opsional)") },
                placeholder = { Text("https://maps.app.goo.gl/...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("rw_profile_maps_input")
            )

            val displayedError = localError ?: errorMessage
            if (!displayedError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayedError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    val cleanMaps = mapsUrl.trim()
                    when {
                        rwTitle.trim().length < 2 -> localError = "Nama RW minimal 2 karakter."
                        chairName.trim().length < 2 -> localError = "Nama Ketua RW minimal 2 karakter."
                        cleanMaps.isNotEmpty() && !cleanMaps.startsWith("https://", ignoreCase = true) ->
                            localError = "Tautan Google Maps harus diawali https://"
                        else -> onSubmit(
                            rwTitle.trim(),
                            chairName.trim(),
                            vision.trim(),
                            mission.trim(),
                            history.trim(),
                            areaNote.trim(),
                            cleanMaps
                        )
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("rw_profile_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Menyimpan…")
                } else {
                    Text("Simpan Profil RW")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRtUnitSheet(
    isSubmitting: Boolean,
    errorMessage: String?,
    editingUnit: RtUnitItem? = null,
    onDismiss: () -> Unit,
    onSubmit: (
        unitName: String,
        locationNote: String,
        mapsUrl: String,
        kkCount: Int,
        maleCount: Int,
        femaleCount: Int,
        residentCount: Int,
        sortOrder: Int
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingUnit != null

    var unitName by remember(editingUnit?.id) { mutableStateOf(editingUnit?.unitName.orEmpty()) }
    var locationNote by remember(editingUnit?.id) { mutableStateOf(editingUnit?.locationNote.orEmpty()) }
    var mapsUrl by remember(editingUnit?.id) { mutableStateOf(editingUnit?.mapsUrl.orEmpty()) }
    var kkText by remember(editingUnit?.id) {
        mutableStateOf(editingUnit?.kkCount?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var maleText by remember(editingUnit?.id) {
        mutableStateOf(editingUnit?.maleCount?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var femaleText by remember(editingUnit?.id) {
        mutableStateOf(editingUnit?.femaleCount?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var totalText by remember(editingUnit?.id) {
        mutableStateOf(editingUnit?.residentCount?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var sortOrderText by remember(editingUnit?.id) {
        mutableStateOf((editingUnit?.sortOrder ?: 10).toString())
    }
    var localError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isEditing) "Edit Titik & Statistik RT" else "Tambah Titik / Data RT",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = unitName,
                    onValueChange = { unitName = it; localError = null },
                    label = { Text("Nama RT / Titik") },
                    placeholder = { Text("RT 013 Moyogan / RT 014 Gondangan") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("rt_unit_name_input")
                )
                OutlinedTextField(
                    value = sortOrderText,
                    onValueChange = { raw -> sortOrderText = raw.filter { it.isDigit() }.take(3) },
                    label = { Text("Urutan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.width(96.dp)
                )
            }

            OutlinedTextField(
                value = locationNote,
                onValueChange = { locationNote = it },
                label = { Text("Alamat / Patokan Lokasi (opsional)") },
                placeholder = { Text("Mis. Pos Kamling / Jl. Gondangan") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = mapsUrl,
                onValueChange = { mapsUrl = it; localError = null },
                label = { Text("Tautan Google Maps (HTTPS, opsional)") },
                placeholder = { Text("https://maps.app.goo.gl/...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("rt_unit_maps_input")
            )

            Text(
                text = "Statistik Resmi Warga (kosongkan jika belum didata)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = kkText,
                    onValueChange = { raw -> kkText = raw.filter { it.isDigit() }.take(5) },
                    label = { Text("Jumlah KK") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("rt_unit_kk_input")
                )
                OutlinedTextField(
                    value = totalText,
                    onValueChange = { raw -> totalText = raw.filter { it.isDigit() }.take(6) },
                    label = { Text("Total Warga") },
                    placeholder = { Text("Otomatis L+P") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("rt_unit_total_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = maleText,
                    onValueChange = { raw -> maleText = raw.filter { it.isDigit() }.take(6) },
                    label = { Text("Laki-laki") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = femaleText,
                    onValueChange = { raw -> femaleText = raw.filter { it.isDigit() }.take(6) },
                    label = { Text("Perempuan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            val displayedError = localError ?: errorMessage
            if (!displayedError.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayedError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    val cleanMaps = mapsUrl.trim()
                    val kk = kkText.toIntOrNull() ?: 0
                    val male = maleText.toIntOrNull() ?: 0
                    val female = femaleText.toIntOrNull() ?: 0
                    val total = totalText.toIntOrNull() ?: (male + female)
                    val sortOrder = sortOrderText.toIntOrNull() ?: 10
                    when {
                        unitName.trim().length < 2 -> localError = "Nama RT / lokasi minimal 2 karakter."
                        cleanMaps.isNotEmpty() && !cleanMaps.startsWith("https://", ignoreCase = true) ->
                            localError = "Tautan Google Maps harus diawali https://"
                        sortOrder !in 1..999 -> localError = "Urutan harus antara 1 sampai 999."
                        else -> onSubmit(
                            unitName.trim(),
                            locationNote.trim(),
                            cleanMaps,
                            kk,
                            male,
                            female,
                            total,
                            sortOrder
                        )
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("rt_unit_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Menyimpan…")
                } else {
                    Text(if (isEditing) "Simpan Perubahan" else "Simpan Data RT")
                }
            }
        }
    }
}
