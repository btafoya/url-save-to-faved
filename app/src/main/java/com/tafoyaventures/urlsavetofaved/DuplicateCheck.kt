package com.tafoyaventures.urlsavetofaved

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

data class SavedItem(val id: Int, val title: String, val url: String, val tagIds: List<Int>)

data class Duplicates(val exact: List<SavedItem>, val similar: List<SavedItem>)

private val TRACKING_PARAMS = setOf("fbclid", "gclid", "si")

private fun HttpUrl.domain() = host.removePrefix("www.")

// Comparison only: scheme, "www.", trailing slash, fragment, query order and
// tracking parameters are ignored. Saved and shared URLs are never rewritten.
private fun HttpUrl.matchKey(): String {
    val query = (0 until querySize)
        .map { queryParameterName(it) to queryParameterValue(it) }
        .filterNot { (name, _) -> name.startsWith("utm_") || name in TRACKING_PARAMS }
        .map { (name, value) -> "$name=$value" }
        .sorted()
    val customPort = if (port == HttpUrl.defaultPort(scheme)) "" else ":$port"
    return "${domain()}$customPort/${pathSegments.joinToString("/").trimEnd('/')}?$query"
}

fun findDuplicates(items: List<SavedItem>, urls: List<String>): Duplicates {
    val targets = urls.mapNotNull { it.toHttpUrlOrNull() }
    val keys = targets.map { it.matchKey() }.toSet()
    val domains = targets.map { it.domain() }.toSet()

    val sameDomain = items.mapNotNull { item ->
        val parsed = item.url.toHttpUrlOrNull()
        if (parsed != null && parsed.domain() in domains) item to parsed else null
    }
    val (exact, similar) = sameDomain.partition { (_, parsed) -> parsed.matchKey() in keys }
    return Duplicates(exact.map { it.first }, similar.map { it.first })
}
