package dev.neuefolge.burningseriesvibe.network

import com.fleeksoft.ksoup.Ksoup
import dev.neuefolge.burningseriesvibe.model.BSUtil
import dev.neuefolge.burningseriesvibe.model.SearchItem
import dev.neuefolge.burningseriesvibe.model.Series
import dev.neuefolge.burningseriesvibe.model.SeriesData
import dev.neuefolge.burningseriesvibe.network.common.parseGet
import dev.datlag.tooling.async.suspendCatching
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableSet

data object SerienStream {

    private val langMap = mapOf(
        "german" to ("de" to "Deutsch"),
        "english" to ("en" to "English"),
        "french" to ("fr" to "Français"),
        "spanish" to ("es" to "Español"),
        "japanese" to ("ja" to "Japanese"),
        "turkish" to ("tr" to "Türkçe"),
        "korean" to ("ko" to "Korean"),
        "russian" to ("ru" to "Russian"),
        "portuguese" to ("pt" to "Português")
    )

    private fun url(path: String): String {
        val cleanPath = if (path.startsWith("/")) path else "/$path"
        return "${BSUtil.PROTOCOL_HTTPS}${BSUtil.HOST_SERIENSTREAM_TO}$cleanPath"
    }

    private fun seriesUrl(href: String): String {
        val data = SeriesData.fromHref(BSUtil.normalizeHref(href))
        val slug = data.source
        val season = data.season
        return if (season != null) {
            url("/serie/$slug/staffel-$season")
        } else {
            url("/serie/$slug")
        }
    }

    private suspend fun document(client: HttpClient, path: String) = suspendCatching {
        Ksoup.parseGet(url = url(path), client = client)
    }.getOrNull()

    internal suspend fun search(client: HttpClient): ImmutableSet<SearchItem> {
        val doc = document(client, "/serien") ?: return persistentSetOf()
        return doc.select("li.series-item > a").mapNotNull { anchor ->
            val title = anchor.text().ifBlank { null } ?: return@mapNotNull null
            val href = anchor.attr("href").ifBlank { null } ?: return@mapNotNull null
            SearchItem(
                title = title,
                href = BSUtil.fixSeriesHref(href)
            )
        }.toImmutableSet()
    }

    suspend fun series(client: HttpClient, href: String): Series? {
        val seriesUrl = seriesUrl(href)
        val doc = suspendCatching {
            Ksoup.parseGet(url = seriesUrl, client = client)
        }.getOrNull() ?: return null

        val title = doc.selectFirst("h1.h2")?.text()?.trim()?.ifBlank { null } ?: return null
        val description = doc.selectFirst("p.clamped")?.text()?.trim() ?: ""

        val coverHref = (
            doc.select("img[data-src]").firstOrNull { it.attr("data-src").contains("/channel/") }
                ?: doc.select("img[data-src]").firstOrNull { it.attr("data-src").contains("/media/images/") }
        )?.attr("data-src")?.ifBlank { null }?.let { path ->
            if (path.startsWith("/")) url(path) else path
        }

        val currentSeasonText = doc.select("ol.breadcrumb li.breadcrumb-item.active").text().trim()
        val currentSeasonNum = Regex("\\d+").find(currentSeasonText)?.value?.toIntOrNull()

        val seasons = doc.select("a[data-season-pill]").mapNotNull { a ->
            val value = a.attr("data-season-pill").toIntOrNull() ?: return@mapNotNull null
            Series.Season(value = value, title = value.toString())
        }.toImmutableSet()

        val languages = doc.select("svg[class*=\"svg-flag-\"]").mapNotNull { svg ->
            val cls = svg.className()
            langMap.entries.firstOrNull { (key, _) -> cls.contains(key, ignoreCase = true) }?.value
        }.distinctBy { it.first }.map { (value, displayTitle) ->
            Series.Language(value = value, title = displayTitle)
        }.toImmutableSet()

        val data = SeriesData.fromHref(BSUtil.normalizeHref(href))
        val selectedLanguage = languages.firstOrNull { it.value.equals(data.language, true) }?.value
            ?: languages.firstOrNull()?.value

        val infoItems = doc.select("li.series-group").mapNotNull { li ->
            val strongText = li.selectFirst("strong")?.text()?.trim()?.ifBlank { null } ?: return@mapNotNull null
            val header = strongText.trimEnd(':')
            val fullText = li.text().trim()
            val data = fullText.removePrefix(strongText).trim().trimStart(':').trim()
            if (data.isBlank()) return@mapNotNull null
            Series.Info(header = header, data = data)
        }.toImmutableSet()

        val seasonNum = currentSeasonNum ?: data.season ?: seasons.minByOrNull { it.value }?.value ?: 1
        val slug = data.source

        val episodes = doc.select("tr.episode-row").mapNotNull { tr ->
            val number = tr.selectFirst("th.episode-number-cell")?.text()?.trim()?.ifBlank { null } ?: return@mapNotNull null
            val gerTitle = tr.selectFirst("strong.episode-title-ger")?.attr("title")?.trim() ?: ""
            val engTitle = tr.selectFirst("span.episode-title-eng")?.attr("title")?.trim() ?: ""
            val fullTitle = when {
                gerTitle.isNotBlank() && engTitle.isNotBlank() && !gerTitle.equals(engTitle, ignoreCase = true) ->
                    "$gerTitle | $engTitle"
                gerTitle.isNotBlank() -> gerTitle
                else -> engTitle
            }
            val episodeNum = number.toIntOrNull() ?: return@mapNotNull null
            Series.Episode(
                number = number,
                fullTitle = fullTitle,
                href = "serie/$slug/$seasonNum/$episodeNum",
                hoster = persistentSetOf(
                    Series.Episode.Hoster(
                        title = "S.to",
                        href = "serie/$slug/staffel-$seasonNum/episode-$episodeNum"
                    )
                )
            )
        }.toImmutableSet()

        val normalizedHref = if (currentSeasonNum != null) "serie/$slug/$currentSeasonNum" else "serie/$slug"

        return Series(
            title = title,
            description = description,
            coverHref = coverHref,
            href = normalizedHref,
            seasonTitle = currentSeasonNum?.toString() ?: "",
            selectedLanguage = selectedLanguage,
            seasons = seasons,
            languages = languages,
            info = infoItems,
            episodes = episodes
        )
    }

    data class LanguageHoster(
        val languageValue: String,
        val url: String
    )

    internal suspend fun hosters(client: HttpClient, episodeHref: String): List<LanguageHoster> {
        val doc = document(client, "/$episodeHref") ?: return emptyList()

        return doc.select("button.link-box[data-play-url]").mapNotNull { button ->
            val flagKey = button.selectFirst("use")?.attr("href")?.substringAfter("#icon-flag-", "")?.ifBlank { null }
                ?: return@mapNotNull null
            val languageValue = langMap[flagKey]?.first ?: return@mapNotNull null
            val play = button.attr("data-play-url").ifBlank { null } ?: return@mapNotNull null
            LanguageHoster(
                languageValue = languageValue,
                url = if (play.startsWith("http")) play else url(play)
            )
        }.distinctBy { it.url }
    }

    internal suspend fun streams(client: HttpClient, episodeHref: String): List<String> {
        val hosters = hosters(client, episodeHref)
        if (hosters.isNotEmpty()) {
            return hosters.map { it.url }
        }

        val doc = document(client, "/$episodeHref") ?: return emptyList()

        // The provider list is in static HTML under hosterSiteVideo — no JS needed.
        // Each <li data-lang-key> has a watchEpisode link pointing to /redirect/<id>.
        val hosterItems = doc.selectFirst("div.hosterSiteVideo")?.select("li[data-lang-key]")?.ifEmpty { null }
            ?: doc.select("li[data-lang-key]").ifEmpty { null }

        if (hosterItems != null) {
            return hosterItems.mapNotNull { li ->
                val link = li.selectFirst("a.watchEpisode")?.attr("href")?.ifBlank { null }
                    ?: li.selectFirst("a")?.attr("href")?.ifBlank { null }
                    ?: li.attr("data-link-target").ifBlank { null }
                    ?: li.attr("data-link-id").ifBlank { null }?.let { "/redirect/$it" }
                    ?: return@mapNotNull null
                if (link.startsWith("http")) link else url(link)
            }.distinct()
        }

        // Fallback: some older pages still have a static iframe src.
        return doc.select("iframe[src]").mapNotNull { iframe ->
            val src = iframe.attr("src").ifBlank { null } ?: return@mapNotNull null
            if (src.startsWith("/")) url(src) else src
        }
    }
}
