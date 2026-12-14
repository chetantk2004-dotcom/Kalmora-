package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.repository.RecentWritingItem
import com.example.data.samples.KalamoraConstants
import com.example.ui.KalamoraViewModel
import com.example.ui.components.KalamoraEmptyState
import com.example.ui.components.KalamoraSurfaceCard
import com.example.ui.components.MetadataPill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.DevanagariSerifFontFamily
import com.example.ui.theme.LiterarySerifFontFamily
import com.example.ui.theme.LocalTextScale
import com.example.util.DateFormatter
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: KalamoraViewModel,
    onCreateShayari: (category: String?) -> Unit,
    onCreateDiary: () -> Unit,
    onCreateBook: () -> Unit,
    onOpenShayari: (Long) -> Unit,
    onOpenDiary: (Long) -> Unit,
    onOpenBook: (Long) -> Unit,
    onExploreCategory: (String) -> Unit,
    onOpenMyWriting: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val stats by viewModel.writingStats.collectAsStateWithLifecycle()
    val recentItems by viewModel.recentItems.collectAsStateWithLifecycle()
    val textScale = LocalTextScale.current

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            in 17..20 -> "Good Evening"
            else -> "Peaceful Night"
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Editorial Hero Banner
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .height(216.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_quill_1797257159617),
                    contentDescription = "Kalamora literary desk banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0xF20D0D0F),
                                    0.58f to Color(0xCC0D0D0F),
                                    1.0f to Color(0x4D0D0D0F)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0x38D9B45B),
                            border = BorderStroke(0.8.dp, Color(0x80D9B45B))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFF3DFA6),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "$greeting, ${preferences.penName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF3DFA6)
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "KALAMORA",
                            style = MaterialTheme.typography.displaySmall.copy(
                                letterSpacing = 2.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFFF4EFE6)
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle_hindi),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = DevanagariSerifFontFamily,
                                fontSize = 18.sp
                            ),
                            color = Color(0xFFD9B45B)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD6D0C5)
                        )
                    }
                }
            }
        }

        // Start Writing Quick Action Trio
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(title = stringResource(R.string.home_create_studio))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CreateActionCard(
                        title = stringResource(R.string.home_create_shayari),
                        subtitle = stringResource(R.string.home_create_shayari_sub),
                        icon = Icons.Filled.Create,
                        accent = true,
                        onClick = { onCreateShayari(null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_create_shayari_btn")
                    )
                    CreateActionCard(
                        title = stringResource(R.string.home_create_diary),
                        subtitle = stringResource(R.string.home_create_diary_sub),
                        icon = Icons.Outlined.Lock,
                        accent = false,
                        onClick = onCreateDiary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_create_diary_btn")
                    )
                    CreateActionCard(
                        title = stringResource(R.string.home_write_book),
                        subtitle = stringResource(R.string.home_write_book_sub),
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        accent = false,
                        onClick = onCreateBook,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_write_book_btn")
                    )
                }
            }
        }

        // Writing Statistics
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(title = stringResource(R.string.home_writing_stats))
                KalamoraSurfaceCard(
                    highlightBorder = true,
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatTile(
                                value = stats.totalWords.toString(),
                                label = "Words Written",
                                highlight = true,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = stats.totalWorks.toString(),
                                label = "Total Works",
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                value = stats.favoritesCount.toString(),
                                label = "Favorites",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetadataPill(text = "${stats.shayariCount} Shayari")
                            MetadataPill(text = "${stats.diaryCount} Diary")
                            MetadataPill(text = "${stats.bookCount} Books")
                        }
                    }
                }
            }
        }

        // Featured Built-in Shayari Categories
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = stringResource(R.string.home_featured_categories),
                    subtitle = "Tap any theme to explore curated verses",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(KalamoraConstants.BUILT_IN_CATEGORIES) { category ->
                        val hindiLabel = KalamoraConstants.CATEGORY_HINDI_SUBTITLES[category].orEmpty()
                        Surface(
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onExploreCategory(category) }
                                .testTag("home_category_$category"),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (hindiLabel.isNotBlank()) {
                                    Text(
                                        text = hindiLabel,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = DevanagariSerifFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recently Written Content
        item {
            SectionHeader(
                title = stringResource(R.string.home_recent_writing),
                actionLabel = if (recentItems.isNotEmpty()) stringResource(R.string.home_see_all) else null,
                onActionClick = onOpenMyWriting,
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 20.dp)
            )
        }

        if (recentItems.isEmpty()) {
            item {
                KalamoraEmptyState(
                    title = stringResource(R.string.home_empty_recent_title),
                    body = stringResource(R.string.home_empty_recent_body),
                    actionLabel = stringResource(R.string.home_create_shayari),
                    onActionClick = { onCreateShayari(null) },
                    modifier = Modifier.widthIn(max = 760.dp)
                )
            }
        } else {
            items(recentItems, key = { "${it::class.simpleName}_${it.id}" }) { item ->
                RecentItemCard(
                    item = item,
                    textScale = textScale,
                    onClick = {
                        when (item) {
                            is RecentWritingItem.ShayariItem -> onOpenShayari(item.id)
                            is RecentWritingItem.DiaryItem -> onOpenDiary(item.id)
                            is RecentWritingItem.BookItem -> onOpenBook(item.id)
                        }
                    },
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun CreateActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(126.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (accent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (accent) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (accent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (accent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (accent) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RecentItemCard(
    item: RecentWritingItem,
    textScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (item) {
        is RecentWritingItem.ShayariItem -> Icons.Outlined.EditNote
        is RecentWritingItem.DiaryItem -> Icons.Outlined.Lock
        is RecentWritingItem.BookItem -> Icons.Outlined.Book
    }
    KalamoraSurfaceCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    MetadataPill(text = item.tag, accent = true)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.isFavorite) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Favorite",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = DateFormatter.formatShortDate(item.updatedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = LiterarySerifFontFamily,
                    fontSize = (18f * textScale).sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.preview.isNotBlank()) {
                Text(
                    text = item.preview,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = LiterarySerifFontFamily,
                        fontSize = (14.5f * textScale).sp,
                        lineHeight = (22f * textScale).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
