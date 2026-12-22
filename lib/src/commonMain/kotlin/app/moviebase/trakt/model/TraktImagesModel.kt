package app.moviebase.trakt.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Artwork of a movie or show, returned with `extended=full`.
 *
 * Trakt returns every image URL without a scheme (`media.trakt.tv/images/…`), so prepend `https://`.
 * Hotlinking is blocked: cache the files in your app or on your server.
 */
@Serializable
data class TraktMediaImages(
    @SerialName("fanart") val fanart: List<String> = emptyList(),
    @SerialName("poster") val poster: List<String> = emptyList(),
    @SerialName("logo") val logo: List<String> = emptyList(),
    @SerialName("clearart") val clearart: List<String> = emptyList(),
    @SerialName("banner") val banner: List<String> = emptyList(),
    @SerialName("thumb") val thumb: List<String> = emptyList(),
)

/** Artwork of a season. The URLs follow the rules of [TraktMediaImages]. */
@Serializable
data class TraktSeasonImages(
    @SerialName("poster") val poster: List<String> = emptyList(),
    @SerialName("thumb") val thumb: List<String> = emptyList(),
)

/** Artwork of an episode. The URLs follow the rules of [TraktMediaImages]. */
@Serializable
data class TraktEpisodeImages(
    @SerialName("screenshot") val screenshot: List<String> = emptyList(),
)

/** Artwork of a person, or of their role in a cast or crew. The URLs follow the rules of [TraktMediaImages]. */
@Serializable
data class TraktPersonImages(
    @SerialName("headshot") val headshot: List<String> = emptyList(),
    @SerialName("fanart") val fanart: List<String> = emptyList(),
)

/** Artwork of a list. The URLs follow the rules of [TraktMediaImages]. */
@Serializable
data class TraktListImages(
    @SerialName("posters") val posters: List<String> = emptyList(),
)
