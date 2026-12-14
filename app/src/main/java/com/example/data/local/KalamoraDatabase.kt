package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ShayariEntity::class,
        DiaryEntryEntity::class,
        BookEntity::class,
        ChapterEntity::class,
        CustomCategoryEntity::class,
        FavoriteSampleEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KalamoraDatabase : RoomDatabase() {
    abstract fun shayariDao(): ShayariDao
    abstract fun diaryDao(): DiaryDao
    abstract fun bookDao(): BookDao
    abstract fun categoryDao(): CategoryDao
    abstract fun favoriteSampleDao(): FavoriteSampleDao

    companion object {
        @Volatile
        private var INSTANCE: KalamoraDatabase? = null

        fun getInstance(context: Context): KalamoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KalamoraDatabase::class.java,
                    "kalamora_database.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
