package com.proxystore.app

import com.proxystore.app.data.CatalogQuery
import com.proxystore.app.data.ClientFilter
import com.proxystore.app.data.Platform
import com.proxystore.app.data.Popularity
import com.proxystore.app.data.ProxyCatalog
import com.proxystore.app.data.SourceKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogQueryTest {
    private val catalog = ProxyCatalog.clients

    @Test
    fun searchMatchesNameIntroProtocolAndTags() {
        val byName = CatalogQuery.filterClients(catalog, "v2rayNG", ClientFilter.ALL)
        assertTrue(byName.any { it.id == "v2rayng" })

        val byIntro = CatalogQuery.filterClients(catalog, "小火箭", ClientFilter.ALL)
        assertTrue(byIntro.any { it.id == "shadowrocket" })

        val byProtocol = CatalogQuery.filterClients(catalog, "Hysteria2", ClientFilter.ALL)
        assertTrue(byProtocol.any { it.protocols.any { p -> p.contains("Hysteria2", ignoreCase = true) } })

        val byTag = CatalogQuery.filterClients(catalog, "驾驶舱", ClientFilter.ALL)
        assertTrue(byTag.any { it.id == "sfa-modified" })
    }

    @Test
    fun filtersMainstreamNicheOpenClosedAndroidAndOriginal() {
        val mainstream = CatalogQuery.filterClients(catalog, "", ClientFilter.MAINSTREAM)
        assertTrue(mainstream.isNotEmpty())
        assertTrue(mainstream.all { it.popularity == Popularity.MAINSTREAM && !it.original })

        val niche = CatalogQuery.filterClients(catalog, "", ClientFilter.NICHE)
        assertTrue(niche.all { it.popularity == Popularity.NICHE && !it.original })
        assertTrue(niche.any { it.name == "Husi" })

        val open = CatalogQuery.filterClients(catalog, "", ClientFilter.OPEN)
        assertTrue(open.all { it.source == SourceKind.OPEN })
        assertTrue(open.any { it.id == "cmfa" })

        val closed = CatalogQuery.filterClients(catalog, "", ClientFilter.CLOSED)
        assertTrue(closed.all { it.source == SourceKind.CLOSED })
        assertTrue(closed.any { it.id == "surge" })

        val android = CatalogQuery.filterClients(catalog, "", ClientFilter.ANDROID_ONLY)
        assertTrue(android.all { it.platforms.contains(Platform.ANDROID) })
        assertFalse(android.any { it.id == "clash-verge-rev" })

        val original = CatalogQuery.filterClients(catalog, "", ClientFilter.ORIGINAL)
        assertEquals(8, original.size)
        assertTrue(original.all { it.original })

        val author = CatalogQuery.filterClients(catalog, "", ClientFilter.AUTHOR)
        assertEquals(original.map { it.id }.toSet(), author.map { it.id }.toSet())
    }

    @Test
    fun searchAndFilterCombine() {
        val result = CatalogQuery.filterClients(catalog, "Clash", ClientFilter.ANDROID_ONLY)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.platforms.contains(Platform.ANDROID) })
        assertTrue(result.all { it.searchBlob.contains("clash") })
    }
}
