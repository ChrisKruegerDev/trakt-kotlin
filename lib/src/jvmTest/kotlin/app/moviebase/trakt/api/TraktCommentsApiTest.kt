package app.moviebase.trakt.api

import app.moviebase.trakt.core.NO_CONTENT
import app.moviebase.trakt.core.mockHttpClient
import app.moviebase.trakt.model.TraktCommentReport
import app.moviebase.trakt.model.TraktCommentReportReason
import app.moviebase.trakt.model.TraktMediaType
import app.moviebase.trakt.model.TraktPostComment
import app.moviebase.trakt.model.TraktReactionType
import com.google.common.truth.Truth.assertThat
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktCommentsApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "comments/recent/reviews/movies?include_replies=false&page=1&limit=2" to "recorded/comments_recent.json",
                    "comments/updates/all/shows?page=1&limit=2" to "recorded/comments_updates.json",
                    "comments/1035361/likes?page=1&limit=2" to "recorded/comment_likes.json",
                    "comments/1035361/reactions?page=1&limit=2" to "recorded/comment_reactions.json",
                    "comments/1035361/reactions/summary" to "recorded/comment_reaction_summary.json",
                    "comments/1035361" to "comments/comment.json",
                    "comments/1035361/replies" to "comments/replies.json",
                ),
        )

    val classToTest = TraktCommentsApi(client)

    @Test
    fun `it can fetch a comment`() =
        runTest {
            val comment = classToTest.getComment(1035361)

            assertThat(comment.id).isEqualTo(1035361)
            assertThat(comment.parentId).isEqualTo(0)
            assertThat(comment.replies).isEqualTo(2)
            assertThat(comment.user?.ids?.slug).isEqualTo("dinismiguel")
        }

    @Test
    fun `it can fetch the replies of a comment`() =
        runTest {
            val replies = classToTest.getCommentReplies(1035361)

            assertThat(replies).hasSize(2)
            assertThat(replies.map { it.parentId }).containsExactly(1035361, 1035361)
        }

    @Test
    fun `it decodes the trending feed with the item each comment belongs to`() =
        runTest {
            val feedClient = mockHttpClient(mapOf("comments/trending?page=1&limit=10" to "comments/trending.json"))

            val feed = TraktCommentsApi(feedClient).getTrending()

            assertThat(feed.map { it.comment?.id }).containsExactly(665578, 1041365, 1041419).inOrder()
            assertThat(feed[0].list).isNotNull()
            assertThat(feed[1].type).isEqualTo(TraktMediaType.EPISODE)
            assertThat(feed[1].show).isNotNull()
        }

    @Test
    fun `it filters the trending feed by media type`() =
        runTest {
            val feedClient = mockHttpClient(mapOf("comments/trending/all/movies?page=1&limit=10" to "comments/trending_movies.json"))

            val feed = TraktCommentsApi(feedClient).getTrending(type = TraktMediaType.MOVIE)

            assertThat(feed.map { it.type }.toSet()).containsExactly(TraktMediaType.MOVIE)
            assertThat(feed.first().movie?.title).isEqualTo("Project Hail Mary")
            assertThat(feed.first().comment?.id).isEqualTo(935888)
        }

    @Test
    fun `posting a reply returns the created reply`() =
        runTest {
            val postClient = mockHttpClient(mapOf("comments/1035361/replies" to "comments/reply_posted.json"))

            val reply = TraktCommentsApi(postClient).postCommentReplies(
                id = 1035361,
                comment = TraktPostComment(comment = "yes totally agree with this", spoiler = false),
            )

            assertThat(reply.id).isEqualTo(1047850)
            assertThat(reply.parentId).isEqualTo(1035361)
            assertThat(reply.comment).isEqualTo("yes totally agree with this")
        }

    @Test
    fun `it can fetch who liked a comment`() =
        runTest {
            val likes = classToTest.getLikes(1035361, limit = 2).items

            assertThat(likes).hasSize(2)
            assertThat(likes.first().likedAt).isEqualTo(Instant.parse("2026-08-28T00:54:13Z"))
            assertThat(likes.first().user?.userName).isNotEmpty()
        }

    @Test
    fun `it can fetch the reactions to a comment`() =
        runTest {
            val reaction = classToTest.getReactions(1035361, limit = 2).items.first()
            val summary = classToTest.getReactionSummary(1035361)

            assertThat(reaction.reaction?.type).isEqualTo(TraktReactionType.LIKE)
            assertThat(reaction.user).isNotNull()
            assertThat(summary.reactionCount).isEqualTo(23)
            assertThat(summary.distribution[TraktReactionType.LOVE.value]).isEqualTo(3)
        }

    @Test
    fun `it adds and removes a reaction`() =
        runTest {
            val requests = mutableListOf<String>()
            val comments = TraktCommentsApi(mockHttpClient(mapOf("comments/1/reactions/bravo" to NO_CONTENT), requests))

            comments.addReaction(1, TraktReactionType.BRAVO)
            comments.removeReaction(1, TraktReactionType.BRAVO)

            assertThat(requests).containsExactly("POST comments/1/reactions/bravo", "DELETE comments/1/reactions/bravo").inOrder()
        }

    @Test
    fun `it reports a comment`() =
        runTest {
            val requests = mutableListOf<String>()
            val comments = TraktCommentsApi(mockHttpClient(mapOf("comments/1/report" to NO_CONTENT), requests))

            comments.reportComment(1, TraktCommentReport(TraktCommentReportReason.TOO_SHORT, "one word"))

            assertThat(requests).containsExactly("""POST comments/1/report {"reason":"too_short","message":"one word"}""")
        }

    @Test
    fun `it can fetch recent and updated comments`() =
        runTest {
            val recent = classToTest.getRecent("reviews", TraktMediaType.MOVIE, includeReplies = false, limit = 2)
            val updated = classToTest.getUpdates("all", TraktMediaType.SHOW, limit = 2)

            assertThat(recent.first().movie?.title).isEqualTo("2001: A Space Odyssey")
            assertThat(updated.first().show?.title).isEqualTo("The Wonderfully Weird World of Gumball")
            assertThat(updated.first().comment?.id).isEqualTo(1182012)
        }
}
