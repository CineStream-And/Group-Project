package com.example.startercode.data.model

import com.google.gson.annotations.SerializedName
import java.util.Locale

/**
 * Represents a movie genre.
 */
data class Genre(
    val id: Int = 0,
    val name: String = "",
)

/**
 * Detailed information for a single movie returned by TMDB `/3/movie/{movie_id}`.
 */
data class MovieDetails(
    val id: Int,
    val title: String,
    val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Double = 0.0,
    val genres: List<Genre> = emptyList(),
    val tagline: String? = null,
    val runtime: Int? = null,
) {
    fun posterUrl(size: String = Movie.DEFAULT_POSTER_SIZE): String? {
        val path = posterPath?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val normalizedPath = if (path.startsWith("/")) path else "/$path"
        return "${Movie.IMAGE_BASE_URL}$size$normalizedPath"
    }

    fun backdropUrl(size: String = "w780"): String? {
        val path = backdropPath?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val normalizedPath = if (path.startsWith("/")) path else "/$path"
        return "${Movie.IMAGE_BASE_URL}$size$normalizedPath"
    }

    fun releaseYear(): String {
        val trimmed = releaseDate?.trim().orEmpty()
        return if (trimmed.length >= 4) trimmed.substring(0, 4) else "TBA"
    }

    fun formattedRating(): String {
        return if (voteAverage > 0.0) {
            String.format(Locale.US, "%.1f / 10", voteAverage)
        } else {
            "N/A"
        }
    }

    fun formattedGenres(): String {
        return if (genres.isNotEmpty()) {
            genres.joinToString(", ") { it.name }
        } else {
            "N/A"
        }
    }
}

/**
 * Represents an individual cast member returned by TMDB `/3/movie/{movie_id}/credits`.
 */
data class CastMember(
    val id: Int,
    val name: String,
    val character: String? = null,
    @SerializedName("profile_path") val profilePath: String? = null,
    val order: Int = 0,
) {
    fun profileUrl(size: String = "w185"): String? {
        val path = profilePath?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val normalizedPath = if (path.startsWith("/")) path else "/$path"
        return "${Movie.IMAGE_BASE_URL}$size$normalizedPath"
    }
}

/**
 * Credits response returned by TMDB `/3/movie/{movie_id}/credits`.
 */
data class CreditsResponse(
    val id: Int = 0,
    val cast: List<CastMember> = emptyList(),
)
