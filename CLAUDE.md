# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build and Development Commands

### Building the Project
```bash
# Build the entire project
./gradlew build

# Assemble without running tests
./gradlew assemble

# Clean build outputs
./gradlew clean
```

### Running Tests
```bash
# Run all tests
./gradlew allTests

# Run JVM tests only
./gradlew jvmTest

# Run specific platform tests
./gradlew jsTest           # JavaScript tests
./gradlew iosX64Test       # iOS X64 tests
./gradlew iosSimulatorArm64Test  # iOS Simulator ARM64 tests
```

### Code Quality
```bash
# Run all checks (tests only)
./gradlew check
```

## Architecture Overview

This is a Kotlin Multiplatform library for the Trakt API, supporting JVM, JavaScript, and iOS platforms.

### Key Components

1. **Main Entry Point**: `Trakt` class (lib/src/commonMain/kotlin/app/moviebase/trakt/Trakt.kt:26)
   - Factory function with DSL configuration
   - Lazy-loaded API endpoints
   - HTTP client configuration with interceptors

2. **API Structure**: Each API category has its own class in `app.moviebase.trakt.api`:
   - `TraktMoviesApi` - Movie-related endpoints
   - `TraktShowsApi` - TV show endpoints
   - `TraktSeasonsApi` - Season endpoints
   - `TraktEpisodesApi` - Episode endpoints
   - `TraktSearchApi` - Search functionality
   - `TraktMediaApi` - Movies and shows in one list
   - `TraktPeopleApi`, `TraktListsApi`, `TraktCommentsApi`, `TraktNotesApi`
   - `TraktCalendarsApi`, `TraktScrobbleApi`, `TraktCheckinApi`, `TraktRecommendationsApi`
   - `TraktUsersApi` - User-related operations
   - `TraktSyncApi` - Synchronization features
   - `TraktAuthApi` - Authentication handling

3. **Core Infrastructure**:
   - `HttpClientFactory` - Creates configured Ktor HTTP clients
   - `TraktClientConfig` - Configuration DSL for client setup
   - Request interceptors for API key and version headers
   - JSON serialization with kotlinx-serialization

4. **Platform-Specific Implementations**:
   - JVM: Uses OkHttp engine
   - iOS: Uses Darwin engine
   - JS: Browser and Node.js support

### Dependency Management

The project uses Gradle version catalogs (gradle/libs.versions.toml) for dependency management:
- Kotlin 2.4.10
- Ktor 3.5.1 for HTTP client
- kotlinx-serialization 1.11.0
- kotlinx-datetime 0.8.0

### Testing Approach

- Unit tests in `jvmTest` using JUnit 5 and Google Truth
- `TraktShowIntegrationTest` and `TraktAccountIntegrationTest` call the live API and are `@Disabled`
- `mockHttpClient(responses, requests)` answers from fixtures by URL; pass `requests` to assert the method and body of a write
- Test fixtures for mocked responses in `src/jvmTest/resources/trakt/`
- `recorded/` holds live responses; replace the identity of other members before adding one

### API Reference

- Docs: https://developer.trakt.tv (the old apiary pages are outdated)
- Known gaps and what is left out on purpose: `specs/rest-api-gaps.md`
