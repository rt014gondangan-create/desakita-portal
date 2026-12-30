package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        NewsArticleEntity::class,
        AnnouncementEntity::class,
        GalleryItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VillageDatabase : RoomDatabase() {
    abstract fun villageDao(): VillageDao

    companion object {
        @Volatile
        private var INSTANCE: VillageDatabase? = null

        fun getInstance(context: Context): VillageDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VillageDatabase::class.java,
                    "warta_desa.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
