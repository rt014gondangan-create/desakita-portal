package com.example.ui.components

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.drive.DriveAuthResult
import com.example.data.drive.DrivePhotoFolder
import com.example.data.drive.DriveUploadResult
import com.example.data.drive.GoogleDrivePhotoUploader
import kotlinx.coroutines.launch

/**
 * Reusable zero-permission Photo Picker button that compresses the selected image and uploads it
 * directly into the admin's `RW007_WartaWarga` Google Drive folder via least-privilege OAuth
 * (`drive.file`), returning a ready-to-save HTTPS view URL.
 */
@Composable
fun DrivePhotoUploadButton(
    folder: DrivePhotoFolder,
    nameHint: String,
    label: String = "Pilih Foto & Upload ke Drive",
    enabled: Boolean = true,
    testTag: String = "drive_upload_photo_button",
    onUploadingChange: (Boolean) -> Unit = {},
    onUploaded: (String) -> Unit,
    onError: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isUploading by remember { mutableStateOf(false) }
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var uploadedSuccess by remember { mutableStateOf(false) }

    fun setBusy(busy: Boolean) {
        isUploading = busy
        onUploadingChange(busy)
    }

    suspend fun performUploadWithToken(uri: Uri, token: String) {
        statusText = "Mengompresi & mengunggah ke Google Drive…"
        statusIsError = false
        uploadedSuccess = false
        when (val result = GoogleDrivePhotoUploader.uploadImage(
            context = context,
            imageUri = uri,
            accessToken = token,
            folder = folder,
            nameHint = nameHint
        )) {
            is DriveUploadResult.Success -> {
                pendingUri = null
                setBusy(false)
                uploadedSuccess = true
                statusIsError = false
                statusText = "Tersimpan di Drive: RW007_WartaWarga/${folder.folderName}"
                onUploaded(result.viewUrl)
            }
            is DriveUploadResult.Error -> {
                pendingUri = null
                setBusy(false)
                uploadedSuccess = false
                statusIsError = true
                statusText = result.message
                onError(result.message)
            }
        }
    }

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        val uriToUpload = pendingUri
        if (uriToUpload == null) {
            setBusy(false)
            return@rememberLauncherForActivityResult
        }
        if (activityResult.resultCode != Activity.RESULT_OK) {
            pendingUri = null
            setBusy(false)
            uploadedSuccess = false
            statusIsError = true
            val msg = "Izin Google Drive dibatalkan."
            statusText = msg
            onError(msg)
            return@rememberLauncherForActivityResult
        }
        when (val auth = GoogleDrivePhotoUploader.extractTokenFromConsentResult(context, activityResult.data)) {
            is DriveAuthResult.Authorized -> {
                scope.launch { performUploadWithToken(uriToUpload, auth.accessToken) }
            }
            is DriveAuthResult.NeedsConsent -> {
                pendingUri = null
                setBusy(false)
                statusIsError = true
                val msg = "Izin Google Drive belum selesai diberikan."
                statusText = msg
                onError(msg)
            }
            is DriveAuthResult.Error -> {
                pendingUri = null
                setBusy(false)
                statusIsError = true
                statusText = auth.message
                onError(auth.message)
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        pendingUri = uri
        setBusy(true)
        uploadedSuccess = false
        statusIsError = false
        statusText = "Memeriksa izin Google Drive…"

        scope.launch {
            when (val auth = GoogleDrivePhotoUploader.authorize(context)) {
                is DriveAuthResult.Authorized -> {
                    performUploadWithToken(uri, auth.accessToken)
                }
                is DriveAuthResult.NeedsConsent -> {
                    try {
                        consentLauncher.launch(IntentSenderRequest.Builder(auth.intentSender).build())
                    } catch (_: Exception) {
                        pendingUri = null
                        setBusy(false)
                        statusIsError = true
                        val msg = "Tidak bisa membuka dialog izin Google Drive di perangkat ini."
                        statusText = msg
                        onError(msg)
                    }
                }
                is DriveAuthResult.Error -> {
                    pendingUri = null
                    setBusy(false)
                    statusIsError = true
                    statusText = auth.message
                    onError(auth.message)
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FilledTonalButton(
            onClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            enabled = enabled && !isUploading,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(testTag)
        ) {
            if (isUploading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mengunggah ke Google Drive…")
            } else {
                Icon(
                    imageVector = Icons.Outlined.CloudUpload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(label)
            }
        }

        if (!statusText.isNullOrBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (uploadedSuccess && !statusIsError) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = statusText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (statusIsError) {
                        MaterialTheme.colorScheme.error
                    } else if (uploadedSuccess) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
