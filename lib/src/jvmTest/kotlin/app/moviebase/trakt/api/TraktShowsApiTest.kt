package app.moviebase.trakt.api

import app.moviebase.trakt.TraktExtended
import app.moviebase.trakt.core.NO_CONTENT
import app.moviebase.trakt.core.mockHttpClient
import app.moviebase.trakt.model.TraktPeriod
import com.google.common.truth.Truth.assertThat
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktShowsApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "shows/popular?page=1&limit=2" to "recorded/shows_popular.json",
                    "shows/vikings/related?page=1&limit=2" to "recorded/shows_related.json",
                    "shows/updates/2026-12-20?page=1&limit=2" to "recorded/shows_updates.json",
                    "shows/vikings/watching" to "recorded/users_watching.json",
                    "shows/vikings/translations/de" to "recorded/shows_translations.json",
                    "shows/vikings/last_episode" to "recorded/show_last_episode.json",
                    "shows/silo/progress/watched?hidden=false&specials=true&count_specials=false" to "shows/progress_collection.json",
                    "shows/silo/progress/collection?hidden=false&specials=false&count_specials=true" to "shows/progress_collection.json",
                    "shows/favorited?page=1&limit=2" to "recorded/shows_favorited.json",
                    "shows/played/all?page=1&limit=2" to "recorded/shows_played_all.json",
                    "shows/watched/daily?page=1&limit=2" to "recorded/shows_played_all.json",
                    "shows/collected/weekly?page=1&limit=2" to "recorded/shows_played_all.json",
                    "shows/updates/id/2026-12-20?page=1&limit=5" to "recorded/shows_updated_ids.json",
                    "shows/silo/videos" to "recorded/show_videos.json",
                    "shows/silo/sentiments" to "recorded/show_sentiments.json",
                    "shows/vikings?extended=full" to "shows/show_summary_vikings.json",
                    "shows/the-expanse/aliases" to "shows/aliases.json",
                    "shows/the-expanse/certifications" to "shows/certifications.json",
                    "shows/the-expanse/next_episode" to "shows/next_episode.json",
                    "shows/the-expanse/people" to "shows/people.json",
                    "shows/the-expanse/studios" to "shows/studios.json",
                    "shows/breaking-bad/ratings?extended=all" to "shows/rating_extended.json",
                    "shows/played?page=1&limit=10" to "shows/played.json",
                    "shows/watched?page=1&limit=10" to "shows/watched.json",
                    "shows/collected?page=1&limit=10" to "shows/collected.json",
                ),
        )

    val classToTest = TraktShowsApi(client)

    @Test
    fun `it reads every external rating source of a show`() =
        runTest {
            val rating = classToTest.getRating("breaking-bad", TraktExtended.ALL)

            assertThat(rating.rottenTomatoes?.state).isEqualTo("fresh")
            assertThat(rating.rottenTomatoes?.rating).isEqualTo(96)
            assertThat(rating.metascore?.rating).isEqualTo(87)
            assertThat(rating.imdb?.rating).isEqualTo(9.5f)
            assertThat(rating.tmdb?.votes).isEqualTo(18488)
            assertThat(rating.letterboxd).isNull()
            assertThat(rating.mal?.rating).isNull()
        }

    @Test
    fun `it resolves the nested trakt rating of a show`() =
        runTest {
            val rating = classToTest.getRating("breaking-bad", TraktExtended.ALL)

            assertThat(rating.rating).isEqualTo(0.0)
            assertThat(rating.resolvedRating).isEqualTo(9.31405)
            assertThat(rating.resolvedVotes).isEqualTo(71330)
        }

    @Test
    fun `it can fetch show summary`() =
        runTest {
            val traktShow = classToTest.getSummary("vikings", TraktExtended.FULL)

            assertThat(traktShow.title).isEqualTo("Vikings")
        }

    @Test
    fun `it can fetch show aliases`() =
        runTest {
            val aliases = classToTest.getAliases("the-expanse")

            assertThat(aliases).isNotEmpty()
            val first = aliases.first()
            assertThat(first.title).isEqualTo("The Expanse")
            assertThat(first.country).isEqualTo("us")
        }

    @Test
    fun `it can fetch show certifications`() =
        runTest {
            val certifications = classToTest.getCertifications("the-expanse")

            assertThat(certifications).hasSize(21)
            assertThat(certifications.first().country).isEqualTo("at")
            assertThat(certifications.single { it.country == "us" }.certification).isEqualTo("TV-14")
        }

    @Test
    fun `it reads the counts and show of the most played watched and collected shows`() =
        runTest {
            val played = classToTest.getPlayed(page = 1, limit = 10)
            val watched = classToTest.getWatched(page = 1, limit = 10)
            val collected = classToTest.getCollected(page = 1, limit = 10)

            assertThat(played.first().show?.title).isEqualTo("One Piece")
            assertThat(played.first().playCount).isEqualTo(302513)
            assertThat(played.first().collectorCount).isEqualTo(589)
            assertThat(watched.first().show?.ids?.trakt).isEqualTo(157599)
            assertThat(watched.first().watcherCount).isEqualTo(48059)
            assertThat(collected.first().show?.title).isEqualTo("Jimmy Kimmel Live")
            assertThat(collected.first().collectedCount).isEqualTo(7)
        }

    @Test
    fun `it can fetch next episode`() =
        runTest {
            val episode = classToTest.getNextEpisode("the-expanse")

            assertThat(episode).isNotNull()
            assertThat(episode?.season).isEqualTo(5)
            assertThat(episode?.number).isEqualTo(3)
            assertThat(episode?.title).isEqualTo("Mother")
        }

    @Test
    fun `it can fetch show people`() =
        runTest {
            val credits = classToTest.getPeople("the-expanse")

            assertThat(credits.cast).isNotEmpty()
            val firstCast = credits.cast.first()
            assertThat(firstCast.character).isEqualTo("James Holden")
            assertThat(firstCast.person.name).isEqualTo("Steven Strait")
        }

    @Test
    fun `it can fetch show studios`() =
        runTest {
            val studios = classToTest.getStudios("the-expanse")

            assertThat(studios).isNotEmpty()
            val first = studios.first()
            assertThat(first.name).isEqualTo("Alcon Entertainment")
        }

    @Test
    fun `it can fetch the favorited shows`() =
        runTest {
            val show = classToTest.getFavorited(page = 1, limit = 2).first()

            assertThat(show.userCount).isEqualTo(160)
            assertThat(show.show?.title).isEqualTo("Breaking Bad")
        }

    @Test
    fun `it can fetch the show charts of a period`() =
        runTest {
            assertThat(classToTest.getPlayed(page = 1, limit = 2, period = TraktPeriod.ALL).first().watcherCount).isEqualTo(270240)
            assertThat(classToTest.getWatched(page = 1, limit = 2, period = TraktPeriod.DAILY)).hasSize(2)
            assertThat(classToTest.getCollected(page = 1, limit = 2, period = TraktPeriod.WEEKLY)).hasSize(2)
        }

    @Test
    fun `it can fetch the ids of updated shows`() =
        runTest {
            val ids = classToTest.getUpdatedIds(startDate = "2026-12-20", limit = 5)

            assertThat(ids.items).containsExactly(332267, 2705, 61033, 118833, 97022).inOrder()
        }

    @Test
    fun `it can fetch show videos and sentiments`() =
        runTest {
            assertThat(classToTest.getVideos("silo").first().type).isEqualTo("featurette")
            assertThat(classToTest.getSentiments("silo").bad).hasSize(2)
        }

    @Test
    fun `it can fetch the collection progress of a show`() =
        runTest {
            val progress = classToTest.getCollectionProgress("silo")

            val episodes = progress.seasons.single().episodes
            assertThat(progress.lastCollectedAt).isEqualTo(Instant.parse("2026-12-01T10:00:00Z"))
            assertThat(episodes.map { it.completed }).containsExactly(true, false).inOrder()
            assertThat(episodes.first().collectedAt).isEqualTo(Instant.parse("2026-12-01T10:00:00Z"))
        }

    @Test
    fun `it resets the watched progress from now or from a given time`() =
        runTest {
            val requests = mutableListOf<String>()
            val shows = TraktShowsApi(mockHttpClient(mapOf("shows/silo/progress/watched/reset" to "shows/progress_reset.json"), requests))

            val reset = shows.resetProgress("silo", Instant.parse("2026-12-01T00:00:00Z"))
            shows.resetProgress("silo")

            assertThat(reset.resetAt).isEqualTo(Instant.parse("2026-12-01T00:00:00Z"))
            assertThat(requests).containsExactly(
                """POST shows/silo/progress/watched/reset {"reset_at":"2026-12-01T00:00:00Z"}""",
                "POST shows/silo/progress/watched/reset {}",
            ).inOrder()
        }

    @Test
    fun `it undoes a progress reset`() =
        runTest {
            val requests = mutableListOf<String>()
            val shows = TraktShowsApi(mockHttpClient(mapOf("shows/silo/progress/watched/reset" to NO_CONTENT), requests))

            shows.undoProgressReset("silo")

            assertThat(requests).containsExactly("DELETE shows/silo/progress/watched/reset")
        }

    @Test
    fun `it can fetch popular and related shows`() =
        runTest {
            assertThat(classToTest.getPopular(page = 1, limit = 2).first().title).isEqualTo("The Pitt")
            assertThat(classToTest.getRelated("vikings", page = 1, limit = 2).first().title).isEqualTo("The Last Kingdom")
        }

    @Test
    fun `it can fetch updated shows`() =
        runTest {
            val update = classToTest.getUpdates("2026-12-20", limit = 2).first()

            assertThat(update.show?.title).isEqualTo("13h France 2")
            assertThat(update.updatedAt).isNotNull()
        }

    @Test
    fun `it can fetch who is watching`() =
        runTest {
            assertThat(classToTest.getUsersWatching("vikings")).hasSize(2)
        }

    @Test
    fun `it can fetch translations and the last episode`() =
        runTest {
            assertThat(classToTest.getTranslations("vikings", "de").single().overview).isNotEmpty()
            assertThat(classToTest.getLastEpisode("vikings")?.title).isEqualTo("The Last Act")
        }

    @Test
    fun `it can fetch the watched progress`() =
        runTest {
            assertThat(classToTest.getProgress("silo", specials = true, countSpecials = false).completed).isEqualTo(1)
        }
}
