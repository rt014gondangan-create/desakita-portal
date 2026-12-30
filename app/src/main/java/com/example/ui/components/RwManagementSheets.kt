package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.drive.DrivePhotoFolder
import com.example.data.firebase.OfficialItem
import com.example.data.firebase.RW_UNIT_OPTIONS
import com.example.data.firebase.RtCashEntryItem
import com.example.data.firebase.normalizeImageUrl
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val cashCategories = listOf(
    "Iuran Warga",
    "Donasi",
    "Kegiatan",
    "Kebersihan",
    "Keamanan",
    "Pembangunan",
    "Sosial",
    "Lainnya"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCashEntrySheet(
    isSubmitting: Boolean,
    errorMessage: String?,
    editingEntry: RtCashEntryItem? = null,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        entryType: String,
        category: String,
        amount: Long,
        dateLabel: String,
        unitLabel: String,
        note: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingEntry != null
    val todayLabel = remember {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
    }

    var title by remember(editingEntry?.id) { mutableStateOf(editingEntry?.title.orEmpty()) }
    var entryType by remember(editingEntry?.id) { mutableStateOf(editingEntry?.entryType ?: "INCOME") }
    var category by remember(editingEntry?.id) { mutableStateOf(editingEntry?.category ?: cashCategories.first()) }
    var amountText by remember(editingEntry?.id) {
        mutableStateOf(editingEntry?.amount?.toString().orEmpty())
    }
    var dateLabel by remember(editingEntry?.id) {
        mutableStateOf(editingEntry?.dateLabel?.ifBlank { todayLabel } ?: todayLabel)
    }
    var unitLabel by remember(editingEntry?.id) {
        mutableStateOf(editingEntry?.unitLabel?.ifBlank { "RT 014" } ?: "RT 014")
    }
    var note by remember(editingEntry?.id) { mutableStateOf(editingEntry?.note.orEmpty()) }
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
                text = if (isEditing) "Edit Transaksi Kas RT" else "Catat Transaksi Kas RT",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(text = "Jenis Transaksi", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = entryType == "INCOME",
                    onClick = { entryType = "INCOME" },
                    label = { Text("Pemasukan") },
                    modifier = Modifier.testTag("cash_type_income")
                )
                FilterChip(
                    selected = entryType == "EXPENSE",
                    onClick = { entryType = "EXPENSE" },
                    label = { Text("Pengeluaran") },
                    modifier = Modifier.testTag("cash_type_expense")
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    localError = null
                },
                label = { Text("Uraian Transaksi") },
                placeholder = { Text("Mis. Iuran bulanan warga atau beli lampu jalan") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cash_title_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { raw ->
                    amountText = raw.filter { it.isDigit() }.take(10)
                    localError = null
                },
                label = { Text("Nominal (Rp)") },
                placeholder = { Text("Contoh: 50000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                prefix = { Text("Rp ") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cash_amount_input")
            )

            Text(text = "Kategori", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cashCategories) { cat ->
                    FilterChip(
                        selected = cat == category,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = dateLabel,
                    onValueChange = { dateLabel = it },
                    label = { Text("Tanggal") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = unitLabel,
                    onValueChange = { unitLabel = it },
                    label = { Text("Unit / RT") },
                    placeholder = { Text("RT 013 Moyogan / RT 014 Gondangan") },
                    singleLine = true,
                    modifier = Modifier.weight(0.85f)
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan / Keterangan (opsional)") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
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
                    val amount = amountText.toLongOrNull() ?: 0L
                    when {
                        title.trim().length < 3 -> localError = "Uraian transaksi minimal 3 karakter."
                        amount !in 1L..1_000_000_000L -> localError = "Masukkan nominal lebih dari Rp 0."
                        unitLabel.trim().length < 2 -> localError = "Label RT minimal 2 karakter."
                        else -> onSubmit(
                            title.trim(),
                            entryType,
                            category,
                            amount,
                            dateLabel.trim().ifBlank { todayLabel },
                            unitLabel.trim(),
                            note.trim()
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
                    .testTag("cash_submit_button")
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
                    Text(if (isEditing) "Simpan Perubahan" else "Simpan Transaksi")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateOfficialSheet(
    isSubmitting: Boolean,
    errorMessage: String?,
    editingOfficial: OfficialItem? = null,
    onDismiss: () -> Unit,
    onSubmit: (
        name: String,
        roleTitle: String,
        scopeLevel: String,
        unitLabel: String,
        notes: String,
        sortOrder: Int,
        photoUrl: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingOfficial != null

    var name by remember(editingOfficial?.id) { mutableStateOf(editingOfficial?.name.orEmpty()) }
    var roleTitle by remember(editingOfficial?.id) { mutableStateOf(editingOfficial?.roleTitle.orEmpty()) }
    var scopeLevel by remember(editingOfficial?.id) { mutableStateOf(editingOfficial?.scopeLevel ?: "RT") }
    var unitLabel by remember(editingOfficial?.id) {
        mutableStateOf(
            editingOfficial?.unitLabel?.ifBlank {
                if (scopeLevel == "RW") "RW 007" else "RT 014 Gondangan"
            } ?: if (scopeLevel == "RW") "RW 007" else "RT 014 Gondangan"
        )
    }
    var notes by remember(editingOfficial?.id) { mutableStateOf(editingOfficial?.notes.orEmpty()) }
    var photoUrl by remember(editingOfficial?.id) { mutableStateOf(editingOfficial?.photoUrl.orEmpty()) }
    var sortOrderText by remember(editingOfficial?.id) {
        mutableStateOf((editingOfficial?.sortOrder ?: 10).toString())
    }
    var localError by remember { mutableStateOf<String?>(null) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    val previewPhotoUrl = remember(photoUrl) { normalizeImageUrl(photoUrl) }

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
                text = if (isEditing) "Edit Pengurus RW / RT" else "Tambah Pengurus RW / RT",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(text = "Tingkat Kepengurusan", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = scopeLevel == "RW",
                    onClick = {
                        scopeLevel = "RW"
                        if (unitLabel.startsWith("RT", ignoreCase = true) || unitLabel.isBlank()) {
                            unitLabel = "RW 007"
                        }
                    },
                    label = { Text("Tingkat RW") },
                    modifier = Modifier.testTag("official_scope_rw")
                )
                FilterChip(
                    selected = scopeLevel == "RT",
                    onClick = {
                        scopeLevel = "RT"
                        if (unitLabel == "Tingkat RW" || unitLabel == "RW 007" || unitLabel.isBlank()) {
                            unitLabel = "RT 014 Gondangan"
                        }
                    },
                    label = { Text("Tingkat RT") },
                    modifier = Modifier.testTag("official_scope_rt")
                )
            }

            if (scopeLevel == "RT") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RW_UNIT_OPTIONS.filter { it.startsWith("RT") }) { option ->
                        FilterChip(
                            selected = unitLabel.equals(option, ignoreCase = true),
                            onClick = { unitLabel = option },
                            label = { Text(option) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    localError = null
                },
                label = { Text("Nama Lengkap") },
                placeholder = { Text("Contoh: Bpk. Bambang Trihono") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("official_name_input")
            )

            OutlinedTextField(
                value = roleTitle,
                onValueChange = {
                    roleTitle = it
                    localError = null
                },
                label = { Text("Jabatan") },
                placeholder = { Text("Mis. Ketua RW, Ketua RT, Sekretaris, Bendahara") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("official_role_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = unitLabel,
                    onValueChange = { unitLabel = it },
                    label = { Text("Wilayah / RT") },
                    placeholder = { Text("RT 013 Moyogan / RT 014 Gondangan") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sortOrderText,
                    onValueChange = { raw -> sortOrderText = raw.filter { it.isDigit() }.take(3) },
                    label = { Text("Urutan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.width(104.dp)
                )
            }

            Text(text = "Foto Profil Pengurus (Opsional)", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Pratinjau foto profil pengurus",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        if (previewPhotoUrl.isNotBlank()) {
                            AsyncImage(
                                model = previewPhotoUrl,
                                contentDescription = "Pratinjau foto ${name.ifBlank { "pengurus" }}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = photoUrl,
                    onValueChange = {
                        photoUrl = it
                        localError = null
                    },
                    label = { Text("Link Google Drive / HTTPS") },
                    placeholder = { Text("https://drive.google.com/file/d/.../view") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("official_photo_url_input")
                )
            }
            DrivePhotoUploadButton(
                folder = DrivePhotoFolder.OFFICIALS,
                nameHint = listOf(unitLabel, roleTitle, name).joinToString("_"),
                label = "Pilih Foto dari Galeri & Upload ke Drive",
                testTag = "official_drive_upload_button",
                onUploadingChange = { isUploadingPhoto = it },
                onUploaded = { uploadedUrl ->
                    photoUrl = uploadedUrl
                    localError = null
                },
                onError = { msg -> localError = msg }
            )
            Text(
                text = "Otomatis tersimpan di folder Drive RW007_WartaWarga/01_Foto_Pengurus. Atau tempel link file /file/d/... secara manual di atas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan Tugas (opsional)") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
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
                    val sortOrder = sortOrderText.toIntOrNull() ?: 10
                    val trimmedPhoto = photoUrl.trim()
                    when {
                        name.trim().length < 2 -> localError = "Nama pengurus minimal 2 karakter."
                        roleTitle.trim().length < 2 -> localError = "Jabatan minimal 2 karakter."
                        unitLabel.trim().length < 2 -> localError = "Wilayah / RT minimal 2 karakter."
                        sortOrder !in 1..999 -> localError = "Urutan tampil harus antara 1 sampai 999."
                        trimmedPhoto.contains("drive.google.com/drive/", ignoreCase = true) -> {
                            localError = "Link tersebut adalah halaman utama Drive (my-drive). Buka 1 file foto, klik Bagikan, lalu salin link /file/d/..."
                        }
                        trimmedPhoto.isNotEmpty() && normalizeImageUrl(trimmedPhoto).isEmpty() -> {
                            localError = "Tautan foto harus diawali https:// (mis. link bagikan file Google Drive)."
                        }
                        else -> onSubmit(
                            name.trim(),
                            roleTitle.trim(),
                            scopeLevel,
                            unitLabel.trim(),
                            notes.trim(),
                            sortOrder,
                            trimmedPhoto
                        )
                    }
                },
                enabled = !isSubmitting && !isUploadingPhoto,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("official_submit_button")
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
                    Text(if (isEditing) "Simpan Perubahan" else "Simpan Pengurus")
                }
            }
        }
    }
}
