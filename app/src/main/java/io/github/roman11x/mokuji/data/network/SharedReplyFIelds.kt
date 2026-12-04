package io.github.roman11x.mokuji.data.network

import kotlinx.serialization.Serializable

// contains shared reply fields for reply classes to reuse

@Serializable
data class AniListError(
    val message: String
)

@Serializable
data class Title(
    val userPreferred: String?,
    val romaji: String?,
    val english: String?,
    val native: String?
)

fun Title?.toDisplayTitle(): String? =
    this?.userPreferred
        ?: this?.romaji
        ?: this?.english
        ?: this?.native

@Serializable
data class CoverImage(
    val large: String?
)

