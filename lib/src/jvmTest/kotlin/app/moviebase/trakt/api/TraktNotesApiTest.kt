package app.moviebase.trakt.api

import app.moviebase.trakt.core.mockHttpClient
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktNotesApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "notes/7/item" to "notes/item.json",
                ),
        )

    val classToTest = TraktNotesApi(client)

    @Test
    fun `it can fetch the item a note is attached to`() =
        runTest {
            val item = classToTest.getItem(7)

            assertThat(item.type).isEqualTo("movie")
            assertThat(item.movie?.title).isNotEmpty()
        }
}
