package io.github.roman11x.mokuji.data

import io.github.roman11x.mokuji.data.auth.AuthRepository
import io.github.roman11x.mokuji.data.network.AniListApi
import io.github.roman11x.mokuji.data.network.AniListException
import io.github.roman11x.mokuji.data.network.toUserLibraryEntry
import kotlinx.coroutines.flow.first

/**
 * The library repository the app uses to fetch the user's library.
 */
class DefaultLibraryRepository(
    private val api: AniListApi,
    private val authRepository: AuthRepository
) : LibraryRepository {

    override suspend fun getLibrary(userId: Int): List<UserLibraryEntry> {
        val token =
            authRepository.tokenStream.first() ?: throw InvalidTokenException("No Token is Saved")
        return api.fetchLibrary(userId, token).data
            ?.mediaListCollection
            ?.lists
            // turn the list of the group of lists into a single list of all the entries
            ?.flatMap { it?.entries.orEmpty() }
            ?.mapNotNull { it?.toUserLibraryEntry() }
            ?.distinctBy { it.id } // remove duplicate entries that appear in multiple group lists
            ?: throw AniListException("No Library Found")
    }

}