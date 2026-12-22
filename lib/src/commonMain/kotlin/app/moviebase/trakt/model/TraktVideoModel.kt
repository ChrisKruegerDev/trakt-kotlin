package app.moviebase.trakt.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class TraktVideo(
    @SerialName("title") val title: String? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("site") val site: String? = null,
    @SerialName("type") val type: String? = null,
    @SerialName("size") val size: Int? = null,
    @SerialName("official") val official: Boolean = false,
    @SerialName("published_at") val publishedAt: Instant? = null,
    @SerialName("country") val country: String? = null,
    @SerialName("language") val language: String? = null,
)
