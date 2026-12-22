package app.moviebase.trakt.api

import app.moviebase.trakt.core.mockHttpClient
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktEpisodesApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "shows/silo/seasons/1/episodes/1/videos" to "recorded/episode_videos.json",
                ),
        )

    val classToTest = TraktEpisodesApi(client)

    @Test
    fun `it can fetch episode videos`() =
        runTest {
            val videos = classToTest.getVideos("silo", 1, 1)

            assertThat(videos).hasSize(2)
            assertThat(videos.first().type).isEqualTo("clip")
        }
}
