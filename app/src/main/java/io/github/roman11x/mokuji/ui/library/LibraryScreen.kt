package io.github.roman11x.mokuji.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import io.github.roman11x.mokuji.R
import io.github.roman11x.mokuji.data.EntryStatus
import io.github.roman11x.mokuji.data.UserLibraryEntry

enum class LibraryTab(
    val tabResId: Int
) {
    READING(R.string.library_reading_tab),
    PLANNING(R.string.library_planning_tab),
    COMPLETED(R.string.library_completed_tab),
    DROPPED(R.string.library_dropped_tab),
}

@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    libraryViewModel: LibraryViewModel = viewModel(factory = LibraryViewModel.Factory)
) {
    val uiState by libraryViewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(LibraryTab.READING) }
    Box(modifier = modifier.fillMaxSize()) {
        when (val state = uiState) {
            is LibraryUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is LibraryUiState.Error -> {
                Text(
                    text = stringResource(state.messageId),
                    modifier = Modifier.padding(16.dp)
                )
            }

            is LibraryUiState.Content -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // PrimaryTabRow tracks position by Int index, while Tab tracks selection by Boolean.
                    // Updating selectedTab triggers recomposition, so both stay in sync via one source of truth:
                    // - selectedTab.ordinal gives PrimaryTabRow the 0-based index to slide the indicator to.
                    // - selectedTab == tab tells each Tab whether to highlight itself.
                    PrimaryScrollableTabRow(
                        selectedTabIndex = selectedTab.ordinal,
                        edgePadding = 16.dp
                    ) {
                        LibraryTab.entries.forEach { tab ->
                            Tab(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                text = { Text(stringResource(tab.tabResId)) }
                            )
                        }
                    }
                    val currentList = when (selectedTab) {
                        LibraryTab.READING -> state.readingList
                        LibraryTab.PLANNING -> state.planningList
                        LibraryTab.COMPLETED -> state.completedList
                        LibraryTab.DROPPED -> state.droppedList
                    }
                    ContentGrid(
                        contentList = currentList,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Displays a grid of manga entries for the selected library tab.
 * Displays a centered empty state message if [contentList] is empty.
 *
 * @param contentList The list of [UserLibraryEntry] items to display.
 * @param modifier The modifier to be applied to the grid or empty state container.
 */
@Composable
fun ContentGrid(contentList: List<UserLibraryEntry>, modifier: Modifier = Modifier) {
    if (contentList.isEmpty()) {
        Box(modifier = modifier.fillMaxSize()) {
            Text(
                text = stringResource(R.string.nothing_to_show),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    } else {
        LazyVerticalGrid(
            modifier = modifier.fillMaxSize(),
            columns = GridCells.Adaptive(minSize = 128.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(contentList, key = { it.id }) { entry ->
                EntryCard(entry = entry)
            }
        }
    }
}

/**
 * Displays an individual manga entry card containing its cover image and reading metadata.
 *
 * @param entry The [UserLibraryEntry] containing manga media details and reading progress.
 * @param modifier The modifier to be applied to the card layout.
 */
@Composable
private fun EntryCard(entry: UserLibraryEntry, modifier: Modifier = Modifier) {
    val emptyBox =
        ColorPainter(MaterialTheme.colorScheme.secondaryContainer) //Material you secondary color
    val media = entry.media
    val entryStatus = entry.entryStatus
    val entryProgress = entry.progress
    val mediaChapters = media.chapters
    Column(modifier = modifier) {
        AsyncImage(
            model = media.coverUrl,
            contentDescription = null, //decorative, the entry title is displayed regardless
            contentScale = ContentScale.Crop,
            placeholder = emptyBox,
            error = emptyBox,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(230f / 325f) //AniList large cover ratio: 230 x 325 px
                .clip(RoundedCornerShape(8.dp))
        )
        Text(
            text = media.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, start = 2.dp, end = 2.dp)
        )
        if (entryProgress != null && mediaChapters != null) {
            if (entryStatus != EntryStatus.PLANNING && entryStatus != EntryStatus.COMPLETED) {
                UserProgressIndicator(
                    entryProgress = entryProgress,
                    mediaChapters = mediaChapters
                )
            }
        }
    }
}

/**
 * Displays the user's reading progress for a manga entry, including numerical chapter count and a progress bar.
 *
 * @param entryProgress The number of chapters read by the user.
 * @param mediaChapters The total number of chapters in the manga.
 * @param modifier The modifier to be applied to the progress layout.
 */
@Composable
private fun UserProgressIndicator(
    entryProgress: Int,
    mediaChapters: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val userProgress =
            if (mediaChapters > 0) entryProgress.toFloat() / mediaChapters.toFloat() else 0f
        ProgressText(
            entryProgress = entryProgress,
            mediaChapters = mediaChapters
        )

        LinearProgressIndicator(
            progress = { userProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

/**
 * Displays formatted numerical progress text (e.g., "12 / 45 ch").
 *
 * @param entryProgress The number of chapters read by the user.
 * @param mediaChapters The total number of chapters in the manga.
 */
@Composable
private fun ProgressText(
    entryProgress: Int, mediaChapters: Int,
) {
    Text(
        text = stringResource(
            R.string.numerical_progress,
            entryProgress, mediaChapters
        ),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 2.dp)
    )
}


