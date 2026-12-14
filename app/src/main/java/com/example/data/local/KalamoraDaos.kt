package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShayariDao {
    @Query("SELECT * FROM shayari ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ShayariEntity>>

    @Query("SELECT * FROM shayari WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun observeFavorites(): Flow<List<ShayariEntity>>

    @Query("SELECT * FROM shayari WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ShayariEntity?

    @Query("SELECT * FROM shayari ORDER BY updatedAt DESC")
    suspend fun getAllSnapshot(): List<ShayariEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(shayari: ShayariEntity): Long

    @Update
    suspend fun update(shayari: ShayariEntity)

    @Query("UPDATE shayari SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM shayari WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary_entries ORDER BY entryDate DESC")
    fun observeAll(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries WHERE isFavorite = 1 ORDER BY entryDate DESC")
    fun observeFavorites(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DiaryEntryEntity?

    @Query("SELECT * FROM diary_entries ORDER BY entryDate DESC")
    suspend fun getAllSnapshot(): List<DiaryEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: DiaryEntryEntity): Long

    @Update
    suspend fun update(entry: DiaryEntryEntity)

    @Query("UPDATE diary_entries SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM diary_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BookDao {
    @Transaction
    @Query("SELECT * FROM books ORDER BY updatedAt DESC")
    fun observeAllBooksWithChapters(): Flow<List<BookWithChapters>>

    @Transaction
    @Query("SELECT * FROM books WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun observeFavoriteBooksWithChapters(): Flow<List<BookWithChapters>>

    @Transaction
    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    fun observeBookWithChapters(bookId: Long): Flow<BookWithChapters?>

    @Transaction
    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    suspend fun getBookWithChapters(bookId: Long): BookWithChapters?

    @Transaction
    @Query("SELECT * FROM books ORDER BY updatedAt DESC")
    suspend fun getAllBooksSnapshot(): List<BookWithChapters>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity): Long

    @Update
    suspend fun updateBook(book: BookEntity)

    @Query("UPDATE books SET updatedAt = :updatedAt WHERE id = :bookId")
    suspend fun touchBook(bookId: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE books SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :bookId")
    suspend fun setBookFavorite(bookId: Long, isFavorite: Boolean, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteBookById(bookId: Long)

    @Query("SELECT * FROM chapters WHERE id = :chapterId LIMIT 1")
    suspend fun getChapterById(chapterId: Long): ChapterEntity?

    @Query("SELECT * FROM chapters WHERE bookId = :bookId ORDER BY chapterNumber ASC, createdAt ASC")
    suspend fun getChaptersForBook(bookId: Long): List<ChapterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Update
    suspend fun updateChapter(chapter: ChapterEntity)

    @Query("DELETE FROM chapters WHERE id = :chapterId")
    suspend fun deleteChapterById(chapterId: Long)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM custom_categories ORDER BY name ASC")
    fun observeCustomCategories(): Flow<List<CustomCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: CustomCategoryEntity): Long

    @Query("DELETE FROM custom_categories WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FavoriteSampleDao {
    @Query("SELECT sampleId FROM favorite_samples ORDER BY savedAt DESC")
    fun observeFavoriteSampleIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteSampleEntity)

    @Query("DELETE FROM favorite_samples WHERE sampleId = :sampleId")
    suspend fun delete(sampleId: String)
}
