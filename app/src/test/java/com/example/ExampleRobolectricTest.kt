package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.KalamoraDatabase
import com.example.data.repository.KalamoraRepository
import com.example.data.samples.BundledShayariCatalog
import com.example.data.samples.KalamoraConstants
import com.example.util.ExportManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: KalamoraDatabase
    private lateinit var repository: KalamoraRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, KalamoraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = KalamoraRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `app name matches Kalamora`() {
        assertEquals("Kalamora", context.getString(R.string.app_name))
    }

    @Test
    fun `bundled offline shayari catalog covers all built in categories`() {
        val sampleCategories = BundledShayariCatalog.samples.map { it.category }.toSet()
        KalamoraConstants.BUILT_IN_CATEGORIES.forEach { category ->
            assertTrue("Missing sample for $category", sampleCategories.contains(category))
        }
    }

    @Test
    fun `save edit favorite and delete shayari persists in Room`() = runTest {
        val id = repository.saveShayari(
            id = 0L,
            title = "चाँदनी रात",
            content = "चाँदनी रात में लफ़्ज़ों का सफ़र चलता है",
            language = "Hindi",
            category = "Love",
            isFavorite = false,
            isDraft = true
        )
        assertTrue(id > 0L)

        repository.saveShayari(
            id = id,
            title = "चाँदनी रात",
            content = "चाँदनी रात में लफ़्ज़ों का सफ़र चलता है।",
            language = "Hindi",
            category = "Love",
            isFavorite = true,
            isDraft = false
        )

        val fetched = repository.getShayariById(id)
        assertNotNull(fetched)
        assertEquals(false, fetched?.isDraft)
        assertEquals(true, fetched?.isFavorite)
        assertTrue((fetched?.wordCount ?: 0) >= 7)

        repository.deleteShayari(id)
        assertEquals(0, repository.allShayari.first().size)
    }

    @Test
    fun `book chapters word count and export text work end to end`() = runTest {
        val bookId = repository.saveBook(
            id = 0L,
            title = "कलम की दास्तान",
            description = "An original multilingual anthology.",
            language = "Hindi",
            genre = "Poetry Anthology",
            isFavorite = false
        )
        repository.saveChapter(0L, bookId, "अध्याय एक", "एक नई सुबह की शुरुआत हुई।")
        repository.saveChapter(0L, bookId, "Chapter Two", "Words flow like rivers across silent pages.")

        val bookWithChapters = repository.getBookWithChapters(bookId)
        assertNotNull(bookWithChapters)
        assertEquals(2, bookWithChapters!!.chapters.size)
        assertTrue(bookWithChapters.totalWordCount >= 12)

        val txtExport = ExportManager.formatBookAsTxt(bookWithChapters, "Aarav")
        assertTrue(txtExport.contains("कलम की दास्तान"))
        assertTrue(txtExport.contains("Chapter 1: अध्याय एक"))
        assertTrue(txtExport.contains("Chapter 2: Chapter Two"))
    }
}
