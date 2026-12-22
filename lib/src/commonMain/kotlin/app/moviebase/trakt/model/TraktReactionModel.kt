package app.moviebase.trakt.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
enum class TraktReactionType(
    val value: String,
) {
    @SerialName("like")
    LIKE("like"),

    @SerialName("dislike")
    DISLIKE("dislike"),

    @SerialName("love")
    LOVE("love"),

    @SerialName("laugh")
    LAUGH("laugh"),

    @SerialName("shocked")
    SHOCKED("shocked"),

    @SerialName("bravo")
    BRAVO("bravo"),

    @SerialName("spoiler")
    SPOILER("spoiler"),
}

@Serializable
data class TraktReaction(
    @SerialName("type") val type: TraktReactionType? = null,
    @SerialName("emoji") val emoji: String? = null,
)

@Serializable
data class TraktCommentReaction(
    @SerialName("reacted_at") val reactedAt: Instant? = null,
    @SerialName("reaction") val reaction: TraktReaction? = null,
    @SerialName("user") val user: TraktUser? = null,
)

/**
 * [distribution] counts the reactions by [TraktReactionType.value].
 */
@Serializable
data class TraktReactionSummary(
    @SerialName("reaction_count") val reactionCount: Int = 0,
    @SerialName("user_count") val userCount: Int = 0,
    @SerialName("distribution") val distribution: Map<String, Int> = emptyMap(),
)

/**
 * A comment the authenticated user reacted to.
 */
@Serializable
data class TraktReactedComment(
    @SerialName("reacted_at") val reactedAt: Instant? = null,
    @SerialName("reaction") val reaction: TraktReaction? = null,
    @SerialName("comment") val comment: TraktComment? = null,
)
