package com.example.startercode

import com.example.startercode.data.model.MovieResponse
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchQueryAndParsingTest {

    private val gson = Gson()

    @Test
    fun normalizeQuery_returnsNullForNullEmptyOrBlank() {
        assertNull(SearchQueryValidator.normalizeQuery(null))
        assertNull(SearchQueryValidator.normalizeQuery(""))
        assertNull(SearchQueryValidator.normalizeQuery("   \n\t  "))
        assertFalse(SearchQueryValidator.isValidQuery(null))
        assertFalse(SearchQueryValidator.isValidQuery("   "))
    }

    @Test
    fun normalizeQuery_trimsWhitespaceAndPreservesKeyword() {
        assertEquals("Inception", SearchQueryValidator.normalizeQuery("  Inception  "))
        assertEquals("Sci-Fi", SearchQueryValidator.normalizeQuery("\tSci-Fi\n"))
        assertTrue(SearchQueryValidator.isValidQuery("  Inception  "))
    }

    @Test
    fun movieResponse_deserializesPopulatedResultsWithGson() {
        val json = """
            {
              "page": 1,
              "results": [
                {
                  "id": 27205,
                  "title": "Inception",
                  "overview": "A thief who steals corporate secrets through dream-sharing.",
                  "poster_path": "/oYuLEt3zVCKq57qu2F8dT7NIa6f.jpg",
                  "release_date": "2010-07-15",
                  "vote_average": 8.4
                }
              ],
              "total_pages": 1,
              "total_results": 1
            }
        """.trimIndent()

        val response = gson.fromJson(json, MovieResponse::class.java)

        assertNotNull(response)
        assertEquals(1, response.results.size)
        assertEquals("Inception", response.results.first().title)
    }

    @Test
    fun movieResponse_deserializesEmptyResultsWithGson() {
        val json = """
            {
              "page": 1,
              "results": [],
              "total_pages": 0,
              "total_results": 0
            }
        """.trimIndent()

        val response = gson.fromJson(json, MovieResponse::class.java)

        assertNotNull(response)
        assertEquals(0, response.results.size)
        assertTrue(response.results.isEmpty())
    }
}
