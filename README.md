[Website](https://www.trakt.tv) |
[Support](https://support.trakt.tv/support/home) |
[Documentation](https://developer.trakt.tv/)

<a href="https://www.trakt.tv"><img alt="Trakt" src="doc/images/trakt-wide-red-black.svg" width="300"></a>

***Track and discover your TV shows and movies with Trakt.***

[![Maven Central](https://img.shields.io/maven-central/v/app.moviebase/trakt-api?label=Maven%20Central)](https://central.sonatype.com/artifact/app.moviebase/trakt-api/)
[![Issues](https://img.shields.io/github/issues/ChrisKruegerDev/trakt-kotlin)](https://github.com/ChrisKruegerDev/trakt-kotlin/issues)
[![Kotlin](https://img.shields.io/badge/kotlin-2.4.10-blue.svg?logo=kotlin)](http://kotlinlang.org)
[![Gradle](https://img.shields.io/badge/Gradle-9-green?style=flat)](https://gradle.org)
[![GitHub License](https://img.shields.io/badge/license-Apache%20License%202.0-blue.svg?style=flat)](http://www.apache.org/licenses/LICENSE-2.0)
[![GitHub Account](https://img.shields.io/static/v1?label=GitHub&message=chrisnkrueger&color=C51162)](https://github.com/ChrisKruegerDev)

<hr>

# Trakt Kotlin

Trakt Kotlin is a **Kotlin Multiplatform** library for tracking your series and movies.

* Written in Kotlin native with ktor from the ground up.
* Support for Android, iOS, desktop, and web applications.
* High customizable HttpClient configuration

Sample projects:

* [Moviebase](https://play.google.com/store/apps/details?id=com.moviebase)
* [tivi](https://github.com/chrisbanes/tivi)

## Setup

The library is available on Maven Central.

### Gradle

Add the Maven Central repository if it is not already there.

```kotlin
repositories {
    mavenCentral()
}
```

To use the library in a single-platform project, add a dependency.

```kotlin
dependencies {
    implementation("app.moviebase:trakt-api:1.19.0")
}
```

In Kotlin Multiplatform projects, add the dependency to your commonMain source-set dependencies.

```kotlin
commonMain {
    dependencies {
        implementation("app.moviebase:trakt-api:1.19.0")
    }
}
```

## Usage
Most of the library follows the possibilities and naming at the official [Trakt documentation](https://developer.trakt.tv/).

### Configuration
Build up your Trakt instance to access the APIs. You can configure the entire HttpClient of ktor.

```kotlin
val trakt = Trakt {
    clientId = "clientId"
    clientSecret = "clientSecret" // only needed to sign users in

    useCache = true
    useTimeout = true
    maxRequestRetries = 3 // retries timeouts, 429 and 5xx; null turns it off

    // use your own engine
    httpClient(OkHttp) {
        engine {

        }
    }

    // or configure the default HttpClient
    httpClient {

    }
}
```

### Sign in
`trakt.auth` covers the OAuth code flow (with optional PKCE) and the device flow. Hand the tokens to the
client through `userAuthentication`; it sends them with every request and refreshes them once they expire.

```kotlin
val trakt = Trakt {
    clientId = "clientId"
    clientSecret = "clientSecret"

    userAuthentication {
        loadTokens { BearerTokens("accessToken", "refreshToken") }
        refreshTokens {
            val token = Trakt {
                clientId = "clientId"
                clientSecret = "clientSecret"
            }.auth.requestRefreshToken("redirectUri", oldTokens?.refreshToken.orEmpty())
            // store the new tokens here, Trakt accepts each refresh token only once
            BearerTokens(token.accessToken.orEmpty(), token.refreshToken)
        }
    }
}
```

### What is covered

| Property | Covers |
|----------|--------|
| `movies`, `shows`, `seasons`, `episodes`, `people` | details, charts, ratings, translations, videos, sentiments, credits, updates |
| `media` | movies and shows in one list: trending, anticipated |
| `search` | text, exact, people, lists, id lookup |
| `calendars` | personal and global calendars, streaming and hot releases |
| `sync` | history, watched, collection, ratings, watchlist, favorites, progress, up next, playback |
| `users` | profile, settings, lists, follows, blocking, hidden items, comments, notes, stats |
| `lists`, `comments`, `notes` | public lists, comments with likes, reactions and reports, private notes |
| `scrobble`, `checkin`, `recommendations` | now watching and personal recommendations |
| `auth` | OAuth code flow, device flow, refresh, revoke |
| `genres`, `certifications`, `countries`, `languages`, `networks` | reference data |

Not covered are the endpoints Trakt reserves for its own apps, such as streaming links (`watchnow`), and
smart lists.

### Get information
For getting basic information about a shows or other media content.

```kotlin
val trakt = Trakt("clientId")
val traktShow = trakt.shows.getSummary("vikings")
```

### Images
Movies, shows, seasons, episodes and people carry `images` when you request `TraktExtended.FULL`.
Trakt returns the URLs without a scheme and blocks hotlinking, so prepend `https://` and cache the files.

```kotlin
val movie = trakt.movies.getSummary("tron-legacy-2010", TraktExtended.FULL)
val posterUrl = movie.images?.poster?.firstOrNull()?.let { "https://$it" }
```

### Ratings
`getRating` returns Trakt's own score. Passing `TraktExtended.ALL` adds the external sources —
TMDB, IMDb, Metascore, Rotten Tomatoes, Letterboxd and MyAnimeList — each with its own `rating`,
`votes` and `link`.

```kotlin
val rating = trakt.movies.getRating("tron-legacy-2010", TraktExtended.ALL)

rating.resolvedRating      // 7.18649 — Trakt's own score
rating.imdb?.rating        // 6.8 on a 0-10 scale
rating.rottenTomatoes?.rating  // 51 on a 0-100 scale, with `state` and `userRating`
rating.letterboxd?.rating  // 3.26 on a 0-5 scale
```

`extended=all` moves Trakt's own score into a nested object and omits the flat `rating`/`votes`
fields, so read it through `resolvedRating`/`resolvedVotes` — the flat properties report `0.0`/`0`
for such a response. Every source is independently nullable and each uses its own scale; the library
returns raw values and leaves normalisation to the caller.

### Search
Search by text, or look up an id from TMDB, IMDb or TVDB.

```kotlin
val shows = trakt.search.searchTextQueryShow(TraktSearchQuery(query = "vikings", page = 1, limit = 10))

val results = trakt.search.searchIdLookup(
    idType = TraktIdType.TMDB,
    id = "63639",
    searchType = TraktSearchType.SHOW,
)
```

### Sync
Reading and changing a user's data needs a signed-in user.

```kotlin
val movie = TraktSyncMovie(ids = TraktItemIds(tmdb = 20526))
trakt.sync.addToWatchlist(TraktSyncItems(movies = listOf(movie)))

val upNext = trakt.sync.getUpNext(limit = 20).items
```

### Paging
Methods that return a `TraktPage` carry the page numbers Trakt sends along with the `items`.

```kotlin
var page = 1
do {
    val result = trakt.sync.getWatchlistMoviesPage(page = page, limit = 100)
    println(result.items)
} while (page++ < (result.pageCount ?: 1))
```

### Errors
Every response outside 2xx throws a `TraktException`.

```kotlin
try {
    trakt.shows.getSummary("vikings")
} catch (e: TraktException) {
    when {
        e.isNotFound -> println("no such show")
        e.isUnauthorized -> println("sign in again")
        e.isVipOnly -> println("VIP members only: ${e.upgradeUrl}")
        e.isRateLimited -> println("try again in ${e.retryAfter}")
    }
}
```

## Contributing 🤝
Please feel free to [open an issue](https://github.com/ChrisKruegerDev/trakt-kotlin/issues/new/choose) if you have any questions or suggestions. Or participate in the [discussion](https://github.com/ChrisKruegerDev/trakt-kotlin/discussions). If you want to contribute, please read the [contribution guidelines](https://github.com/ChrisKruegerDev/trakt-kotlin/blob/main/CONTRIBUTING.md) for more information.

<br>

<hr>

*This library uses the Trakt but is not endorsed or certified by Trakt.*
