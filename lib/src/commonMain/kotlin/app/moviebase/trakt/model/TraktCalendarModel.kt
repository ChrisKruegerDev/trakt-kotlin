package app.moviebase.trakt.model

import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TraktCalendarShow(
    @SerialName("first_aired") val firstAired: Instant? = null,
    @SerialName("episode") val episode: TraktEpisode? = null,
    @SerialName("show") val show: TraktShow? = null,
    @SerialName("released") val released: String? = null,
)

/**
 * Entry of a calendar that mixes movies and episodes: [episode] and [firstAired] are only set for a show.
 */
@Serializable
data class TraktCalendarMedia(
    @SerialName("released") val released: String? = null,
    @SerialName("first_aired") val firstAired: Instant? = null,
    @SerialName("movie") override val movie: TraktMovie? = null,
    @SerialName("show") override val show: TraktShow? = null,
    @SerialName("episode") val episode: TraktEpisode? = null,
) : TraktMediaItem

@Serializable
data class TraktCalendarMovie(
    @SerialName("released") val released: String? = null,
    @SerialName("movie") val movie: TraktMovie? = null,
)
