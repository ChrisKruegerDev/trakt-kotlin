package app.moviebase.trakt.api

import app.moviebase.trakt.TraktExtended
import app.moviebase.trakt.core.TraktPage
import app.moviebase.trakt.core.bodyPage
import app.moviebase.trakt.core.endPoint
import app.moviebase.trakt.core.parameterExtended
import app.moviebase.trakt.core.parameterLimit
import app.moviebase.trakt.core.parameterPage
import app.moviebase.trakt.model.TraktComment
import app.moviebase.trakt.model.TraktCommentSort
import app.moviebase.trakt.model.TraktCredits
import app.moviebase.trakt.model.TraktEpisode
import app.moviebase.trakt.model.TraktList
import app.moviebase.trakt.model.TraktRating
import app.moviebase.trakt.model.TraktSeason
import app.moviebase.trakt.model.TraktStats
import app.moviebase.trakt.model.TraktTranslation
import app.moviebase.trakt.model.TraktUser
import app.moviebase.trakt.model.TraktVideo
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode

class TraktSeasonsApi(
    private val client: HttpClient,
) {
    /**
     * Returns all seasons for a show including the number of episodes in each season.
     */
    suspend fun getSummary(
        showId: String,
        extended: TraktExtended? = null,
    ): List<TraktSeason> = client.get {
        endPoint("shows", showId, "seasons")
        extended?.let { parameterExtended(it) }
    }.body()

    /**
     * Returns all episodes for a specific season of a show.
     */
    suspend fun getSeason(
        showId: String,
        seasonNumber: Int,
        extended: TraktExtended? = null,
    ): List<TraktEpisode> = client.get {
        endPointSeasons(showId, seasonNumber)
        extended?.let { parameterExtended(it) }
    }.body()

    /**
     * Returns rating (between 0 and 10) and distribution for a season.
     * @param showId trakt ID, trakt slug, or IMDB ID. Example: "game-of-thrones".
     */
    suspend fun getRatings(
        showId: String,
        seasonNumber: Int,
        extended: TraktExtended? = null,
    ): TraktRating {
        val response = client.get {
            endPointSeasons(showId, seasonNumber, "ratings")
            extended?.let { parameterExtended(it) }
        }
        if (response.status == HttpStatusCode.NoContent) return TraktRating()
        return response.body()
    }

    /**
     * Returns stats (watchers, plays, collectors, etc.) for a season.
     */
    suspend fun getStats(
        showId: String,
        seasonNumber: Int,
    ): TraktStats = client.get {
        endPointSeasons(showId, seasonNumber, "stats")
    }.body()

    /**
     * Returns translation data for a season.
     */
    suspend fun getTranslations(
        showId: String,
        seasonNumber: Int,
        language: String? = null,
    ): List<TraktTranslation> = client.get {
        if (language != null) {
            endPointSeasons(showId, seasonNumber, "translations", language)
        } else {
            endPointSeasons(showId, seasonNumber, "translations")
        }
    }.body()

    /**
     * Returns all top level comments for a season.
     */
    suspend fun getComments(
        showId: String,
        seasonNumber: Int,
        sort: TraktCommentSort = TraktCommentSort.NEWEST,
        page: Int = 1,
        limit: Int = 10,
    ): TraktPage<TraktComment> = client.get {
        endPointSeasons(showId, seasonNumber, "comments", sort.value)
        parameterPage(page)
        parameterLimit(limit)
    }.bodyPage()

    /**
     * Returns lists that contain this season.
     */
    suspend fun getLists(
        showId: String,
        seasonNumber: Int,
        type: String = "personal",
        sort: String = "popular",
        page: Int = 1,
        limit: Int = 10,
    ): List<TraktList> = client.get {
        endPointSeasons(showId, seasonNumber, "lists", type, sort)
        parameterPage(page)
        parameterLimit(limit)
    }.body()

    /**
     * Returns all cast and crew for a season.
     */
    suspend fun getPeople(
        showId: String,
        seasonNumber: Int,
        extended: TraktExtended? = null,
    ): TraktCredits = client.get {
        endPointSeasons(showId, seasonNumber, "people")
        extended?.let { parameterExtended(it) }
    }.body()

    /**
     * Returns all users watching this season right now.
     */
    suspend fun getUsersWatching(
        showId: String,
        seasonNumber: Int,
        extended: TraktExtended? = null,
    ): List<TraktUser> = client.get {
        endPointSeasons(showId, seasonNumber, "watching")
        extended?.let { parameterExtended(it) }
    }.body()

    suspend fun getVideos(
        showId: String,
        seasonNumber: Int,
    ): List<TraktVideo> = client.get {
        endPointSeasons(showId, seasonNumber, "videos")
    }.body()

    /**
     * The season's own details. [getSeason] returns its episodes instead.
     */
    suspend fun getSeasonInfo(
        showId: String,
        seasonNumber: Int,
        extended: TraktExtended? = null,
    ): TraktSeason = client.get {
        endPointSeasons(showId, seasonNumber, "info")
        extended?.let { parameterExtended(it) }
    }.body()

    /**
     * Path: /shows/id/seasons/season/...
     */
    private fun HttpRequestBuilder.endPointSeasons(
        showId: String,
        seasonNumber: Int,
        vararg paths: String,
    ) {
        endPoint("shows", showId, "seasons", seasonNumber.toString(), *paths)
    }
}
