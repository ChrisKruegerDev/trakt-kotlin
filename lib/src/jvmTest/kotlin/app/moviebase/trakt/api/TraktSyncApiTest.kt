package app.moviebase.trakt.api

import app.moviebase.trakt.core.NO_CONTENT
import app.moviebase.trakt.core.mockHttpClient
import app.moviebase.trakt.model.TraktListItemUpdate
import app.moviebase.trakt.model.TraktMediaType
import app.moviebase.trakt.model.TraktWatchlistUpdate
import com.google.common.truth.Truth.assertThat
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktSyncApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "sync/history/movies/5693?start_at=2026-12-01T00:00:00Z&page=1&limit=10" to "recorded/account/history_item.json",
                    "sync/collection/episodes?page=1&limit=100" to "sync/collection_episodes.json",
                    "sync/collection/minimal/movies" to "sync/collection_minimal.json",
                    "sync/collection/minimal/episodes" to "sync/collection_minimal.json",
                    "sync/collection/minimal/shows" to "sync/collection_minimal_shows.json",
                    "sync/progress/up_next?page=1&limit=10&sort_by=added&sort_how=desc&include_stats=true" to "sync/progress_shows.json",
                    "sync/progress/watched?page=1&limit=10&hide_completed=true" to "sync/progress_shows.json",
                    "sync/last_activities" to "sync/last_activities.json",
                    "sync/playback" to "sync/playback.json",
                    "sync/playback/movies" to "sync/playback.json",
                    "sync/collection/shows" to "sync/collection_shows.json",
                    "sync/watched/movies?page=2&limit=250" to "sync/watched_movies.json",
                    "sync/watched/shows?page=1&limit=250" to "sync/watched_shows.json",
                ),
        )

    val classToTest = TraktSyncApi(client)

    @Test
    fun `it can fetch last activities`() =
        runTest {
            val activities = classToTest.getLastActivities()

            assertThat(activities.all).isNotNull()
            assertThat(activities.movies).isNotNull()
            assertThat(activities.movies?.watchedAt).isNotNull()
            assertThat(activities.episodes).isNotNull()
            assertThat(activities.shows).isNotNull()
        }

    @Test
    fun `it can fetch playback progress`() =
        runTest {
            val playback = classToTest.getPlaybackProgress()

            assertThat(playback).isNotEmpty()
            val first = playback.first()
            assertThat(first.id).isEqualTo(12345)
            assertThat(first.progress).isEqualTo(45.5f)
            assertThat(first.type).isEqualTo(TraktMediaType.MOVIE)
            assertThat(first.movie).isNotNull()
        }

    @Test
    fun `it can fetch playback progress for movies only`() =
        runTest {
            val playback = classToTest.getPlaybackProgress(type = TraktMediaType.MOVIE)

            assertThat(playback).isNotEmpty()
        }

    @Test
    fun `it can fetch collection shows when nested episodes omit season field`() =
        runTest {
            val collection = classToTest.getCollectionShows()

            assertThat(collection).isNotEmpty()
            val episodes = collection.first().seasons.first().episodes ?: emptyList()
            assertThat(episodes).isNotEmpty()
            assertThat(episodes.first().number).isEqualTo(1)
            assertThat(episodes.first().season).isNull()
        }

    @Test
    fun `it sends page and limit when fetching watched movies`() =
        runTest {
            val page = classToTest.getWatchedMoviesPage(page = 2, limit = 250)

            assertThat(page.items).hasSize(2)
            assertThat(page.items.first().plays).isEqualTo(3)
            assertThat(page.items.first().movie?.ids?.tmdb).isEqualTo(564)
        }

    @Test
    fun `it sends page and limit when fetching watched shows`() =
        runTest {
            val page = classToTest.getWatchedShowsPage(page = 1, limit = 250)

            assertThat(page.items).hasSize(1)
            assertThat(page.items.first().show?.ids?.tmdb).isEqualTo(881)
        }

    @Test
    fun `the watched movies list delegates to the paged call`() =
        runTest {
            val items = classToTest.getWatchedMovies(page = 2, limit = 250)

            assertThat(items).hasSize(2)
        }

    @Test
    fun `it can fetch the next episodes to watch`() =
        runTest {
            val item = classToTest.getUpNext(sortBy = "added", sortHow = "desc", includeStats = true).items.single()

            assertThat(item.show?.title).isEqualTo("Dexter: Resurrection")
            assertThat(item.progress?.completed).isEqualTo(10)
            assertThat(item.progress?.nextEpisode?.title).isEqualTo("Pilot")
            assertThat(item.progress?.stats?.minutesLeft).isEqualTo(416)
        }

    @Test
    fun `it can fetch the watched progress of all shows`() =
        runTest {
            val item = classToTest.getWatchedProgress(hideCompleted = true).items.single()

            assertThat(item.progress?.aired).isEqualTo(18)
        }

    @Test
    fun `it can fetch collected episodes`() =
        runTest {
            val item = classToTest.getCollectionEpisodes().items.single()

            assertThat(item.episode?.title).isEqualTo("Pilot")
            assertThat(item.collectedAt).isEqualTo(Instant.parse("2026-12-01T10:00:00Z"))
        }

    @Test
    fun `it can fetch the minimal collection`() =
        runTest {
            val collectedAt = Instant.parse("2026-12-01T10:00:00Z")

            assertThat(classToTest.getMinimalCollectionMovies()).containsExactly(102156, collectedAt)
            assertThat(classToTest.getMinimalCollectionEpisodes()).containsExactly(102156, collectedAt)
            assertThat(classToTest.getMinimalCollectionShows()[1388]?.get(1)?.get(2)).isEqualTo(collectedAt)
        }

    @Test
    fun `it reorders the watchlist and favorites`() =
        runTest {
            val requests = mutableListOf<String>()
            val sync = TraktSyncApi(
                mockHttpClient(mapOf("sync/watchlist/reorder" to "sync/reorder.json", "sync/favorites/reorder" to "sync/reorder.json"), requests),
            )

            val watchlist = sync.reorderWatchlist(listOf(3, 1))
            sync.reorderFavorites(listOf(2))

            assertThat(watchlist.updated).isEqualTo(2)
            assertThat(watchlist.skippedIds).containsExactly(99L)
            assertThat(requests).containsExactly(
                """POST sync/watchlist/reorder {"rank":[3,1]}""",
                """POST sync/favorites/reorder {"rank":[2]}""",
            ).inOrder()
        }

    @Test
    fun `it updates the watchlist and single entries`() =
        runTest {
            val requests = mutableListOf<String>()
            val sync = TraktSyncApi(
                mockHttpClient(
                    mapOf("sync/watchlist" to "sync/watchlist_update.json", "sync/watchlist/7" to NO_CONTENT, "sync/favorites/8" to NO_CONTENT),
                    requests,
                ),
            )

            val watchlist = sync.updateWatchlist(TraktWatchlistUpdate(sortBy = "added", sortHow = "desc"))
            sync.updateWatchlistItem(7, TraktListItemUpdate(notes = "with Sam"))
            sync.updateFavoriteItem(8, TraktListItemUpdate(rank = 1))

            assertThat(watchlist.sortBy).isEqualTo("added")
            assertThat(requests).containsExactly(
                """PUT sync/watchlist {"sort_by":"added","sort_how":"desc"}""",
                """PUT sync/watchlist/7 {"notes":"with Sam"}""",
                """PUT sync/favorites/8 {"rank":1}""",
            ).inOrder()
        }

    @Test
    fun `it can fetch a page of the history of one movie`() =
        runTest {
            val page = classToTest.getHistoryPage(
                type = TraktMediaType.MOVIE,
                itemId = 5693,
                startAt = Instant.parse("2026-12-01T00:00:00Z"),
                page = 1,
                limit = 10,
            )

            assertThat(page.items).isNotEmpty()
        }
}
