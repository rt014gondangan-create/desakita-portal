package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val VILLAGE_ID = "desa-gondangan"
const val ADMIN_EMAIL = "rt014gondangan@gmail.com"
const val RW_CHAIR_NAME = "Bpk. Bambang Trihono"
const val RW_TITLE = "RW 007 Gondangan–Moyogan"
const val RW_ADDRESS = "Desa Somokaton, Kec. Karangnongko, Kab. Klaten, Jawa Tengah 57483"
const val RW_FULL_ADDRESS = "RW 007 Gondangan–Moyogan (RT 013 Moyogan & RT 014 Gondangan), Desa Somokaton, Kec. Karangnongko, Kab. Klaten, Jawa Tengah 57483"
val RW_UNIT_OPTIONS = listOf("RT 013 Moyogan", "RT 014 Gondangan", "RW 007")

data class OfficialSeedSpec(
    val docId: String,
    val name: String,
    val roleTitle: String,
    val scopeLevel: String,
    val unitLabel: String,
    val notes: String,
    val sortOrder: Int
)

val DEFAULT_RW_OFFICIALS = listOf(
    OfficialSeedSpec(
        docId = "ketua_rw",
        name = RW_CHAIR_NAME,
        roleTitle = "Ketua RW",
        scopeLevel = "RW",
        unitLabel = "RW 007",
        notes = "Ketua RW 007 Gondangan–Moyogan.",
        sortOrder = 1
    ),
    OfficialSeedSpec(
        docId = "rt014_ketua",
        name = "Bpk. Lumadi",
        roleTitle = "Ketua RT",
        scopeLevel = "RT",
        unitLabel = "RT 014 Gondangan",
        notes = "",
        sortOrder = 10
    ),
    OfficialSeedSpec(
        docId = "rt014_sekretaris",
        name = "Bpk. Eko Cahyono",
        roleTitle = "Sekretaris",
        scopeLevel = "RT",
        unitLabel = "RT 014 Gondangan",
        notes = "",
        sortOrder = 11
    ),
    OfficialSeedSpec(
        docId = "rt014_bendahara",
        name = "Bpk. Mardiyono",
        roleTitle = "Bendahara",
        scopeLevel = "RT",
        unitLabel = "RT 014 Gondangan",
        notes = "",
        sortOrder = 12
    ),
    OfficialSeedSpec(
        docId = "rt014_kelistrikan",
        name = "Bpk. Dwi Yulianto",
        roleTitle = "Seksi Kelistrikan",
        scopeLevel = "RT",
        unitLabel = "RT 014 Gondangan",
        notes = "",
        sortOrder = 13
    ),
    OfficialSeedSpec(
        docId = "rt013_ketua",
        name = "Bpk. Heru",
        roleTitle = "Ketua RT",
        scopeLevel = "RT",
        unitLabel = "RT 013 Moyogan",
        notes = "Pengurus RT 013 Moyogan lainnya menyusul (proses pembaruan pengurus).",
        sortOrder = 20
    )
)

@Keep
@IgnoreExtraProperties
data class NewsArticleDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val authorUid: String = "",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val category: String = "Umum",
    val author: String = "",
    val authorRole: String = "Warga",
    val publishedDate: String = "",
    val readTimeMinutes: Long = 3L,
    val drawableKey: String = "gotong_royong",
    val imageUrl: String = "",
    val featured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnnouncementDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val authorUid: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "Umum",
    val priority: String = "NORMAL", // "URGENT", "EVENT", "NORMAL"
    val issuer: String = "",
    val eventDate: String = "",
    val location: String = "",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryItemDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val authorUid: String = "",
    val title: String = "",
    val caption: String = "",
    val category: String = "Lainnya",
    val photographer: String = "",
    val dateTaken: String = "",
    val location: String = "",
    val drawableKey: String = "gotong_royong",
    val imageUrl: String = "",
    val aspectRatioHint: Double = 1.1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkDoc(
    @DocumentId val id: String = "",
    val articleId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReadAnnouncementDoc(
    @DocumentId val id: String = "",
    val announcementId: String = "",
    @ServerTimestamp val readAt: Timestamp? = null
)

// UI-ready combined models carrying per-user bookmark/read state
data class NewsArticleItem(
    val id: String,
    val authorUid: String,
    val title: String,
    val summary: String,
    val content: String,
    val category: String,
    val author: String,
    val authorRole: String,
    val publishedDate: String,
    val readTimeMinutes: Int,
    val drawableKey: String,
    val imageUrl: String,
    val isFeatured: Boolean,
    val isBookmarked: Boolean,
    val createdAt: Timestamp?
)

data class AnnouncementItem(
    val id: String,
    val authorUid: String,
    val title: String,
    val body: String,
    val category: String,
    val priority: String,
    val issuer: String,
    val eventDate: String,
    val location: String,
    val isPinned: Boolean,
    val isRead: Boolean,
    val createdAt: Timestamp?
)

data class GalleryItem(
    val id: String,
    val authorUid: String,
    val title: String,
    val caption: String,
    val category: String,
    val photographer: String,
    val dateTaken: String,
    val location: String,
    val drawableKey: String,
    val imageUrl: String,
    val aspectRatioHint: Float,
    val createdAt: Timestamp?
)

@Keep
@IgnoreExtraProperties
data class OfficialDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val authorUid: String = "",
    val name: String = "",
    val roleTitle: String = "",
    val scopeLevel: String = "RT", // "RW" | "RT"
    val unitLabel: String = "RT 014",
    val notes: String = "",
    val photoUrl: String = "",
    val sortOrder: Long = 10L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class OfficialItem(
    val id: String,
    val authorUid: String,
    val name: String,
    val roleTitle: String,
    val scopeLevel: String,
    val unitLabel: String,
    val notes: String,
    val photoUrl: String = "",
    val sortOrder: Int,
    val createdAt: Timestamp?
)

@Keep
@IgnoreExtraProperties
data class RtCashEntryDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val authorUid: String = "",
    val title: String = "",
    val entryType: String = "INCOME", // "INCOME" | "EXPENSE"
    val category: String = "Iuran Warga",
    val amount: Long = 0L,
    val dateLabel: String = "",
    val unitLabel: String = "RT 014",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class RtCashEntryItem(
    val id: String,
    val authorUid: String,
    val title: String,
    val entryType: String,
    val category: String,
    val amount: Long,
    val dateLabel: String,
    val unitLabel: String,
    val note: String,
    val createdAt: Timestamp?
)

fun formatRupiah(amount: Long): String {
    val absValue = kotlin.math.abs(amount)
    val raw = absValue.toString()
    val grouped = buildString {
        raw.forEachIndexed { index, ch ->
            if (index > 0 && (raw.length - index) % 3 == 0) append('.')
            append(ch)
        }
    }
    return if (amount < 0) "-Rp $grouped" else "Rp $grouped"
}

@Keep
@IgnoreExtraProperties
data class RwProfileDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val authorUid: String = "",
    val rwTitle: String = RW_TITLE,
    val chairName: String = RW_CHAIR_NAME,
    val vision: String = "",
    val mission: String = "",
    val history: String = "",
    val areaNote: String = RW_FULL_ADDRESS,
    val mapsUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class RwProfileItem(
    val id: String = VILLAGE_ID,
    val rwTitle: String = RW_TITLE,
    val chairName: String = RW_CHAIR_NAME,
    val vision: String = "",
    val mission: String = "",
    val history: String = "",
    val areaNote: String = RW_FULL_ADDRESS,
    val mapsUrl: String = "",
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RtUnitDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val authorUid: String = "",
    val unitName: String = "",
    val locationNote: String = "",
    val mapsUrl: String = "",
    val kkCount: Long = 0L,
    val maleCount: Long = 0L,
    val femaleCount: Long = 0L,
    val residentCount: Long = 0L,
    val sortOrder: Long = 10L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class RtUnitItem(
    val id: String,
    val authorUid: String,
    val unitName: String,
    val locationNote: String,
    val mapsUrl: String,
    val kkCount: Int,
    val maleCount: Int,
    val femaleCount: Int,
    val residentCount: Int,
    val sortOrder: Int,
    val createdAt: Timestamp?
) {
    val hasPopulationStats: Boolean
        get() = kkCount > 0 || residentCount > 0 || maleCount > 0 || femaleCount > 0
}

fun normalizeHttpsUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    return if (trimmed.startsWith("https://", ignoreCase = true)) trimmed else ""
}

@Keep
@IgnoreExtraProperties
data class ComplaintDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val reporterUid: String = "",
    val reporterName: String = "",
    val ticketCode: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Infrastruktur",
    val unitLabel: String = "RT 014",
    val imageUrl: String = "",
    val status: String = "RECEIVED", // "RECEIVED" | "IN_PROGRESS" | "RESOLVED"
    @get:com.google.firebase.firestore.PropertyName("isPublic")
    @field:com.google.firebase.firestore.PropertyName("isPublic")
    val isPublic: Boolean = false,
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ComplaintItem(
    val id: String,
    val reporterUid: String,
    val reporterName: String,
    val ticketCode: String,
    val title: String,
    val description: String,
    val category: String,
    val unitLabel: String,
    val imageUrl: String,
    val status: String,
    val isPublic: Boolean,
    val adminReply: String,
    val createdAt: Timestamp?
)

val LETTER_TYPES = listOf(
    "Pengantar Berobat",
    "Pengantar Buat KK",
    "Pengantar Buat KTP",
    "Pengantar Nikah",
    "Surat Keterangan Miskin",
    "Proposal Pengajuan Dana"
)

const val LETTER_TYPE_PROPOSAL = "Proposal Pengajuan Dana"

@Keep
@IgnoreExtraProperties
data class LetterRequestDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val requesterUid: String = "",
    val requesterName: String = "",
    val ticketCode: String = "",
    val letterType: String = "Pengantar Berobat",
    val purpose: String = "",
    val unitLabel: String = "RT 014",
    val requestedAmount: Long = 0L,
    val attachmentUrl: String = "",
    val status: String = "RECEIVED", // "RECEIVED" | "IN_PROGRESS" | "READY" | "COMPLETED" | "REJECTED"
    val letterNumber: String = "",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class LetterRequestItem(
    val id: String,
    val requesterUid: String,
    val requesterName: String,
    val ticketCode: String,
    val letterType: String,
    val purpose: String,
    val unitLabel: String,
    val requestedAmount: Long,
    val attachmentUrl: String,
    val status: String,
    val letterNumber: String,
    val adminNote: String,
    val createdAt: Timestamp?
) {
    val isProposal: Boolean get() = letterType == LETTER_TYPE_PROPOSAL
}

val LAPAK_CATEGORIES = listOf(
    "Kuliner",
    "Kerajinan",
    "Pertanian",
    "Fashion",
    "Jasa",
    "Kelontong",
    "Lainnya"
)

@Keep
@IgnoreExtraProperties
data class LapakItemDoc(
    @DocumentId val id: String = "",
    val villageId: String = VILLAGE_ID,
    val ownerUid: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Kuliner",
    val price: Long = 0L,
    val unitLabel: String = "RT 014 Gondangan",
    val sellerName: String = "",
    val whatsappNumber: String = "",
    val imageUrl: String = "",
    val drawableKey: String = "posyandu_warga",
    @get:com.google.firebase.firestore.PropertyName("isAvailable")
    @field:com.google.firebase.firestore.PropertyName("isAvailable")
    val isAvailable: Boolean = true,
    @get:com.google.firebase.firestore.PropertyName("isApproved")
    @field:com.google.firebase.firestore.PropertyName("isApproved")
    val isApproved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class LapakItem(
    val id: String,
    val ownerUid: String,
    val title: String,
    val description: String,
    val category: String,
    val price: Long,
    val unitLabel: String,
    val sellerName: String,
    val whatsappNumber: String,
    val imageUrl: String,
    val drawableKey: String,
    val isAvailable: Boolean,
    val isApproved: Boolean,
    val createdAt: Timestamp?
)

/**
 * Converts a validated Indonesian phone number (08xx / +628xx / 628xx) into digits-only
 * international format (`628xx`) safe for `https://wa.me/...` links.
 */
fun toWaMeDigits(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
        digits.startsWith("62") -> digits
        digits.startsWith("0") -> "62" + digits.drop(1)
        else -> digits
    }
}

/**
 * Normalizes a WhatsApp number while validating it matches our Firestore rules regex.
 */
fun normalizeWhatsappInput(raw: String): String {
    val cleaned = raw.trim().replace(" ", "").replace("-", "")
    return if (Regex("""^(\+?62|0)[0-9]{7,14}$""").matches(cleaned)) cleaned else ""
}

/**
 * Converts standard Google Drive sharing links to direct viewable HTTPS image URLs
 * while rejecting non-HTTPS schemes so payloads always match Firestore security rules.
 */
fun normalizeImageUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    val driveFileRegex = Regex("""https://drive\.google\.com/file/d/([a-zA-Z0-9_-]+)""")
    val driveMatch = driveFileRegex.find(trimmed)
    if (driveMatch != null) {
        val id = driveMatch.groupValues[1]
        return "https://drive.google.com/uc?export=view&id=$id"
    }
    val driveOpenRegex = Regex("""https://drive\.google\.com/open\?id=([a-zA-Z0-9_-]+)""")
    val openMatch = driveOpenRegex.find(trimmed)
    if (openMatch != null) {
        val id = openMatch.groupValues[1]
        return "https://drive.google.com/uc?export=view&id=$id"
    }
    return if (trimmed.startsWith("https://")) trimmed else ""
}
