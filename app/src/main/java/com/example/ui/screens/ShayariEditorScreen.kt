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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import com.example.ui.components.CategorySelectorRow
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.MetadataPill
import com.example.ui.theme.LiterarySerifFontFamily
import com.example.ui.theme.LocalTextScale
import com.example.util.ShareAndClipboardHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShayariEditorScreen(
    shayariId: Long,
    initialCategory: String?,
    initialLanguage: String?,
    viewModel: KalamoraViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val categories by viewModel.allCategoryNames.collectAsStateWithLifecycle()
    val textScale = LocalTextScale.current

    var currentId by remember { mutableLongStateOf(shayariId) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(initialLanguage?.takeIf { it.isNotBlank() } ?: preferences.defaultLanguage) }
    var category by remember { mutableStateOf(initialCategory?.takeIf { it.isNotBlank() } ?: "Love") }
    var isFavorite by remember { mutableStateOf(false) }
    var isDraft by remember { mutableStateOf(shayariId == 0L) }
    var isLoaded by remember { mutableStateOf(shayariId == 0L) }
    var hasDirtyChanges by remember { mutableStateOf(false) }
    var saveStatusText by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var contentError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(shayariId) {
        if (shayariId != 0L) {
            val existing = viewModel.getShayariById(shayariId)
            if (existing != null) {
                currentId = existing.id
                title = existing.title
                content = existing.content
                language = existing.language
                category = existing.category
                isFavorite = existing.isFavorite
                isDraft = existing.isDraft
                saveStatusText = if (existing.isDraft) "Draft" else "Saved"
            }
            isLoaded = true
        }
    }

    // Debounced draft autosave to prevent accidental data loss
    LaunchedEffect(title, content, language, category, isFavorite, isLoaded) {
        if (!isLoaded || !hasDirtyChanges) return@LaunchedEffect
        if (title.isBlank() && content.isBlank()) return@LaunchedEffect
        delay(1400)
        val savedId = viewModel.saveShayari(
            id = currentId,
            title = title.ifBlank { "Untitled Draft" },
            content = content,
            language = language,
            category = category,
            isFavorite = isFavorite,
            isDraft = isDraft
        )
        currentId = savedId
        hasDirtyChanges = false
        saveStatusText = if (isDraft) "Draft autosaved" else "Changes saved"
    }

    fun handleBackWithAutosave() {
        scope.launch {
            if (hasDirtyChanges && (title.isNotBlank() || content.isNotBlank())) {
                viewModel.saveShayari(
                    id = currentId,
                    title = title.ifBlank { "Untitled Draft" },
                    content = content,
                    language = language,
                    category = category,
                    isFavorite = isFavorite,
                    isDraft = isDraft
                )
            }
            onNavigateBack()
        }
    }

    BackHandler { handleBackWithAutosave() }

    val wordCount = remember(content) { KalamoraConstants.countWords(content) }
    val lineCount = remember(content) {
        if (content.isBlank()) 0 else content.lines().count { it.isNotBlank() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (currentId == 0L) "Shayari Writer" else "Edit Shayari",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (saveStatusText.isNotBlank()) {
                            Text(
                                text = saveStatusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { handleBackWithAutosave() },
                        modifier = Modifier.testTag("shayari_back_button")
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
                                viewModel.toggleShayariFavorite(currentId, isFavorite)
                            }
                        },
                        modifier = Modifier.testTag("shayari_favorite_button")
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
                                scope.launch { snackbarHostState.showSnackbar("Write some verses first to copy.") }
                            } else {
                                ShareAndClipboardHelper.copyToClipboard(
                                    context,
                                    title.ifBlank { "Shayari" },
                                    ShareAndClipboardHelper.formatShayariForShare(title, content, category)
                                )
                                scope.launch { snackbarHostState.showSnackbar(context.getString(R.string.msg_copied)) }
                            }
                        },
                        modifier = Modifier.testTag("shayari_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.action_copy)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (content.isBlank()) {
                                scope.launch { snackbarHostState.showSnackbar("Write some verses first to share.") }
                            } else {
                                ShareAndClipboardHelper.shareText(
                                    context,
                                    title.ifBlank { "Kalamora Shayari" },
                                    ShareAndClipboardHelper.formatShayariForShare(title, content, category)
                                )
                            }
                        },
                        modifier = Modifier.testTag("shayari_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.action_share)
                        )
                    }
                    if (currentId != 0L) {
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.testTag("shayari_delete_button")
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

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "CATEGORY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                CategorySelectorRow(
                    categories = categories,
                    selectedCategory = category,
                    onCategorySelected = {
                        category = it
                        hasDirtyChanges = true
                    },
                    onAddCustomCategory = { newCat ->
                        viewModel.addCustomCategory(newCat)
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
                    label = { Text("Title / शीर्षक") },
                    placeholder = { Text("Give your Shayari or poem a title…") },
                    singleLine = true,
                    isError = titleError != null,
                    supportingText = titleError?.let { { Text(it) } },
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = LiterarySerifFontFamily,
                        fontSize = (19f * textScale).sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shayari_title_input")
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
                    Column(modifier = Modifier.padding(4.dp)) {
                        OutlinedTextField(
                            value = content,
                            onValueChange = {
                                content = it
                                contentError = null
                                hasDirtyChanges = true
                            },
                            placeholder = {
                                Text(
                                    "लिखिए अपने दिल की बात…\nCompose in Hindi, English, Hinglish, or any script.",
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
                                .heightIn(min = 240.dp)
                                .testTag("shayari_content_input")
                        )
                    }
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetadataPill(text = "$wordCount words")
                    MetadataPill(text = "$lineCount lines")
                    MetadataPill(text = "${content.length} chars")
                    Spacer(modifier = Modifier.weight(1f))
                    if (isDraft && currentId != 0L) {
                        MetadataPill(text = "Draft", accent = true)
                    }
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
                            val savedId = viewModel.saveShayari(
                                id = currentId,
                                title = trimmedTitle,
                                content = trimmedContent,
                                language = language,
                                category = category,
                                isFavorite = isFavorite,
                                isDraft = false
                            )
                            currentId = savedId
                            isDraft = false
                            hasDirtyChanges = false
                            saveStatusText = "Saved"
                            snackbarHostState.showSnackbar(context.getString(R.string.msg_saved))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("shayari_save_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Shayari",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            message = stringResource(R.string.dialog_delete_shayari_body),
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteShayari(currentId)
                onNavigateBack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}
