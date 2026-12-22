package app.moviebase.trakt.api

import app.moviebase.trakt.core.mockHttpClient
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktMediaApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "media/trending?page=1&limit=2" to "recorded/media_trending.json",
                    "media/anticipated?page=1&limit=2" to "recorded/media_anticipated.json",
                    "media/recommendations/anticipated?page=1&limit=10" to "recommendations/anticipated.json",
                ),
        )

    val classToTest = TraktMediaApi(client)

    @Test
    fun `it can fetch trending movies and shows`() =
        runTest {
            val (show, movie) = classToTest.getTrending(limit = 2).items

            assertThat(show.watchers).isEqualTo(6247)
            assertThat(show.show?.title).isEqualTo("Dexter: Resurrection")
            assertThat(movie.movie).isNotNull()
            assertThat(movie.show).isNull()
        }

    @Test
    fun `it can fetch anticipated movies and shows`() =
        runTest {
            val (show, movie) = classToTest.getAnticipated(limit = 2).items

            assertThat(show.listCount).isEqualTo(67303)
            assertThat(movie.movie).isNotNull()
        }

    @Test
    fun `it can fetch anticipated recommendations`() =
        runTest {
            val item = classToTest.getAnticipatedRecommendations().items.single()

            assertThat(item.score).isEqualTo(0.91)
            assertThat(item.released).isEqualTo("2027-07-02")
            assertThat(item.movie).isNotNull()
        }
}
