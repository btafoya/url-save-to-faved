package com.tafoyaventures.urlsavetofaved

import org.junit.Assert.assertEquals
import org.junit.Test

class DuplicateCheckTest {
    private fun item(url: String) = SavedItem(id = 1, title = "t", url = url, tagIds = emptyList())

    private fun check(saved: String, vararg shared: String): String {
        val found = findDuplicates(listOf(item(saved)), shared.toList())
        return when {
            found.exact.isNotEmpty() -> "exact"
            found.similar.isNotEmpty() -> "similar"
            else -> "none"
        }
    }

    @Test
    fun ignoresSchemeWwwTrailingSlashAndFragment() {
        assertEquals("exact", check("http://www.example.com/a/", "https://example.com/a#part"))
    }

    @Test
    fun differentQueryIsOnlySimilar() {
        assertEquals("similar", check("https://youtube.com/watch?v=A", "https://youtube.com/watch?v=B"))
    }

    @Test
    fun ignoresTrackingParametersAndQueryOrder() {
        assertEquals(
            "exact",
            check("https://example.com/a?x=1&y=2", "https://example.com/a?y=2&utm_source=n&fbclid=z&gclid=g&si=s&x=1")
        )
    }

    @Test
    fun matchesAnyOfTheSharedUrls() {
        assertEquals("exact", check("https://example.com/short", "https://example.com/short", "https://example.com/long"))
    }

    @Test
    fun matchesUrlsTheServerReturnsDecoded() {
        assertEquals("exact", check("https://example.com/a b?q=c d", "https://example.com/a%20b?q=c+d"))
    }

    @Test
    fun otherDomainsAndBadUrlsDoNotMatch() {
        assertEquals("none", check("https://other.com/a", "https://example.com/a"))
        assertEquals("none", check("javascript:void(0)", "https://example.com/a"))
    }
}
