package app.moviebase.trakt.api

import app.moviebase.trakt.TraktExtended
import app.moviebase.trakt.core.mockHttpClient
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktSeasonsApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "shows/vikings/seasons/1/ratings" to "recorded/season_ratings.json",
                    "shows/vikings/seasons/1/translations/de" to "recorded/episodes_translations.json",
                    "shows/vikings/seasons/1/watching" to "recorded/users_watching.json",
                    "shows/silo/seasons/1/videos" to "recorded/season_videos.json",
                    "shows/silo/seasons/1/info?extended=full" to "recorded/season_info.json",
                    "shows/the-expanse/seasons/4?extended=full" to "seasons/seasons_episodes_expanse_season_4.json",
                ),
        )

    val classToTest = TraktSeasonsApi(client)

    @Test
    fun `it can fetch season episodes`() =
        runTest {
            val episodes = classToTest.getSeason("the-expanse", 4, TraktExtended.FULL)

            val episodeOne = episodes.first()
            assertThat(episodeOne.season).isEqualTo(4)
            assertThat(episodeOne.number).isEqualTo(1)
            assertThat(episodeOne.title).isEqualTo("New Terra")
        }

    @Test
    fun `it can fetch season videos`() =
        runTest {
            assertThat(classToTest.getVideos("silo", 1).first().type).isEqualTo("recap")
        }

    @Test
    fun `it can fetch the details of one season`() =
        runTest {
            val season = classToTest.getSeasonInfo("silo", 1, TraktExtended.FULL)

            assertThat(season.number).isEqualTo(1)
            assertThat(season.title).isEqualTo("Season 1")
            assertThat(season.episodeCount).isEqualTo(10)
            assertThat(season.images?.poster).isNotEmpty()
        }

    @Test
    fun `it can fetch ratings`() =
        runTest {
            assertThat(classToTest.getRatings("vikings", 1).resolvedVotes).isEqualTo(3348)
        }

    @Test
    fun `it can fetch translations`() =
        runTest {
            assertThat(classToTest.getTranslations("vikings", 1, "de").single().overview).isNotEmpty()
        }

    @Test
    fun `it can fetch who is watching`() =
        runTest {
            assertThat(classToTest.getUsersWatching("vikings", 1)).hasSize(2)
        }
}
