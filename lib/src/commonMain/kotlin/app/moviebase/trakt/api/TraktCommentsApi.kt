package app.moviebase.trakt.api

import app.moviebase.trakt.TraktExtended
import app.moviebase.trakt.core.TraktPage
import app.moviebase.trakt.core.bodyPage
import app.moviebase.trakt.core.endPoint
import app.moviebase.trakt.core.parameterExtended
import app.moviebase.trakt.core.parameterLimit
import app.moviebase.trakt.core.parameterPage
import app.moviebase.trakt.model.TraktComment
import app.moviebase.trakt.model.TraktCommentItem
import app.moviebase.trakt.model.TraktCommentReaction
import app.moviebase.trakt.model.TraktCommentReport
import app.moviebase.trakt.model.TraktMediaType
import app.moviebase.trakt.model.TraktPostComment
import app.moviebase.trakt.model.TraktReactionSummary
import app.moviebase.trakt.model.TraktReactionType
import app.moviebase.trakt.model.TraktUserLike
import app.moviebase.trakt.model.pathSegment
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class TraktCommentsApi(
    private val client: HttpClient,
) {
    suspend fun postComment(comment: TraktPostComment): TraktComment = client.post {
        endPoint("comments")
        contentType(ContentType.Application.Json)
        setBody(comment)
    }.body()

    suspend fun updateComment(
        id: Int,
        comment: TraktPostComment,
    ): TraktComment = client.put {
        endPoint("comments", id.toString())
        contentType(ContentType.Application.Json)
        setBody(comment)
    }.body()

    suspend fun getComment(id: Int): TraktComment = client.get {
        endPoint("comments", id.toString())
    }.body()

    /**
     * Returns the media item attached to a comment.
     */
    suspend fun getCommentItem(id: Int): TraktCommentItem = client.get {
        endPoint("comments", id.toString(), "item")
    }.body()

    suspend fun deleteComment(id: Int) {
        client.delete {
            endPoint("comments", id.toString())
        }
    }

    suspend fun getCommentReplies(id: Int): List<TraktComment> = client.get {
        endPoint("comments", id.toString(), "replies")
    }.body()

    suspend fun postCommentReplies(
        id: Int,
        comment: TraktPostComment,
    ): TraktComment = client.post {
        endPoint("comments", id.toString(), "replies")
        contentType(ContentType.Application.Json)
        setBody(comment)
    }.body()

    suspend fun likeComment(id: Int) = client.post {
        endPoint("comments", id.toString(), "like")
    }

    suspend fun unlikeComment(id: Int) = client.delete {
        endPoint("comments", id.toString(), "like")
    }

    suspend fun getLikes(
        id: Int,
        page: Int = 1,
        limit: Int = 10,
    ): TraktPage<TraktUserLike> = client.get {
        endPoint("comments", id.toString(), "likes")
        parameterPage(page)
        parameterLimit(limit)
    }.bodyPage()

    suspend fun getReactions(
        id: Int,
        page: Int = 1,
        limit: Int = 10,
        extended: TraktExtended? = null,
    ): TraktPage<TraktCommentReaction> = client.get {
        endPoint("comments", id.toString(), "reactions")
        parameterPage(page)
        parameterLimit(limit)
        extended?.let { parameterExtended(it) }
    }.bodyPage()

    suspend fun getReactionSummary(id: Int): TraktReactionSummary = client.get {
        endPoint("comments", id.toString(), "reactions", "summary")
    }.body()

    suspend fun addReaction(
        id: Int,
        type: TraktReactionType,
    ) {
        client.post {
            endPoint("comments", id.toString(), "reactions", type.value)
        }
    }

    suspend fun removeReaction(
        id: Int,
        type: TraktReactionType,
    ) {
        client.delete {
            endPoint("comments", id.toString(), "reactions", type.value)
        }
    }

    suspend fun reportComment(
        id: Int,
        report: TraktCommentReport,
    ) {
        client.post {
            endPoint("comments", id.toString(), "report")
            contentType(ContentType.Application.Json)
            setBody(report)
        }
    }

    suspend fun getTrending(
        commentType: String? = null,
        type: TraktMediaType? = null,
        includeReplies: Boolean? = null,
        page: Int = 1,
        limit: Int = 10,
    ): List<TraktCommentItem> = client.get {
        endPointComments("trending", commentType, type)
        includeReplies?.let { parameter("include_replies", it) }
        parameterPage(page)
        parameterLimit(limit)
    }.body()

    suspend fun getRecent(
        commentType: String? = null,
        type: TraktMediaType? = null,
        includeReplies: Boolean? = null,
        page: Int = 1,
        limit: Int = 10,
    ): List<TraktCommentItem> = client.get {
        endPointComments("recent", commentType, type)
        includeReplies?.let { parameter("include_replies", it) }
        parameterPage(page)
        parameterLimit(limit)
    }.body()

    suspend fun getUpdates(
        commentType: String? = null,
        type: TraktMediaType? = null,
        includeReplies: Boolean? = null,
        page: Int = 1,
        limit: Int = 10,
    ): List<TraktCommentItem> = client.get {
        endPointComments("updates", commentType, type)
        includeReplies?.let { parameter("include_replies", it) }
        parameterPage(page)
        parameterLimit(limit)
    }.body()

    private fun HttpRequestBuilder.endPointComments(
        category: String,
        commentType: String?,
        type: TraktMediaType?,
    ) {
        val paths = buildList {
            add("comments")
            add(category)
            if (type != null) {
                add(commentType ?: "all")
                add(type.pathSegment)
            } else {
                commentType?.let { add(it) }
            }
        }
        endPoint(*paths.toTypedArray())
    }
}
