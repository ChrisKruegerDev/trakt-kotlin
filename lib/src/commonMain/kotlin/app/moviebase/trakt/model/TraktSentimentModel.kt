package app.moviebase.trakt.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

/**
 * What people liked and disliked about a title, summarized by Trakt from its comments.
 */
@Serializable
data class TraktSentiments(
    @SerialName("good") val good: List<TraktSentiment> = emptyList(),
    @SerialName("bad") val bad: List<TraktSentiment> = emptyList(),
    @SerialName("analyzed_at") val analyzedAt: Instant? = null,
    @SerialName("comment_count") val commentCount: Int = 0,
)

@Serializable
data class TraktSentiment(
    @SerialName("sentiment") val sentiment: String? = null,
    @SerialName("comment_ids") val commentIds: List<Int> = emptyList(),
)
