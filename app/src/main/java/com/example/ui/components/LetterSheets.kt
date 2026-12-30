package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.firebase.LETTER_TYPES
import com.example.data.firebase.LETTER_TYPE_PROPOSAL
import com.example.data.firebase.LetterRequestItem

private val LetterStatusOptions = listOf(
    "RECEIVED" to "Diterima",
    "IN_PROGRESS" to "Diproses",
    "READY" to "Siap Diambil",
    "COMPLETED" to "Selesai",
    "REJECTED" to "Perlu Revisi"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SubmitLetterRequestSheet(
    defaultName: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (
        requesterName: String,
        letterType: String,
        purpose: String,
        unitLabel: String,
        requestedAmount: Long,
        attachmentUrl: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var requesterName by remember { mutableStateOf(defaultName) }
    var selectedType by remember { mutableStateOf(LETTER_TYPES.first()) }
    var unitLabel by remember { mutableStateOf("RT 014 Gondangan") }
    var purpose by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var attachmentUrl by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val isProposal = selectedType == LETTER_TYPE_PROPOSAL

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ajukan Surat / Proposal",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Privat & aman: hanya Anda dan admin RW yang dapat membaca. Jangan cantumkan NIK atau nomor KK lengkap — cukup bawa dokumen asli saat pengambilan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Text(
                text = "Pilih Jenis Surat",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LETTER_TYPES.forEach { type ->
                    val selected = type == selectedType
                    FilterChip(
                        selected = selected,
                        onClick = { selectedType = type },
                        label = {
                            Text(
                                text = type,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("letter_type_${type.lowercase().replace(" ", "_")}")
                    )
                }
            }

            OutlinedTextField(
                value = requesterName,
                onValueChange = { requesterName = it },
                label = { Text("Nama Lengkap Pemohon") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("letter_input_name")
            )

            Text(
                text = "Pilih Wilayah RT / RW",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("RT 013 Moyogan", "RT 014 Gondangan", "RW 007").forEach { opt ->
                    FilterChip(
                        selected = unitLabel.equals(opt, ignoreCase = true),
                        onClick = { unitLabel = opt },
                        label = { Text(opt, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            OutlinedTextField(
                value = unitLabel,
                onValueChange = { unitLabel = it },
                label = { Text("Asal RT / Wilayah (RT 013 Moyogan / RT 014 Gondangan)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("letter_input_unit")
            )

            OutlinedTextField(
                value = purpose,
                onValueChange = { purpose = it },
                label = {
                    Text(
                        if (isProposal) "Uraian Kegiatan & Keperluan Dana" else "Keperluan Pengajuan Surat"
                    )
                },
                placeholder = {
                    Text(
                        if (isProposal) {
                            "Contoh: Perbaikan saluran drainase gang RT 013 Moyogan / RT 014 Gondangan."
                        } else {
                            "Contoh: Pengantar berobat ke Puskesmas Karangnongko / pembaruan KK keluarga."
                        }
                    )
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("letter_input_purpose")
            )

            if (isProposal) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        amountText = input.filter { it.isDigit() }.take(10)
                    },
                    label = { Text("Estimasi Nominal Dana (Rp, opsional)") },
                    placeholder = { Text("Contoh: 2500000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("letter_input_amount")
                )
            }

            OutlinedTextField(
                value = attachmentUrl,
                onValueChange = { attachmentUrl = it },
                label = {
                    Text(
                        if (isProposal) "Tautan Dokumen Proposal HTTPS (opsional)" else "Tautan Berkas Pendukung HTTPS (opsional)"
                    )
                },
                placeholder = { Text("https://drive.google.com/...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("letter_input_attachment")
            )

            val shownError = localError ?: errorMessage
            if (!shownError.isNullOrBlank()) {
                Text(
                    text = shownError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Batal")
                }
                Button(
                    onClick = {
                        val cleanName = requesterName.trim()
                        val cleanUnit = unitLabel.trim()
                        val cleanPurpose = purpose.trim()
                        val cleanUrl = attachmentUrl.trim()
                        val parsedAmount = if (isProposal && amountText.isNotBlank()) {
                            amountText.toLongOrNull() ?: 0L
                        } else {
                            0L
                        }
                        when {
                            cleanName.length < 2 -> localError = "Nama lengkap minimal 2 karakter."
                            cleanUnit.length < 2 -> localError = "Asal RT minimal 2 karakter."
                            cleanPurpose.length < 10 -> localError = "Keterangan keperluan minimal 10 karakter."
                            parsedAmount !in 0L..1_000_000_000L -> localError = "Nominal dana maksimal Rp 1.000.000.000."
                            cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://", ignoreCase = true) ->
                                localError = "Tautan berkas harus diawali https://"
                            else -> {
                                localError = null
                                onSubmit(cleanName, selectedType, cleanPurpose, cleanUnit, parsedAmount, cleanUrl)
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("letter_submit_button")
                ) {
                    Text(if (isSubmitting) "Mengirim…" else "Kirim Pengajuan")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProcessLetterRequestSheet(
    item: LetterRequestItem,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (status: String, letterNumber: String, adminNote: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedStatus by remember(item.id) { mutableStateOf(item.status) }
    var letterNumber by remember(item.id) { mutableStateOf(item.letterNumber) }
    var adminNote by remember(item.id) { mutableStateOf(item.adminNote) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Proses Pengajuan • ${item.ticketCode}",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${item.letterType} — ${item.requesterName} (${item.unitLabel})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Status Pengajuan",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LetterStatusOptions.forEach { (code, label) ->
                    FilterChip(
                        selected = selectedStatus == code,
                        onClick = { selectedStatus = code },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("letter_admin_status_${code.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = letterNumber,
                onValueChange = { letterNumber = it.take(80) },
                label = { Text("Nomor Surat Resmi (opsional)") },
                placeholder = { Text("Contoh: 014/RW-GDG/XII/2026") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("letter_admin_number_input")
            )

            OutlinedTextField(
                value = adminNote,
                onValueChange = { adminNote = it.take(1500) },
                label = { Text("Catatan / Jadwal Pengambilan") },
                placeholder = { Text("Contoh: Surat siap diambil pukul 19.00 WIB dengan membawa KK/KTP asli.") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("letter_admin_note_input")
            )

            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Batal")
                }
                Button(
                    onClick = { onSave(selectedStatus, letterNumber.trim(), adminNote.trim()) },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("letter_admin_save_button")
                ) {
                    Text(if (isSubmitting) "Menyimpan…" else "Simpan Status")
                }
            }
        }
    }
}
