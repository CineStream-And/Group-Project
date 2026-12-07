package com.example.startercode.data.remote

import com.example.startercode.data.model.CreditsResponse
import com.example.startercode.data.model.MovieDetails
import com.example.startercode.data.model.MovieResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit contract for The Movie Database (TMDB) REST API v3.
 *
 * Teammates can extend this interface for `/3/search/movie`, `/3/movie/{movie_id}`,
 * `/3/movie/{movie_id}/credits`, and `/3/movie/top_rated`.
 */
interface TmdbApiService {
    @GET("trending/movie/week")
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String,
        @Query("page") page: Int = 1,
    ): MovieResponse

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("page") page: Int = 1
    ): MovieResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
    ): MovieDetails

    @GET("movie/{movie_id}/credits")
    suspend fun getMovieCredits(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
    ): CreditsResponse

    object SearchQueryValidator {
        fun normalizeQuery(rawQuery: String?): String? {
            val trimmed = rawQuery?.trim().orEmpty()
            return trimmed.takeIf { it.isNotEmpty() }
        }

        fun isValidQuery(rawQuery: String?): Boolean = normalizeQuery(rawQuery) != null
    }

}
