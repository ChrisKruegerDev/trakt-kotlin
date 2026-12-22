package app.moviebase.trakt.model

/**
 * Time range of the played, watched, collected and favorited charts.
 */
enum class TraktPeriod(
    val value: String,
) {
    DAILY("daily"),
    WEEKLY("weekly"),
    MONTHLY("monthly"),

    // Documented, but Trakt answered with the weekly chart on 2026-12-22.
    YEARLY("yearly"),
    ALL("all"),
}
