package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.data.samples.BundledShayariCatalog
import com.example.ui.KalamoraViewModel
import com.example.ui.components.KalamoraEmptyState
import com.example.ui.components.KalamoraSurfaceCard
import com.example.ui.components.MetadataPill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LiterarySerifFontFamily
import com.example.ui.theme.LocalTextScale
import com.example.util.DateFormatter
import com.example.util.ShareAndClipboardHelper
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    viewModel: KalamoraViewModel,
    onOpenShayari: (Long) -> Unit,
    onOpenDiary: (Long) -> Unit,
    onOpenBook: (Long) -> Unit,
    onWriteSimilar: (category: String, language: String) -> Unit,
    onExploreSamples: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val allShayari by viewModel.allShayari.collectAsStateWithLifecycle()
    val allDiaries by viewModel.allDiaryEntries.collectAsStateWithLifecycle()
    val allBooks by viewModel.allBooks.collectAsStateWithLifecycle()
    val favoriteSampleIds by viewModel.favoriteSampleIds.collectAsStateWithLifecycle()
    val textScale = LocalTextScale.current

    val favShayari = remember(allShayari) { allShayari.filter { it.isFavorite } }
    val favDiaries = remember(allDiaries) { allDiaries.filter { it.isFavorite } }
    val favBooks = remember(allBooks) { allBooks.filter { it.book.isFavorite } }
    val favSamples = remember(favoriteSampleIds) {
        val idSet = favoriteSampleIds.toSet()
        BundledShayariCatalog.samples.filter { it.id in idSet }
    }

    val totalCount = favShayari.size + favSamples.size + favDiaries.size + favBooks.size
    val filters = listOf("All", "My Shayari", "Featured Samples", "Diary", "Books")
    var selectedFilter by remember { mutableStateOf("All") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.favorites_title),
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "$totalCount cherished pieces saved locally",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filters) { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            if (totalCount == 0) {
                item {
                    KalamoraEmptyState(
                        title = stringResource(R.string.favorites_empty_title),
                        body = stringResource(R.string.favorites_empty_body),
                        actionLabel = "Explore Featured Samples",
                        onActionClick = onExploreSamples,
                        showArtwork = false,
                        icon = Icons.Outlined.FavoriteBorder,
                        modifier = Modifier.widthIn(max = 720.dp)
                    )
                }
            } else {
                // My Favorite Shayari
                if ((selectedFilter == "All" || selectedFilter == "My Shayari") && favShayari.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "My Shayari (${favShayari.size})",
                            modifier = Modifier.widthIn(max = 720.dp)
                        )
                    }
                    items(favShayari, key = { "fav_shayari_${it.id}" }) { shayari ->
                        KalamoraSurfaceCard(
                            onClick = { onOpenShayari(shayari.id) },
                            highlightBorder = true,
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxWidth()
                                .testTag("fav_shayari_${shayari.id}")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MetadataPill(text = shayari.category, accent = true)
                                    MetadataPill(text = shayari.language)
                                }
                                Text(
                                    text = shayari.title.ifBlank { "Untitled Shayari" },
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = LiterarySerifFontFamily,
                                        fontSize = (18f * textScale).sp
                                    )
                                )
                                Text(
                                    text = shayari.content,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = LiterarySerifFontFamily,
                                        fontSize = (15.5f * textScale).sp,
                                        lineHeight = (26f * textScale).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = {
                                        viewModel.toggleShayariFavorite(shayari.id, false)
                                        scope.launch { snackbarHostState.showSnackbar("Removed from Favorites") }
                                    }) {
                                        Icon(
                                            Icons.Filled.Favorite,
                                            contentDescription = "Remove from favorites",
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                    IconButton(onClick = {
                                        ShareAndClipboardHelper.copyToClipboard(
                                            context,
                                            shayari.title,
                                            ShareAndClipboardHelper.formatShayariForShare(
                                                shayari.title,
                                                shayari.content,
                                                shayari.category
                                            )
                                        )
                                        scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_copied)) }
                                    }) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = stringResource(R.string.action_copy))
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
                                }
                            }
                        }
                    }
                }

                // Favorite Featured Samples
                if ((selectedFilter == "All" || selectedFilter == "Featured Samples") && favSamples.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Saved Featured Samples (${favSamples.size})",
                            modifier = Modifier.widthIn(max = 720.dp)
                        )
                    }
                    items(favSamples, key = { "fav_sample_${it.id}" }) { sample ->
                        SampleShayariCard(
                            sample = sample,
                            isFavorite = true,
                            textScale = textScale,
                            onToggleFavorite = {
                                viewModel.toggleSampleFavorite(sample.id, currentlyFavorite = true)
                                scope.launch { snackbarHostState.showSnackbar("Removed from Favorites") }
                            },
                            onCopy = {
                                ShareAndClipboardHelper.copyToClipboard(
                                    context,
                                    sample.title,
                                    ShareAndClipboardHelper.formatShayariForShare(
                                        sample.title,
                                        sample.content,
                                        sample.category
                                    )
                                )
                                scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_copied)) }
                            },
                            onShare = {
                                ShareAndClipboardHelper.shareText(
                                    context,
                                    sample.title,
                                    ShareAndClipboardHelper.formatShayariForShare(
                                        sample.title,
                                        sample.content,
                                        sample.category
                                    )
                                )
                            },
                            onWriteSimilar = { onWriteSimilar(sample.category, sample.language) },
                            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()
                        )
                    }
                }

                // Favorite Diary Entries
                if ((selectedFilter == "All" || selectedFilter == "Diary") && favDiaries.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Favorite Diary Entries (${favDiaries.size})",
                            modifier = Modifier.widthIn(max = 720.dp)
                        )
                    }
                    items(favDiaries, key = { "fav_diary_${it.id}" }) { diary ->
                        KalamoraSurfaceCard(
                            onClick = { onOpenDiary(diary.id) },
                            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MetadataPill(text = diary.mood, accent = true)
                                    Text(
                                        text = DateFormatter.formatShortDate(diary.entryDate),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = diary.title.ifBlank { "Diary Entry" },
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = LiterarySerifFontFamily)
                                )
                                Text(
                                    text = diary.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = {
                                        viewModel.toggleDiaryFavorite(diary.id, false)
                                        scope.launch { snackbarHostState.showSnackbar("Removed from Favorites") }
                                    }) {
                                        Icon(
                                            Icons.Filled.Favorite,
                                            contentDescription = "Remove from favorites",
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Favorite Books
                if ((selectedFilter == "All" || selectedFilter == "Books") && favBooks.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Favorite Books (${favBooks.size})",
                            modifier = Modifier.widthIn(max = 720.dp)
                        )
                    }
                    items(favBooks, key = { "fav_book_${it.book.id}" }) { bwc ->
                        KalamoraSurfaceCard(
                            onClick = { onOpenBook(bwc.book.id) },
                            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    MetadataPill(text = "${bwc.chapters.size} ch. • ${bwc.totalWordCount} words", accent = true)
                                    Text(
                                        text = bwc.book.title,
                                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = LiterarySerifFontFamily)
                                    )
                                    if (bwc.book.description.isNotBlank()) {
                                        Text(
                                            text = bwc.book.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onOpenBook(bwc.book.id) }) {
                                        Icon(Icons.Outlined.MenuBook, contentDescription = "Open book")
                                    }
                                    IconButton(onClick = {
                                        viewModel.toggleBookFavorite(bwc.book.id, false)
                                        scope.launch { snackbarHostState.showSnackbar("Removed from Favorites") }
                                    }) {
                                        Icon(
                                            Icons.Filled.Favorite,
                                            contentDescription = "Remove from favorites",
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Empty state when a specific filter tab has no items
                val filterEmpty = when (selectedFilter) {
                    "My Shayari" -> favShayari.isEmpty()
                    "Featured Samples" -> favSamples.isEmpty()
                    "Diary" -> favDiaries.isEmpty()
                    "Books" -> favBooks.isEmpty()
                    else -> false
                }
                if (filterEmpty) {
                    item {
                        KalamoraEmptyState(
                            title = "No favorites in $selectedFilter",
                            body = "Mark items in $selectedFilter with a heart to organize them here.",
                            showArtwork = false,
                            icon = Icons.Outlined.FavoriteBorder,
                            modifier = Modifier.widthIn(max = 720.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
