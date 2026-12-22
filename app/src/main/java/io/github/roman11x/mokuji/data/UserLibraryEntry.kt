package io.github.roman11x.mokuji.data

// represents a single library entry of the user's MediaList
data class UserLibraryEntry(
    val id: Int,
    val entryStatus: EntryStatus,
    val progress: Int?,
    val repeat: Int?,
    val media: EntryMedia

)

// represents the Media belonging to the library entry
data class EntryMedia(
    val title: String,
    val coverUrl: String?,
    val chapters: Int?,
    val mediaStatus: MediaStatus?
)

// the user's reading status. E.G COMPLETED, DROPPED
enum class EntryStatus {
    CURRENT,
    COMPLETED,
    REPEATING,
    PAUSED,
    DROPPED,
    PLANNING
}

fun toEntryStatus(replyEntryStatus: String?): EntryStatus? =
    EntryStatus.entries.firstOrNull() { it.name == replyEntryStatus }


// the status of the manga. E.G FINISHED, RELEASING
enum class MediaStatus {
    FINISHED,
    RELEASING,
    HIATUS,
    CANCELLED,
    NOT_YET_RELEASED
}

fun toMediaStatus(replyMediaStatus: String?): MediaStatus? =
    MediaStatus.entries.firstOrNull { it.name == replyMediaStatus }