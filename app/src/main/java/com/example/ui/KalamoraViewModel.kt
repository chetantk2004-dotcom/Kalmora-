package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookWithChapters
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.DiaryEntryEntity
import com.example.data.local.KalamoraDatabase
import com.example.data.local.ShayariEntity
import com.example.data.preferences.TextSizeOption
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.KalamoraRepository
import com.example.data.repository.RecentWritingItem
import com.example.data.repository.WritingStats
import com.example.data.samples.KalamoraConstants
import com.example.util.ExportManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KalamoraViewModel(
    private val repository: KalamoraRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    val writingStats: StateFlow<WritingStats> = repository.writingStats
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WritingStats()
        )

    val recentItems: StateFlow<List<RecentWritingItem>> = repository.recentWritingItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allShayari: StateFlow<List<ShayariEntity>> = repository.allShayari
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allDiaryEntries: StateFlow<List<DiaryEntryEntity>> = repository.allDiaryEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allBooks: StateFlow<List<BookWithChapters>> = repository.allBooksWithChapters
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val customCategories: StateFlow<List<CustomCategoryEntity>> = repository.customCategories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allCategoryNames: StateFlow<List<String>> = repository.allCategoryNames
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = KalamoraConstants.BUILT_IN_CATEGORIES
        )

    val favoriteSampleIds: StateFlow<List<String>> = repository.favoriteSampleIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // --- Shayari Operations ---
    suspend fun getShayariById(id: Long): ShayariEntity? = repository.getShayariById(id)

    suspend fun saveShayari(
        id: Long,
        title: String,
        content: String,
        language: String,
        category: String,
        isFavorite: Boolean,
        isDraft: Boolean
    ): Long = repository.saveShayari(
        id = id,
        title = title,
        content = content,
        language = language,
        category = category,
        isFavorite = isFavorite,
        isDraft = isDraft
    )

    fun toggleShayariFavorite(id: Long, isFavorite: Boolean) {
        viewModelScope.launch { repository.toggleShayariFavorite(id, isFavorite) }
    }

    fun deleteShayari(id: Long) {
        viewModelScope.launch { repository.deleteShayari(id) }
    }

    // --- Diary Operations ---
    suspend fun getDiaryById(id: Long): DiaryEntryEntity? = repository.getDiaryById(id)

    suspend fun saveDiaryEntry(
        id: Long,
        title: String,
        content: String,
        mood: String,
        language: String,
        isFavorite: Boolean
    ): Long = repository.saveDiaryEntry(
        id = id,
        title = title,
        content = content,
        mood = mood,
        language = language,
        isFavorite = isFavorite
    )

    fun toggleDiaryFavorite(id: Long, isFavorite: Boolean) {
        viewModelScope.launch { repository.toggleDiaryFavorite(id, isFavorite) }
    }

    fun deleteDiaryEntry(id: Long) {
        viewModelScope.launch { repository.deleteDiaryEntry(id) }
    }

    // --- Book & Chapter Operations ---
    fun observeBookWithChapters(bookId: Long): Flow<BookWithChapters?> =
        repository.observeBookWithChapters(bookId)

    suspend fun getBookWithChapters(bookId: Long): BookWithChapters? =
        repository.getBookWithChapters(bookId)

    suspend fun saveBook(
        id: Long,
        title: String,
        description: String,
        language: String,
        genre: String,
        isFavorite: Boolean
    ): Long = repository.saveBook(id, title, description, language, genre, isFavorite)

    fun toggleBookFavorite(bookId: Long, isFavorite: Boolean) {
        viewModelScope.launch { repository.toggleBookFavorite(bookId, isFavorite) }
    }

    fun deleteBook(bookId: Long) {
        viewModelScope.launch { repository.deleteBook(bookId) }
    }

    suspend fun getChapterById(chapterId: Long) = repository.getChapterById(chapterId)

    suspend fun saveChapter(
        id: Long,
        bookId: Long,
        title: String,
        content: String,
        chapterNumber: Int? = null
    ): Long = repository.saveChapter(id, bookId, title, content, chapterNumber)

    fun deleteChapter(chapterId: Long, bookId: Long) {
        viewModelScope.launch { repository.deleteChapter(chapterId, bookId) }
    }

    fun moveChapter(bookId: Long, chapterId: Long, moveUp: Boolean) {
        viewModelScope.launch { repository.moveChapter(bookId, chapterId, moveUp) }
    }

    // --- Categories & Samples ---
    fun addCustomCategory(name: String) {
        viewModelScope.launch { repository.addCustomCategory(name) }
    }

    fun deleteCustomCategory(id: Long) {
        viewModelScope.launch { repository.deleteCustomCategory(id) }
    }

    fun toggleSampleFavorite(sampleId: String, currentlyFavorite: Boolean) {
        viewModelScope.launch { repository.toggleSampleFavorite(sampleId, currentlyFavorite) }
    }

    // --- Preferences ---
    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { preferencesRepository.setDarkTheme(isDark) }
    }

    fun setDefaultLanguage(language: String) {
        viewModelScope.launch { preferencesRepository.setDefaultLanguage(language) }
    }

    fun setTextSize(option: TextSizeOption) {
        viewModelScope.launch { preferencesRepository.setTextSize(option) }
    }

    fun setPenName(name: String) {
        viewModelScope.launch { preferencesRepository.setPenName(name) }
    }

    // --- Exports ---
    fun exportBookToTxt(
        context: Context,
        uri: Uri,
        bookId: Long,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val book = repository.getBookWithChapters(bookId)
            if (book == null) {
                onResult(false)
                return@launch
            }
            val text = ExportManager.formatBookAsTxt(book, userPreferences.value.penName)
            val result = ExportManager.writeTxtToUri(context, uri, text)
            onResult(result.isSuccess)
        }
    }

    fun exportBookToPdf(
        context: Context,
        uri: Uri,
        bookId: Long,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val book = repository.getBookWithChapters(bookId)
            if (book == null) {
                onResult(false)
                return@launch
            }
            val result = ExportManager.exportBookAsPdf(
                context = context,
                uri = uri,
                bookWithChapters = book,
                penName = userPreferences.value.penName
            )
            onResult(result.isSuccess)
        }
    }

    fun exportAllWritingToTxt(
        context: Context,
        uri: Uri,
        onResult: (Boolean, Boolean) -> Unit // (isSuccess, wasEmpty)
    ) {
        viewModelScope.launch {
            val bundle = repository.getFullExportBundle()
            if (bundle.isEmpty) {
                onResult(false, true)
                return@launch
            }
            val text = ExportManager.formatAllWritingAsTxt(bundle, userPreferences.value.penName)
            val result = ExportManager.writeTxtToUri(context, uri, text)
            onResult(result.isSuccess, false)
        }
    }

    fun exportAllWritingToPdf(
        context: Context,
        uri: Uri,
        onResult: (Boolean, Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val bundle = repository.getFullExportBundle()
            if (bundle.isEmpty) {
                onResult(false, true)
                return@launch
            }
            val result = ExportManager.exportAllWritingAsPdf(
                context = context,
                uri = uri,
                bundle = bundle,
                penName = userPreferences.value.penName
            )
            onResult(result.isSuccess, false)
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = KalamoraDatabase.getInstance(context.applicationContext)
            val repo = KalamoraRepository(db)
            val prefs = UserPreferencesRepository(context.applicationContext)
            return KalamoraViewModel(repo, prefs) as T
        }
    }
}
