package app.moviebase.trakt.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class TraktMediaType(
    val value: String,
) {
    @SerialName("movie")
    MOVIE("movie"),

    @SerialName("show")
    SHOW("show"),

    @SerialName("season")
    SEASON("season"),

    @SerialName("episode")
    EPISODE("episode"),
}

// Path segments are plural (`/sync/history/movies`); Trakt 400s or silently drops the filter on the singular.
internal val TraktMediaType.pathSegment: String get() = "${value}s"

sealed interface TraktIds {
    val trakt: Int?
    val slug: String?
    val tmdb: Int?
    val imdb: String?
}

@Serializable
data class TraktItemIds(
    @SerialName("trakt") override val trakt: Int? = null,
    @SerialName("slug") override val slug: String? = null,
    @SerialName("tmdb") override val tmdb: Int? = null,
    @SerialName("tvdb") val tvdb: Int? = null,
    @SerialName("imdb") override val imdb: String? = null,
    @SerialName("plex") val plex: TraktPlexIds? = null,
) : TraktIds

@Serializable
data class TraktPersonIds(
    @SerialName("trakt") override val trakt: Int,
    @SerialName("slug") override val slug: String? = null,
    @SerialName("tmdb") override val tmdb: Int? = null,
    @SerialName("imdb") override val imdb: String? = null,
    @SerialName("tvrage") val tvrage: String? = null,
    @SerialName("tvdb") val tvdb: Int? = null,
) : TraktIds

@Serializable
data class TraktPlexIds(
    @SerialName("guid") val guid: String? = null,
    @SerialName("slug") val slug: String? = null,
)

/** Account and article names, not URLs. Trakt fills everything after [wikipedia] for people only. */
@Serializable
data class TraktSocialIds(
    @SerialName("twitter") val twitter: String? = null,
    @SerialName("facebook") val facebook: String? = null,
    @SerialName("instagram") val instagram: String? = null,
    @SerialName("wikipedia") val wikipedia: String? = null,
    @SerialName("tiktok") val tiktok: String? = null,
    @SerialName("youtube") val youtube: String? = null,
    @SerialName("wikidata") val wikidata: String? = null,
    @SerialName("wikipedia_language") val wikipediaLanguage: String? = null,
)

/** Hex colors such as `#F1E8E6`, taken from the item's poster. */
@Serializable
data class TraktColors(
    @SerialName("poster") val poster: List<String> = emptyList(),
)
