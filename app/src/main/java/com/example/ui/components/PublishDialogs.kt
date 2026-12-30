package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.data.drive.DrivePhotoFolder
import com.example.data.firebase.AnnouncementItem
import com.example.data.firebase.GalleryItem
import com.example.data.firebase.NewsArticleItem
import com.example.data.firebase.normalizeImageUrl
import com.example.data.local.ReadyNewsDraft

private val presetPhotos = listOf(
    "gotong_royong" to "Gotong Royong",
    "musyawarah_desa" to "Musyawarah",
    "panen_raya" to "Panen Raya",
    "posyandu_warga" to "Posyandu & UMKM"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateArticleSheet(
    defaultAuthorName: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    editingArticle: NewsArticleItem? = null,
    initialDraft: ReadyNewsDraft? = null,
    availableDrafts: List<ReadyNewsDraft> = emptyList(),
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        summary: String,
        content: String,
        category: String,
        authorName: String,
        authorRole: String,
        drawableKey: String,
        imageUrl: String,
        featured: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categories = listOf("Pembangunan", "Pemerintahan", "Ekonomi", "Sosial", "Budaya", "Umum")
    val isEditing = editingArticle != null
    val formKey = editingArticle?.id ?: initialDraft?.id

    var title by remember(formKey) { mutableStateOf(editingArticle?.title ?: initialDraft?.title.orEmpty()) }
    var summary by remember(formKey) { mutableStateOf(editingArticle?.summary ?: initialDraft?.summary.orEmpty()) }
    var content by remember(formKey) { mutableStateOf(editingArticle?.content ?: initialDraft?.content.orEmpty()) }
    var category by remember(formKey) {
        mutableStateOf(editingArticle?.category ?: initialDraft?.category ?: categories.first())
    }
    var authorName by remember(formKey) {
        mutableStateOf(
            editingArticle?.author
                ?: initialDraft?.author
                ?: defaultAuthorName.ifBlank { "Redaksi Warta Desa" }
        )
    }
    var authorRole by remember(formKey) {
        mutableStateOf(
            editingArticle?.authorRole
                ?: initialDraft?.authorRole
                ?: "Kontributor Desa"
        )
    }
    var selectedPreset by remember(formKey) {
        mutableStateOf(editingArticle?.drawableKey ?: initialDraft?.drawableKey ?: "gotong_royong")
    }
    var imageUrl by remember(formKey) { mutableStateOf(editingArticle?.imageUrl.orEmpty()) }
    var featured by remember(formKey) {
        mutableStateOf(editingArticle?.isFeatured ?: initialDraft?.isFeatured ?: false)
    }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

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
                text = when {
                    isEditing -> "Edit Berita Desa"
                    initialDraft != null -> "Tinjau & Publikasikan Draf"
                    else -> "Tulis Berita Desa"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!isEditing && availableDrafts.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableDrafts, key = { it.id }) { draft ->
                        FilterChip(
                            selected = title == draft.title,
                            onClick = {
                                title = draft.title
                                summary = draft.summary
                                content = draft.content
                                category = draft.category
                                authorName = draft.author
                                authorRole = draft.authorRole
                                selectedPreset = draft.drawableKey
                                featured = draft.isFeatured
                            },
                            label = {
                                val shortTitle = if (draft.title.length > 28) {
                                    draft.title.take(28).trimEnd() + "…"
                                } else {
                                    draft.title
                                }
                                Text("Muat Draf: $shortTitle")
                            },
                            modifier = Modifier.testTag("load_draft_chip_${draft.id}")
                        )
                    }
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Berita") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("create_article_title")
            )
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Ringkasan Singkat") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Isi Berita Lengkap") },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )
            Text(text = "Kategori", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = cat == category,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }
            PresetPhotoPicker(
                selectedKey = selectedPreset,
                onSelect = { selectedPreset = it }
            )
            DrivePhotoUploadButton(
                folder = DrivePhotoFolder.NEWS,
                nameHint = title.ifBlank { "berita_rw007" },
                label = "Upload Foto Berita ke Drive",
                testTag = "article_drive_upload_button",
                onUploadingChange = { isUploadingPhoto = it },
                onUploaded = { uploadedUrl ->
                    imageUrl = uploadedUrl
                    uploadError = null
                },
                onError = { msg -> uploadError = msg }
            )
            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it; uploadError = null },
                label = { Text("URL Foto HTTPS / Google Drive (opsional)") },
                placeholder = { Text("https://drive.google.com/file/d/...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (imageUrl.isNotBlank()) {
                UrlPhotoPreview(rawUrl = imageUrl)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = authorName,
                    onValueChange = { authorName = it },
                    label = { Text("Penulis") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = authorRole,
                    onValueChange = { authorRole = it },
                    label = { Text("Peran") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Jadikan Sorotan Utama", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = featured, onCheckedChange = { featured = it })
            }
            val shownArticleError = uploadError ?: errorMessage
            if (shownArticleError != null) {
                Text(
                    text = shownArticleError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Button(
                onClick = {
                    onSubmit(
                        title, summary, content, category,
                        authorName, authorRole, selectedPreset, imageUrl, featured
                    )
                },
                enabled = !isSubmitting && !isUploadingPhoto,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_article_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEditing) "Simpan Perubahan" else "Publikasikan ke Firestore")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAnnouncementSheet(
    isSubmitting: Boolean,
    errorMessage: String?,
    editingAnnouncement: AnnouncementItem? = null,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        body: String,
        category: String,
        priority: String,
        issuer: String,
        eventDate: String,
        location: String,
        pinned: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categories = listOf("Layanan", "Jadwal", "Darurat", "Kegiatan", "Umum")
    val priorities = listOf("NORMAL" to "Informasi", "EVENT" to "Agenda", "URGENT" to "Penting")
    val isEditing = editingAnnouncement != null

    var title by remember(editingAnnouncement?.id) { mutableStateOf(editingAnnouncement?.title.orEmpty()) }
    var body by remember(editingAnnouncement?.id) { mutableStateOf(editingAnnouncement?.body.orEmpty()) }
    var category by remember(editingAnnouncement?.id) {
        mutableStateOf(editingAnnouncement?.category ?: categories.first())
    }
    var priority by remember(editingAnnouncement?.id) {
        mutableStateOf(editingAnnouncement?.priority ?: "NORMAL")
    }
    var issuer by remember(editingAnnouncement?.id) {
        mutableStateOf(editingAnnouncement?.issuer ?: "Pengurus RT 014")
    }
    var eventDate by remember(editingAnnouncement?.id) {
        mutableStateOf(editingAnnouncement?.eventDate.orEmpty())
    }
    var location by remember(editingAnnouncement?.id) {
        mutableStateOf(editingAnnouncement?.location.orEmpty())
    }
    var pinned by remember(editingAnnouncement?.id) {
        mutableStateOf(editingAnnouncement?.isPinned ?: false)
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
            Text(
                text = if (isEditing) "Edit Pengumuman Warga" else "Buat Pengumuman Warga",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Pengumuman") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("create_ann_title")
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Isi Pengumuman") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            Text(text = "Kategori", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = cat == category,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }
            Text(text = "Prioritas", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                priorities.forEach { (key, label) ->
                    FilterChip(
                        selected = key == priority,
                        onClick = { priority = key },
                        label = { Text(label) }
                    )
                }
            }
            OutlinedTextField(
                value = eventDate,
                onValueChange = { eventDate = it },
                label = { Text("Waktu / Jadwal") },
                placeholder = { Text("Contoh: Minggu, 10 Jan 2027 • 07.00 WIB") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Lokasi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = issuer,
                onValueChange = { issuer = it },
                label = { Text("Pihak Penerbit") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Sematkan di Atas", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = pinned, onCheckedChange = { pinned = it })
            }
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Button(
                onClick = { onSubmit(title, body, category, priority, issuer, eventDate, location, pinned) },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_ann_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEditing) "Simpan Perubahan" else "Kirim Pengumuman")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGallerySheet(
    defaultPhotographer: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    editingGalleryItem: GalleryItem? = null,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        caption: String,
        category: String,
        photographer: String,
        location: String,
        drawableKey: String,
        imageUrl: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categories = listOf("Gotong Royong", "Pertanian", "Musyawarah", "Kemasyarakatan", "Budaya", "Lainnya")
    val isEditing = editingGalleryItem != null

    var title by remember(editingGalleryItem?.id) { mutableStateOf(editingGalleryItem?.title.orEmpty()) }
    var caption by remember(editingGalleryItem?.id) { mutableStateOf(editingGalleryItem?.caption.orEmpty()) }
    var category by remember(editingGalleryItem?.id) {
        mutableStateOf(editingGalleryItem?.category ?: categories.first())
    }
    var photographer by remember(editingGalleryItem?.id) {
        mutableStateOf(editingGalleryItem?.photographer ?: defaultPhotographer.ifBlank { "Tim Dokumentasi Desa" })
    }
    var location by remember(editingGalleryItem?.id) { mutableStateOf(editingGalleryItem?.location.orEmpty()) }
    var selectedPreset by remember(editingGalleryItem?.id) {
        mutableStateOf(editingGalleryItem?.drawableKey ?: "gotong_royong")
    }
    var imageUrl by remember(editingGalleryItem?.id) { mutableStateOf(editingGalleryItem?.imageUrl.orEmpty()) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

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
                text = if (isEditing) "Edit Dokumentasi Galeri" else "Tambah Dokumentasi Galeri",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Foto") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("create_gallery_title")
            )
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Keterangan Kegiatan") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            Text(text = "Album / Kategori", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = cat == category,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }
            PresetPhotoPicker(
                selectedKey = selectedPreset,
                onSelect = { selectedPreset = it }
            )
            DrivePhotoUploadButton(
                folder = DrivePhotoFolder.GALLERY,
                nameHint = title.ifBlank { "galeri_rw007" },
                label = "Upload Foto Galeri ke Drive",
                testTag = "gallery_drive_upload_button",
                onUploadingChange = { isUploadingPhoto = it },
                onUploaded = { uploadedUrl ->
                    imageUrl = uploadedUrl
                    uploadError = null
                },
                onError = { msg -> uploadError = msg }
            )
            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it; uploadError = null },
                label = { Text("URL Foto HTTPS / Google Drive (opsional)") },
                placeholder = { Text("https://drive.google.com/file/d/...") },
                supportingText = { Text("Otomatis terisi saat upload ke Drive, atau tempel tautan /file/d/... manual.") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (imageUrl.isNotBlank()) {
                UrlPhotoPreview(rawUrl = imageUrl)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lokasi") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = photographer,
                    onValueChange = { photographer = it },
                    label = { Text("Fotografer") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            val shownGalleryError = uploadError ?: errorMessage
            if (shownGalleryError != null) {
                Text(
                    text = shownGalleryError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Button(
                onClick = { onSubmit(title, caption, category, photographer, location, selectedPreset, imageUrl) },
                enabled = !isSubmitting && !isUploadingPhoto,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_gallery_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEditing) "Simpan Perubahan" else "Simpan ke Galeri Cloud")
                }
            }
        }
    }
}

@Composable
private fun UrlPhotoPreview(rawUrl: String) {
    val normalized = normalizeImageUrl(rawUrl)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (normalized.isEmpty()) {
            Text(
                text = "Format tautan belum valid. Gunakan URL yang diawali https:// (termasuk tautan berbagi Google Drive).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(12.dp)
            )
        } else {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Pratinjau Foto dari Tautan:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                SubcomposeAsyncImage(
                    model = normalized,
                    contentDescription = "Pratinjau foto dari URL",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(10.dp)),
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        }
                    },
                    error = {
                        Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Foto belum dapat dimuat. Pastikan tautan bisa diakses publik.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PresetPhotoPicker(
    selectedKey: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(
            text = "Foto Sampul Bawaan (Cadangan)",
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(presetPhotos) { (key, label) ->
                val selected = key == selectedKey
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .width(104.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(key) }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        VillageImage(
                            drawableKey = key,
                            contentDescription = label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
