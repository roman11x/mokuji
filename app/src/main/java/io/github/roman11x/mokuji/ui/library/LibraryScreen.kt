package io.github.roman11x.mokuji.ui.library

import androidx.annotation.StringRes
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
import androidx.compose.material3.Badge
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
import androidx.compose.ui.res.pluralStringResource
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
import io.github.roman11x.mokuji.data.MediaStatus
import io.github.roman11x.mokuji.data.UserLibraryEntry

/**
 * Represents the sub-tabs displayed on the Library screen for filtering manga entries by reading status.
 *
 * @property tabResId String resource ID for the tab label.
 */
enum class LibraryTab(
    val tabResId: Int
) {
    READING(R.string.library_reading_tab),
    PLANNING(R.string.library_planning_tab),
    COMPLETED(R.string.library_completed_tab),
    DROPPED(R.string.library_dropped_tab),
}

/**
 * Displays the Library screen for viewing and filtering the user's manga collection by reading status.
 * Handles state transitions for [LibraryUiState.Loading], [LibraryUiState.Error], and [LibraryUiState.Content].
 *
 * @param modifier The modifier to be applied to the root screen layout.
 * @param libraryViewModel The [LibraryViewModel] managing state and data loading for this screen.
 */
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
                    // PrimaryScrollableTabRow tracks position by Int index, while Tab tracks selection by Boolean.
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
private fun ContentGrid(contentList: List<UserLibraryEntry>, modifier: Modifier = Modifier) {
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
    val media = entry.media
    val entryStatus = entry.entryStatus
    val entryProgress = entry.progress
    val mediaChapters = media.chapters
    val mediaStatus = media.mediaStatus
    Column(modifier = modifier) {
        EntryCover(
            mediaUrl = media.coverUrl,
            entryStatus = entryStatus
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
        EntryProgress(
            entryProgress = entryProgress,
            mediaChapters = mediaChapters,
            entryStatus = entryStatus,
            mediaStatus = mediaStatus
        )
    }
}

/**
 * Displays the manga cover image with an optional overlay badge (e.g., "Rereading" for [EntryStatus.REPEATING]).
 *
 * @param mediaUrl The URL string of the cover image, or null if unrecorded.
 * @param entryStatus The reading status of the entry used to determine if a status badge overlay should be displayed.
 * @param modifier The modifier to be applied to the cover container layout.
 */
@Composable
private fun EntryCover(
    mediaUrl: String?,
    entryStatus: EntryStatus,
    modifier: Modifier = Modifier
) {
    val emptyBox =
        ColorPainter(MaterialTheme.colorScheme.secondaryContainer) //Material you secondary color

    Box(modifier = modifier) {
        AsyncImage(
            model = mediaUrl,
            contentDescription = null, //decorative, the entry title is displayed regardless
            contentScale = ContentScale.Crop,
            placeholder = emptyBox,
            error = emptyBox,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(230f / 325f) //AniList large cover ratio: 230 x 325 px
                .clip(RoundedCornerShape(8.dp))
        )
        if (entryStatus == EntryStatus.REPEATING) {
            Badge(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.rereading_badge),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

    }
}

/**
 * Selects and renders the appropriate progress component based on chapter availability and reading status.
 *
 * @param entryProgress The number of chapters read by the user, or null if unrecorded.
 * @param mediaChapters The total number of chapters in the manga, or null if ongoing/unknown.
 * @param entryStatus The reading status of the entry (e.g., CURRENT, COMPLETED, PLANNING).
 * @param mediaStatus The release status of the manga (e.g., RELEASING, HIATUS, CANCELLED).
 * @param modifier The modifier to be applied to the progress layout.
 */
@Composable
private fun EntryProgress(
    entryProgress: Int?,
    mediaChapters: Int?,
    entryStatus: EntryStatus,
    mediaStatus: MediaStatus?,
    modifier: Modifier = Modifier
) {
    if (entryProgress == null) return

    when {
        mediaChapters != null -> {
            if (entryStatus != EntryStatus.PLANNING && entryStatus != EntryStatus.COMPLETED) {
                UserProgressIndicator(
                    entryProgress = entryProgress,
                    mediaChapters = mediaChapters,
                    modifier = modifier
                )
            } else {
                FiniteProgressText(
                    entryProgress = entryProgress,
                    mediaChapters = mediaChapters,
                    modifier = modifier
                )
            }
        }

        else -> {
            NonFiniteProgressText(
                entryProgress = entryProgress,
                mediaStatus = mediaStatus,
                modifier = modifier
            )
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
        FiniteProgressText(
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
 * @param modifier The modifier to be applied to the text layout.
 */
@Composable
private fun FiniteProgressText(
    entryProgress: Int,
    mediaChapters: Int,
    modifier: Modifier = Modifier
) {
    ProgressText(
        text = stringResource(
            R.string.numerical_progress,
            entryProgress, mediaChapters
        ),
        modifier = modifier
    )
}

/**
 * Displays reading progress text for manga with ongoing or unknown chapter counts based on [mediaStatus]
 * (e.g., "12 / ongoing", "12 / on hiatus", or "12 chapters read").
 *
 * @param entryProgress The number of chapters read by the user.
 * @param mediaStatus The release status of the manga (e.g., RELEASING, HIATUS, CANCELLED).
 * @param modifier The modifier to be applied to the text layout.
 */
@Composable
private fun NonFiniteProgressText(
    entryProgress: Int,
    mediaStatus: MediaStatus?,
    modifier: Modifier = Modifier
) {
    @Composable
    fun format(@StringRes id: Int) = stringResource(id, entryProgress)

    val textString = when (mediaStatus) {

        MediaStatus.RELEASING -> format(R.string.ongoing_progress)

        MediaStatus.HIATUS -> format(R.string.hiatus_progress)

        MediaStatus.CANCELLED -> format(R.string.cancelled_progress)

        null, MediaStatus.FINISHED, MediaStatus.NOT_YET_RELEASED -> {
            pluralStringResource(
                R.plurals.chapters_read_progress,
                count = entryProgress,
                entryProgress
            )
        }
    }
    ProgressText(
        text = textString,
        modifier = modifier
    )
}

/**
 * Renders styled reading progress text centered across the card width.
 *
 * @param text The pre-formatted progress text string to display.
 * @param modifier The modifier to be applied to the text layout.
 */
@Composable
private fun ProgressText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp)
    )
}


