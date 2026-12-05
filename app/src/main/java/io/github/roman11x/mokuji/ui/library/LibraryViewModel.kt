package io.github.roman11x.mokuji.ui.library

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.roman11x.mokuji.MokujiApplication
import io.github.roman11x.mokuji.R
import io.github.roman11x.mokuji.data.EntryStatus
import io.github.roman11x.mokuji.data.InvalidTokenException
import io.github.roman11x.mokuji.data.LibraryRepository
import io.github.roman11x.mokuji.data.UserLibraryEntry
import io.github.roman11x.mokuji.data.auth.AuthRepository
import io.github.roman11x.mokuji.data.network.AniListException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException


private const val TAG = "Mokuji"

/**
 * ViewModel responsible for managing the state and business logic of the Library feature.
 *
 * @param authRepository Repository for observing authentication credentials and user ID.
 * @param libraryRepository Repository for fetching the user's manga library entries from AniList.
 * @param log Logging lambda used for recording errors (defaults to [Log.e], injectable for unit testing).
 */
class LibraryViewModel(
    private val authRepository: AuthRepository,
    private val libraryRepository: LibraryRepository,
    private val log: (String?, Exception) -> Unit = { msg, ex -> Log.e(TAG, msg, ex) }
) : ViewModel() {
    private val _uiState = MutableStateFlow<LibraryUiState>(LibraryUiState.Loading)

    /**
     * The current UI state of the Library screen exposed as a read-only [StateFlow].
     */
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            loadLibrary()
        }
    }

    /**
     * Fetches the user's ID from storage and loads their library entries from AniList.
     * Categorizes the returned entries into their respective reading lists.
     * Updates [_uiState] to [LibraryUiState.Content] on success or [LibraryUiState.Error] on failure.
     */
    private suspend fun loadLibrary() {
        try {
            val id = authRepository.idStream.filterNotNull().first()
            val userEntries = libraryRepository.getLibrary(id)
            val readingList = mutableListOf<UserLibraryEntry>()
            val completedList = mutableListOf<UserLibraryEntry>()
            val droppedList = mutableListOf<UserLibraryEntry>()
            val planningList = mutableListOf<UserLibraryEntry>()
            userEntries.forEach { entry ->
                when (entry.entryStatus) {
                    EntryStatus.CURRENT -> readingList.add(entry)
                    EntryStatus.COMPLETED -> completedList.add(entry)
                    EntryStatus.REPEATING -> readingList.add(entry)
                    EntryStatus.DROPPED -> droppedList.add(entry)
                    EntryStatus.PLANNING -> planningList.add(entry)
                    EntryStatus.PAUSED -> {}
                }
            }
            _uiState.value = LibraryUiState.Content(
                readingList = readingList,
                completedList = completedList,
                droppedList = droppedList,
                planningList = planningList
            )

        } catch (e: IOException) {
            _uiState.value = LibraryUiState.Error(R.string.library_error)
        } catch (e: AniListException) {
            _uiState.value = LibraryUiState.Error(R.string.anilist_error)
        } catch (e: InvalidTokenException) {
            log("No token is saved", e) //If there's no token, the tabs screen shouldn't appear
        }
    }

    companion object {
        /**
         * Factory recipe used by [ViewModelProvider] to instantiate [LibraryViewModel] with dependencies from [MokujiApplication].
         */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as MokujiApplication
                LibraryViewModel(
                    authRepository = application.container.authRepository,
                    libraryRepository = application.container.libraryRepository
                )
            }
        }
    }
}