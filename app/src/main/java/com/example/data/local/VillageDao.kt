package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VillageDao {

    // News queries
    @Query("SELECT * FROM news_articles ORDER BY isFeatured DESC, timestamp DESC")
    fun getAllArticles(): Flow<List<NewsArticleEntity>>

    @Query("SELECT * FROM news_articles WHERE id = :id LIMIT 1")
    fun getArticleById(id: String): Flow<NewsArticleEntity?>

    @Query("SELECT * FROM news_articles WHERE isBookmarked = 1 ORDER BY timestamp DESC")
    fun getBookmarkedArticles(): Flow<List<NewsArticleEntity>>

    @Query("SELECT COUNT(*) FROM news_articles")
    suspend fun getArticleCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArticles(items: List<NewsArticleEntity>)

    @Query("UPDATE news_articles SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun setArticleBookmarked(id: String, isBookmarked: Boolean)

    // Announcement queries
    @Query("SELECT * FROM announcements ORDER BY isPinned DESC, timestamp DESC")
    fun getAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT COUNT(*) FROM announcements")
    suspend fun getAnnouncementCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAnnouncements(items: List<AnnouncementEntity>)

    @Query("UPDATE announcements SET isRead = :isRead WHERE id = :id")
    suspend fun setAnnouncementRead(id: String, isRead: Boolean)

    // Gallery queries
    @Query("SELECT * FROM gallery_items ORDER BY timestamp DESC")
    fun getAllGalleryItems(): Flow<List<GalleryItemEntity>>

    @Query("SELECT COUNT(*) FROM gallery_items")
    suspend fun getGalleryCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGalleryItems(items: List<GalleryItemEntity>)
}
