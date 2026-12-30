package com.example.data.drive

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

enum class DrivePhotoFolder(val folderName: String, val maxDimensionPx: Int) {
    OFFICIALS("01_Foto_Pengurus", 800),
    NEWS("02_Foto_Berita", 1280),
    GALLERY("03_Foto_Galeri", 1280),
    LAPAK("04_Foto_Lapak", 1280)
}

sealed interface DriveAuthResult {
    data class Authorized(val accessToken: String) : DriveAuthResult
    data class NeedsConsent(val intentSender: IntentSender) : DriveAuthResult
    data class Error(val message: String) : DriveAuthResult
}

sealed interface DriveUploadResult {
    data class Success(
        val fileId: String,
        val viewUrl: String,
        val fileName: String
    ) : DriveUploadResult

    data class Error(
        val message: String,
        val needsReauth: Boolean = false
    ) : DriveUploadResult
}

/**
 * Handles least-privilege (`drive.file`) Google Drive authorization and direct JPEG photo
 * uploads into an app-managed `RW007_WartaWarga` folder tree.
 *
 * Security notes:
 * - Access tokens are cached strictly in memory (never written to disk or logged).
 * - Only `https://www.googleapis.com/auth/drive.file` scope is requested.
 * - Folder names in Drive queries come exclusively from hardcoded constants.
 */
object GoogleDrivePhotoUploader {
    private const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"
    private const val ROOT_FOLDER_NAME = "RW007_WartaWarga"
    private const val FOLDER_MIME_TYPE = "application/vnd.google-apps.folder"
    private const val MAX_UPLOAD_BYTES = 5 * 1024 * 1024
    private const val TOKEN_CACHE_TTL_MS = 45 * 60 * 1000L

    private val SAFE_DRIVE_ID_REGEX = Regex("^[a-zA-Z0-9_-]+$")
    private val SAFE_NAME_REGEX = Regex("[^a-zA-Z0-9_-]+")

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var cachedTokenAtMs: Long = 0L

    @Volatile
    private var cachedRootFolderId: String? = null

    private val cachedSubfolderIds = mutableMapOf<DrivePhotoFolder, String>()

    fun clearCachedToken() {
        cachedToken = null
        cachedTokenAtMs = 0L
    }

    private fun getFreshCachedToken(): String? {
        val token = cachedToken ?: return null
        val isFresh = (System.currentTimeMillis() - cachedTokenAtMs) < TOKEN_CACHE_TTL_MS
        return if (isFresh && token.isNotBlank()) token else null
    }

    private fun cacheToken(token: String) {
        cachedToken = token
        cachedTokenAtMs = System.currentTimeMillis()
    }

    suspend fun authorize(context: Context): DriveAuthResult {
        getFreshCachedToken()?.let { return DriveAuthResult.Authorized(it) }
        return try {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE)))
                .build()
            val result = Identity.getAuthorizationClient(context)
                .authorize(request)
                .await()
            if (result.hasResolution()) {
                val pendingIntent = result.pendingIntent
                    ?: return DriveAuthResult.Error("Gagal membuka jendela izin Google Drive.")
                DriveAuthResult.NeedsConsent(pendingIntent.intentSender)
            } else {
                val token = result.accessToken
                if (token.isNullOrBlank()) {
                    DriveAuthResult.Error("Token akses Google Drive tidak tersedia. Silakan coba lagi.")
                } else {
                    cacheToken(token)
                    DriveAuthResult.Authorized(token)
                }
            }
        } catch (e: Exception) {
            DriveAuthResult.Error(
                e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Izin Google Drive gagal diminta. Pastikan akun Google aktif di perangkat."
            )
        }
    }

    fun extractTokenFromConsentResult(context: Context, data: Intent?): DriveAuthResult {
        if (data == null) {
            return DriveAuthResult.Error("Izin Google Drive dibatalkan.")
        }
        return try {
            val result = Identity.getAuthorizationClient(context)
                .getAuthorizationResultFromIntent(data)
            val token = result.accessToken
            if (token.isNullOrBlank()) {
                DriveAuthResult.Error("Akses Google Drive belum diberikan.")
            } else {
                cacheToken(token)
                DriveAuthResult.Authorized(token)
            }
        } catch (e: Exception) {
            DriveAuthResult.Error("Gagal memproses izin Google Drive.")
        }
    }

    suspend fun uploadImage(
        context: Context,
        imageUri: Uri,
        accessToken: String,
        folder: DrivePhotoFolder,
        nameHint: String
    ): DriveUploadResult = withContext(Dispatchers.IO) {
        try {
            val jpegBytes = prepareCompressedJpeg(context, imageUri, folder.maxDimensionPx)
                ?: return@withContext DriveUploadResult.Error(
                    "Foto tidak bisa dibaca. Pastikan file berupa gambar JPG/PNG yang valid."
                )
            if (jpegBytes.size > MAX_UPLOAD_BYTES) {
                return@withContext DriveUploadResult.Error(
                    "Ukuran foto terlalu besar setelah dikompresi. Pilih gambar yang lebih kecil."
                )
            }

            val rootFolderId = resolveOrCreateFolder(
                accessToken = accessToken,
                folderName = ROOT_FOLDER_NAME,
                parentId = null,
                cachedId = cachedRootFolderId
            ).also { id ->
                if (id is FolderResult.Found) cachedRootFolderId = id.folderId
            }

            val parentId = when (rootFolderId) {
                is FolderResult.Found -> rootFolderId.folderId
                is FolderResult.Failed -> return@withContext DriveUploadResult.Error(
                    rootFolderId.message,
                    needsReauth = rootFolderId.needsReauth
                )
            }

            val subFolderCached = synchronized(cachedSubfolderIds) { cachedSubfolderIds[folder] }
            val subFolderResult = resolveOrCreateFolder(
                accessToken = accessToken,
                folderName = folder.folderName,
                parentId = parentId,
                cachedId = subFolderCached
            )

            val targetFolderId = when (subFolderResult) {
                is FolderResult.Found -> {
                    synchronized(cachedSubfolderIds) { cachedSubfolderIds[folder] = subFolderResult.folderId }
                    subFolderResult.folderId
                }
                is FolderResult.Failed -> return@withContext DriveUploadResult.Error(
                    subFolderResult.message,
                    needsReauth = subFolderResult.needsReauth
                )
            }

            val safePrefix = sanitizeFilePrefix(nameHint)
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "${safePrefix}_${stamp}.jpg"

            val fileId = uploadMultipartJpeg(
                accessToken = accessToken,
                parentFolderId = targetFolderId,
                fileName = fileName,
                jpegBytes = jpegBytes
            ).let { result ->
                when (result) {
                    is FileUploadResponse.Created -> result.fileId
                    is FileUploadResponse.Failed -> return@withContext DriveUploadResult.Error(
                        result.message,
                        needsReauth = result.needsReauth
                    )
                }
            }

            if (!SAFE_DRIVE_ID_REGEX.matches(fileId)) {
                return@withContext DriveUploadResult.Error("ID file Drive tidak valid.")
            }

            val sharedOk = makeFileAnyoneViewer(accessToken, fileId)
            if (!sharedOk) {
                return@withContext DriveUploadResult.Error(
                    "Foto terunggah, tetapi izin lihat publik gagal diaktifkan. Coba ulangi atau atur izin di Drive."
                )
            }

            DriveUploadResult.Success(
                fileId = fileId,
                viewUrl = "https://drive.google.com/uc?export=view&id=$fileId",
                fileName = fileName
            )
        } catch (e: Exception) {
            DriveUploadResult.Error(
                "Gagal mengunggah foto ke Google Drive. Periksa koneksi internet lalu coba lagi."
            )
        }
    }

    private sealed interface FolderResult {
        data class Found(val folderId: String) : FolderResult
        data class Failed(val message: String, val needsReauth: Boolean = false) : FolderResult
    }

    private sealed interface FileUploadResponse {
        data class Created(val fileId: String) : FileUploadResponse
        data class Failed(val message: String, val needsReauth: Boolean = false) : FileUploadResponse
    }

    private fun resolveOrCreateFolder(
        accessToken: String,
        folderName: String,
        parentId: String?,
        cachedId: String?
    ): FolderResult {
        if (!cachedId.isNullOrBlank() && SAFE_DRIVE_ID_REGEX.matches(cachedId)) {
            if (folderExists(accessToken, cachedId)) {
                return FolderResult.Found(cachedId)
            }
        }

        val queryBuilder = StringBuilder()
            .append("name = '").append(folderName).append("' ")
            .append("and mimeType = '").append(FOLDER_MIME_TYPE).append("' ")
            .append("and trashed = false")
        if (!parentId.isNullOrBlank() && SAFE_DRIVE_ID_REGEX.matches(parentId)) {
            queryBuilder.append(" and '").append(parentId).append("' in parents")
        }

        val encodedQuery = URLEncoder.encode(queryBuilder.toString(), "UTF-8")
        val listUrl = "https://www.googleapis.com/drive/v3/files?q=$encodedQuery&fields=files(id,name)&pageSize=1&spaces=drive"
        val listRequest = Request.Builder()
            .url(listUrl)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        httpClient.newCall(listRequest).execute().use { response ->
            if (response.code == 401) {
                clearCachedToken()
                return FolderResult.Failed("Sesi Google Drive kedaluwarsa. Ketuk ulang untuk izinkan.", needsReauth = true)
            }
            if (!response.isSuccessful) {
                return FolderResult.Failed(mapHttpErrorMessage(response.code))
            }
            val body = response.body?.string().orEmpty()
            val files = JSONObject(body).optJSONArray("files") ?: JSONArray()
            if (files.length() > 0) {
                val foundId = files.getJSONObject(0).optString("id")
                if (SAFE_DRIVE_ID_REGEX.matches(foundId)) {
                    return FolderResult.Found(foundId)
                }
            }
        }

        val metadata = JSONObject()
            .put("name", folderName)
            .put("mimeType", FOLDER_MIME_TYPE)
        if (!parentId.isNullOrBlank()) {
            metadata.put("parents", JSONArray().put(parentId))
        }

        val createRequest = Request.Builder()
            .url("https://www.googleapis.com/drive/v3/files?fields=id")
            .header("Authorization", "Bearer $accessToken")
            .post(metadata.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        httpClient.newCall(createRequest).execute().use { response ->
            if (response.code == 401) {
                clearCachedToken()
                return FolderResult.Failed("Sesi Google Drive kedaluwarsa. Ketuk ulang untuk izinkan.", needsReauth = true)
            }
            if (!response.isSuccessful) {
                return FolderResult.Failed(mapHttpErrorMessage(response.code))
            }
            val createdId = JSONObject(response.body?.string().orEmpty()).optString("id")
            return if (SAFE_DRIVE_ID_REGEX.matches(createdId)) {
                FolderResult.Found(createdId)
            } else {
                FolderResult.Failed("Folder Google Drive gagal dibuat.")
            }
        }
    }

    private fun folderExists(accessToken: String, folderId: String): Boolean {
        val request = Request.Builder()
            .url("https://www.googleapis.com/drive/v3/files/$folderId?fields=id,trashed")
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()
        return try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return false
                val obj = JSONObject(response.body?.string().orEmpty())
                !obj.optBoolean("trashed", false)
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun uploadMultipartJpeg(
        accessToken: String,
        parentFolderId: String,
        fileName: String,
        jpegBytes: ByteArray
    ): FileUploadResponse {
        val boundary = "rw007_${UUID.randomUUID().toString().replace("-", "")}"
        val metadataJson = JSONObject()
            .put("name", fileName)
            .put("parents", JSONArray().put(parentFolderId))
            .toString()

        val payloadStream = ByteArrayOutputStream()
        val crlf = "\r\n"
        payloadStream.write(
            (
                "--$boundary$crlf" +
                    "Content-Type: application/json; charset=UTF-8$crlf$crlf" +
                    metadataJson + crlf +
                    "--$boundary$crlf" +
                    "Content-Type: image/jpeg$crlf$crlf"
                ).toByteArray(Charsets.UTF_8)
        )
        payloadStream.write(jpegBytes)
        payloadStream.write("$crlf--$boundary--$crlf".toByteArray(Charsets.UTF_8))

        val body = payloadStream.toByteArray()
            .toRequestBody("multipart/related; boundary=$boundary".toMediaType())

        val request = Request.Builder()
            .url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,name")
            .header("Authorization", "Bearer $accessToken")
            .post(body)
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (response.code == 401) {
                clearCachedToken()
                return FileUploadResponse.Failed("Sesi Google Drive kedaluwarsa. Ketuk ulang untuk izinkan.", needsReauth = true)
            }
            if (!response.isSuccessful) {
                return FileUploadResponse.Failed(mapHttpErrorMessage(response.code))
            }
            val fileId = JSONObject(response.body?.string().orEmpty()).optString("id")
            return if (SAFE_DRIVE_ID_REGEX.matches(fileId)) {
                FileUploadResponse.Created(fileId)
            } else {
                FileUploadResponse.Failed("Upload selesai tetapi ID file tidak ditemukan.")
            }
        }
    }

    private fun makeFileAnyoneViewer(accessToken: String, fileId: String): Boolean {
        val payload = JSONObject()
            .put("role", "reader")
            .put("type", "anyone")
            .toString()

        val request = Request.Builder()
            .url("https://www.googleapis.com/drive/v3/files/$fileId/permissions")
            .header("Authorization", "Bearer $accessToken")
            .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        return httpClient.newCall(request).execute().use { response ->
            response.isSuccessful
        }
    }

    private fun mapHttpErrorMessage(code: Int): String = when (code) {
        403 -> "Akses Google Drive ditolak (403). Pastikan izin Google Drive disetujui dan ruang Drive masih cukup."
        404 -> "Folder tujuan tidak ditemukan di Google Drive."
        429 -> "Terlalu banyak permintaan ke Google Drive. Tunggu sebentar lalu coba lagi."
        in 500..599 -> "Server Google Drive sedang sibuk. Silakan coba lagi sebentar."
        else -> "Gagal terhubung ke Google Drive (kode $code)."
    }

    private fun sanitizeFilePrefix(raw: String): String {
        val cleaned = raw.trim()
            .lowercase(Locale.US)
            .replace(SAFE_NAME_REGEX, "_")
            .trim('_')
            .take(36)
        return cleaned.ifBlank { "foto_rw007" }
    }

    private fun prepareCompressedJpeg(
        context: Context,
        uri: Uri,
        maxDimensionPx: Int
    ): ByteArray? {
        val resolver = context.contentResolver
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        } ?: return null

        val srcWidth = boundsOptions.outWidth
        val srcHeight = boundsOptions.outHeight
        if (srcWidth <= 0 || srcHeight <= 0) return null

        var sampleSize = 1
        val largestSide = max(srcWidth, srcHeight)
        while ((largestSide / sampleSize) > maxDimensionPx * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return null

        val rotationDegrees = readExifRotationDegrees(context, uri)
        val rotated = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val scaled = scaleDownIfNeeded(rotated, maxDimensionPx)
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
        var bytes = out.toByteArray()
        if (bytes.size > MAX_UPLOAD_BYTES) {
            out.reset()
            scaled.compress(Bitmap.CompressFormat.JPEG, 65, out)
            bytes = out.toByteArray()
        }
        scaled.recycle()
        return bytes
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimensionPx: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDimensionPx) return bitmap
        val ratio = maxDimensionPx.toFloat() / largest.toFloat()
        val targetWidth = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val targetHeight = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true).also {
            if (it != bitmap) bitmap.recycle()
        }
    }

    private fun readExifRotationDegrees(context: Context, uri: Uri): Float {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (_: Exception) {
            0f
        }
    }
}
