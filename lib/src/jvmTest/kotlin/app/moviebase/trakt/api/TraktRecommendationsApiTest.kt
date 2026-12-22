package app.moviebase.trakt.api

import app.moviebase.trakt.core.NO_CONTENT
import app.moviebase.trakt.core.mockHttpClient
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktRecommendationsApiTest {

    @Test
    fun `it hides a recommended show`() =
        runTest {
            val requests = mutableListOf<String>()
            val recommendations = TraktRecommendationsApi(mockHttpClient(mapOf("recommendations/shows/vikings" to NO_CONTENT), requests))

            recommendations.hideShow("vikings")

            assertThat(requests).containsExactly("DELETE recommendations/shows/vikings")
        }
}
