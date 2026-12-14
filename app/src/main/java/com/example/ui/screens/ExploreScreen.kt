package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.samples.BundledShayariCatalog
import com.example.data.samples.KalamoraConstants
import com.example.data.samples.SampleShayari
import com.example.ui.KalamoraViewModel
import com.example.ui.components.KalamoraEmptyState
import com.example.ui.components.KalamoraSurfaceCard
import com.example.ui.components.MetadataPill
import com.example.ui.theme.LiterarySerifFontFamily
import com.example.ui.theme.LocalTextScale
import com.example.util.ShareAndClipboardHelper
import kotlinx.coroutines.launch

@Composable
fun ExploreScreen(
    initialCategory: String?,
    viewModel: KalamoraViewModel,
    onWriteSimilar: (category: String, language: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val favoriteSampleIds by viewModel.favoriteSampleIds.collectAsStateWithLifecycle()
    val textScale = LocalTextScale.current

    var selectedCategory by remember { mutableStateOf(initialCategory?.takeIf { it.isNotBlank() } ?: "All") }
    var selectedLanguage by remember { mutableStateOf("All") }

    LaunchedEffect(initialCategory) {
        if (!initialCategory.isNullOrBlank()) {
            selectedCategory = initialCategory
        }
    }

    val categories = remember { listOf("All") + KalamoraConstants.BUILT_IN_CATEGORIES }
    val languages = remember { listOf("All", "Hindi", "English", "Hinglish") }

    val filteredSamples = remember(selectedCategory, selectedLanguage) {
        BundledShayariCatalog.samples.filter { sample ->
            val catMatch = selectedCategory == "All" || sample.category.equals(selectedCategory, ignoreCase = true)
            val langMatch = selectedLanguage == "All" || sample.language.equals(selectedLanguage, ignoreCase = true)
            catMatch && langMatch
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Featured Samples Offline Banner
            item {
                Box(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .height(172.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_explore_mushaira_1797257160197),
                        contentDescription = "Explore featured Shayari samples",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color(0xF0111114),
                                        0.68f to Color(0xBF111114),
                                        1.0f to Color(0x40111114)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0x38D9B45B),
                            border = BorderStroke(0.8.dp, Color(0x99D9B45B))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFF3DFA6),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.explore_badge),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF3DFA6)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = stringResource(R.string.explore_banner_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF4EFE6)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.explore_banner_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD6D0C5)
                            )
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("explore_cat_$category")
                        )
                    }
                }
            }

            // Language Filter Chips
            item {
                LazyRow(
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(languages) { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.testTag("explore_lang_$lang")
                        )
                    }
                }
            }

            if (filteredSamples.isEmpty()) {
                item {
                    KalamoraEmptyState(
                        title = "No samples match this filter",
                        body = "Try switching language or category, or compose your own original Shayari.",
                        actionLabel = "Reset Filters",
                        onActionClick = {
                            selectedCategory = "All"
                            selectedLanguage = "All"
                        },
                        showArtwork = false,
                        modifier = Modifier.widthIn(max = 720.dp)
                    )
                }
            } else {
                items(filteredSamples, key = { it.id }) { sample ->
                    val isFav = favoriteSampleIds.contains(sample.id)
                    SampleShayariCard(
                        sample = sample,
                        isFavorite = isFav,
                        textScale = textScale,
                        onToggleFavorite = {
                            viewModel.toggleSampleFavorite(sample.id, isFav)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (isFav) "Removed from Favorites" else "Saved to Favorites"
                                )
                            }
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
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SampleShayariCard(
    sample: SampleShayari,
    isFavorite: Boolean,
    textScale: Float,
    onToggleFavorite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onWriteSimilar: () -> Unit,
    modifier: Modifier = Modifier
) {
    KalamoraSurfaceCard(
        highlightBorder = isFavorite,
        modifier = modifier.testTag("sample_card_${sample.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetadataPill(text = sample.label, accent = true)
                    MetadataPill(text = sample.category)
                    MetadataPill(text = sample.language)
                }
            }
            Text(
                text = sample.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = LiterarySerifFontFamily,
                    fontSize = (18.5f * textScale).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sample.content,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = LiterarySerifFontFamily,
                    fontSize = (16f * textScale).sp,
                    lineHeight = (27f * textScale).sp
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onWriteSimilar) {
                    Icon(
                        imageVector = Icons.Outlined.Create,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.explore_inspire_action))
                }
                Row {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("sample_fav_${sample.id}")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.action_favorite),
                            tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = stringResource(R.string.action_copy))
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.action_share))
                    }
                }
            }
        }
    }
}
