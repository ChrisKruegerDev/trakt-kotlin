package app.moviebase.trakt.api

import app.moviebase.trakt.TraktExtended
import app.moviebase.trakt.core.TraktPage
import app.moviebase.trakt.core.bodyPage
import app.moviebase.trakt.core.endPoint
import app.moviebase.trakt.core.parameterExtended
import app.moviebase.trakt.core.parameterLimit
import app.moviebase.trakt.core.parameterPage
import app.moviebase.trakt.model.TraktAnticipatedMedia
import app.moviebase.trakt.model.TraktAnticipatedRecommendation
import app.moviebase.trakt.model.TraktTrendingMedia
import io.ktor.client.HttpClient
import io.ktor.client.request.get

/**
 * Charts that mix movies and shows in one ranking; each item has either a movie or a show.
 */
class TraktMediaApi(
    private val client: HttpClient,
) {
    suspend fun getTrending(
        page: Int = 1,
        limit: Int = 10,
        extended: TraktExtended? = null,
    ): TraktPage<TraktTrendingMedia> = client.get {
        endPoint("media", "trending")
        parameterPage(page)
        parameterLimit(limit)
        extended?.let { parameterExtended(it) }
    }.bodyPage()

    suspend fun getAnticipated(
        page: Int = 1,
        limit: Int = 10,
        extended: TraktExtended? = null,
    ): TraktPage<TraktAnticipatedMedia> = client.get {
        endPoint("media", "anticipated")
        parameterPage(page)
        parameterLimit(limit)
        extended?.let { parameterExtended(it) }
    }.bodyPage()

    /**
     * Requires OAuth.
     */
    suspend fun getAnticipatedRecommendations(
        page: Int = 1,
        limit: Int = 10,
        extended: TraktExtended? = null,
    ): TraktPage<TraktAnticipatedRecommendation> = client.get {
        endPoint("media", "recommendations", "anticipated")
        parameterPage(page)
        parameterLimit(limit)
        extended?.let { parameterExtended(it) }
    }.bodyPage()
}
