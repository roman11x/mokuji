package io.github.roman11x.mokuji.data.network

import io.github.roman11x.mokuji.data.EntryMedia
import io.github.roman11x.mokuji.data.UserLibraryEntry
import io.github.roman11x.mokuji.data.toEntryStatus
import io.github.roman11x.mokuji.data.toMediaStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * This class serializes the reply for the library query.
 * We ask for the user's MediaListCollection via their id.
 */
@Serializable
data class LibraryReply(
    val data: LibraryData?,
    val errors: List<AniListError> = emptyList() // on a successful request, the errors key is missing
)

@Serializable
data class LibraryData(
    @SerialName("MediaListCollection") val mediaListCollection: LibraryCollection?
)

@Serializable
data class LibraryCollection(
    val hasNextChunk: Boolean?,
    val lists: List<LibraryGroup?>? // grouped media list entries
)

@Serializable
data class LibraryGroup(
    val entries: List<LibraryEntry?>? // this group's entries
)

@Serializable
data class LibraryEntry(
    val id: Int,
    val status: String?, // the user's reading status. E.G COMPLETED, DROPPED
    val progress: Int?, // the reader's progress in chapters
    val repeat: Int?,  // the amount of times the user has reread
    val media: LibraryMedia?
)

@Serializable
data class LibraryMedia(
    val title: Title?,
    val coverImage: CoverImage?,
    val chapters: Int?, // amount of chapters in the manga
    val status: String? // the status of the manga. E.G FINISHED, RELEASING
)

/**
 * convert the reply's library entry into a user facing library entry
 * If the media, entryStatus or title are null it returns null
 * We want to discard such entries because null media cannot be displayed
 * if the title is null, there's nothing else we can fall back on if there's no image
 * and if there's no entry status we can't put it on any of the tabs
 */
fun LibraryEntry.toUserLibraryEntry(): UserLibraryEntry? {
    val displayTitle = media?.title.toDisplayTitle() ?: return null
    val entryStatus = toEntryStatus(status) ?: return null

    val entryMedia = EntryMedia(
        title = displayTitle,
        coverUrl = media?.coverImage?.large,
        chapters = media?.chapters,
        mediaStatus = toMediaStatus(media?.status)
    )
    return UserLibraryEntry(
        id = id,
        entryStatus = entryStatus,
        progress = progress,
        repeat = repeat,
        media = entryMedia
    )
}
