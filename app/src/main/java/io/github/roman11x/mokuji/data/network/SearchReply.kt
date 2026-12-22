package io.github.roman11x.mokuji.data.network

import io.github.roman11x.mokuji.data.Manga
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * This file serializes the JSON reply from the Anilist API
 */
@Serializable
data class MangaReply(
    val data: SearchData?,
    val errors: List<AniListError> = emptyList() //on a successful request, the errors key is missing
)


@Serializable
data class SearchData(
    @SerialName("Page") val page: SearchPage?
)


@Serializable
data class SearchPage(
    val media: List<SearchMedia?>?
)

@Serializable
data class SearchMedia(
    val id: Int,
    val title: Title?,
    val format: String?,
    val startDate: StartDate?,
    val coverImage: CoverImage?
)


@Serializable
data class StartDate(
    val year: Int?
)


// converts the search media to a Manga object
fun SearchMedia.toManga(): Manga? {
    val displayTitle =
        title.toDisplayTitle() ?: return null // no title in any language, drop this manga

    return Manga(
        id = id,
        title = displayTitle,
        coverUrl = coverImage?.large,
        format = format,
        year = startDate?.year
    )
}