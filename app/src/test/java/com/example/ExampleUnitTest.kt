package com.example

import com.example.data.local.BookEntity
import com.example.data.local.BookWithChapters
import com.example.data.local.ChapterEntity
import com.example.data.local.DiaryEntryEntity
import com.example.data.local.ShayariEntity
import com.example.data.repository.FullWritingExportBundle
import com.example.data.samples.BundledShayariCatalog
import com.example.data.samples.KalamoraConstants
import com.example.util.ExportManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `countWords handles Hindi, English, Hinglish, and blank text accurately`() {
        assertEquals(0, KalamoraConstants.countWords("   \n\t  "))
        assertEquals(4, KalamoraConstants.countWords("Your Words, Your World."))
        assertEquals(6, KalamoraConstants.countWords("कलम की दुनिया में आपका स्वागत"))
        assertEquals(5, KalamoraConstants.countWords("Dil ki baat\n  kagaz par"))
    }

    @Test
    fun `bundled offline shayari catalog covers all built in categories and languages`() {
        val sampleCategories = BundledShayariCatalog.samples.map { it.category }.toSet()
        KalamoraConstants.BUILT_IN_CATEGORIES.forEach { category ->
            assertTrue("Expected offline sample for $category", sampleCategories.contains(category))
        }
        val languages = BundledShayariCatalog.samples.map { it.language }.toSet()
        assertTrue(languages.contains("Hindi"))
        assertTrue(languages.contains("English"))
        assertTrue(languages.contains("Hinglish"))
        assertTrue(BundledShayariCatalog.samples.all { it.label == "Featured Sample" })
    }

    @Test
    fun `book with chapters sorts properly and computes total word count and TXT export`() {
        val book = BookEntity(
            id = 1L,
            title = "कलम की दास्तान",
            description = "A multilingual collection.",
            language = "Hindi",
            genre = "Poetry Anthology"
        )
        val ch2 = ChapterEntity(
            id = 2L,
            bookId = 1L,
            chapterNumber = 2,
            title = "Second Dawn",
            content = "Five words in this chapter",
            wordCount = 5
        )
        val ch1 = ChapterEntity(
            id = 1L,
            bookId = 1L,
            chapterNumber = 1,
            title = "पहला अध्याय",
            content = "एक नई शुरुआत आज हुई",
            wordCount = 5
        )
        val bookWithChapters = BookWithChapters(book = book, chapters = listOf(ch2, ch1))

        assertEquals(10, bookWithChapters.totalWordCount)
        assertEquals(listOf(1, 2), bookWithChapters.sortedChapters.map { it.chapterNumber })

        val exportedTxt = ExportManager.formatBookAsTxt(bookWithChapters, "Meera")
        assertTrue(exportedTxt.contains("कलम की दास्तान"))
        assertTrue(exportedTxt.contains("By Meera"))
        assertTrue(exportedTxt.contains("Chapter 1: पहला अध्याय"))
        assertTrue(exportedTxt.contains("Chapter 2: Second Dawn"))
    }

    @Test
    fun `full archive TXT export includes Shayari, Diary, and Books`() {
        val bundle = FullWritingExportBundle(
            shayariList = listOf(
                ShayariEntity(
                    id = 1L,
                    title = "शाम",
                    content = "शाम की ख़ामोशी में एक गीत है।",
                    language = "Hindi",
                    category = "Nature",
                    wordCount = 7
                )
            ),
            diaryEntries = listOf(
                DiaryEntryEntity(
                    id = 1L,
                    title = "A Quiet Evening",
                    content = "Grateful for peaceful solitude.",
                    mood = "Grateful",
                    language = "English",
                    wordCount = 4
                )
            ),
            books = emptyList()
        )
        val archive = ExportManager.formatAllWritingAsTxt(bundle, "Kabir")
        assertTrue(archive.contains("SHAYARI & POEMS (1)"))
        assertTrue(archive.contains("PERSONAL DIARY (1)"))
        assertTrue(archive.contains("A Quiet Evening"))
        assertEquals("kalamora_book", ExportManager.sanitizeFileName("   !!!   ", "kalamora_book"))
    }
}
