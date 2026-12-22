package app.moviebase.trakt.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TraktTrendingMedia(
    @SerialName("watchers") val watchers: Int = 0,
    @SerialName("movie") override val movie: TraktMovie? = null,
    @SerialName("show") override val show: TraktShow? = null,
) : TraktMediaItem

@Serializable
data class TraktAnticipatedMedia(
    @SerialName("list_count") val listCount: Int = 0,
    @SerialName("movie") override val movie: TraktMovie? = null,
    @SerialName("show") override val show: TraktShow? = null,
) : TraktMediaItem

/**
 * An unreleased title picked for the authenticated user.
 */
@Serializable
data class TraktAnticipatedRecommendation(
    @SerialName("score") val score: Double? = null,
    @SerialName("released") val released: String? = null,
    @SerialName("movie") override val movie: TraktMovie? = null,
    @SerialName("show") override val show: TraktShow? = null,
) : TraktMediaItem
