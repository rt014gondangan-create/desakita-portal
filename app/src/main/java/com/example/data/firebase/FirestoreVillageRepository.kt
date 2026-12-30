package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.local.VillageSeedData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FirestoreVillageRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Silakan masuk dengan akun Google terlebih dahulu.")
    }

    fun observeArticles(): Flow<List<NewsArticleDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("news_articles")
                .whereEqualTo("villageId", VILLAGE_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        NewsArticleDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<NewsArticleDoc> { it.featured }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "news_articles")
                    throw error
                }
        )
    }

    fun observeAnnouncements(): Flow<List<AnnouncementDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("announcements")
                .whereEqualTo("villageId", VILLAGE_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AnnouncementDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<AnnouncementDoc> { it.pinned }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "announcements")
                    throw error
                }
        )
    }

    fun observeGalleryItems(): Flow<List<GalleryItemDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("gallery_items")
                .whereEqualTo("villageId", VILLAGE_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GalleryItemDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "gallery_items")
                    throw error
                }
        )
    }

    fun observeBookmarkedIds(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.map { it.id }.toSet()
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    fun observeReadAnnouncementIds(): Flow<Set<String>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/read_announcements"
        emitAll(
            db.collection("users").document(uid).collection("read_announcements")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.map { it.id }.toSet()
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, path)
                    throw error
                }
        )
    }

    suspend fun setBookmarked(articleId: String, bookmarked: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$articleId"
        return try {
            val uid = requireUserId()
            require(articleId.isNotBlank()) { "ID berita tidak valid" }
            val ref = db.collection("users").document(uid).collection("bookmarks").document(articleId)
            docPath = ref.path
            if (bookmarked) {
                ref.set(
                    mapOf(
                        "articleId" to articleId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (bookmarked) OperationType.CREATE else OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAnnouncementRead(announcementId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/read_announcements/$announcementId"
        return try {
            val uid = requireUserId()
            require(announcementId.isNotBlank()) { "ID pengumuman tidak valid" }
            val ref = db.collection("users").document(uid).collection("read_announcements").document(announcementId)
            docPath = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                ref.set(
                    mapOf(
                        "announcementId" to announcementId,
                        "readAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createArticle(
        title: String,
        summary: String,
        content: String,
        category: String,
        authorName: String,
        authorRole: String,
        drawableKey: String,
        imageUrlRaw: String,
        featured: Boolean
    ): Result<Unit> {
        var docPath = "news_articles"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanSummary = summary.trim()
            val cleanContent = content.trim()
            val cleanUrl = normalizeImageUrl(imageUrlRaw)
            require(cleanTitle.length in 3..180) { "Judul berita harus 3–180 karakter." }
            require(cleanSummary.length in 3..400) { "Ringkasan harus 3–400 karakter." }
            require(cleanContent.length in 10..12000) { "Isi berita minimal 10 karakter." }
            require(imageUrlRaw.isBlank() || cleanUrl.isNotEmpty()) { "URL foto harus diawali https:// (mendukung tautan Google Drive)." }

            val words = cleanContent.split(Regex("\\s+")).size
            val readMinutes = (words / 160).coerceIn(1, 60)
            val dateLabel = formatIndonesianDate(Date())
            val docRef = db.collection("news_articles").document()
            docPath = docRef.path

            val payload = buildMap<String, Any> {
                put("villageId", VILLAGE_ID)
                put("authorUid", uid)
                put("title", cleanTitle)
                put("summary", cleanSummary)
                put("content", cleanContent)
                put("category", category)
                put("author", authorName.trim().ifBlank { "Warga Gondangan" }.take(80))
                put("authorRole", authorRole.trim().ifBlank { "Kontributor Desa" }.take(80))
                put("publishedDate", dateLabel)
                put("readTimeMinutes", readMinutes.toLong())
                put("drawableKey", drawableKey.ifBlank { "gotong_royong" })
                if (cleanUrl.isNotEmpty()) put("imageUrl", cleanUrl)
                put("featured", featured)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateArticle(
        articleId: String,
        title: String,
        summary: String,
        content: String,
        category: String,
        authorName: String,
        authorRole: String,
        drawableKey: String,
        imageUrlRaw: String,
        featured: Boolean
    ): Result<Unit> {
        val docPath = "news_articles/$articleId"
        return try {
            requireUserId()
            val cleanTitle = title.trim()
            val cleanSummary = summary.trim()
            val cleanContent = content.trim()
            val cleanUrl = normalizeImageUrl(imageUrlRaw)
            require(cleanTitle.length in 3..180) { "Judul berita harus 3–180 karakter." }
            require(cleanSummary.length in 3..400) { "Ringkasan harus 3–400 karakter." }
            require(cleanContent.length in 10..12000) { "Isi berita minimal 10 karakter." }
            require(imageUrlRaw.isBlank() || cleanUrl.isNotEmpty()) { "URL foto harus diawali https:// (mendukung tautan Google Drive)." }

            val words = cleanContent.split(Regex("\\s+")).size
            val readMinutes = (words / 160).coerceIn(1, 60)

            val payload = mapOf(
                "title" to cleanTitle,
                "summary" to cleanSummary,
                "content" to cleanContent,
                "category" to category,
                "author" to authorName.trim().ifBlank { "Warga Gondangan" }.take(80),
                "authorRole" to authorRole.trim().ifBlank { "Kontributor Desa" }.take(80),
                "readTimeMinutes" to readMinutes.toLong(),
                "drawableKey" to drawableKey.ifBlank { "gotong_royong" },
                "imageUrl" to cleanUrl,
                "featured" to featured,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("news_articles").document(articleId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteArticle(articleId: String): Result<Unit> {
        val docPath = "news_articles/$articleId"
        return try {
            requireUserId()
            db.collection("news_articles").document(articleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createAnnouncement(
        title: String,
        body: String,
        category: String,
        priority: String,
        issuer: String,
        eventDate: String,
        location: String,
        pinned: Boolean
    ): Result<Unit> {
        var docPath = "announcements"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            val cleanIssuer = issuer.trim()
            val cleanEventDate = eventDate.trim()
            val cleanLocation = location.trim()
            require(cleanTitle.length in 3..180) { "Judul pengumuman harus 3–180 karakter." }
            require(cleanBody.length in 10..6000) { "Isi pengumuman minimal 10 karakter." }
            require(cleanIssuer.length in 2..100) { "Pengirim harus 2–100 karakter." }
            require(cleanEventDate.length in 2..80) { "Jadwal wajib diisi." }
            require(cleanLocation.length in 2..120) { "Lokasi wajib diisi." }

            val docRef = db.collection("announcements").document()
            docPath = docRef.path
            val payload = mapOf(
                "villageId" to VILLAGE_ID,
                "authorUid" to uid,
                "title" to cleanTitle,
                "body" to cleanBody,
                "category" to category,
                "priority" to priority,
                "issuer" to cleanIssuer,
                "eventDate" to cleanEventDate,
                "location" to cleanLocation,
                "pinned" to pinned,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateAnnouncement(
        announcementId: String,
        title: String,
        body: String,
        category: String,
        priority: String,
        issuer: String,
        eventDate: String,
        location: String,
        pinned: Boolean
    ): Result<Unit> {
        val docPath = "announcements/$announcementId"
        return try {
            requireUserId()
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            val cleanIssuer = issuer.trim()
            val cleanEventDate = eventDate.trim()
            val cleanLocation = location.trim()
            require(cleanTitle.length in 3..180) { "Judul pengumuman harus 3–180 karakter." }
            require(cleanBody.length in 10..6000) { "Isi pengumuman minimal 10 karakter." }
            require(cleanIssuer.length in 2..100) { "Pengirim harus 2–100 karakter." }
            require(cleanEventDate.length in 2..80) { "Jadwal wajib diisi." }
            require(cleanLocation.length in 2..120) { "Lokasi wajib diisi." }

            val payload = mapOf(
                "title" to cleanTitle,
                "body" to cleanBody,
                "category" to category,
                "priority" to priority,
                "issuer" to cleanIssuer,
                "eventDate" to cleanEventDate,
                "location" to cleanLocation,
                "pinned" to pinned,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("announcements").document(announcementId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val docPath = "announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createGalleryItem(
        title: String,
        caption: String,
        category: String,
        photographer: String,
        location: String,
        drawableKey: String,
        imageUrlRaw: String
    ): Result<Unit> {
        var docPath = "gallery_items"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanCaption = caption.trim()
            val cleanLocation = location.trim()
            val cleanPhotographer = photographer.trim().ifBlank { "Tim Dokumentasi Desa" }.take(80)
            val cleanUrl = normalizeImageUrl(imageUrlRaw)
            require(cleanTitle.length in 3..140) { "Judul foto harus 3–140 karakter." }
            require(cleanCaption.length in 3..600) { "Keterangan minimal 3 karakter." }
            require(cleanLocation.length in 2..120) { "Lokasi wajib diisi." }
            require(imageUrlRaw.isBlank() || cleanUrl.isNotEmpty()) { "URL foto harus diawali https:// (mendukung tautan Google Drive)." }

            val dateLabel = formatIndonesianDate(Date())
            val docRef = db.collection("gallery_items").document()
            docPath = docRef.path

            val payload = buildMap<String, Any> {
                put("villageId", VILLAGE_ID)
                put("authorUid", uid)
                put("title", cleanTitle)
                put("caption", cleanCaption)
                put("category", category)
                put("photographer", cleanPhotographer)
                put("dateTaken", dateLabel)
                put("location", cleanLocation)
                put("drawableKey", drawableKey.ifBlank { "gotong_royong" })
                if (cleanUrl.isNotEmpty()) put("imageUrl", cleanUrl)
                put("aspectRatioHint", 1.05)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGalleryItem(
        itemId: String,
        title: String,
        caption: String,
        category: String,
        photographer: String,
        location: String,
        drawableKey: String,
        imageUrlRaw: String
    ): Result<Unit> {
        val docPath = "gallery_items/$itemId"
        return try {
            requireUserId()
            val cleanTitle = title.trim()
            val cleanCaption = caption.trim()
            val cleanLocation = location.trim()
            val cleanPhotographer = photographer.trim().ifBlank { "Tim Dokumentasi Desa" }.take(80)
            val cleanUrl = normalizeImageUrl(imageUrlRaw)
            require(cleanTitle.length in 3..140) { "Judul foto harus 3–140 karakter." }
            require(cleanCaption.length in 3..600) { "Keterangan minimal 3 karakter." }
            require(cleanLocation.length in 2..120) { "Lokasi wajib diisi." }
            require(imageUrlRaw.isBlank() || cleanUrl.isNotEmpty()) { "URL foto harus diawali https:// (mendukung tautan Google Drive)." }

            val payload = mapOf(
                "title" to cleanTitle,
                "caption" to cleanCaption,
                "category" to category,
                "photographer" to cleanPhotographer,
                "location" to cleanLocation,
                "drawableKey" to drawableKey.ifBlank { "gotong_royong" },
                "imageUrl" to cleanUrl,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("gallery_items").document(itemId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGalleryItem(itemId: String): Result<Unit> {
        val docPath = "gallery_items/$itemId"
        return try {
            requireUserId()
            db.collection("gallery_items").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Populates starter Desa Gondangan content into Firestore if collections are empty.
     * Safe to invoke multiple times; skips collections that already contain documents.
     */
    suspend fun seedStarterDataIfEmpty(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            var hasWrites = false

            val existingNews = db.collection("news_articles")
                .whereEqualTo("villageId", VILLAGE_ID)
                .limit(1)
                .get()
                .await()
            if (existingNews.isEmpty) {
                VillageSeedData.newsArticles.forEach { item ->
                    val ref = db.collection("news_articles").document(item.id)
                    batch.set(
                        ref,
                        mapOf(
                            "villageId" to VILLAGE_ID,
                            "authorUid" to uid,
                            "title" to item.title,
                            "summary" to item.summary,
                            "content" to item.content,
                            "category" to item.category,
                            "author" to item.author,
                            "authorRole" to item.authorRole,
                            "publishedDate" to item.publishedDate,
                            "readTimeMinutes" to item.readTimeMinutes.toLong(),
                            "drawableKey" to item.drawableKey,
                            "featured" to item.isFeatured,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    hasWrites = true
                }
            }

            val existingAnn = db.collection("announcements")
                .whereEqualTo("villageId", VILLAGE_ID)
                .limit(1)
                .get()
                .await()
            if (existingAnn.isEmpty) {
                VillageSeedData.announcements.forEach { item ->
                    val ref = db.collection("announcements").document(item.id)
                    batch.set(
                        ref,
                        mapOf(
                            "villageId" to VILLAGE_ID,
                            "authorUid" to uid,
                            "title" to item.title,
                            "body" to item.body,
                            "category" to item.category,
                            "priority" to item.priority,
                            "issuer" to item.issuer,
                            "eventDate" to item.eventDate,
                            "location" to item.location,
                            "pinned" to item.isPinned,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    hasWrites = true
                }
            }

            val existingGal = db.collection("gallery_items")
                .whereEqualTo("villageId", VILLAGE_ID)
                .limit(1)
                .get()
                .await()
            if (existingGal.isEmpty) {
                VillageSeedData.galleryItems.forEach { item ->
                    val ref = db.collection("gallery_items").document(item.id)
                    batch.set(
                        ref,
                        mapOf(
                            "villageId" to VILLAGE_ID,
                            "authorUid" to uid,
                            "title" to item.title,
                            "caption" to item.caption,
                            "category" to item.category,
                            "photographer" to item.photographer,
                            "dateTaken" to item.dateTaken,
                            "location" to item.location,
                            "drawableKey" to item.drawableKey,
                            "aspectRatioHint" to item.aspectRatioHint.toDouble(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    hasWrites = true
                }
            }

            if (hasWrites) {
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_starter_data")
            Result.failure(e)
        }
    }

    fun observeOfficials(): Flow<List<OfficialDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("officials")
                .whereEqualTo("villageId", VILLAGE_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OfficialDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<OfficialDoc> { it.sortOrder }
                            .thenBy { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "officials")
                    throw error
                }
        )
    }

    suspend fun createOfficial(
        name: String,
        roleTitle: String,
        scopeLevel: String,
        unitLabel: String,
        notes: String,
        sortOrder: Int,
        photoUrlRaw: String = ""
    ): Result<Unit> {
        var docPath = "officials"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanRole = roleTitle.trim()
            val cleanUnit = unitLabel.trim()
            val cleanNotes = notes.trim().take(300)
            val rawPhoto = photoUrlRaw.trim()
            val cleanPhotoUrl = normalizeImageUrl(rawPhoto)
            require(cleanName.length in 2..100) { "Nama pengurus harus 2–100 karakter." }
            require(cleanRole.length in 2..80) { "Jabatan harus 2–80 karakter." }
            require(scopeLevel in listOf("RW", "RT")) { "Tingkat harus RW atau RT." }
            require(cleanUnit.length in 2..40) { "Wilayah/RT harus 2–40 karakter." }
            require(sortOrder in 1..999) { "Urutan tampil harus 1–999." }
            require(!rawPhoto.contains("drive.google.com/drive/", ignoreCase = true)) {
                "Gunakan link bagikan 1 file foto Google Drive (/file/d/...), bukan link halaman my-drive."
            }
            require(rawPhoto.isEmpty() || cleanPhotoUrl.isNotEmpty()) {
                "URL foto harus diawali https:// (mendukung link bagikan Google Drive)."
            }

            val docRef = db.collection("officials").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("villageId", VILLAGE_ID)
                put("authorUid", uid)
                put("name", cleanName)
                put("roleTitle", cleanRole)
                put("scopeLevel", scopeLevel)
                put("unitLabel", cleanUnit)
                if (cleanNotes.isNotEmpty()) put("notes", cleanNotes)
                if (cleanPhotoUrl.isNotEmpty()) put("photoUrl", cleanPhotoUrl)
                put("sortOrder", sortOrder.toLong())
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOfficial(
        officialId: String,
        name: String,
        roleTitle: String,
        scopeLevel: String,
        unitLabel: String,
        notes: String,
        sortOrder: Int,
        photoUrlRaw: String = ""
    ): Result<Unit> {
        val docPath = "officials/$officialId"
        return try {
            requireUserId()
            val cleanName = name.trim()
            val cleanRole = roleTitle.trim()
            val cleanUnit = unitLabel.trim()
            val cleanNotes = notes.trim().take(300)
            val rawPhoto = photoUrlRaw.trim()
            val cleanPhotoUrl = normalizeImageUrl(rawPhoto)
            require(cleanName.length in 2..100) { "Nama pengurus harus 2–100 karakter." }
            require(cleanRole.length in 2..80) { "Jabatan harus 2–80 karakter." }
            require(scopeLevel in listOf("RW", "RT")) { "Tingkat harus RW atau RT." }
            require(cleanUnit.length in 2..40) { "Wilayah/RT harus 2–40 karakter." }
            require(sortOrder in 1..999) { "Urutan tampil harus 1–999." }
            require(!rawPhoto.contains("drive.google.com/drive/", ignoreCase = true)) {
                "Gunakan link bagikan 1 file foto Google Drive (/file/d/...), bukan link halaman my-drive."
            }
            require(rawPhoto.isEmpty() || cleanPhotoUrl.isNotEmpty()) {
                "URL foto harus diawali https:// (mendukung link bagikan Google Drive)."
            }

            val payload = mapOf(
                "name" to cleanName,
                "roleTitle" to cleanRole,
                "scopeLevel" to scopeLevel,
                "unitLabel" to cleanUnit,
                "notes" to cleanNotes,
                "photoUrl" to cleanPhotoUrl,
                "sortOrder" to sortOrder.toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("officials").document(officialId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteOfficial(officialId: String): Result<Unit> {
        val docPath = "officials/$officialId"
        return try {
            requireUserId()
            db.collection("officials").document(officialId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedKetuaRwIfEmpty(): Result<Unit> {
        val docPath = "officials"
        return try {
            val uid = requireUserId()
            val existingIds = db.collection("officials")
                .whereEqualTo("villageId", VILLAGE_ID)
                .get()
                .await()
                .documents
                .map { it.id }
                .toSet()
            val missing = DEFAULT_RW_OFFICIALS.filterNot { it.docId in existingIds }
            if (missing.isNotEmpty()) {
                val batch = db.batch()
                missing.forEach { spec ->
                    val ref = db.collection("officials").document(spec.docId)
                    batch.set(
                        ref,
                        buildMap<String, Any> {
                            put("villageId", VILLAGE_ID)
                            put("authorUid", uid)
                            put("name", spec.name)
                            put("roleTitle", spec.roleTitle)
                            put("scopeLevel", spec.scopeLevel)
                            put("unitLabel", spec.unitLabel)
                            if (spec.notes.isNotEmpty()) put("notes", spec.notes)
                            put("sortOrder", spec.sortOrder.toLong())
                            put("createdAt", FieldValue.serverTimestamp())
                            put("updatedAt", FieldValue.serverTimestamp())
                        }
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeRtCashEntries(): Flow<List<RtCashEntryDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("rt_cash_entries")
                .whereEqualTo("villageId", VILLAGE_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RtCashEntryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "rt_cash_entries")
                    throw error
                }
        )
    }

    suspend fun createCashEntry(
        title: String,
        entryType: String,
        category: String,
        amount: Long,
        dateLabel: String,
        unitLabel: String,
        note: String
    ): Result<Unit> {
        var docPath = "rt_cash_entries"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanDate = dateLabel.trim().ifBlank { formatIndonesianDate(Date()) }
            val cleanUnit = unitLabel.trim().ifBlank { "RT 014" }
            val cleanNote = note.trim().take(400)
            require(cleanTitle.length in 3..120) { "Uraian transaksi harus 3–120 karakter." }
            require(entryType in listOf("INCOME", "EXPENSE")) { "Jenis transaksi tidak valid." }
            require(amount in 1L..1_000_000_000L) { "Nominal harus lebih dari Rp 0." }
            require(cleanUnit.length in 2..40) { "Label RT harus 2–40 karakter." }

            val docRef = db.collection("rt_cash_entries").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("villageId", VILLAGE_ID)
                put("authorUid", uid)
                put("title", cleanTitle)
                put("entryType", entryType)
                put("category", category)
                put("amount", amount)
                put("dateLabel", cleanDate.take(40))
                put("unitLabel", cleanUnit)
                if (cleanNote.isNotEmpty()) put("note", cleanNote)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCashEntry(
        entryId: String,
        title: String,
        entryType: String,
        category: String,
        amount: Long,
        dateLabel: String,
        unitLabel: String,
        note: String
    ): Result<Unit> {
        val docPath = "rt_cash_entries/$entryId"
        return try {
            requireUserId()
            val cleanTitle = title.trim()
            val cleanDate = dateLabel.trim().ifBlank { formatIndonesianDate(Date()) }
            val cleanUnit = unitLabel.trim().ifBlank { "RT 014" }
            val cleanNote = note.trim().take(400)
            require(cleanTitle.length in 3..120) { "Uraian transaksi harus 3–120 karakter." }
            require(entryType in listOf("INCOME", "EXPENSE")) { "Jenis transaksi tidak valid." }
            require(amount in 1L..1_000_000_000L) { "Nominal harus lebih dari Rp 0." }
            require(cleanUnit.length in 2..40) { "Label RT harus 2–40 karakter." }

            val payload = mapOf(
                "title" to cleanTitle,
                "entryType" to entryType,
                "category" to category,
                "amount" to amount,
                "dateLabel" to cleanDate.take(40),
                "unitLabel" to cleanUnit,
                "note" to cleanNote,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("rt_cash_entries").document(entryId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCashEntry(entryId: String): Result<Unit> {
        val docPath = "rt_cash_entries/$entryId"
        return try {
            requireUserId()
            db.collection("rt_cash_entries").document(entryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeRwProfile(): Flow<RwProfileDoc?> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("rw_profiles")
                .whereEqualTo("villageId", VILLAGE_ID)
                .limit(1)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RwProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).firstOrNull()
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "rw_profiles")
                    throw error
                }
        )
    }

    suspend fun saveRwProfile(
        rwTitle: String,
        chairName: String,
        vision: String,
        mission: String,
        history: String,
        areaNote: String,
        mapsUrlRaw: String
    ): Result<Unit> {
        val docPath = "rw_profiles/$VILLAGE_ID"
        return try {
            val uid = requireUserId()
            val cleanTitle = rwTitle.trim()
            val cleanChair = chairName.trim()
            val cleanVision = vision.trim().take(1000)
            val cleanMission = mission.trim().take(3000)
            val cleanHistory = history.trim().take(2000)
            val cleanArea = areaNote.trim().take(400)
            val cleanMaps = normalizeHttpsUrl(mapsUrlRaw)
            require(cleanTitle.length in 2..100) { "Nama RW harus 2–100 karakter." }
            require(cleanChair.length in 2..100) { "Nama Ketua RW harus 2–100 karakter." }
            require(mapsUrlRaw.isBlank() || cleanMaps.isNotEmpty()) { "Tautan peta harus diawali https://" }

            val docRef = db.collection("rw_profiles").document(VILLAGE_ID)
            val existing = db.collection("rw_profiles")
                .whereEqualTo("villageId", VILLAGE_ID)
                .limit(1)
                .get()
                .await()
                .documents
                .firstOrNull()

            if (existing != null) {
                val updatePayload = mapOf(
                    "rwTitle" to cleanTitle,
                    "chairName" to cleanChair,
                    "vision" to cleanVision,
                    "mission" to cleanMission,
                    "history" to cleanHistory,
                    "areaNote" to cleanArea,
                    "mapsUrl" to cleanMaps,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                existing.reference.update(updatePayload).await()
            } else {
                val createPayload = buildMap<String, Any> {
                    put("villageId", VILLAGE_ID)
                    put("authorUid", uid)
                    put("rwTitle", cleanTitle)
                    put("chairName", cleanChair)
                    if (cleanVision.isNotEmpty()) put("vision", cleanVision)
                    if (cleanMission.isNotEmpty()) put("mission", cleanMission)
                    if (cleanHistory.isNotEmpty()) put("history", cleanHistory)
                    if (cleanArea.isNotEmpty()) put("areaNote", cleanArea)
                    if (cleanMaps.isNotEmpty()) put("mapsUrl", cleanMaps)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeRtUnits(): Flow<List<RtUnitDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("rt_units")
                .whereEqualTo("villageId", VILLAGE_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RtUnitDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<RtUnitDoc> { it.sortOrder }
                            .thenBy { it.unitName.lowercase(Locale.getDefault()) }
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "rt_units")
                    throw error
                }
        )
    }

    suspend fun createRtUnit(
        unitName: String,
        locationNote: String,
        mapsUrlRaw: String,
        kkCount: Int,
        maleCount: Int,
        femaleCount: Int,
        residentCount: Int,
        sortOrder: Int
    ): Result<Unit> {
        var docPath = "rt_units"
        return try {
            val uid = requireUserId()
            val cleanName = unitName.trim()
            val cleanLoc = locationNote.trim().take(250)
            val cleanMaps = normalizeHttpsUrl(mapsUrlRaw)
            val resolvedTotal = if (residentCount > 0) residentCount else (maleCount + femaleCount)
            require(cleanName.length in 2..40) { "Nama RT / lokasi harus 2–40 karakter." }
            require(mapsUrlRaw.isBlank() || cleanMaps.isNotEmpty()) { "Tautan peta harus diawali https://" }
            require(kkCount in 0..50_000) { "Jumlah KK harus 0–50.000." }
            require(maleCount in 0..100_000) { "Jumlah laki-laki harus 0–100.000." }
            require(femaleCount in 0..100_000) { "Jumlah perempuan harus 0–100.000." }
            require(resolvedTotal in 0..200_000) { "Total warga harus 0–200.000." }
            require(sortOrder in 1..999) { "Urutan tampil harus 1–999." }

            val docRef = db.collection("rt_units").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("villageId", VILLAGE_ID)
                put("authorUid", uid)
                put("unitName", cleanName)
                if (cleanLoc.isNotEmpty()) put("locationNote", cleanLoc)
                if (cleanMaps.isNotEmpty()) put("mapsUrl", cleanMaps)
                put("kkCount", kkCount.toLong())
                put("maleCount", maleCount.toLong())
                put("femaleCount", femaleCount.toLong())
                put("residentCount", resolvedTotal.toLong())
                put("sortOrder", sortOrder.toLong())
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateRtUnit(
        unitId: String,
        unitName: String,
        locationNote: String,
        mapsUrlRaw: String,
        kkCount: Int,
        maleCount: Int,
        femaleCount: Int,
        residentCount: Int,
        sortOrder: Int
    ): Result<Unit> {
        val docPath = "rt_units/$unitId"
        return try {
            requireUserId()
            val cleanName = unitName.trim()
            val cleanLoc = locationNote.trim().take(250)
            val cleanMaps = normalizeHttpsUrl(mapsUrlRaw)
            val resolvedTotal = if (residentCount > 0) residentCount else (maleCount + femaleCount)
            require(cleanName.length in 2..40) { "Nama RT / lokasi harus 2–40 karakter." }
            require(mapsUrlRaw.isBlank() || cleanMaps.isNotEmpty()) { "Tautan peta harus diawali https://" }
            require(kkCount in 0..50_000) { "Jumlah KK harus 0–50.000." }
            require(maleCount in 0..100_000) { "Jumlah laki-laki harus 0–100.000." }
            require(femaleCount in 0..100_000) { "Jumlah perempuan harus 0–100.000." }
            require(resolvedTotal in 0..200_000) { "Total warga harus 0–200.000." }
            require(sortOrder in 1..999) { "Urutan tampil harus 1–999." }

            val payload = mapOf(
                "unitName" to cleanName,
                "locationNote" to cleanLoc,
                "mapsUrl" to cleanMaps,
                "kkCount" to kkCount.toLong(),
                "maleCount" to maleCount.toLong(),
                "femaleCount" to femaleCount.toLong(),
                "residentCount" to resolvedTotal.toLong(),
                "sortOrder" to sortOrder.toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("rt_units").document(unitId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRtUnit(unitId: String): Result<Unit> {
        val docPath = "rt_units/$unitId"
        return try {
            requireUserId()
            db.collection("rt_units").document(unitId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observePublicComplaints(): Flow<List<ComplaintDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("complaints")
                .whereEqualTo("villageId", VILLAGE_ID)
                .whereEqualTo("isPublic", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ComplaintDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "complaints_public")
                    throw error
                }
        )
    }

    fun observeMyComplaints(reporterUid: String): Flow<List<ComplaintDoc>> = flow {
        if (reporterUid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("complaints")
                .whereEqualTo("villageId", VILLAGE_ID)
                .whereEqualTo("reporterUid", reporterUid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ComplaintDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "complaints_mine")
                    throw error
                }
        )
    }

    fun observeAllComplaints(): Flow<List<ComplaintDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("complaints")
                .whereEqualTo("villageId", VILLAGE_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ComplaintDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<ComplaintDoc> { it.isPublic }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "complaints_admin")
                    throw error
                }
        )
    }

    suspend fun createComplaint(
        reporterName: String,
        title: String,
        description: String,
        category: String,
        unitLabel: String,
        imageUrlRaw: String
    ): Result<String> {
        var docPath = "complaints"
        return try {
            val uid = requireUserId()
            val cleanName = reporterName.trim().ifBlank { "Warga Gondangan" }.take(80)
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            val cleanUnit = unitLabel.trim().ifBlank { "RT 014" }.take(40)
            val cleanUrl = normalizeImageUrl(imageUrlRaw)
            val allowedCategories = listOf("Infrastruktur", "Kebersihan", "Keamanan", "Sosial", "Layanan", "Lainnya")
            require(cleanName.length >= 2) { "Nama pelapor minimal 2 karakter." }
            require(cleanTitle.length in 3..140) { "Judul laporan harus 3–140 karakter." }
            require(cleanDesc.length in 10..3000) { "Uraian laporan minimal 10 karakter." }
            require(category in allowedCategories) { "Kategori tidak valid." }
            require(cleanUnit.length >= 2) { "Lokasi/RT minimal 2 karakter." }
            require(imageUrlRaw.isBlank() || cleanUrl.isNotEmpty()) { "URL foto harus diawali https:// (mendukung Google Drive)." }

            val ticketSuffix = (System.currentTimeMillis() % 90000L + 10000L).toString()
            val ticketCode = "ADU-$ticketSuffix"
            val docRef = db.collection("complaints").document()
            docPath = docRef.path

            val payload = buildMap<String, Any> {
                put("villageId", VILLAGE_ID)
                put("reporterUid", uid)
                put("reporterName", cleanName)
                put("ticketCode", ticketCode)
                put("title", cleanTitle)
                put("description", cleanDesc)
                put("category", category)
                put("unitLabel", cleanUnit)
                if (cleanUrl.isNotEmpty()) put("imageUrl", cleanUrl)
                put("status", "RECEIVED")
                put("isPublic", false)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(ticketCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun moderateComplaint(
        complaintId: String,
        status: String,
        isPublic: Boolean,
        adminReply: String
    ): Result<Unit> {
        val docPath = "complaints/$complaintId"
        return try {
            requireUserId()
            require(status in listOf("RECEIVED", "IN_PROGRESS", "RESOLVED")) { "Status tidak valid." }
            val cleanReply = adminReply.trim().take(2000)
            val payload = mapOf(
                "status" to status,
                "isPublic" to isPublic,
                "adminReply" to cleanReply,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("complaints").document(complaintId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteComplaint(complaintId: String): Result<Unit> {
        val docPath = "complaints/$complaintId"
        return try {
            requireUserId()
            db.collection("complaints").document(complaintId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeMyLetterRequests(requesterUid: String): Flow<List<LetterRequestDoc>> = flow {
        if (requesterUid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("letter_requests")
                .whereEqualTo("villageId", VILLAGE_ID)
                .whereEqualTo("requesterUid", requesterUid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LetterRequestDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "letter_requests_mine")
                    throw error
                }
        )
    }

    fun observeAllLetterRequests(): Flow<List<LetterRequestDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("letter_requests")
                .whereEqualTo("villageId", VILLAGE_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LetterRequestDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<LetterRequestDoc> { doc ->
                            when (doc.status) {
                                "RECEIVED" -> 0
                                "IN_PROGRESS" -> 1
                                "READY" -> 2
                                "COMPLETED" -> 3
                                else -> 4
                            }
                        }.thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "letter_requests_admin")
                    throw error
                }
        )
    }

    suspend fun createLetterRequest(
        requesterName: String,
        letterType: String,
        purpose: String,
        unitLabel: String,
        requestedAmount: Long,
        attachmentUrlRaw: String
    ): Result<String> {
        var docPath = "letter_requests"
        return try {
            val uid = requireUserId()
            val cleanName = requesterName.trim().take(100)
            val cleanPurpose = purpose.trim()
            val cleanUnit = unitLabel.trim().ifBlank { "RT 014" }.take(40)
            val cleanUrl = normalizeHttpsUrl(attachmentUrlRaw)
            require(cleanName.length >= 2) { "Nama lengkap pemohon minimal 2 karakter." }
            require(letterType in LETTER_TYPES) { "Jenis surat tidak valid." }
            require(cleanPurpose.length in 10..3000) { "Keterangan keperluan minimal 10 karakter." }
            require(cleanUnit.length >= 2) { "Asal RT/wilayah minimal 2 karakter." }
            require(requestedAmount in 0L..1_000_000_000L) { "Nominal dana harus 0 sampai Rp 1.000.000.000." }
            require(attachmentUrlRaw.isBlank() || cleanUrl.isNotEmpty()) {
                "Tautan berkas harus diawali https:// (mis. tautan Google Drive)."
            }

            val ticketSuffix = (System.currentTimeMillis() % 90000L + 10000L).toString()
            val ticketCode = "SRT-$ticketSuffix"
            val docRef = db.collection("letter_requests").document()
            docPath = docRef.path

            val payload = buildMap<String, Any> {
                put("villageId", VILLAGE_ID)
                put("requesterUid", uid)
                put("requesterName", cleanName)
                put("ticketCode", ticketCode)
                put("letterType", letterType)
                put("purpose", cleanPurpose)
                put("unitLabel", cleanUnit)
                if (requestedAmount > 0L) put("requestedAmount", requestedAmount)
                if (cleanUrl.isNotEmpty()) put("attachmentUrl", cleanUrl)
                put("status", "RECEIVED")
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(ticketCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLetterRequestStatus(
        requestId: String,
        status: String,
        letterNumber: String,
        adminNote: String
    ): Result<Unit> {
        val docPath = "letter_requests/$requestId"
        return try {
            requireUserId()
            require(status in listOf("RECEIVED", "IN_PROGRESS", "READY", "COMPLETED", "REJECTED")) {
                "Status pengajuan tidak valid."
            }
            val cleanNumber = letterNumber.trim().take(80)
            val cleanNote = adminNote.trim().take(1500)
            val payload = mapOf(
                "status" to status,
                "letterNumber" to cleanNumber,
                "adminNote" to cleanNote,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("letter_requests").document(requestId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteLetterRequest(requestId: String): Result<Unit> {
        val docPath = "letter_requests/$requestId"
        return try {
            requireUserId()
            db.collection("letter_requests").document(requestId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observePublicLapakItems(): Flow<List<LapakItemDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("lapak_items")
                .whereEqualTo("villageId", VILLAGE_ID)
                .whereEqualTo("isApproved", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LapakItemDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<LapakItemDoc> { it.isAvailable }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "lapak_public")
                    throw error
                }
        )
    }

    fun observeMyLapakItems(ownerUid: String): Flow<List<LapakItemDoc>> = flow {
        if (ownerUid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("lapak_items")
                .whereEqualTo("villageId", VILLAGE_ID)
                .whereEqualTo("ownerUid", ownerUid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LapakItemDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "lapak_mine")
                    throw error
                }
        )
    }

    fun observeAllLapakItemsAdmin(): Flow<List<LapakItemDoc>> = flow {
        val uid = auth.currentUser?.uid
        emitAll(
            db.collection("lapak_items")
                .whereEqualTo("villageId", VILLAGE_ID)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LapakItemDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<LapakItemDoc> { it.isApproved }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, uid, "lapak_admin")
                    throw error
                }
        )
    }

    suspend fun createLapakItem(
        title: String,
        description: String,
        category: String,
        price: Long,
        unitLabel: String,
        sellerName: String,
        whatsappRaw: String,
        imageUrlRaw: String,
        drawableKey: String,
        isAvailable: Boolean,
        publishApproved: Boolean
    ): Result<Unit> {
        var docPath = "lapak_items"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            val cleanUnit = unitLabel.trim()
            val cleanSeller = sellerName.trim()
            val cleanWa = normalizeWhatsappInput(whatsappRaw)
            val rawImage = imageUrlRaw.trim()
            require(!rawImage.contains("drive.google.com/drive/", ignoreCase = true)) {
                "Gunakan tautan file foto (/file/d/...) atau tombol upload ke Drive, bukan tautan folder/my-drive."
            }
            val cleanImg = normalizeImageUrl(rawImage)
            require(cleanTitle.length in 3..120) { "Nama produk/jasa harus 3–120 karakter." }
            require(cleanDesc.length in 10..1500) { "Deskripsi harus 10–1500 karakter." }
            require(category in LAPAK_CATEGORIES) { "Kategori lapak tidak valid." }
            require(price in 0L..100_000_000L) { "Harga harus antara 0 sampai 100.000.000." }
            require(cleanUnit.length in 2..40) { "RT / lokasi penjual harus 2–40 karakter." }
            require(cleanSeller.length in 2..80) { "Nama penjual/usaha harus 2–80 karakter." }
            require(cleanWa.isNotEmpty()) { "Nomor WhatsApp tidak valid (contoh: 081234567890)." }
            require(rawImage.isEmpty() || cleanImg.isNotEmpty()) { "URL foto harus diawali https://" }

            val docRef = db.collection("lapak_items").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("villageId", VILLAGE_ID)
                put("ownerUid", uid)
                put("title", cleanTitle)
                put("description", cleanDesc)
                put("category", category)
                put("price", price)
                put("unitLabel", cleanUnit)
                put("sellerName", cleanSeller)
                put("whatsappNumber", cleanWa)
                if (cleanImg.isNotEmpty()) put("imageUrl", cleanImg)
                put("drawableKey", drawableKey.ifBlank { "posyandu_warga" })
                put("isAvailable", isAvailable)
                put("isApproved", publishApproved)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLapakItem(
        itemId: String,
        title: String,
        description: String,
        category: String,
        price: Long,
        unitLabel: String,
        sellerName: String,
        whatsappRaw: String,
        imageUrlRaw: String,
        drawableKey: String,
        isAvailable: Boolean,
        isApproved: Boolean? = null
    ): Result<Unit> {
        val docPath = "lapak_items/$itemId"
        return try {
            requireUserId()
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            val cleanUnit = unitLabel.trim()
            val cleanSeller = sellerName.trim()
            val cleanWa = normalizeWhatsappInput(whatsappRaw)
            val rawImage = imageUrlRaw.trim()
            require(!rawImage.contains("drive.google.com/drive/", ignoreCase = true)) {
                "Gunakan tautan file foto (/file/d/...) atau tombol upload ke Drive, bukan tautan folder/my-drive."
            }
            val cleanImg = normalizeImageUrl(rawImage)
            require(cleanTitle.length in 3..120) { "Nama produk/jasa harus 3–120 karakter." }
            require(cleanDesc.length in 10..1500) { "Deskripsi harus 10–1500 karakter." }
            require(category in LAPAK_CATEGORIES) { "Kategori lapak tidak valid." }
            require(price in 0L..100_000_000L) { "Harga harus antara 0 sampai 100.000.000." }
            require(cleanUnit.length in 2..40) { "RT / lokasi penjual harus 2–40 karakter." }
            require(cleanSeller.length in 2..80) { "Nama penjual/usaha harus 2–80 karakter." }
            require(cleanWa.isNotEmpty()) { "Nomor WhatsApp tidak valid (contoh: 081234567890)." }
            require(rawImage.isEmpty() || cleanImg.isNotEmpty()) { "URL foto harus diawali https://" }

            val payload = buildMap<String, Any> {
                put("title", cleanTitle)
                put("description", cleanDesc)
                put("category", category)
                put("price", price)
                put("unitLabel", cleanUnit)
                put("sellerName", cleanSeller)
                put("whatsappNumber", cleanWa)
                put("imageUrl", cleanImg)
                put("drawableKey", drawableKey.ifBlank { "posyandu_warga" })
                put("isAvailable", isAvailable)
                if (isApproved != null) put("isApproved", isApproved)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("lapak_items").document(itemId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setLapakApproval(
        itemId: String,
        isApproved: Boolean,
        isAvailable: Boolean
    ): Result<Unit> {
        val docPath = "lapak_items/$itemId"
        return try {
            requireUserId()
            val payload = mapOf(
                "isApproved" to isApproved,
                "isAvailable" to isAvailable,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("lapak_items").document(itemId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteLapakItem(itemId: String): Result<Unit> {
        val docPath = "lapak_items/$itemId"
        return try {
            requireUserId()
            db.collection("lapak_items").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(error: Throwable, uid: String?, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
    }

    private fun formatIndonesianDate(date: Date): String {
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
        return formatter.format(date)
    }
}
