# Close the gaps between the library and Trakt's REST API

**Source:** `https://developer.trakt.tv/openapi.json` (333 operations, read 2026-12-22), checked with
live read-only requests. **Version:** stays at 1.19.0, which is not published yet.

## Scenarios

None — a client library; the reader of the result is app code, not a user on a screen.

## Requirements

- **R1** Every path the library sends exists in Trakt's spec. Today `getMyStreaming` and
  `getAllStreaming` request `calendars/{target}/movies/streaming` (404 live; the spec has
  `calendars/{target}/streaming`), and `addFavorites`/`removeFavorites` post to `users/me/favorites`,
  which the spec does not have (`sync/favorites` is the documented path).
- **R2** Titles expose videos, sentiments, the favorited charts, updated ids and one season's details.
  The played, watched, collected and favorited charts take a period; without one Trakt uses `weekly`.
- **R3** Search returns people and lists, and supports exact matches. Movies and shows can be read
  mixed (`media/*`, `calendars/{target}/media`).
- **R4** People expose updates, updated ids and the episodes they worked on in a show.
- **R5** Comments and lists expose who liked them; comments expose reactions (read, add, remove) and
  can be reported. A user's comments and reactions can be read.
- **R6** Progress across all shows (`up_next`, `watched`), collection progress of one show, and
  resetting or restoring a show's watched progress.
- **R7** Watchlist and favorites can be reordered and an entry's notes or rank changed; collected
  episodes and the minimal collection maps can be read.
- **R8** Users can be blocked and unblocked, sent follow requests, collaborations and dropped shows
  read, and another user's list liked, unliked and its item edited.
- **R9** Every public API method is called by at least one JVM test that fails on a wrong path.
- **R10** README and CLAUDE.md name the current version, the live docs and what is covered.

## Design decisions

- One method per operation in the existing `Trakt*Api` class of its first path segment; a new class
  only for `media` (`TraktMediaApi`, exposed as `Trakt.media`).
- Existing signatures stay source compatible. New parameters go last with a default.
- `TraktMediaType` gets no `person`/`list` entry, because apps match on it exhaustively. People and
  lists get their own result types (`TraktPersonSearchResult`, `TraktListSearchResult`).
- Response fields are nullable or defaulted, as in every model here: the spec marks fields as
  required that live responses leave out.
- Paged endpoints return `TraktPage<T>` through `bodyPage()`. Writes without a response body return
  `Unit`.
- Fixtures are trimmed live responses in `recorded/`. Other people's names, usernames, avatars and
  locations are replaced before they are saved. OAuth endpoints have no recorded response, so their
  fixtures follow the spec's schema and live in the folder of the area (`sync/`, `users/`, `shows/`).

## Not shipping

- The 33 operations Trakt limits to official apps: watchnow, awards, year and month in review,
  social activity, avatar and cover upload, syncs, younify. Live answer: 403 or
  `official_app_required`.
- `media/popular`: its items don't say whether they are a movie or a show.
- Smart lists: no public one was found to check the models against.
- `up_next_nitro` (same shape as `up_next`), recent searches, `PUT /users/settings`, JustWatch
  refresh, `team`, and reports other than for comments.
- No publish, no push, no change in any app.

## Steps

- [x] **S1** Fix the streaming calendar and favorites paths (R1)
- [x] **S2** Title extras: videos, sentiments, favorited, updated ids, chart periods, season info (R2)
- [x] **S3** People and list search, exact search, `TraktMediaApi`, media calendars (R3)
- [x] **S4** People updates and show episodes (R4)
- [x] **S5** Likes, reactions and comment reports (R5)
- [ ] **S6** Progress across shows, collection progress, reset (R6)
- [ ] **S7** Reorder and edit watchlist and favorites, collected episodes, minimal collection (R7)
- [ ] **S8** Blocking, follow requests, collaborations, dropped shows, list likes and items (R8)
- [ ] **S9** Tests for the existing methods that have none (R9)
- [ ] **S10** README and CLAUDE.md (R10)

## Required evidence

- R1–R8: a JVM test per new or fixed method; `mockHttpClient` fails on any other path.
- R9: the method list of `lib/src/commonMain/**/*Api.kt` compared with the calls in `lib/src/jvmTest`
  reports no untested method.
- Every step: `./gradlew jvmTest compileKotlinIosSimulatorArm64 compileKotlinJs` is green before its
  commit.

## Allowed paths

`lib/src/commonMain/**`, `lib/src/jvmTest/**`, `README.md`, `CLAUDE.md`, `specs/rest-api-gaps.md`
