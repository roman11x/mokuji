package io.github.roman11x.mokuji.ui.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.roman11x.mokuji.R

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
                Column(modifier = modifier.fillMaxSize()) {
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
                    when (selectedTab) {
                        LibraryTab.READING -> Text("Reading List Size: ${state.readingList.size}")
                        LibraryTab.PLANNING -> Text("Planning List Size: ${state.planningList.size}")
                        LibraryTab.COMPLETED -> Text("Completed List Size: ${state.completedList.size}")
                        LibraryTab.DROPPED -> Text("Dropped List Size: ${state.droppedList.size}")
                    }

                }
            }
        }
    }
}