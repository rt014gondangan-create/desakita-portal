package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.drive.DrivePhotoFolder
import com.example.data.firebase.LAPAK_CATEGORIES
import com.example.data.firebase.LapakItem
import com.example.data.firebase.RW_TITLE
import com.example.data.firebase.RW_UNIT_OPTIONS
import com.example.data.firebase.normalizeImageUrl
import com.example.data.firebase.normalizeWhatsappInput
import com.example.data.firebase.toWaMeDigits
import java.text.NumberFormat
import java.util.Locale

fun formatLapakPrice(price: Long): String {
    if (price <= 0L) return "Tanya Penjual"
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp${formatter.format(price)}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LapakItemFormSheet(
    defaultSellerName: String,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    errorMessage: String?,
    editingItem: LapakItem? = null,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        description: String,
        category: String,
        price: Long,
        unitLabel: String,
        sellerName: String,
        whatsappNumber: String,
        imageUrl: String,
        isAvailable: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingItem != null

    var title by remember(editingItem?.id) { mutableStateOf(editingItem?.title.orEmpty()) }
    var description by remember(editingItem?.id) { mutableStateOf(editingItem?.description.orEmpty()) }
    var category by remember(editingItem?.id) { mutableStateOf(editingItem?.category ?: LAPAK_CATEGORIES.first()) }
    var priceText by remember(editingItem?.id) {
        mutableStateOf(editingItem?.price?.takeIf { it > 0L }?.toString().orEmpty())
    }
    var sellerName by remember(editingItem?.id) {
        mutableStateOf(editingItem?.sellerName ?: defaultSellerName)
    }
    var unitLabel by remember(editingItem?.id) {
        mutableStateOf(editingItem?.unitLabel?.ifBlank { "RT 014 Gondangan" } ?: "RT 014 Gondangan")
    }
    var whatsapp by remember(editingItem?.id) { mutableStateOf(editingItem?.whatsappNumber.orEmpty()) }
    var imageUrl by remember(editingItem?.id) { mutableStateOf(editingItem?.imageUrl.orEmpty()) }
    var isAvailable by remember(editingItem?.id) { mutableStateOf(editingItem?.isAvailable ?: true) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    val previewPhotoUrl = remember(imageUrl) { normalizeImageUrl(imageUrl) }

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
                text = if (isEditing) "Edit Produk Lapak" else "Promosikan Usaha Warga",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isAdmin) {
                    "Produk dari admin langsung tayang di etalase Lapak Warga."
                } else {
                    "Kiriman warga akan diperiksa admin RW sebelum tampil untuk publik."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; localError = null },
                label = { Text("Nama Produk / Jasa") },
                placeholder = { Text("Contoh: Nasi Liwet Bu Sari / Servis AC") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lapak_title_input")
            )

            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LAPAK_CATEGORIES) { cat ->
                    FilterChip(
                        selected = cat == category,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            OutlinedTextField(
                value = priceText,
                onValueChange = { raw -> priceText = raw.filter { it.isDigit() }.take(9) },
                label = { Text("Harga (Rp — kosongkan jika tanya penjual)") },
                placeholder = { Text("Mis. 15000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lapak_price_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it; localError = null },
                label = { Text("Deskripsi Produk / Jasa") },
                placeholder = { Text("Jelaskan keunggulan, varian, jam buka, atau area antar.") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lapak_desc_input")
            )

            Text("Wilayah / RT Penjual", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RW_UNIT_OPTIONS) { unit ->
                    FilterChip(
                        selected = unitLabel.equals(unit, ignoreCase = true),
                        onClick = { unitLabel = unit },
                        label = { Text(unit) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = sellerName,
                    onValueChange = { sellerName = it; localError = null },
                    label = { Text("Nama Penjual / Usaha") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lapak_seller_input")
                )
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it; localError = null },
                    label = { Text("No. WhatsApp") },
                    placeholder = { Text("0812xxxxxxxx") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lapak_wa_input")
                )
            }

            Text("Foto Produk (Opsional)", style = MaterialTheme.typography.labelLarge)
            if (isAdmin) {
                DrivePhotoUploadButton(
                    folder = DrivePhotoFolder.LAPAK,
                    nameHint = title.ifBlank { "lapak_rw007" },
                    label = "Pilih Foto Produk & Upload ke Drive",
                    testTag = "lapak_drive_upload_button",
                    onUploadingChange = { isUploadingPhoto = it },
                    onUploaded = { uploadedUrl ->
                        imageUrl = uploadedUrl
                        localError = null
                    },
                    onError = { msg -> localError = msg }
                )
            }
            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it; localError = null },
                label = { Text("Link Foto HTTPS / Google Drive") },
                placeholder = { Text("https://drive.google.com/file/d/...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lapak_photo_url_input")
            )
            if (previewPhotoUrl.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    AsyncImage(
                        model = previewPhotoUrl,
                        contentDescription = "Pratinjau foto produk",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Stok Tersedia", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = if (isAvailable) "Pembeli bisa langsung memesan via WhatsApp" else "Ditandai sementara habis",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = isAvailable, onCheckedChange = { isAvailable = it })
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

            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    val trimmedPhoto = imageUrl.trim()
                    val normalizedWa = normalizeWhatsappInput(whatsapp)
                    when {
                        title.trim().length < 3 -> localError = "Nama produk/jasa minimal 3 karakter."
                        description.trim().length < 10 -> localError = "Deskripsi minimal 10 karakter."
                        sellerName.trim().length < 2 -> localError = "Nama penjual/usaha minimal 2 karakter."
                        unitLabel.trim().length < 2 -> localError = "Wilayah / RT minimal 2 karakter."
                        normalizedWa.isEmpty() -> localError = "Nomor WhatsApp belum valid (contoh: 081234567890)."
                        price !in 0L..100_000_000L -> localError = "Nominal harga tidak valid."
                        trimmedPhoto.contains("drive.google.com/drive/", ignoreCase = true) -> {
                            localError = "Gunakan tautan 1 file foto (/file/d/...), bukan tautan folder/my-drive."
                        }
                        trimmedPhoto.isNotEmpty() && normalizeImageUrl(trimmedPhoto).isEmpty() -> {
                            localError = "Tautan foto harus diawali https://"
                        }
                        else -> onSubmit(
                            title.trim(),
                            description.trim(),
                            category,
                            price,
                            unitLabel.trim(),
                            sellerName.trim(),
                            normalizedWa,
                            trimmedPhoto,
                            isAvailable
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
                    .testTag("lapak_submit_button")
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
                    Text(if (isEditing) "Simpan Perubahan" else if (isAdmin) "Tayangkan di Lapak Warga" else "Kirim untuk Ditinjau Admin")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LapakDetailSheet(
    item: LapakItem,
    isAdmin: Boolean,
    isOwner: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onToggleApproval: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val photoUrl = remember(item.imageUrl) { normalizeImageUrl(item.imageUrl) }
    val priceLabel = remember(item.price) { formatLapakPrice(item.price) }

    val shareBody = remember(item) {
        buildString {
            append("${item.title} — $priceLabel\n")
            append("Penjual: ${item.sellerName} (${item.unitLabel})\n")
            append("${item.description}\n")
            append("WA: ${item.whatsappNumber}\n")
            append("Lapak Warga $RW_TITLE")
        }
    }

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
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = item.title,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    if (photoUrl.isNotEmpty()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (!item.isApproved) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "Menunggu Admin",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        } else if (!item.isAvailable) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Text(
                                    text = "Stok Habis",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = priceLabel,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = item.sellerName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${item.unitLabel} • $RW_TITLE",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Direct WhatsApp button
            Button(
                onClick = {
                    val waDigits = toWaMeDigits(item.whatsappNumber)
                    if (waDigits.length < 9) {
                        onShowMessage("Nomor WhatsApp penjual belum valid.")
                        return@Button
                    }
                    val message = Uri.encode("Halo ${item.sellerName}, saya melihat \"${item.title}\" di Lapak Warga $RW_TITLE. Apakah masih tersedia?")
                    val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waDigits?text=$message"))
                    try {
                        context.startActivity(waIntent)
                    } catch (_: Exception) {
                        copyToClipboard(context, "WhatsApp ${item.sellerName}", item.whatsappNumber)
                        onShowMessage("Nomor WhatsApp disalin: ${item.whatsappNumber}")
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("lapak_detail_whatsapp_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Chat,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hubungi via WhatsApp")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        copyToClipboard(context, item.title, shareBody)
                        onShowMessage("Info produk berhasil disalin.")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin")
                }
                OutlinedButton(
                    onClick = { shareText(context, item.title, shareBody) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bagikan")
                }
            }

            if (isAdmin) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                OutlinedButton(
                    onClick = { onToggleApproval(!item.isApproved) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("lapak_detail_approve_button")
                ) {
                    Icon(
                        imageVector = if (item.isApproved) Icons.Outlined.VisibilityOff else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (item.isApproved) "Sembunyikan dari Publik" else "Setujui & Tayangkan")
                }
            }

            if (isAdmin || isOwner) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lapak_detail_edit_button")
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Produk")
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.secondary
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("lapak_detail_delete_button")
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus produk", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
