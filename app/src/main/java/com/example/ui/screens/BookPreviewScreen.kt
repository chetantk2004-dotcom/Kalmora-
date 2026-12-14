package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.KalamoraViewModel
import com.example.ui.components.KalamoraSurfaceCard
import com.example.ui.components.MetadataPill
import com.example.ui.theme.LiterarySerifFontFamily
import com.example.ui.theme.LocalTextScale
import com.example.util.DateFormatter
import com.example.util.ExportManager
import com.example.util.ShareAndClipboardHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookPreviewScreen(
    bookId: Long,
    viewModel: KalamoraViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val bookFlow = remember(bookId) { viewModel.observeBookWithChapters(bookId) }
    val bookWithChapters by bookFlow.collectAsStateWithLifecycle(initialValue = null)
    val textScale = LocalTextScale.current

    val exportTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBookToTxt(context, uri, bookId) { success ->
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
        if (uri != null) {
            viewModel.exportBookToPdf(context, uri, bookId) { success ->
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (success) context.getString(R.string.msg_export_success)
                        else context.getString(R.string.msg_export_failed)
                    )
                }
            }
        }
    }

    BackHandler { onNavigateBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Preview", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("preview_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    val loaded = bookWithChapters
                    if (loaded != null) {
                        IconButton(
                            onClick = {
                                val base = ExportManager.sanitizeFileName(loaded.book.title, "kalamora_book")
                                exportTxtLauncher.launch("$base.txt")
                            },
                            modifier = Modifier.testTag("preview_export_txt")
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = stringResource(R.string.action_export_txt))
                        }
                        IconButton(
                            onClick = {
                                val base = ExportManager.sanitizeFileName(loaded.book.title, "kalamora_book")
                                exportPdfLauncher.launch("$base.pdf")
                            },
                            modifier = Modifier.testTag("preview_export_pdf")
                        ) {
                            Icon(Icons.Outlined.PictureAsPdf, contentDescription = stringResource(R.string.action_export_pdf))
                        }
                        IconButton(
                            onClick = {
                                ShareAndClipboardHelper.shareText(
                                    context,
                                    loaded.book.title,
                                    ExportManager.formatBookAsTxt(loaded, preferences.penName)
                                )
                            },
                            modifier = Modifier.testTag("preview_share")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.action_share))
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
        val loaded = bookWithChapters
        if (loaded == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading manuscript…", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            val chapters = loaded.sortedChapters
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Literary Title Page
                item {
                    KalamoraSurfaceCard(
                        highlightBorder = true,
                        contentPadding = PaddingValues(28.dp),
                        modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MetadataPill(text = "${loaded.book.genre} • ${loaded.book.language}", accent = true)
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = loaded.book.title.ifBlank { "Untitled Book" },
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = (28f * textScale).sp,
                                    lineHeight = (36f * textScale).sp
                                ),
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "By ${preferences.penName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(2.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            if (loaded.book.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = loaded.book.description,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontStyle = FontStyle.Italic,
                                        fontSize = (15f * textScale).sp,
                                        lineHeight = (24f * textScale).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "${chapters.size} Chapters • ${loaded.totalWordCount} Words • ${DateFormatter.formatShortDate(loaded.book.createdAt)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Chapters Content
                if (chapters.isEmpty()) {
                    item {
                        Text(
                            text = "No chapters written yet. Add chapters in Book Studio to preview your complete manuscript.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 600.dp).padding(vertical = 24.dp)
                        )
                    }
                } else {
                    items(chapters, key = { it.id }) { chapter ->
                        Column(
                            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "CHAPTER ${chapter.chapterNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = chapter.title.ifBlank { "Untitled Chapter" },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = LiterarySerifFontFamily,
                                    fontSize = (22f * textScale).sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = chapter.content.ifBlank { "(Empty chapter)" },
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = LiterarySerifFontFamily,
                                    fontSize = (16.5f * textScale).sp,
                                    lineHeight = (29f * textScale).sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = "${chapter.wordCount} words",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 20.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.width(80.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "KALAMORA – कलम की दुनिया",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
