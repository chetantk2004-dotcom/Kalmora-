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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Share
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.samples.KalamoraConstants
import com.example.ui.KalamoraViewModel
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.MetadataPill
import com.example.ui.components.MoodSelectorRow
import com.example.ui.theme.LiterarySerifFontFamily
import com.example.ui.theme.LocalTextScale
import com.example.util.DateFormatter
import com.example.util.ShareAndClipboardHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryEditorScreen(
    diaryId: Long,
    viewModel: KalamoraViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val textScale = LocalTextScale.current

    var currentId by remember { mutableLongStateOf(diaryId) }
    var entryDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("Reflective") }
    var language by remember { mutableStateOf(preferences.defaultLanguage) }
    var isFavorite by remember { mutableStateOf(false) }
    var isLoaded by remember { mutableStateOf(diaryId == 0L) }
    var hasDirtyChanges by remember { mutableStateOf(false) }
    var saveStatus by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var contentError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(diaryId) {
        if (diaryId != 0L) {
            val existing = viewModel.getDiaryById(diaryId)
            if (existing != null) {
                currentId = existing.id
                entryDate = existing.entryDate
                title = existing.title
                content = existing.content
                mood = existing.mood
                language = existing.language
                isFavorite = existing.isFavorite
                saveStatus = "Saved privately"
            }
            isLoaded = true
        }
    }

    LaunchedEffect(title, content, mood, language, isFavorite, isLoaded) {
        if (!isLoaded || !hasDirtyChanges) return@LaunchedEffect
        if (title.isBlank() && content.isBlank()) return@LaunchedEffect
        delay(1500)
        val savedId = viewModel.saveDiaryEntry(
            id = currentId,
            title = title.ifBlank { "Diary • ${DateFormatter.formatShortDate(entryDate)}" },
            content = content,
            mood = mood,
            language = language,
            isFavorite = isFavorite
        )
        currentId = savedId
        hasDirtyChanges = false
        saveStatus = "Autosaved privately"
    }

    fun handleBack() {
        scope.launch {
            if (hasDirtyChanges && (title.isNotBlank() || content.isNotBlank())) {
                viewModel.saveDiaryEntry(
                    id = currentId,
                    title = title.ifBlank { "Diary • ${DateFormatter.formatShortDate(entryDate)}" },
                    content = content,
                    mood = mood,
                    language = language,
                    isFavorite = isFavorite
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
                            text = if (currentId == 0L) "Personal Diary" else "Edit Diary Entry",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (saveStatus.isNotBlank()) {
                            Text(
                                text = saveStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { handleBack() },
                        modifier = Modifier.testTag("diary_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            isFavorite = !isFavorite
                            hasDirtyChanges = true
                            if (currentId != 0L) {
                                viewModel.toggleDiaryFavorite(currentId, isFavorite)
                            }
                        },
                        modifier = Modifier.testTag("diary_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.action_favorite),
                            tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            if (content.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Write an entry first to copy.") }
                            } else {
                                ShareAndClipboardHelper.copyToClipboard(
                                    context,
                                    title.ifBlank { "Diary Entry" },
                                    "${title.ifBlank { "Diary Entry" }}\n${DateFormatter.formatFullDate(entryDate)}\n\n$content"
                                )
                                scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_copied)) }
                            }
                        },
                        modifier = Modifier.testTag("diary_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.action_copy)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (content.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Write an entry first to share.") }
                            } else {
                                ShareAndClipboardHelper.shareText(
                                    context,
                                    title.ifBlank { "Diary Reflection" },
                                    "${title.ifBlank { "Diary Reflection" }}\n${DateFormatter.formatFullDate(entryDate)}\n\n$content"
                                )
                            }
                        },
                        modifier = Modifier.testTag("diary_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.action_share)
                        )
                    }
                    if (currentId != 0L) {
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.testTag("diary_delete_button")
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
                // Automatic Date & Privacy Banner
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = DateFormatter.formatFullDate(entryDate),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Private on device",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Private • Local",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "MOOD",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                MoodSelectorRow(
                    selectedMood = mood,
                    onMoodSelected = {
                        mood = it
                        hasDirtyChanges = true
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "LANGUAGE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                LanguageSelectorRow(
                    selectedLanguage = language,
                    onLanguageSelected = {
                        language = it
                        hasDirtyChanges = true
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                        hasDirtyChanges = true
                    },
                    label = { Text("Entry Title / आज का शीर्षक") },
                    placeholder = { Text("What defined today?") },
                    singleLine = true,
                    isError = titleError != null,
                    supportingText = titleError?.let { { Text(it) } },
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = LiterarySerifFontFamily,
                        fontSize = (19f * textScale).sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("diary_title_input")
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
                                "Dear Diary…\nWrite freely. Your thoughts stay strictly on your device.",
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
                            .heightIn(min = 250.dp)
                            .padding(4.dp)
                            .testTag("diary_content_input")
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
                    MetadataPill(text = "$wordCount words")
                    MetadataPill(text = mood, accent = true)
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
                            val savedId = viewModel.saveDiaryEntry(
                                id = currentId,
                                title = trimmedTitle,
                                content = trimmedContent,
                                mood = mood,
                                language = language,
                                isFavorite = isFavorite
                            )
                            currentId = savedId
                            hasDirtyChanges = false
                            saveStatus = "Saved privately"
                            snackbarHostState.showSnackbar(context.getString(R.string.msg_saved))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("diary_save_button")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Diary Entry",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            message = stringResource(R.string.dialog_delete_diary_body),
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteDiaryEntry(currentId)
                onNavigateBack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}
