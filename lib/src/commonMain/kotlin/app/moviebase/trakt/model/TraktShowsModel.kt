package app.moviebase.trakt.model

import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TraktShow(
    @SerialName("title") val title: String? = null,
    @SerialName("overview") val overview: String? = null,
    @SerialName("homepage") val homepage: String? = null,
    @SerialName("certification") val certification: String? = null,
    @SerialName("country") val country: String? = null,
    @SerialName("year") val year: Int? = null,
    @SerialName("ids") val ids: TraktItemIds? = null,
    @SerialName("network") val network: String? = null,
    @SerialName("aired_episodes") val airedEpisodes: Int? = null,
    @SerialName("first_aired") val firstAired: Instant? = null,
    @SerialName("runtime") val runtime: Int? = null,
    @SerialName("rating") val rating: Float? = null,
    @SerialName("votes") val votes: Int? = null,
    @SerialName("status") val status: TraktShowStatus? = null,
    @SerialName("airs") val airs: TraktAirs? = null,
    @SerialName("genres") val genres: List<String> = emptyList(),
    @SerialName("tagline") val tagline: String? = null,
    @SerialName("trailer") val trailer: String? = null,
    @SerialName("language") val language: String? = null,
    @SerialName("original_title") val originalTitle: String? = null,
    @SerialName("languages") val languages: List<String> = emptyList(),
    @SerialName("available_translations") val availableTranslations: List<String> = emptyList(),
    @SerialName("subgenres") val subgenres: List<String> = emptyList(),
    @SerialName("comment_count") val commentCount: Int? = null,
    @SerialName("last_aired") val lastAired: Instant? = null,
    @SerialName("ending") val ending: String? = null,
    @SerialName("total_runtime") val totalRuntime: Int? = null,
    @SerialName("updated_at") val updatedAt: Instant? = null,
    @SerialName("colors") val colors: TraktColors? = null,
    @SerialName("social_ids") val socialIds: TraktSocialIds? = null,
    @SerialName("images") val images: TraktMediaImages? = null,
)

@Serializable
data class TraktAirs(
    @SerialName("day") val day: String? = null,
    @SerialName("time") val time: String? = null,
    @SerialName("timezone") val timezone: String? = null,
)

@Serializable
enum class TraktShowStatus(
    val value: String,
) {
    @SerialName("returning series")
    RETURNING_SERIES("returning series"),

    @SerialName("continuing")
    CONTINUING("continuing"),

    @SerialName("in production")
    IN_PRODUCTION("in production"),

    @SerialName("planned")
    PLANNED("planned"),

    @SerialName("upcoming")
    UPCOMING("upcoming"),

    @SerialName("pilot")
    PILOT("pilot"),

    @SerialName("canceled")
    CANCELED("canceled"),

    @SerialName("ended")
    ENDED("ended"),
}

@Serializable
data class TraktShowCounts(
    @SerialName("watcher_count") val watcherCount: Int? = null,
    @SerialName("play_count") val playCount: Int? = null,
    @SerialName("collected_count") val collectedCount: Int? = null,
    @SerialName("collector_count") val collectorCount: Int? = null,
    @SerialName("show") val show: TraktShow? = null,
)

@Serializable
data class TraktShowCertification(
    @SerialName("certification") val certification: String? = null,
    @SerialName("country") val country: String? = null,
)

@Serializable
data class TraktTrendingShow(
    @SerialName("show") val show: TraktShow? = null,
    @SerialName("watchers") val watchers: Int? = null,
)

@Serializable
data class TraktAnticipatedShow(
    @SerialName("show") val show: TraktShow? = null,
    @SerialName("list_count") val listCount: Int? = null,
)

@Serializable
data class TraktFavoritedShow(
    @SerialName("user_count") val userCount: Int = 0,
    @SerialName("show") val show: TraktShow? = null,
)

@Serializable
data class TraktShowUpdate(
    @SerialName("updated_at") val updatedAt: Instant,
    @SerialName("show") val show: TraktShow,
)

@Serializable
data class TraktShowProgress(
    @SerialName("aired") val aired: Int = 0,
    @SerialName("completed") val completed: Int = 0,
    @SerialName("last_watched_at") val lastWatchedAt: Instant? = null,
    @SerialName("reset_at") val resetAt: Instant? = null,
    @SerialName("seasons") val seasons: List<TraktSeasonProgress> = emptyList(),
    @SerialName("hidden_seasons") val hiddenSeasons: List<TraktSeason> = emptyList(),
    @SerialName("next_episode") val nextEpisode: TraktEpisode? = null,
    @SerialName("last_episode") val lastEpisode: TraktEpisode? = null,
    @SerialName("stats") val stats: TraktProgressStats? = null,
    @SerialName("last_collected_at") val lastCollectedAt: Instant? = null,
)

/**
 * Progress of one show in a list; [TraktShowProgress.seasons] is empty there.
 */
@Serializable
data class TraktShowProgressItem(
    @SerialName("show") val show: TraktShow? = null,
    @SerialName("progress") val progress: TraktShowProgress? = null,
)

@Serializable
data class TraktProgressReset(
    @SerialName("reset_at") val resetAt: Instant? = null,
)

@Serializable
data class TraktSeasonProgress(
    @SerialName("number") val number: Int,
    @SerialName("title") val title: String? = null,
    @SerialName("aired") val aired: Int = 0,
    @SerialName("completed") val completed: Int = 0,
    @SerialName("episodes") val episodes: List<TraktEpisodeProgress> = emptyList(),
    @SerialName("stats") val stats: TraktProgressStats? = null,
)

@Serializable
data class TraktEpisodeProgress(
    @SerialName("number") val number: Int,
    @SerialName("completed") val completed: Boolean = false,
    @SerialName("last_watched_at") val lastWatchedAt: Instant? = null,
    @SerialName("stats") val stats: TraktProgressStats? = null,
    @SerialName("collected_at") val collectedAt: Instant? = null,
)

@Serializable
data class TraktProgressStats(
    @SerialName("play_count") val playCount: Int = 0,
    @SerialName("minutes_watched") val minutesWatched: Int = 0,
    @SerialName("minutes_left") val minutesLeft: Int? = null,
)
