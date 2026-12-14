package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.samples.KalamoraConstants
import com.example.ui.KalamoraViewModel
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.MetadataPill
import com.example.ui.theme.LiterarySerifFontFamily
import com.example.ui.theme.LocalTextScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterEditorScreen(
    bookId: Long,
    chapterId: Long,
    viewModel: KalamoraViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val textScale = LocalTextScale.current

    var currentChapterId by remember { mutableLongStateOf(chapterId) }
    var chapterNumber by remember { mutableIntStateOf(1) }
    var bookTitle by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isLoaded by remember { mutableStateOf(false) }
    var hasDirtyChanges by remember { mutableStateOf(false) }
    var saveStatus by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var contentError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(bookId, chapterId) {
        val book = viewModel.getBookWithChapters(bookId)
        bookTitle = book?.book?.title.orEmpty()
        if (chapterId != 0L) {
            val existing = viewModel.getChapterById(chapterId)
            if (existing != null) {
                currentChapterId = existing.id
                chapterNumber = existing.chapterNumber
                title = existing.title
                content = existing.content
                saveStatus = "Saved"
            }
        } else {
            chapterNumber = (book?.chapters?.size ?: 0) + 1
        }
        isLoaded = true
    }

    LaunchedEffect(title, content, isLoaded) {
        if (!isLoaded || !hasDirtyChanges) return@LaunchedEffect
        if (title.isBlank() && content.isBlank()) return@LaunchedEffect
        delay(1500)
        val savedId = viewModel.saveChapter(
            id = currentChapterId,
            bookId = bookId,
            title = title.ifBlank { "Chapter $chapterNumber" },
            content = content,
            chapterNumber = chapterNumber
        )
        currentChapterId = savedId
        hasDirtyChanges = false
        saveStatus = "Autosaved"
    }

    fun handleBack() {
        scope.launch {
            if (hasDirtyChanges && (title.isNotBlank() || content.isNotBlank())) {
                viewModel.saveChapter(
                    id = currentChapterId,
                    bookId = bookId,
                    title = title.ifBlank { "Chapter $chapterNumber" },
                    content = content,
                    chapterNumber = chapterNumber
                )
            }
            onNavigateBack()
        }
    }

    BackHandler { handleBack() }

    val wordCount = remember(content) { KalamoraConstants.countWords(content) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Chapter $chapterNumber",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = buildString {
                                if (bookTitle.isNotBlank()) append(bookTitle)
                                if (saveStatus.isNotBlank()) {
                                    if (isNotEmpty()) append(" • ")
                                    append(saveStatus)
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { handleBack() },
                        modifier = Modifier.testTag("chapter_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (currentChapterId != 0L) {
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.testTag("chapter_delete_button")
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                        hasDirtyChanges = true
                    },
                    label = { Text("Chapter Title / अध्याय का शीर्षक") },
                    placeholder = { Text("e.g., The Beginning of Dawn") },
                    singleLine = true,
                    isError = titleError != null,
                    supportingText = titleError?.let { { Text(it) } },
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = LiterarySerifFontFamily,
                        fontSize = (19f * textScale).sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chapter_title_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (contentError != null) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = content,
                        onValueChange = {
                            content = it
                            contentError = null
                            hasDirtyChanges = true
                        },
                        placeholder = {
                            Text(
                                "Write your chapter here…",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = (16f * textScale).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                )
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = LiterarySerifFontFamily,
                            fontSize = (17f * textScale).sp,
                            lineHeight = (29f * textScale).sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceContainer,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 320.dp)
                            .padding(4.dp)
                            .testTag("chapter_content_input")
                    )
                }

                if (contentError != null) {
                    Text(
                        text = contentError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(start = 12.dp, top = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetadataPill(text = "$wordCount words", accent = true)
                    MetadataPill(text = "${content.length} chars")
                }

                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        val trimmedContent = content.trim()
                        var valid = true
                        if (trimmedTitle.isEmpty()) {
                            titleError = context.getString(R.string.error_title_required)
                            valid = false
                        }
                        if (trimmedContent.isEmpty()) {
                            contentError = context.getString(R.string.error_content_required)
                            valid = false
                        }
                        if (!valid) return@Button

                        scope.launch {
                            val savedId = viewModel.saveChapter(
                                id = currentChapterId,
                                bookId = bookId,
                                title = trimmedTitle,
                                content = trimmedContent,
                                chapterNumber = chapterNumber
                            )
                            currentChapterId = savedId
                            hasDirtyChanges = false
                            saveStatus = "Saved"
                            snackbarHostState.showSnackbar(context.getString(R.string.msg_saved))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("chapter_save_button")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Chapter",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            message = stringResource(R.string.dialog_delete_chapter_body),
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteChapter(currentChapterId, bookId)
                onNavigateBack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}
