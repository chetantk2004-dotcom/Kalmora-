package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.ChapterEntity
import com.example.data.samples.KalamoraConstants
import com.example.ui.KalamoraViewModel
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.KalamoraEmptyState
import com.example.ui.components.KalamoraSurfaceCard
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.MetadataPill
import com.example.ui.components.SectionHeader
import com.example.util.ExportManager
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookId: Long,
    viewModel: KalamoraViewModel,
    onNavigateBack: () -> Unit,
    onOpenChapter: (bookId: Long, chapterId: Long) -> Unit,
    onOpenPreview: (bookId: Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()

    var currentBookId by remember { mutableLongStateOf(bookId) }
    val bookFlow = remember(currentBookId) {
        if (currentBookId == 0L) flowOf(null) else viewModel.observeBookWithChapters(currentBookId)
    }
    val bookWithChapters by bookFlow.collectAsStateWithLifecycle(initialValue = null)

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(preferences.defaultLanguage) }
    var genre by remember { mutableStateOf("Fiction") }
    var isFavorite by remember { mutableStateOf(false) }
    var initializedFromDb by remember { mutableStateOf(bookId == 0L) }
    var titleError by remember { mutableStateOf<String?>(null) }

    var showDeleteBookDialog by remember { mutableStateOf(false) }
    var chapterPendingDelete by remember { mutableStateOf<ChapterEntity?>(null) }

    LaunchedEffect(bookWithChapters) {
        val loaded = bookWithChapters?.book
        if (loaded != null && !initializedFromDb) {
            title = loaded.title
            description = loaded.description
            language = loaded.language
            genre = loaded.genre
            isFavorite = loaded.isFavorite
            initializedFromDb = true
        }
    }

    val exportTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null && currentBookId != 0L) {
            viewModel.exportBookToTxt(context, uri, currentBookId) { success ->
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (success) context.getString(R.string.msg_export_success)
                        else context.getString(R.string.msg_export_failed)
                    )
                }
            }
        }
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null && currentBookId != 0L) {
            viewModel.exportBookToPdf(context, uri, currentBookId) { success ->
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (success) context.getString(R.string.msg_export_success)
                        else context.getString(R.string.msg_export_failed)
                    )
                }
            }
        }
    }

    suspend fun persistBookMetadata(showToast: Boolean): Long? {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            titleError = context.getString(R.string.error_title_required)
            return null
        }
        val savedId = viewModel.saveBook(
            id = currentBookId,
            title = trimmedTitle,
            description = description.trim(),
            language = language,
            genre = genre,
            isFavorite = isFavorite
        )
        currentBookId = savedId
        initializedFromDb = true
        if (showToast) {
            snackbarHostState.showSnackbar(context.getString(R.string.msg_saved))
        }
        return savedId
    }

    BackHandler { onNavigateBack() }

    val chapters = bookWithChapters?.sortedChapters.orEmpty()
    val totalWords = bookWithChapters?.totalWordCount ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (currentBookId == 0L) "New Book" else "Book Studio",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("book_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (currentBookId != 0L) {
                        IconButton(
                            onClick = {
                                isFavorite = !isFavorite
                                viewModel.toggleBookFavorite(currentBookId, isFavorite)
                            },
                            modifier = Modifier.testTag("book_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(R.string.action_favorite),
                                tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showDeleteBookDialog = true },
                            modifier = Modifier.testTag("book_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Stats Summary Bar
            if (currentBookId != 0L) {
                item {
                    Row(
                        modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        KalamoraSurfaceCard(
                            modifier = Modifier.weight(1f),
                            highlightBorder = true,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column {
                                Text(
                                    text = "$totalWords",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Total Words",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        KalamoraSurfaceCard(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column {
                                Text(
                                    text = "${chapters.size}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Chapters",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Book Metadata Form
            item {
                KalamoraSurfaceCard(
                    modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "BOOK DETAILS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                titleError = null
                            },
                            label = { Text("Book Title / पुस्तक का नाम") },
                            placeholder = { Text("Enter your book title…") },
                            singleLine = true,
                            isError = titleError != null,
                            supportingText = titleError?.let { { Text(it) } },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("book_title_input")
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Synopsis / Description") },
                            placeholder = { Text("Write a brief synopsis or dedication…") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("book_description_input")
                        )

                        Text(
                            text = "LANGUAGE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LanguageSelectorRow(
                            selectedLanguage = language,
                            onLanguageSelected = { language = it }
                        )

                        Text(
                            text = "GENRE",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(KalamoraConstants.BOOK_GENRES) { itemGenre ->
                                FilterChip(
                                    selected = genre.equals(itemGenre, ignoreCase = true),
                                    onClick = { genre = itemGenre },
                                    label = { Text(itemGenre) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = {
                                scope.launch { persistBookMetadata(showToast = true) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("book_save_button")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (currentBookId == 0L) "Create Book" else "Save Book Details")
                        }
                    }
                }
            }

            // Preview & Export Actions
            if (currentBookId != 0L) {
                item {
                    Column(
                        modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val id = persistBookMetadata(showToast = false) ?: return@launch
                                    onOpenPreview(id)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("book_preview_button")
                        ) {
                            Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.action_preview))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val base = ExportManager.sanitizeFileName(title, "kalamora_book")
                                    exportTxtLauncher.launch("$base.txt")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("book_export_txt_button")
                            ) {
                                Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_export_txt))
                            }
                            OutlinedButton(
                                onClick = {
                                    val base = ExportManager.sanitizeFileName(title, "kalamora_book")
                                    exportPdfLauncher.launch("$base.pdf")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("book_export_pdf_button")
                            ) {
                                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_export_pdf))
                            }
                        }
                    }
                }
            }

            // Chapters Header
            item {
                SectionHeader(
                    title = "Chapters",
                    subtitle = "${chapters.size} chapters • $totalWords total words",
                    actionLabel = "+ Add Chapter",
                    onActionClick = {
                        scope.launch {
                            val id = persistBookMetadata(showToast = false) ?: return@launch
                            onOpenChapter(id, 0L)
                        }
                    },
                    modifier = Modifier.widthIn(max = 680.dp)
                )
            }

            if (chapters.isEmpty()) {
                item {
                    KalamoraEmptyState(
                        title = "No chapters yet",
                        body = "Begin your manuscript by adding Chapter 1.",
                        actionLabel = stringResource(R.string.action_add_chapter),
                        onActionClick = {
                            scope.launch {
                                val id = persistBookMetadata(showToast = false) ?: return@launch
                                onOpenChapter(id, 0L)
                            }
                        },
                        showArtwork = false,
                        icon = Icons.Filled.Add,
                        modifier = Modifier.widthIn(max = 680.dp)
                    )
                }
            } else {
                itemsIndexed(chapters, key = { _, ch -> ch.id }) { index, chapter ->
                    KalamoraSurfaceCard(
                        onClick = { onOpenChapter(currentBookId, chapter.id) },
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                            .testTag("chapter_card_${chapter.id}")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MetadataPill(text = "Chapter ${chapter.chapterNumber}", accent = true)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewModel.moveChapter(currentBookId, chapter.id, moveUp = true) },
                                        enabled = index > 0
                                    ) {
                                        Icon(
                                            Icons.Outlined.ArrowUpward,
                                            contentDescription = "Move chapter up",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.moveChapter(currentBookId, chapter.id, moveUp = false) },
                                        enabled = index < chapters.lastIndex
                                    ) {
                                        Icon(
                                            Icons.Outlined.ArrowDownward,
                                            contentDescription = "Move chapter down",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { chapterPendingDelete = chapter }
                                    ) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = "Delete chapter",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = chapter.title.ifBlank { "Untitled Chapter" },
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (chapter.content.isNotBlank()) {
                                Text(
                                    text = chapter.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${chapter.wordCount} words",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showDeleteBookDialog) {
        ConfirmDeleteDialog(
            message = stringResource(R.string.dialog_delete_book_body),
            onConfirm = {
                showDeleteBookDialog = false
                viewModel.deleteBook(currentBookId)
                onNavigateBack()
            },
            onDismiss = { showDeleteBookDialog = false }
        )
    }

    chapterPendingDelete?.let { chapter ->
        ConfirmDeleteDialog(
            message = stringResource(R.string.dialog_delete_chapter_body),
            onConfirm = {
                viewModel.deleteChapter(chapter.id, currentBookId)
                chapterPendingDelete = null
            },
            onDismiss = { chapterPendingDelete = null }
        )
    }
}
