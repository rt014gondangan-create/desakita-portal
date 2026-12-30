package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Local on-device storage for guest readers (without Google Sign-In)
 * so citizens can still bookmark favorite news and track read announcements.
 */
class LocalReadingPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _bookmarkedIds = MutableStateFlow(readSet(KEY_BOOKMARKS))
    val bookmarkedIds: StateFlow<Set<String>> = _bookmarkedIds.asStateFlow()

    private val _readAnnouncementIds = MutableStateFlow(readSet(KEY_READ_ANNOUNCEMENTS))
    val readAnnouncementIds: StateFlow<Set<String>> = _readAnnouncementIds.asStateFlow()

    fun setBookmarked(articleId: String, bookmarked: Boolean) {
        if (articleId.isBlank()) return
        val updated = _bookmarkedIds.value.toMutableSet()
        if (bookmarked) updated.add(articleId) else updated.remove(articleId)
        val immutable = updated.toSet()
        prefs.edit().putStringSet(KEY_BOOKMARKS, immutable).apply()
        _bookmarkedIds.value = immutable
    }

    fun markAnnouncementRead(announcementId: String) {
        if (announcementId.isBlank()) return
        val current = _readAnnouncementIds.value
        if (announcementId in current) return
        val updated = current + announcementId
        prefs.edit().putStringSet(KEY_READ_ANNOUNCEMENTS, updated).apply()
        _readAnnouncementIds.value = updated
    }

    private fun readSet(key: String): Set<String> {
        return prefs.getStringSet(key, emptySet())?.toSet().orEmpty()
    }

    private companion object {
        const val PREFS_NAME = "warta_desa_guest_prefs"
        const val KEY_BOOKMARKS = "bookmarked_article_ids"
        const val KEY_READ_ANNOUNCEMENTS = "read_announcement_ids"
    }
}
