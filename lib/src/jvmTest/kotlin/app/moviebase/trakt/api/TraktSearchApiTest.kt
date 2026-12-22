package app.moviebase.trakt.api

import app.moviebase.trakt.core.mockHttpClient
import app.moviebase.trakt.model.TraktIdType
import app.moviebase.trakt.model.TraktMediaType
import app.moviebase.trakt.model.TraktSearchQuery
import app.moviebase.trakt.model.TraktSearchType
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktSearchApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "search/movie?query=tron&years=2010&page=1&limit=2" to "recorded/search_text.json",
                    "search/show?query=vikings&page=1&limit=2" to "recorded/search_text_show.json",
                    "search/movie/exact?query=TRON:+Legacy" to "recorded/search_exact.json",
                    "search/person?query=bryan+cranston&page=1&limit=1" to "recorded/search_person.json",
                    "search/list?query=marvel&page=1&limit=1" to "recorded/search_list.json",
                    "search/imdb/nm0186505?type=person" to "recorded/lookup_person.json",
                    "search/tmdb/63639?type=show" to "search/search_tmdb_expanse.json",
                ),
        )

    val classToTest = TraktSearchApi(client)

    @Test
    fun `it can search tmdb show`() =
        runTest {
            val results =
                classToTest.searchIdLookup(
                    idType = TraktIdType.TMDB,
                    id = "63639",
                    searchType = TraktSearchType.SHOW,
                )

            val showResult = results.first()
            assertThat(results.size).isEqualTo(1)

            assertThat(showResult.type).isEqualTo(TraktMediaType.SHOW)
            assertThat(showResult.show?.title).isEqualTo("The Expanse")
        }

    @Test
    fun `it can search a movie by its exact title`() =
        runTest {
            val result = classToTest.searchExact(TraktMediaType.MOVIE, "TRON: Legacy").single()

            assertThat(result.type).isEqualTo(TraktMediaType.MOVIE)
            assertThat(result.movie?.year).isEqualTo(2010)
        }

    @Test
    fun `it can search people`() =
        runTest {
            val result = classToTest.searchPeople(TraktSearchQuery(query = "bryan cranston", page = 1, limit = 1)).single()

            assertThat(result.person.name).isEqualTo("Bryan Cranston")
            assertThat(result.score).isGreaterThan(0.0)
        }

    @Test
    fun `it can search lists`() =
        runTest {
            val result = classToTest.searchLists(TraktSearchQuery(query = "marvel", page = 1, limit = 1)).single()

            assertThat(result.list.itemCount).isEqualTo(128)
            assertThat(result.list.ids?.trakt).isNotNull()
        }

    @Test
    fun `it can look up a person by imdb id`() =
        runTest {
            val result = classToTest.searchPersonIdLookup(TraktIdType.IMDB, "nm0186505").single()

            assertThat(result.person.ids.tmdb).isEqualTo(17419)
        }

    @Test
    fun `it can search movies and shows by text`() =
        runTest {
            val movies = classToTest.searchTextQueryMovie(TraktSearchQuery(query = "tron", years = "2010", page = 1, limit = 2))
            val shows = classToTest.searchTextQueryShow(TraktSearchQuery(query = "vikings", page = 1, limit = 2))

            assertThat(movies.first().movie?.title).isEqualTo("TRON: Legacy")
            assertThat(shows.first().show?.title).isEqualTo("Vikings")
        }
}
