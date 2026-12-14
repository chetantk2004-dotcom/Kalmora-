package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.BookWithChapters
import com.example.data.repository.FullWritingExportBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    fun formatFullDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatShortDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatFileTimestamp(timestamp: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US)
        return sdf.format(Date(timestamp))
    }
}

object ShareAndClipboardHelper {
    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, "Share via")
        context.startActivity(chooser)
    }

    fun formatShayariForShare(title: String, content: String, category: String): String {
        return buildString {
            if (title.isNotBlank()) {
                appendLine(title.trim())
                appendLine()
            }
            appendLine(content.trim())
            appendLine()
            append("— Written on Kalamora • #$category")
        }
    }
}

object ExportManager {
    private const val PAGE_WIDTH = 595 // A4 width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height in points
    private const val MARGIN_HORIZONTAL = 52f
    private const val MARGIN_TOP = 58f
    private const val MARGIN_BOTTOM = 58f
    private const val CONTENT_WIDTH = (PAGE_WIDTH - MARGIN_HORIZONTAL * 2).toInt()

    fun sanitizeFileName(raw: String, fallback: String): String {
        val cleaned = raw.trim()
            .replace(Regex("[^a-zA-Z0-9\\u0900-\\u097F _-]"), "")
            .replace(Regex("\\s+"), "_")
            .take(40)
        return cleaned.ifBlank { fallback }
    }

    fun formatBookAsTxt(bookWithChapters: BookWithChapters, penName: String): String {
        val book = bookWithChapters.book
        val chapters = bookWithChapters.sortedChapters
        return buildString {
            appendLine("====================================================")
            appendLine(book.title.ifBlank { "Untitled Book" })
            appendLine("By $penName")
            appendLine("Language: ${book.language} | Genre: ${book.genre}")
            appendLine("Total Words: ${bookWithChapters.totalWordCount} | Chapters: ${chapters.size}")
            appendLine("Created: ${DateFormatter.formatShortDate(book.createdAt)}")
            appendLine("====================================================")
            if (book.description.isNotBlank()) {
                appendLine()
                appendLine(book.description)
            }
            appendLine()
            chapters.forEach { chapter ->
                appendLine("----------------------------------------------------")
                appendLine("Chapter ${chapter.chapterNumber}: ${chapter.title.ifBlank { "Untitled Chapter" }}")
                appendLine("----------------------------------------------------")
                appendLine()
                appendLine(chapter.content)
                appendLine()
            }
            appendLine("====================================================")
            appendLine("Exported from Kalamora – कलम की दुनिया")
        }
    }

    fun formatAllWritingAsTxt(bundle: FullWritingExportBundle, penName: String): String {
        return buildString {
            appendLine("====================================================")
            appendLine("KALAMORA – कलम की दुनिया")
            appendLine("Personal Writing Archive • $penName")
            appendLine("Exported on: ${DateFormatter.formatFullDate(System.currentTimeMillis())}")
            appendLine("====================================================")
            appendLine()

            if (bundle.shayariList.isNotEmpty()) {
                appendLine("********** SHAYARI & POEMS (${bundle.shayariList.size}) **********")
                appendLine()
                bundle.shayariList.forEachIndexed { index, item ->
                    appendLine("${index + 1}. ${item.title.ifBlank { "Untitled Shayari" }}")
                    appendLine("[${item.category} • ${item.language} • ${DateFormatter.formatShortDate(item.updatedAt)}]")
                    appendLine(item.content)
                    appendLine()
                    appendLine("----------------------------------------------------")
                    appendLine()
                }
            }

            if (bundle.diaryEntries.isNotEmpty()) {
                appendLine("********** PERSONAL DIARY (${bundle.diaryEntries.size}) **********")
                appendLine()
                bundle.diaryEntries.forEachIndexed { index, entry ->
                    appendLine("${index + 1}. ${entry.title.ifBlank { "Diary Entry" }}")
                    appendLine("[${DateFormatter.formatFullDate(entry.entryDate)} • Mood: ${entry.mood} • ${entry.language}]")
                    appendLine(entry.content)
                    appendLine()
                    appendLine("----------------------------------------------------")
                    appendLine()
                }
            }

            if (bundle.books.isNotEmpty()) {
                appendLine("********** BOOKS (${bundle.books.size}) **********")
                appendLine()
                bundle.books.forEach { bookWithChapters ->
                    appendLine(formatBookAsTxt(bookWithChapters, penName))
                    appendLine()
                }
            }
        }
    }

    suspend fun writeTxtToUri(context: Context, uri: Uri, content: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                    out.flush()
                } ?: error("Unable to open destination file")
            }
        }

    suspend fun exportBookAsPdf(
        context: Context,
        uri: Uri,
        bookWithChapters: BookWithChapters,
        penName: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val sections = buildList {
                add(
                    PdfSection(
                        heading = bookWithChapters.book.title.ifBlank { "Untitled Book" },
                        meta = "By $penName • ${bookWithChapters.book.language} • ${bookWithChapters.book.genre} • ${bookWithChapters.totalWordCount} words",
                        body = bookWithChapters.book.description,
                        isCoverHeader = true
                    )
                )
                bookWithChapters.sortedChapters.forEach { ch ->
                    add(
                        PdfSection(
                            heading = "Chapter ${ch.chapterNumber}: ${ch.title.ifBlank { "Untitled Chapter" }}",
                            meta = "${ch.wordCount} words",
                            body = ch.content,
                            isCoverHeader = false
                        )
                    )
                }
            }
            context.contentResolver.openOutputStream(uri)?.use { out ->
                renderSectionsToPdf(context, out, sections)
            } ?: error("Unable to open destination PDF file")
        }
    }

    suspend fun exportAllWritingAsPdf(
        context: Context,
        uri: Uri,
        bundle: FullWritingExportBundle,
        penName: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val sections = buildList {
                add(
                    PdfSection(
                        heading = "KALAMORA – कलम की दुनिया",
                        meta = "Personal Writing Anthology • $penName • ${DateFormatter.formatShortDate(System.currentTimeMillis())}",
                        body = "Shayari: ${bundle.shayariList.size}  |  Diary Entries: ${bundle.diaryEntries.size}  |  Books: ${bundle.books.size}",
                        isCoverHeader = true
                    )
                )
                bundle.shayariList.forEach { shayari ->
                    add(
                        PdfSection(
                            heading = shayari.title.ifBlank { "Untitled Shayari" },
                            meta = "Shayari • ${shayari.category} • ${shayari.language} • ${DateFormatter.formatShortDate(shayari.updatedAt)}",
                            body = shayari.content
                        )
                    )
                }
                bundle.diaryEntries.forEach { entry ->
                    add(
                        PdfSection(
                            heading = entry.title.ifBlank { "Diary Entry" },
                            meta = "Diary • ${DateFormatter.formatFullDate(entry.entryDate)} • ${entry.mood}",
                            body = entry.content
                        )
                    )
                }
                bundle.books.forEach { bookWithChapters ->
                    add(
                        PdfSection(
                            heading = "Book: ${bookWithChapters.book.title.ifBlank { "Untitled Book" }}",
                            meta = "${bookWithChapters.book.genre} • ${bookWithChapters.book.language} • ${bookWithChapters.totalWordCount} words",
                            body = bookWithChapters.book.description
                        )
                    )
                    bookWithChapters.sortedChapters.forEach { ch ->
                        add(
                            PdfSection(
                                heading = "Chapter ${ch.chapterNumber}: ${ch.title.ifBlank { "Untitled Chapter" }}",
                                meta = "${ch.wordCount} words",
                                body = ch.content
                            )
                        )
                    }
                }
            }
            context.contentResolver.openOutputStream(uri)?.use { out ->
                renderSectionsToPdf(context, out, sections)
            } ?: error("Unable to open destination PDF file")
        }
    }

    private data class PdfSection(
        val heading: String,
        val meta: String,
        val body: String,
        val isCoverHeader: Boolean = false
    )

    private fun renderSectionsToPdf(
        context: Context,
        outputStream: OutputStream,
        sections: List<PdfSection>
    ) {
        val pdfDocument = PdfDocument()
        val devanagariTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.martel)
        }.getOrNull() ?: Typeface.SERIF

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 22, 20)
            textSize = 20f
            typeface = Typeface.create(devanagariTypeface, Typeface.BOLD)
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(34, 30, 26)
            textSize = 15f
            typeface = Typeface.create(devanagariTypeface, Typeface.BOLD)
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(138, 104, 32) // Antique burnished gold
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(42, 39, 36)
            textSize = 11.5f
            typeface = devanagariTypeface
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(130, 125, 118)
            textSize = 9f
            typeface = Typeface.SANS_SERIF
        }
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(196, 158, 72)
            strokeWidth = 1.2f
        }

        var pageNumber = 1
        var currentPage = pdfDocument.startPage(
            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        )
        var canvas = currentPage.canvas
        var y = MARGIN_TOP

        fun drawFooter(c: Canvas, num: Int) {
            c.drawText(
                "Kalamora • Page $num",
                MARGIN_HORIZONTAL,
                PAGE_HEIGHT - 28f,
                footerPaint
            )
        }

        fun nextPage() {
            drawFooter(canvas, pageNumber)
            pdfDocument.finishPage(currentPage)
            pageNumber++
            currentPage = pdfDocument.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            )
            canvas = currentPage.canvas
            y = MARGIN_TOP
        }

        fun drawMultiline(text: String, paint: TextPaint, extraBottomSpace: Float) {
            if (text.isBlank()) return
            val paragraphs = text.split("\n")
            for (paragraph in paragraphs) {
                if (paragraph.isBlank()) {
                    y += paint.textSize * 0.85f
                    if (y > PAGE_HEIGHT - MARGIN_BOTTOM) nextPage()
                    continue
                }
                val layout = StaticLayout.Builder
                    .obtain(paragraph, 0, paragraph.length, paint, CONTENT_WIDTH)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(4f, 1.15f)
                    .setIncludePad(false)
                    .build()

                for (lineIndex in 0 until layout.lineCount) {
                    val lineHeight = (layout.getLineBottom(lineIndex) - layout.getLineTop(lineIndex)).toFloat()
                    if (y + lineHeight > PAGE_HEIGHT - MARGIN_BOTTOM) {
                        nextPage()
                    }
                    val start = layout.getLineStart(lineIndex)
                    val end = layout.getLineEnd(lineIndex)
                    val lineText = paragraph.substring(start, end)
                    canvas.drawText(lineText, MARGIN_HORIZONTAL, y - paint.ascent(), paint)
                    y += lineHeight
                }
            }
            y += extraBottomSpace
        }

        try {
            sections.forEachIndexed { idx, section ->
                if (!section.isCoverHeader && y > PAGE_HEIGHT - MARGIN_BOTTOM - 90f) {
                    nextPage()
                }
                drawMultiline(
                    text = section.heading,
                    paint = if (section.isCoverHeader) titlePaint else headingPaint,
                    extraBottomSpace = 6f
                )
                drawMultiline(section.meta, metaPaint, extraBottomSpace = 8f)
                canvas.drawLine(
                    MARGIN_HORIZONTAL,
                    y,
                    PAGE_WIDTH - MARGIN_HORIZONTAL,
                    y,
                    rulePaint
                )
                y += 14f
                drawMultiline(section.body, bodyPaint, extraBottomSpace = if (idx == 0) 20f else 18f)
            }
            drawFooter(canvas, pageNumber)
            pdfDocument.finishPage(currentPage)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
        } finally {
            pdfDocument.close()
        }
    }
}
