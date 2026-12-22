package app.moviebase.trakt.api

import app.moviebase.trakt.core.NO_CONTENT
import app.moviebase.trakt.core.mockHttpClient
import app.moviebase.trakt.model.TraktListItemType
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TraktListsApiTest {
    val client =
        mockHttpClient(
            responses =
                mapOf(
                    "lists/42/comments/likes?page=1&limit=10" to "comments/replies.json",
                    "lists/popular/personal?page=1&limit=1" to "recorded/lists_popular_personal.json",
                    "lists/trending/official?page=1&limit=1" to "recorded/lists_popular_personal.json",
                    "lists/best-sci-fi-movies/likes?page=1&limit=2" to "recorded/list_likes.json",
                    "lists/trending?page=1&limit=10" to "lists/trending.json",
                    "lists/popular?page=1&limit=10" to "lists/popular.json",
                    "lists/best-sci-fi-movies" to "lists/list.json",
                    "lists/best-sci-fi-movies/items?page=1&limit=10" to "lists/items.json",
                ),
        )

    val classToTest = TraktListsApi(client)

    @Test
    fun `it can fetch trending lists`() =
        runTest {
            val lists = classToTest.getTrending()

            assertThat(lists).isNotEmpty()
            val first = lists.first()
            assertThat(first.likeCount).isEqualTo(125)
            assertThat(first.commentCount).isEqualTo(15)
            assertThat(first.list?.name).isEqualTo("Best Sci-Fi Movies")
        }

    @Test
    fun `it can fetch popular lists`() =
        runTest {
            val lists = classToTest.getPopular()

            assertThat(lists).isNotEmpty()
            val first = lists.first()
            assertThat(first.likeCount).isEqualTo(500)
            assertThat(first.list?.name).isEqualTo("Marvel Cinematic Universe")
        }

    @Test
    fun `it can fetch a single list`() =
        runTest {
            val list = classToTest.getList("best-sci-fi-movies")

            assertThat(list.name).isEqualTo("Best Sci-Fi Movies")
            assertThat(list.ids?.slug).isEqualTo("best-sci-fi-movies")
        }

    @Test
    fun `it can fetch list items`() =
        runTest {
            val items = classToTest.getListItems("best-sci-fi-movies")

            assertThat(items).isNotEmpty()
            val first = items.first()
            assertThat(first.rank).isEqualTo(1)
            assertThat(first.type).isEqualTo(TraktListItemType.MOVIE)
            assertThat(first.movie).isNotNull()
        }

    @Test
    fun `it can fetch lists of one type`() =
        runTest {
            assertThat(classToTest.getPopular(limit = 1, type = "personal").single().likeCount).isEqualTo(6367)
            assertThat(classToTest.getTrending(limit = 1, type = "official")).hasSize(1)
        }

    @Test
    fun `it can fetch who liked a list`() =
        runTest {
            val like = classToTest.getLikes("best-sci-fi-movies", limit = 2).items.first()

            assertThat(like.likedAt).isNotNull()
            assertThat(like.user?.userName).isNotEmpty()
        }

    @Test
    fun `it can fetch the comments of a list`() =
        runTest {
            assertThat(classToTest.getListComments("42", sort = "likes")).hasSize(2)
        }

    @Test
    fun `it likes and unlikes a list`() =
        runTest {
            val requests = mutableListOf<String>()
            val lists = TraktListsApi(mockHttpClient(mapOf("lists/42/like" to NO_CONTENT), requests))

            lists.likeList("42")
            lists.unlikeList("42")

            assertThat(requests).containsExactly("POST lists/42/like", "DELETE lists/42/like").inOrder()
        }
}
