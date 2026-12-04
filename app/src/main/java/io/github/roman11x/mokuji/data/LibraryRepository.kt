package io.github.roman11x.mokuji.data

/**
 * Contract for library repositories
 */
interface LibraryRepository {
    suspend fun getLibrary(userId: Int): List<UserLibraryEntry>
}