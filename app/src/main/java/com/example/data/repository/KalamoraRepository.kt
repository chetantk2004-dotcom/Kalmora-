package com.example.data.repository

import com.example.data.local.BookDao
import com.example.data.local.BookEntity
import com.example.data.local.BookWithChapters
import com.example.data.local.CategoryDao
import com.example.data.local.ChapterEntity
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.DiaryDao
import com.example.data.local.DiaryEntryEntity
import com.example.data.local.FavoriteSampleDao
import com.example.data.local.FavoriteSampleEntity
import com.example.data.local.KalamoraDatabase
import com.example.data.local.ShayariDao
import com.example.data.local.ShayariEntity
import com.example.data.samples.KalamoraConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class WritingStats(
    val shayariCount: Int = 0,
    val diaryCount: Int = 0,
    val bookCount: Int = 0,
    val chapterCount: Int = 0,
    val totalWords: Int = 0,
    val favoritesCount: Int = 0
) {
    val totalWorks: Int get() = shayariCount + diaryCount + bookCount
}

sealed class RecentWritingItem {
    abstract val id: Long
    abstract val title: String
    abstract val preview: String
    abstract val updatedAt: Long
    abstract val tag: String
    abstract val isFavorite: Boolean

    data class ShayariItem(val entity: ShayariEntity) : RecentWritingItem() {
        override val id: Long = entity.id
        override val title: String = entity.title.ifBlank { "Untitled Shayari" }
        override val preview: String = entity.content
        override val updatedAt: Long = entity.updatedAt
        override val tag: String = if (entity.isDraft) "Draft • ${entity.category}" else entity.category
        override val isFavorite: Boolean = entity.isFavorite
    }

    data class DiaryItem(val entity: DiaryEntryEntity) : RecentWritingItem() {
        override val id: Long = entity.id
        override val title: String = entity.title.ifBlank { "Diary Reflection" }
        override val preview: String = entity.content
        override val updatedAt: Long = entity.updatedAt
        override val tag: String = "Diary • ${entity.mood}"
        override val isFavorite: Boolean = entity.isFavorite
    }

    data class BookItem(val bookWithChapters: BookWithChapters) : RecentWritingItem() {
        override val id: Long = bookWithChapters.book.id
        override val title: String = bookWithChapters.book.title.ifBlank { "Untitled Book" }
        override val preview: String = bookWithChapters.book.description.ifBlank {
            "${bookWithChapters.chapters.size} chapters • ${bookWithChapters.totalWordCount} words"
        }
        override val updatedAt: Long = bookWithChapters.book.updatedAt
        override val tag: String = "Book • ${bookWithChapters.chapters.size} ch."
        override val isFavorite: Boolean = bookWithChapters.book.isFavorite
    }
}

data class FullWritingExportBundle(
    val shayariList: List<ShayariEntity>,
    val diaryEntries: List<DiaryEntryEntity>,
    val books: List<BookWithChapters>
) {
    val isEmpty: Boolean
        get() = shayariList.isEmpty() && diaryEntries.isEmpty() && books.isEmpty()
}

class KalamoraRepository(
    private val shayariDao: ShayariDao,
    private val diaryDao: DiaryDao,
    private val bookDao: BookDao,
    private val categoryDao: CategoryDao,
    private val favoriteSampleDao: FavoriteSampleDao
) {
    constructor(database: KalamoraDatabase) : this(
        shayariDao = database.shayariDao(),
        diaryDao = database.diaryDao(),
        bookDao = database.bookDao(),
        categoryDao = database.categoryDao(),
        favoriteSampleDao = database.favoriteSampleDao()
    )

    val allShayari: Flow<List<ShayariEntity>> = shayariDao.observeAll()
    val favoriteShayari: Flow<List<ShayariEntity>> = shayariDao.observeFavorites()

    val allDiaryEntries: Flow<List<DiaryEntryEntity>> = diaryDao.observeAll()
    val favoriteDiaryEntries: Flow<List<DiaryEntryEntity>> = diaryDao.observeFavorites()

    val allBooksWithChapters: Flow<List<BookWithChapters>> = bookDao.observeAllBooksWithChapters()
    val favoriteBooksWithChapters: Flow<List<BookWithChapters>> = bookDao.observeFavoriteBooksWithChapters()

    val customCategories: Flow<List<CustomCategoryEntity>> = categoryDao.observeCustomCategories()
    val favoriteSampleIds: Flow<List<String>> = favoriteSampleDao.observeFavoriteSampleIds()

    val allCategoryNames: Flow<List<String>> = customCategories.combine(allShayari) { custom, _ ->
        (KalamoraConstants.BUILT_IN_CATEGORIES + custom.map { it.name })
            .distinctBy { it.lowercase() }
    }

    val writingStats: Flow<WritingStats> = combine(
        allShayari,
        allDiaryEntries,
        allBooksWithChapters,
        favoriteSampleIds
    ) { shayari, diaries, books, favSamples ->
        val shayariWords = shayari.sumOf { it.wordCount }
        val diaryWords = diaries.sumOf { it.wordCount }
        val bookWords = books.sumOf { it.totalWordCount }
        val chaptersCount = books.sumOf { it.chapters.size }
        val favCount = shayari.count { it.isFavorite } +
            diaries.count { it.isFavorite } +
            books.count { it.book.isFavorite } +
            favSamples.size
        WritingStats(
            shayariCount = shayari.size,
            diaryCount = diaries.size,
            bookCount = books.size,
            chapterCount = chaptersCount,
            totalWords = shayariWords + diaryWords + bookWords,
            favoritesCount = favCount
        )
    }

    val recentWritingItems: Flow<List<RecentWritingItem>> = combine(
        allShayari,
        allDiaryEntries,
        allBooksWithChapters
    ) { shayari, diaries, books ->
        val items = buildList {
            addAll(shayari.map { RecentWritingItem.ShayariItem(it) })
            addAll(diaries.map { RecentWritingItem.DiaryItem(it) })
            addAll(books.map { RecentWritingItem.BookItem(it) })
        }
        items.sortedByDescending { it.updatedAt }.take(8)
    }

    // --- Shayari ---
    suspend fun getShayariById(id: Long): ShayariEntity? = shayariDao.getById(id)

    suspend fun saveShayari(
        id: Long,
        title: String,
        content: String,
        language: String,
        category: String,
        isFavorite: Boolean,
        isDraft: Boolean,
        createdAt: Long? = null
    ): Long {
        val now = System.currentTimeMillis()
        val words = KalamoraConstants.countWords(content)
        return if (id == 0L) {
            shayariDao.insert(
                ShayariEntity(
                    title = title.trim(),
                    content = content.trimEnd(),
                    language = language.trim().ifEmpty { "Hindi" },
                    category = category.trim().ifEmpty { "Life" },
                    isFavorite = isFavorite,
                    isDraft = isDraft,
                    wordCount = words,
                    createdAt = createdAt ?: now,
                    updatedAt = now
                )
            )
        } else {
            val existing = shayariDao.getById(id)
            val entity = ShayariEntity(
                id = id,
                title = title.trim(),
                content = content.trimEnd(),
                language = language.trim().ifEmpty { "Hindi" },
                category = category.trim().ifEmpty { "Life" },
                isFavorite = isFavorite,
                isDraft = isDraft,
                wordCount = words,
                createdAt = existing?.createdAt ?: createdAt ?: now,
                updatedAt = now
            )
            shayariDao.update(entity)
            id
        }
    }

    suspend fun toggleShayariFavorite(id: Long, isFavorite: Boolean) {
        shayariDao.setFavorite(id, isFavorite)
    }

    suspend fun deleteShayari(id: Long) {
        shayariDao.deleteById(id)
    }

    // --- Diary ---
    suspend fun getDiaryById(id: Long): DiaryEntryEntity? = diaryDao.getById(id)

    suspend fun saveDiaryEntry(
        id: Long,
        title: String,
        content: String,
        mood: String,
        language: String,
        isFavorite: Boolean,
        entryDate: Long? = null
    ): Long {
        val now = System.currentTimeMillis()
        val words = KalamoraConstants.countWords(content)
        return if (id == 0L) {
            diaryDao.insert(
                DiaryEntryEntity(
                    title = title.trim(),
                    content = content.trimEnd(),
                    mood = mood.ifBlank { "Reflective" },
                    language = language.trim().ifEmpty { "English" },
                    isFavorite = isFavorite,
                    wordCount = words,
                    entryDate = entryDate ?: now,
                    updatedAt = now
                )
            )
        } else {
            val existing = diaryDao.getById(id)
            val entity = DiaryEntryEntity(
                id = id,
                title = title.trim(),
                content = content.trimEnd(),
                mood = mood.ifBlank { "Reflective" },
                language = language.trim().ifEmpty { "English" },
                isFavorite = isFavorite,
                wordCount = words,
                entryDate = existing?.entryDate ?: entryDate ?: now,
                updatedAt = now
            )
            diaryDao.update(entity)
            id
        }
    }

    suspend fun toggleDiaryFavorite(id: Long, isFavorite: Boolean) {
        diaryDao.setFavorite(id, isFavorite)
    }

    suspend fun deleteDiaryEntry(id: Long) {
        diaryDao.deleteById(id)
    }

    // --- Books & Chapters ---
    fun observeBookWithChapters(bookId: Long): Flow<BookWithChapters?> =
        bookDao.observeBookWithChapters(bookId)

    suspend fun getBookWithChapters(bookId: Long): BookWithChapters? =
        bookDao.getBookWithChapters(bookId)

    suspend fun saveBook(
        id: Long,
        title: String,
        description: String,
        language: String,
        genre: String,
        isFavorite: Boolean
    ): Long {
        val now = System.currentTimeMillis()
        return if (id == 0L) {
            bookDao.insertBook(
                BookEntity(
                    title = title.trim(),
                    description = description.trim(),
                    language = language.trim().ifEmpty { "Hindi" },
                    genre = genre.trim().ifEmpty { "Fiction" },
                    isFavorite = isFavorite,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            val existing = bookDao.getBookWithChapters(id)?.book
            bookDao.updateBook(
                BookEntity(
                    id = id,
                    title = title.trim(),
                    description = description.trim(),
                    language = language.trim().ifEmpty { "Hindi" },
                    genre = genre.trim().ifEmpty { "Fiction" },
                    isFavorite = isFavorite,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
            )
            id
        }
    }

    suspend fun toggleBookFavorite(bookId: Long, isFavorite: Boolean) {
        bookDao.setBookFavorite(bookId, isFavorite)
    }

    suspend fun deleteBook(bookId: Long) {
        bookDao.deleteBookById(bookId)
    }

    suspend fun getChapterById(chapterId: Long): ChapterEntity? = bookDao.getChapterById(chapterId)

    suspend fun saveChapter(
        id: Long,
        bookId: Long,
        title: String,
        content: String,
        chapterNumber: Int? = null
    ): Long {
        val now = System.currentTimeMillis()
        val words = KalamoraConstants.countWords(content)
        val resultId = if (id == 0L) {
            val nextNumber = chapterNumber ?: (bookDao.getChaptersForBook(bookId).size + 1)
            bookDao.insertChapter(
                ChapterEntity(
                    bookId = bookId,
                    chapterNumber = nextNumber,
                    title = title.trim(),
                    content = content.trimEnd(),
                    wordCount = words,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            val existing = bookDao.getChapterById(id)
            bookDao.updateChapter(
                ChapterEntity(
                    id = id,
                    bookId = bookId,
                    chapterNumber = chapterNumber ?: existing?.chapterNumber ?: 1,
                    title = title.trim(),
                    content = content.trimEnd(),
                    wordCount = words,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
            )
            id
        }
        bookDao.touchBook(bookId, now)
        return resultId
    }

    suspend fun deleteChapter(chapterId: Long, bookId: Long) {
        bookDao.deleteChapterById(chapterId)
        val remaining = bookDao.getChaptersForBook(bookId)
        remaining.forEachIndexed { index, chapter ->
            if (chapter.chapterNumber != index + 1) {
                bookDao.updateChapter(chapter.copy(chapterNumber = index + 1))
            }
        }
        bookDao.touchBook(bookId)
    }

    suspend fun moveChapter(bookId: Long, chapterId: Long, moveUp: Boolean) {
        val chapters = bookDao.getChaptersForBook(bookId).toMutableList()
        val index = chapters.indexOfFirst { it.id == chapterId }
        if (index == -1) return
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in chapters.indices) return
        val swapped = chapters[index]
        chapters[index] = chapters[targetIndex]
        chapters[targetIndex] = swapped
        chapters.forEachIndexed { idx, ch ->
            bookDao.updateChapter(ch.copy(chapterNumber = idx + 1))
        }
        bookDao.touchBook(bookId)
    }

    // --- Custom Categories ---
    suspend fun addCustomCategory(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        val isBuiltIn = KalamoraConstants.BUILT_IN_CATEGORIES.any { it.equals(trimmed, ignoreCase = true) }
        if (isBuiltIn) return false
        return categoryDao.insert(CustomCategoryEntity(name = trimmed)) != -1L
    }

    suspend fun deleteCustomCategory(id: Long) {
        categoryDao.deleteById(id)
    }

    // --- Featured Sample Favorites ---
    suspend fun toggleSampleFavorite(sampleId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            favoriteSampleDao.delete(sampleId)
        } else {
            favoriteSampleDao.insert(FavoriteSampleEntity(sampleId = sampleId))
        }
    }

    // --- Export Snapshot ---
    suspend fun getFullExportBundle(): FullWritingExportBundle {
        return FullWritingExportBundle(
            shayariList = shayariDao.getAllSnapshot(),
            diaryEntries = diaryDao.getAllSnapshot(),
            books = bookDao.getAllBooksSnapshot()
        )
    }
}
