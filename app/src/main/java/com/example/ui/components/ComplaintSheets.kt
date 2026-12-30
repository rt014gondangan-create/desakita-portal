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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.data.firebase.ComplaintItem

private val complaintCategories = listOf(
    "Infrastruktur",
    "Kebersihan",
    "Keamanan",
    "Sosial",
    "Layanan",
    "Lainnya"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitComplaintSheet(
    defaultReporterName: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (
        reporterName: String,
        title: String,
        description: String,
        category: String,
        unitLabel: String,
        imageUrl: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var reporterName by remember { mutableStateOf(defaultReporterName.ifBlank { "Warga RW 007" }) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(complaintCategories.first()) }
    var unitLabel by remember { mutableStateOf("RT 014 Gondangan") }
    var imageUrl by remember { mutableStateOf("") }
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
                text = "Kirim Pengaduan / Aspirasi",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Laporan akan masuk ke antrean verifikasi admin RW terlebih dahulu sebelum ditampilkan ke publik.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; localError = null },
                label = { Text("Judul Laporan") },
                placeholder = { Text("Mis. Lampu jalan depan pos ronda mati") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("complaint_title_input")
            )

            Text(text = "Kategori", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(complaintCategories) { cat ->
                    FilterChip(
                        selected = cat == category,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; localError = null },
                label = { Text("Uraian Lengkap") },
                placeholder = { Text("Jelaskan lokasi, kondisi, atau usulan secara singkat dan jelas…") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth().testTag("complaint_desc_input")
            )

            Text(text = "Pilih Wilayah RT / RW", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("RT 013 Moyogan", "RT 014 Gondangan", "RW 007")) { opt ->
                    FilterChip(
                        selected = unitLabel.equals(opt, ignoreCase = true),
                        onClick = { unitLabel = opt },
                        label = { Text(opt) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = reporterName,
                    onValueChange = { reporterName = it },
                    label = { Text("Nama / Inisial") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = unitLabel,
                    onValueChange = { unitLabel = it },
                    label = { Text("RT / Lokasi") },
                    placeholder = { Text("RT 013 / RT 014") },
                    singleLine = true,
                    modifier = Modifier.weight(0.95f)
                )
            }

            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it; localError = null },
                label = { Text("Tautan Foto Bukti HTTPS / Drive (opsional)") },
                placeholder = { Text("https://drive.google.com/file/d/...") },
                singleLine = true,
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
                    val cleanUrl = imageUrl.trim()
                    when {
                        title.trim().length < 3 -> localError = "Judul laporan minimal 3 karakter."
                        description.trim().length < 10 -> localError = "Uraian laporan minimal 10 karakter."
                        reporterName.trim().length < 2 -> localError = "Nama pelapor minimal 2 karakter."
                        unitLabel.trim().length < 2 -> localError = "RT / Lokasi minimal 2 karakter."
                        cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://", ignoreCase = true) ->
                            localError = "Tautan foto harus diawali https://"
                        else -> onSubmit(
                            reporterName.trim(),
                            title.trim(),
                            description.trim(),
                            category,
                            unitLabel.trim(),
                            cleanUrl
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
                    .testTag("complaint_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mengirim…")
                } else {
                    Text("Kirim Pengaduan")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModerateComplaintSheet(
    complaint: ComplaintItem,
    isSubmitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (status: String, isPublic: Boolean, adminReply: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var status by remember(complaint.id) { mutableStateOf(complaint.status) }
    var isPublic by remember(complaint.id) { mutableStateOf(complaint.isPublic) }
    var adminReply by remember(complaint.id) { mutableStateOf(complaint.adminReply) }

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
                text = "Moderasi ${complaint.ticketCode}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = complaint.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${complaint.reporterName} • ${complaint.unitLabel} • ${complaint.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = complaint.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(text = "Status Tindak Lanjut", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = status == "RECEIVED",
                    onClick = { status = "RECEIVED" },
                    label = { Text("Diterima") }
                )
                FilterChip(
                    selected = status == "IN_PROGRESS",
                    onClick = { status = "IN_PROGRESS" },
                    label = { Text("Diproses") }
                )
                FilterChip(
                    selected = status == "RESOLVED",
                    onClick = { status = "RESOLVED" },
                    label = { Text("Selesai") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tampilkan ke Publik",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Jika aktif, seluruh warga dapat melihat laporan & tanggapan ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isPublic,
                    onCheckedChange = { isPublic = it },
                    modifier = Modifier.testTag("moderate_public_switch")
                )
            }

            OutlinedTextField(
                value = adminReply,
                onValueChange = { adminReply = it },
                label = { Text("Tanggapan Resmi RW / RT") },
                placeholder = { Text("Tuliskan hasil pemeriksaan, jadwal tindak lanjut, atau solusi…") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth().testTag("moderate_reply_input")
            )

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = { onSubmit(status, isPublic, adminReply.trim()) },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("moderate_submit_button")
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
                    Text("Simpan Tanggapan & Status")
                }
            }
        }
    }
}
