package com.proxystore.app

import com.proxystore.app.data.AirportCatalog
import com.proxystore.app.data.AirportCategory
import com.proxystore.app.data.AirportFilter
import com.proxystore.app.data.CatalogQuery
import com.proxystore.app.data.CustomAirportStore
import com.proxystore.app.data.FavoritesStore
import com.proxystore.app.data.MemoryKeyValueStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI

class AirportAndStoreTest {
    @Test
    fun curatedDirectoryContainsRequiredAirports() {
        val names = AirportCatalog.curated.map { it.name }
        listOf(
            "Just My Socks (JMS)",
            "WgetCloud (全球加速)",
            "奶昔 (Nexitally)",
            "TAG Internet",
            "Dler Cloud",
            "花云 (FlowerCloud)",
            "FlyingBird (飞鸟)",
            "魔戒 (MoJie)",
            "一元机场",
            "GLaDOS",
            "红杏云",
            "星链云",
        ).forEach { required ->
            assertTrue("missing airport $required", names.contains(required))
        }
        assertEquals(names.size, names.toSet().size)
        AirportCatalog.curated.forEach { airport ->
            val uri = URI(airport.url)
            assertEquals("https", uri.scheme)
            assertTrue(airport.formats.containsAll(listOf("Clash", "sing-box", "Shadowrocket", "V2Ray")))
            assertTrue(airport.intro.isNotBlank())
        }
        assertTrue(AirportCatalog.curated.any { it.category == AirportCategory.IEPL })
        assertTrue(AirportCatalog.curated.any { it.category == AirportCategory.VETERAN })
        assertTrue(AirportCatalog.curated.any { it.category == AirportCategory.RELAY })
        assertTrue(AirportCatalog.curated.any { it.category == AirportCategory.PAYG })
    }

    @Test
    fun airportCategoryFilterWorks() {
        val payg = CatalogQuery.filterAirports(AirportCatalog.curated, "", AirportFilter.PAYG)
        assertTrue(payg.any { it.id == "mojie" })
        assertTrue(payg.all { it.category == AirportCategory.PAYG })
        val search = CatalogQuery.filterAirports(AirportCatalog.curated, "奶昔", AirportFilter.ALL)
        assertEquals(1, search.size)
    }

    @Test
    fun customAirportPersistenceAddAndDelete() {
        val kv = MemoryKeyValueStore()
        val store = CustomAirportStore(kv)
        assertTrue(store.list().isEmpty())
        val added = store.add("自建节点站", AirportCategory.CUSTOM, "https://example.com/airport", "Clash 订阅")
        assertEquals(1, store.list().size)
        assertEquals("自建节点站", store.list().first().name)
        assertTrue(store.list().first().custom)

        val reloaded = CustomAirportStore(kv)
        assertEquals(1, reloaded.list().size)
        assertEquals(added.id, reloaded.list().first().id)
        assertEquals("https://example.com/airport", reloaded.list().first().url)
        assertEquals("Clash 订阅", reloaded.list().first().subscriptionNote)

        reloaded.delete(added.id)
        assertTrue(CustomAirportStore(kv).list().isEmpty())
    }

    @Test
    fun favoritesPersistInKeyValueStore() {
        val kv = MemoryKeyValueStore()
        val store = FavoritesStore(kv)
        store.toggleClient("v2rayng")
        store.toggleAirport("jms")
        val reloaded = FavoritesStore(kv)
        assertTrue(reloaded.isClientFavorite("v2rayng"))
        assertTrue(reloaded.isAirportFavorite("jms"))
        reloaded.toggleClient("v2rayng")
        assertFalse(FavoritesStore(kv).isClientFavorite("v2rayng"))
    }
}
