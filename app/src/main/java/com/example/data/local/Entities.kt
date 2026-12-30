package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "news_articles")
data class NewsArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val category: String,
    val author: String,
    val authorRole: String,
    val publishedDate: String,
    val readTimeMinutes: Int,
    val drawableKey: String,
    val isFeatured: Boolean,
    val isBookmarked: Boolean = false,
    val timestamp: Long
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val category: String,
    val priority: String, // "URGENT", "EVENT", "NORMAL"
    val issuer: String,
    val eventDate: String,
    val location: String,
    val isPinned: Boolean,
    val isRead: Boolean = false,
    val timestamp: Long
)

@Entity(tableName = "gallery_items")
data class GalleryItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val caption: String,
    val category: String,
    val photographer: String,
    val dateTaken: String,
    val location: String,
    val drawableKey: String,
    val aspectRatioHint: Float, // width / height ratio for masonry variety
    val timestamp: Long
)
