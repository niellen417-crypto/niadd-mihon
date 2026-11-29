package eu.kanade.tachiyomi.extension.pt.niadd

import eu.kanade.tachiyomi.network.GET
import eu.kanade.tachiyomi.source.model.*
import eu.kanade.tachiyomi.source.online.ParsedHttpSource
import okhttp3.Headers
import okhttp3.Request
import okhttp3.Response
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.text.SimpleDateFormat
import java.util.Locale

/** Fonte Niadd PT-BR. Scaffold para integração no repositório extensions-source do Mihon. */
class Niadd : ParsedHttpSource() {
    override val name = "Niadd"
    override val baseUrl = "https://br.niadd.com"
    override val lang = "pt-BR"
    override val supportsLatest = true
    override val client = network.cloudflareClient

    override fun headersBuilder() = Headers.Builder()
        .add("Referer", "$baseUrl/")
        .add("User-Agent", "Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 Chrome/157.0.0.0 Mobile Safari/537.36")

    override fun popularMangaRequest(page: Int): Request = GET("$baseUrl/category/" + if (page == 1) "" else "index_${page}.html", headers)
    override fun popularMangaSelector() = "a[href*='/chapter/'], a[href*='/manga/']"
    override fun popularMangaFromElement(element: Element): SManga = mangaFromElement(element)
    override fun popularMangaNextPageSelector() = "a:matchesOwn(Próximo|Next)"

    override fun latestUpdatesRequest(page: Int): Request = GET("$baseUrl/category/updated_84.html" + if (page > 1) "?page=$page" else "", headers)
    override fun latestUpdatesSelector() = popularMangaSelector()
    override fun latestUpdatesFromElement(element: Element): SManga = mangaFromElement(element)
    override fun latestUpdatesNextPageSelector() = popularMangaNextPageSelector()

    override fun searchMangaRequest(page: Int, query: String, filters: FilterList): Request =
        GET("$baseUrl/search?name=${java.net.URLEncoder.encode(query, "UTF-8")}&page=$page", headers)
    override fun searchMangaSelector() = popularMangaSelector()
    override fun searchMangaFromElement(element: Element): SManga = mangaFromElement(element)
    override fun searchMangaNextPageSelector() = popularMangaNextPageSelector()

    private fun mangaFromElement(element: Element): SManga {
        val a = if (element.tagName() == "a") element else element.selectFirst("a[href]") ?: element
        val title = a.attr("title").ifBlank { a.text().trim() }
        val img = a.selectFirst("img") ?: element.selectFirst("img")
        return SManga.create().apply {
            this.title = title
            url = a.attr("href").let { if (it.startsWith("http")) it else "$baseUrl$it" }.removePrefix(baseUrl)
            thumbnail_url = img?.let { it.absUrl("src").ifBlank { it.absUrl("data-src") } }
        }
    }

    override fun mangaDetailsRequest(manga: SManga) = GET(baseUrl + manga.url, headers)
    override fun mangaDetailsParse(document: Document) {
        val info = document.selectFirst(".detail-info, .manga-info, .comic-info, .book-detail")
        val title = document.selectFirst("h1")?.text().orEmpty()
        val img = document.selectFirst(".detail-info img, .manga-info img, .comic-info img")
        // A página do site varia entre layouts; campos indisponíveis permanecem vazios.
        manga.title = title.ifBlank { manga.title }
        manga.thumbnail_url = img?.absUrl("src")?.ifBlank { img.absUrl("data-src") } ?: manga.thumbnail_url
        manga.author = info?.selectFirst("a[href*='author'], .author")?.text().orEmpty()
        manga.artist = manga.author
        manga.description = info?.selectFirst(".description, .summary, .detail-content")?.text().orEmpty()
        manga.genre = info?.select(".genre a, .genres a")?.joinToString { it.text() }.orEmpty()
        manga.status = when {
            document.text().contains("Concluído", true) -> SManga.COMPLETED
            document.text().contains("em progresso", true) -> SManga.ONGOING
            else -> SManga.UNKNOWN
        }
    }

    override fun chapterListSelector() = "a[href*='/chapter/']"
    override fun chapterFromElement(element: Element) = SChapter.create().apply {
        name = element.text().trim().ifBlank { element.attr("title") }
        url = element.attr("href").let { if (it.startsWith("http")) it else "$baseUrl$it" }.removePrefix(baseUrl)
        date_upload = 0L
        chapter_number = Regex("(?i)(?:cap(?:ítulo)?|chapter)[ .#-]*(\\d+(?:\\.\\d+)?)").find(name)?.groupValues?.get(1)?.toFloatOrNull() ?: -1f
    }

    override fun pageListParse(document: Document): List<Page> {
        val imageUrls = linkedSetOf<String>()
        document.select("img").forEach { img ->
            val url = listOf("data-src", "data-original", "data-lazy-src", "src").asSequence()
                .map { img.absUrl(it) }.firstOrNull { it.startsWith("http") && it.matches(Regex("(?i).*\\.(jpg|jpeg|png|webp)(\\?.*)?$")) }
            if (url != null && !url.contains("logo", true) && !url.contains("avatar", true)) imageUrls.add(url)
        }
        // Alguns leitores guardam as URLs no HTML/JS em vez de tags img.
        Regex("https?://[^\\\"'\\s<>]+?\\.(?:jpg|jpeg|png|webp)(?:\\?[^\\\"'\\s<>]*)?", RegexOption.IGNORE_CASE)
            .findAll(document.html()).forEach { imageUrls.add(it.value.replace("\\/", "/")) }
        return imageUrls.toList().mapIndexed { index, url -> Page(index, url, url) }
    }

    override fun imageUrlParse(document: Document) = document.selectFirst("img")?.absUrl("src").orEmpty()
}
