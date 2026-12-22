package app.moviebase.trakt.api

import app.moviebase.trakt.core.mockHttpClient
import com.google.common.truth.Truth.assertThat
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktPeopleApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "people/bryan-cranston/movies" to "recorded/person_movies.json",
                    "people/bryan-cranston/shows" to "recorded/person_shows.json",
                    "people/vince-gilligan/shows/breaking-bad/episodes?page=1&limit=2" to "recorded/person_episodes.json",
                    "people/updates/2026-12-20?page=1&limit=2" to "recorded/people_updates.json",
                    "people/updates/id/2026-12-20?page=1&limit=5" to "recorded/people_updated_ids.json",
                ),
        )

    val classToTest = TraktPeopleApi(client)

    @Test
    fun `it can fetch the episodes a person worked on`() =
        runTest {
            val (crew, cast) = classToTest.getShowEpisodes("vince-gilligan", "breaking-bad", limit = 2).items

            assertThat(crew.characters).isEmpty()
            assertThat(crew.jobs["directing"]).containsExactly("Director")
            assertThat(cast.characters).containsExactly("Walter White")
            assertThat(cast.jobs).isEmpty()
            assertThat(cast.episode?.title).isEqualTo("Pilot")
        }

    @Test
    fun `it can fetch updated people`() =
        runTest {
            val update = classToTest.getUpdates(startDate = "2026-12-20", limit = 2).items.first()

            assertThat(update.updatedAt).isEqualTo(Instant.parse("2026-12-20T07:32:04Z"))
            assertThat(update.person?.name).isEqualTo("Jasmine Akakpo")
        }

    @Test
    fun `it can fetch the ids of updated people`() =
        runTest {
            val ids = classToTest.getUpdatedIds(startDate = "2026-12-20", limit = 5).items

            assertThat(ids).containsExactly(1384999, 2365321, 2837739, 2955226, 3024668).inOrder()
        }

    @Test
    fun `it can fetch the credits of a person`() =
        runTest {
            assertThat(classToTest.getMovieCredits("bryan-cranston").cast.single().movie.title).isEqualTo("Bill Moyers: A Story Worth Telling")
            assertThat(classToTest.getShowCredits("bryan-cranston").cast.single().show.title).isEqualTo("FIFA World Cup on FOX After Hours with James Corden")
        }
}
