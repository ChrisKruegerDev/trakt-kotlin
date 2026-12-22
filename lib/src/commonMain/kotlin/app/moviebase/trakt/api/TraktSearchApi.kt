package app.moviebase.trakt.api

import app.moviebase.trakt.TraktExtended
import app.moviebase.trakt.core.endPoint
import app.moviebase.trakt.core.parameterExtended
import app.moviebase.trakt.core.parameterLimit
import app.moviebase.trakt.core.parameterPage
import app.moviebase.trakt.core.parameters
import app.moviebase.trakt.model.TraktIdType
import app.moviebase.trakt.model.TraktListSearchResult
import app.moviebase.trakt.model.TraktMediaType
import app.moviebase.trakt.model.TraktPersonSearchResult
import app.moviebase.trakt.model.TraktSearchQuery
import app.moviebase.trakt.model.TraktSearchResult
import app.moviebase.trakt.model.TraktSearchType
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class TraktSearchApi(
    private val client: HttpClient,
) {
    /**
     * Lookup items by their Trakt, IMDB, TMDB, TVDB, or TVRage ID.
     * URL example: /search/tmdb/:id?type=movie
     *
     * Movies, shows and episodes only: people come from [searchPersonIdLookup].
     *
     * @see [Search - ID Lookup](https://developer.trakt.tv/)
     */
    suspend fun searchIdLookup(
        idType: TraktIdType,
        id: String,
        searchType: TraktSearchType,
        extended: TraktExtended? = null,
        page: Int? = null,
        limit: Int? = null,
    ): List<TraktSearchResult> = client.get {
        endPointSearch(idType.value, id)
        parameter("type", searchType.value)
        extended?.let { parameterExtended(it) }
        page?.let { parameterPage(it) }
        limit?.let { parameterLimit(it) }
    }.body()

    suspend fun searchTextQuery(
        mediaType: TraktMediaType,
        searchQuery: TraktSearchQuery,
    ): List<TraktSearchResult> = client.get {
        endPointSearch(mediaType.value)
        parameters(searchQuery.parameters)
    }.body()

    suspend fun searchTextQueryMovie(searchQuery: TraktSearchQuery) = searchTextQuery(TraktMediaType.MOVIE, searchQuery)

    suspend fun searchTextQueryShow(searchQuery: TraktSearchQuery) = searchTextQuery(TraktMediaType.SHOW, searchQuery)

    /**
     * Titles whose name matches [title] exactly. Only [TraktMediaType.MOVIE] and [TraktMediaType.SHOW] are supported.
     */
    suspend fun searchExact(
        mediaType: TraktMediaType,
        title: String,
        extended: TraktExtended? = null,
    ): List<TraktSearchResult> = client.get {
        endPointSearch(mediaType.value, "exact")
        parameter("query", title)
        extended?.let { parameterExtended(it) }
    }.body()

    suspend fun searchPeople(searchQuery: TraktSearchQuery): List<TraktPersonSearchResult> = client.get {
        endPointSearch(TraktSearchType.PERSON.value)
        parameters(searchQuery.parameters)
    }.body()

    suspend fun searchLists(searchQuery: TraktSearchQuery): List<TraktListSearchResult> = client.get {
        endPointSearch(TraktSearchType.LIST.value)
        parameters(searchQuery.parameters)
    }.body()

    suspend fun searchPersonIdLookup(
        idType: TraktIdType,
        id: String,
        extended: TraktExtended? = null,
    ): List<TraktPersonSearchResult> = client.get {
        endPointSearch(idType.value, id)
        parameter("type", TraktSearchType.PERSON.value)
        extended?.let { parameterExtended(it) }
    }.body()

    private fun HttpRequestBuilder.endPointSearch(vararg paths: String) {
        endPoint("search", *paths)
    }
}
