package app.moviebase.trakt.model

import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TraktEpisode(
    @SerialName("season") val season: Int? = null,
    @SerialName("number") val number: Int? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("overview") val overview: String? = null,
    @SerialName("ids") val ids: TraktItemIds? = null,
    @SerialName("number_abs") val numberAbs: Int? = null,
    @SerialName("first_aired") val firstAired: Instant? = null,
    @SerialName("rating") val rating: Float? = null,
    @SerialName("votes") val votes: Int? = null,
    @SerialName("runtime") val runtime: Int? = null,
    @SerialName("released") val released: String? = null,
    @SerialName("effective_release_date") val effectiveReleaseDate: Instant? = null,
    @SerialName("episode_type") val episodeType: TraktEpisodeType? = null,
    @SerialName("original_title") val originalTitle: String? = null,
    @SerialName("comment_count") val commentCount: Int? = null,
    @SerialName("available_translations") val availableTranslations: List<String> = emptyList(),
    @SerialName("after_credits") val afterCredits: Boolean? = null,
    @SerialName("during_credits") val duringCredits: Boolean? = null,
    @SerialName("updated_at") val updatedAt: Instant? = null,
    /** Set only for the episodes inside a [TraktCollectionItem]. */
    @SerialName("collected_at") val collectedAt: Instant? = null,
    /** Set only on the hot releases calendar, when several episodes come out together. */
    @SerialName("episodes") val episodes: List<TraktEpisode> = emptyList(),
    @SerialName("images") val images: TraktEpisodeImages? = null,
)

@Serializable
enum class TraktEpisodeType(
    val value: String,
) {
    @SerialName("standard")
    STANDARD("standard"),

    @SerialName("series_premiere")
    SERIES_PREMIERE("series_premiere"),

    @SerialName("season_premiere")
    SEASON_PREMIERE("season_premiere"),

    @SerialName("mid_season_finale")
    MID_SEASON_FINALE("mid_season_finale"),

    @SerialName("mid_season_premiere")
    MID_SEASON_PREMIERE("mid_season_premiere"),

    @SerialName("season_finale")
    SEASON_FINALE("season_finale"),

    @SerialName("series_finale")
    SERIES_FINALE("series_finale"),

    @SerialName("full_season")
    FULL_SEASON("full_season"),

    @SerialName("multiple_episodes")
    MULTIPLE_EPISODES("multiple_episodes"),
}
