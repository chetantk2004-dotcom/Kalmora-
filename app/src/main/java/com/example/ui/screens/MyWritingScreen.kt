package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.BookWithChapters
import com.example.data.local.DiaryEntryEntity
import com.example.data.local.ShayariEntity
import com.example.ui.KalamoraViewModel
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.KalamoraEmptyState
import com.example.ui.components.KalamoraSurfaceCard
import com.example.ui.components.MetadataPill
import com.example.ui.theme.LiterarySerifFontFamily
import com.example.ui.theme.LocalTextScale
import com.example.util.DateFormatter
import com.example.util.ExportManager
import com.example.util.ShareAndClipboardHelper

enum class WritingSortOption(val label: String) {
    RECENTLY_UPDATED("Recently Updated"),
    NEWEST_FIRST("Newest First"),
    OLDEST_FIRST("Oldest First"),
    TITLE_AZ("Title A–Z"),
    WORD_COUNT("Most Words")
}

private sealed class DeleteTarget {
    data class Shayari(val entity: ShayariEntity) : DeleteTarget()
    data class Diary(val entity: DiaryEntryEntity) : DeleteTarget()
    data class Book(val book: BookWithChapters) : DeleteTarget()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyWritingScreen(
    viewModel: KalamoraViewModel,
    onCreateShayari: () -> Unit,
    onCreateDiary: () -> Unit,
    onCreateBook: () -> Unit,
    onEditShayari: (Long) -> Unit,
    onEditDiary: (Long) -> Unit,
    onOpenBook: (Long) -> Unit,
    onPreviewBook: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val shayariList by viewModel.allShayari.collectAsStateWithLifecycle()
    val diaryList by viewModel.allDiaryEntries.collectAsStateWithLifecycle()
    val bookList by viewModel.allBooks.collectAsStateWithLifecycle()
    val allCategories by viewModel.allCategoryNames.collectAsStateWithLifecycle()
    val textScale = LocalTextScale.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Shayari, 1 = Diary, 2 = Books
    var searchQuery by remember { mutableStateOf("") }
    var sortOption by remember { mutableStateOf(WritingSortOption.RECENTLY_UPDATED) }
    var showSortMenu by remember { mutableStateOf(false) }
    var selectedShayariFilter by remember { mutableStateOf("All") }
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }

    val filteredShayari = remember(shayariList, searchQuery, sortOption, selectedShayariFilter) {
        shayariList
            .filter { item ->
                val matchesFilter = when (selectedShayariFilter) {
                    "All" -> true
                    "Drafts" -> item.isDraft
                    else -> item.category.equals(selectedShayariFilter, ignoreCase = true)
                }
                val q = searchQuery.trim()
                val matchesSearch = q.isEmpty() ||
                    item.title.contains(q, ignoreCase = true) ||
                    item.content.contains(q, ignoreCase = true) ||
                    item.category.contains(q, ignoreCase = true) ||
                    item.language.contains(q, ignoreCase = true)
                matchesFilter && matchesSearch
            }
            .let { list ->
                when (sortOption) {
                    WritingSortOption.RECENTLY_UPDATED -> list.sortedByDescending { it.updatedAt }
                    WritingSortOption.NEWEST_FIRST -> list.sortedByDescending { it.createdAt }
                    WritingSortOption.OLDEST_FIRST -> list.sortedBy { it.createdAt }
                    WritingSortOption.TITLE_AZ -> list.sortedBy { it.title.lowercase() }
                    WritingSortOption.WORD_COUNT -> list.sortedByDescending { it.wordCount }
                }
            }
    }

    val filteredDiaries = remember(diaryList, searchQuery, sortOption) {
        diaryList
            .filter { entry ->
                val q = searchQuery.trim()
                q.isEmpty() ||
                    entry.title.contains(q, ignoreCase = true) ||
                    entry.content.contains(q, ignoreCase = true) ||
                    entry.mood.contains(q, ignoreCase = true) ||
                    DateFormatter.formatFullDate(entry.entryDate).contains(q, ignoreCase = true)
            }
            .let { list ->
                when (sortOption) {
                    WritingSortOption.RECENTLY_UPDATED -> list.sortedByDescending { it.updatedAt }
                    WritingSortOption.NEWEST_FIRST -> list.sortedByDescending { it.entryDate }
                    WritingSortOption.OLDEST_FIRST -> list.sortedBy { it.entryDate }
                    WritingSortOption.TITLE_AZ -> list.sortedBy { it.title.lowercase() }
                    WritingSortOption.WORD_COUNT -> list.sortedByDescending { it.wordCount }
                }
            }
    }

    val filteredBooks = remember(bookList, searchQuery, sortOption) {
        bookList
            .filter { bwc ->
                val q = searchQuery.trim()
                q.isEmpty() ||
                    bwc.book.title.contains(q, ignoreCase = true) ||
                    bwc.book.description.contains(q, ignoreCase = true) ||
                    bwc.book.genre.contains(q, ignoreCase = true) ||
                    bwc.chapters.any { it.title.contains(q, ignoreCase = true) || it.content.contains(q, ignoreCase = true) }
            }
            .let { list ->
                when (sortOption) {
                    WritingSortOption.RECENTLY_UPDATED -> list.sortedByDescending { it.book.updatedAt }
                    WritingSortOption.NEWEST_FIRST -> list.sortedByDescending { it.book.createdAt }
                    WritingSortOption.OLDEST_FIRST -> list.sortedBy { it.book.createdAt }
                    WritingSortOption.TITLE_AZ -> list.sortedBy { it.book.title.lowercase() }
                    WritingSortOption.WORD_COUNT -> list.sortedByDescending { it.totalWordCount }
                }
            }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> onCreateShayari()
                        1 -> onCreateDiary()
                        else -> onCreateBook()
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("my_writing_fab")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = when (selectedTab) {
                        0 -> "Create Shayari"
                        1 -> "Create Diary Entry"
                        else -> "Create Book"
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.writing_title),
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Box {
                        IconButton(
                            onClick = { showSortMenu = true },
                            modifier = Modifier.testTag("writing_sort_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Sort,
                                contentDescription = stringResource(R.string.writing_sort_label),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            WritingSortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (option == sortOption) "✓ ${option.label}" else option.label,
                                            color = if (option == sortOption) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    },
                                    onClick = {
                                        sortOption = option
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Segmented Tabs: Shayari | Diary | Books
                val tabs = listOf(
                    "${stringResource(R.string.writing_tab_shayari)} (${shayariList.size})",
                    "${stringResource(R.string.writing_tab_diary)} (${diaryList.size})",
                    "${stringResource(R.string.writing_tab_books)} (${bookList.size})"
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { index, label ->
                        SegmentedButton(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                            modifier = Modifier.testTag("writing_tab_$index")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.writing_search_hint)) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("writing_search_input")
                )

                // Category filter strip for Shayari
                if (selectedTab == 0) {
                    val filterOptions = remember(allCategories) {
                        listOf("All", "Drafts") + allCategories
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filterOptions) { option ->
                            FilterChip(
                                selected = selectedShayariFilter == option,
                                onClick = { selectedShayariFilter = option },
                                label = { Text(option) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            // Content List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (selectedTab) {
                    0 -> {
                        if (filteredShayari.isEmpty()) {
                            item {
                                KalamoraEmptyState(
                                    title = if (searchQuery.isNotBlank()) "No matching Shayari" else stringResource(R.string.writing_empty_shayari_title),
                                    body = if (searchQuery.isNotBlank()) "Try a different search keyword or filter." else stringResource(R.string.writing_empty_shayari_body),
                                    actionLabel = if (searchQuery.isBlank()) stringResource(R.string.home_create_shayari) else null,
                                    onActionClick = onCreateShayari,
                                    modifier = Modifier.widthIn(max = 720.dp)
                                )
                            }
                        } else {
                            items(filteredShayari, key = { it.id }) { shayari ->
                                KalamoraSurfaceCard(
                                    onClick = { onEditShayari(shayari.id) },
                                    modifier = Modifier
                                        .widthIn(max = 720.dp)
                                        .fillMaxWidth()
                                        .testTag("shayari_item_${shayari.id}")
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                MetadataPill(text = shayari.category, accent = true)
                                                MetadataPill(text = shayari.language)
                                                if (shayari.isDraft) {
                                                    MetadataPill(text = "Draft")
                                                }
                                            }
                                            Text(
                                                text = DateFormatter.formatShortDate(shayari.updatedAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = shayari.title.ifBlank { "Untitled Shayari" },
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = LiterarySerifFontFamily,
                                                fontSize = (18f * textScale).sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = shayari.content,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = LiterarySerifFontFamily,
                                                fontSize = (15f * textScale).sp,
                                                lineHeight = (24f * textScale).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${shayari.wordCount} words",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row {
                                                IconButton(onClick = {
                                                    viewModel.toggleShayariFavorite(shayari.id, !shayari.isFavorite)
                                                }) {
                                                    Icon(
                                                        imageVector = if (shayari.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                                        contentDescription = stringResource(R.string.action_favorite),
                                                        tint = if (shayari.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(onClick = {
                                                    ShareAndClipboardHelper.shareText(
                                                        context,
                                                        shayari.title,
                                                        ShareAndClipboardHelper.formatShayariForShare(
                                                            shayari.title,
                                                            shayari.content,
                                                            shayari.category
                                                        )
                                                    )
                                                }) {
                                                    Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.action_share))
                                                }
                                                IconButton(onClick = { onEditShayari(shayari.id) }) {
                                                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.action_edit))
                                                }
                                                IconButton(onClick = { deleteTarget = DeleteTarget.Shayari(shayari) }) {
                                                    Icon(
                                                        Icons.Outlined.DeleteOutline,
                                                        contentDescription = stringResource(R.string.action_delete),
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        if (filteredDiaries.isEmpty()) {
                            item {
                                KalamoraEmptyState(
                                    title = if (searchQuery.isNotBlank()) "No matching diary entries" else stringResource(R.string.writing_empty_diary_title),
                                    body = if (searchQuery.isNotBlank()) "Try searching by title, word, mood, or date." else stringResource(R.string.writing_empty_diary_body),
                                    actionLabel = if (searchQuery.isBlank()) stringResource(R.string.home_create_diary) else null,
                                    onActionClick = onCreateDiary,
                                    modifier = Modifier.widthIn(max = 720.dp)
                                )
                            }
                        } else {
                            items(filteredDiaries, key = { it.id }) { diary ->
                                KalamoraSurfaceCard(
                                    onClick = { onEditDiary(diary.id) },
                                    modifier = Modifier
                                        .widthIn(max = 720.dp)
                                        .fillMaxWidth()
                                        .testTag("diary_item_${diary.id}")
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                MetadataPill(text = diary.mood, accent = true)
                                                MetadataPill(text = diary.language)
                                            }
                                            Text(
                                                text = DateFormatter.formatFullDate(diary.entryDate),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = diary.title.ifBlank { "Diary Reflection" },
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = LiterarySerifFontFamily,
                                                fontSize = (18f * textScale).sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = diary.content,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = LiterarySerifFontFamily,
                                                fontSize = (15f * textScale).sp,
                                                lineHeight = (24f * textScale).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${diary.wordCount} words • Private",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row {
                                                IconButton(onClick = {
                                                    viewModel.toggleDiaryFavorite(diary.id, !diary.isFavorite)
                                                }) {
                                                    Icon(
                                                        imageVector = if (diary.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                                        contentDescription = stringResource(R.string.action_favorite),
                                                        tint = if (diary.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(onClick = { onEditDiary(diary.id) }) {
                                                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.action_edit))
                                                }
                                                IconButton(onClick = { deleteTarget = DeleteTarget.Diary(diary) }) {
                                                    Icon(
                                                        Icons.Outlined.DeleteOutline,
                                                        contentDescription = stringResource(R.string.action_delete),
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (filteredBooks.isEmpty()) {
                            item {
                                KalamoraEmptyState(
                                    title = if (searchQuery.isNotBlank()) "No matching books" else stringResource(R.string.writing_empty_books_title),
                                    body = if (searchQuery.isNotBlank()) "Try a different book title or genre." else stringResource(R.string.writing_empty_books_body),
                                    actionLabel = if (searchQuery.isBlank()) stringResource(R.string.home_write_book) else null,
                                    onActionClick = onCreateBook,
                                    modifier = Modifier.widthIn(max = 720.dp)
                                )
                            }
                        } else {
                            items(filteredBooks, key = { it.book.id }) { bwc ->
                                KalamoraSurfaceCard(
                                    onClick = { onOpenBook(bwc.book.id) },
                                    highlightBorder = true,
                                    modifier = Modifier
                                        .widthIn(max = 720.dp)
                                        .fillMaxWidth()
                                        .testTag("book_item_${bwc.book.id}")
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                MetadataPill(text = bwc.book.genre, accent = true)
                                                MetadataPill(text = bwc.book.language)
                                            }
                                            Text(
                                                text = "${bwc.chapters.size} ch. • ${bwc.totalWordCount} words",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = bwc.book.title.ifBlank { "Untitled Book" },
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = LiterarySerifFontFamily
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (bwc.book.description.isNotBlank()) {
                                            Text(
                                                text = bwc.book.description,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Updated ${DateFormatter.formatShortDate(bwc.book.updatedAt)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row {
                                                IconButton(onClick = {
                                                    viewModel.toggleBookFavorite(bwc.book.id, !bwc.book.isFavorite)
                                                }) {
                                                    Icon(
                                                        imageVector = if (bwc.book.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                                        contentDescription = stringResource(R.string.action_favorite),
                                                        tint = if (bwc.book.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(onClick = { onPreviewBook(bwc.book.id) }) {
                                                    Icon(Icons.Outlined.MenuBook, contentDescription = stringResource(R.string.action_preview))
                                                }
                                                IconButton(onClick = {
                                                    ShareAndClipboardHelper.shareText(
                                                        context,
                                                        bwc.book.title,
                                                        ExportManager.formatBookAsTxt(bwc, preferences.penName)
                                                    )
                                                }) {
                                                    Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.action_share))
                                                }
                                                IconButton(onClick = { deleteTarget = DeleteTarget.Book(bwc) }) {
                                                    Icon(
                                                        Icons.Outlined.DeleteOutline,
                                                        contentDescription = stringResource(R.string.action_delete),
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deleteTarget?.let { target ->
        val message = when (target) {
            is DeleteTarget.Shayari -> stringResource(R.string.dialog_delete_shayari_body)
            is DeleteTarget.Diary -> stringResource(R.string.dialog_delete_diary_body)
            is DeleteTarget.Book -> stringResource(R.string.dialog_delete_book_body)
        }
        ConfirmDeleteDialog(
            message = message,
            onConfirm = {
                when (target) {
                    is DeleteTarget.Shayari -> viewModel.deleteShayari(target.entity.id)
                    is DeleteTarget.Diary -> viewModel.deleteDiaryEntry(target.entity.id)
                    is DeleteTarget.Book -> viewModel.deleteBook(target.book.book.id)
                }
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}
