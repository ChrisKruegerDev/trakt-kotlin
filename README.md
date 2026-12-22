[Website](https://www.trakt.tv) |
[Support](https://support.trakt.tv/support/home) |
[Documentation](https://trakt.docs.apiary.io/)

<a href="https://www.trakt.tv"><img alt="Trakt" src="doc/images/trakt-wide-red-black.svg" width="300"></a>

***Track and discover your TV shows and movies with Trakt.***

[![Maven Central](https://img.shields.io/maven-central/v/app.moviebase/trakt-api?label=Maven%20Central)](https://central.sonatype.com/artifact/app.moviebase/trakt-api/)
![Github Actions](https://github.com/ChrisKruegerDev/trakt-kotlin/actions/workflows/build.yml/badge.svg)
[![Issues](https://img.shields.io/github/issues/ChrisKruegerDev/trakt-kotlin)](https://github.com/ChrisKruegerDev/tmdb-api/issues)
[![Kotlin](https://img.shields.io/badge/kotlin-2.0.21-blue.svg?logo=kotlin)](http://kotlinlang.org)
[![Gradle](https://img.shields.io/badge/Gradle-8-green?style=flat)](https://gradle.org)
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
    implementation("app.moviebase:trakt-api:1.0.0")
}
```

In Kotlin Multiplatform projects, add the dependency to your commonMain source-set dependencies.

```kotlin
commonMain {
    dependencies {
        implementation("app.moviebase:trakt-api:1.0.0")
    }
}
```

## Usage
Most of the library follows the possibilities and naming at the official [Trakt documentation](https://trakt.docs.apiary.io/).

### Configuration
Build up your Trakt instance to access the APIs. You can configure the entire HttpClient of ktor.

```kotlin
val trakt = Trakt {
    traktApiKey = "clientId"

    expectSuccess = false // if you want to disable exceptions
    useCache = true
    useTimeout = true
    maxRetriesOnException = 3 // retries when network calls throw an exception

    // add your own client
    httpClient(OkHttp) {
        engine {

        }
    }

    httpClient {
        // for custom HttpClient configuration
    }
}
```

### Get information
For getting basic information about a shows or other media content.

```kotlin
val trakt = Trakt("clientId")
val traktShow = trakt.shows.getSummary(traktSlug = "vikings")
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
Search for TV shows by a query.

```kotlin
val trakt = Trakt("clientId")
val showPageResult = trakt.search.search(
    searchType = TraktSearchType.TMDB,
    id = "63639",
    mediaType = TraktMediaType.SHOW
)
```

## Contributing 🤝
Please feel free to [open an issue](https://github.com/ChrisKruegerDev/trakt-kotlin/issues/new/choose) if you have any questions or suggestions. Or participate in the [discussion](https://github.com/ChrisKruegerDev/trakt-kotlin/discussions). If you want to contribute, please read the [contribution guidelines](https://github.com/ChrisKruegerDev/trakt-api/blob/main/CONTRIBUTING.md) for more information.

<br>

<hr>

*This library uses the Trakt but is not endorsed or certified by Trakt.*
