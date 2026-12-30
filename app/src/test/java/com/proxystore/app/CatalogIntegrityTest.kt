package com.proxystore.app

import com.proxystore.app.data.AuthorGroup
import com.proxystore.app.data.CatalogSection
import com.proxystore.app.data.Platform
import com.proxystore.app.data.Popularity
import com.proxystore.app.data.ProxyCatalog
import com.proxystore.app.data.SourceKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI

class CatalogIntegrityTest {
    private val clients = ProxyCatalog.clients

    @Test
    fun catalogHasAtLeast28EntriesAndUniqueIds() {
        assertTrue("expected 28+ curated clients, got ${clients.size}", clients.size >= 28)
        val ids = clients.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        val names = clients.map { it.name }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun coversMainstreamNicheOpenAndClosed() {
        assertTrue(clients.any { it.popularity == Popularity.MAINSTREAM && it.source == SourceKind.OPEN && !it.original })
        assertTrue(clients.any { it.popularity == Popularity.MAINSTREAM && it.source == SourceKind.CLOSED })
        assertTrue(clients.any { it.popularity == Popularity.NICHE && it.source == SourceKind.OPEN && !it.original })
        assertTrue(clients.any { it.popularity == Popularity.NICHE && it.source == SourceKind.CLOSED })
        assertTrue(clients.count { it.section == CatalogSection.MAINSTREAM_OPEN } >= 9)
        assertTrue(clients.count { it.section == CatalogSection.MAINSTREAM_CLOSED } >= 8)
        assertTrue(clients.count { it.section == CatalogSection.NICHE } >= 11)
    }

    @Test
    fun requiredMainstreamOpenSourceClientsPresent() {
        val required = listOf(
            "Clash Meta for Android (CMFA)" to "MetaCubeX/ClashMetaForAndroid",
            "FlClash" to "chen08209/FlClash",
            "v2rayNG" to "2dust/v2rayNG",
            "sing-box for Android (SFA)" to "SagerNet/sing-box",
            "NekoBox for Android" to "MatsuriDayo/NekoBoxForAndroid",
            "Hiddify" to "hiddify/hiddify-app",
            "Karing" to "KaringX/karing",
            "Clash Verge Rev" to "clash-verge-rev/clash-verge-rev",
            "Clash Party (Mihomo Party)" to "mihomo-party-org/clash-party",
        )
        required.forEach { (name, repo) ->
            val client = clients.find { it.name == name }
            assertTrue("missing $name", client != null)
            assertEquals(repo, client!!.githubSlug)
            assertEquals(SourceKind.OPEN, client.source)
            assertEquals(Popularity.MAINSTREAM, client.popularity)
        }
    }

    @Test
    fun requiredMainstreamClosedSourceClientsPresent() {
        val required = mapOf(
            "Surfboard" to "https://getsurfboard.com/",
            "V2Box" to "https://play.google.com/store/apps/details?id=dev.hexasoftware.v2box",
            "Shadowrocket (小火箭)" to "https://shadowlaunch.com/",
            "Quantumult X" to "https://apps.apple.com/app/quantumult-x/id1443988620",
            "Stash" to "https://stash.ws/",
            "Loon" to "https://nsloon.app/",
            "Surge" to "https://nssurge.com/",
            "Psiphon (赛风)" to "https://psiphon.ca/",
        )
        required.forEach { (name, url) ->
            val client = clients.find { it.name == name }
            assertTrue("missing $name", client != null)
            assertEquals(url, client!!.homepage)
            assertEquals(SourceKind.CLOSED, client.source)
        }
    }

    @Test
    fun requiredNicheClientsPresent() {
        val required = listOf(
            "Exclave", "Husi", "Clash Mi", "ByeDPI", "AmneziaVPN", "Brook",
            "NaïveProxy", "Hysteria 2", "dae / daed", "AnXray", "Kitsunebi",
        )
        required.forEach { name ->
            assertTrue("missing niche $name", clients.any { it.name == name && it.popularity == Popularity.NICHE })
        }
        assertEquals(SourceKind.CLOSED, clients.first { it.name == "Kitsunebi" }.source)
    }

    @Test
    fun allEightAuthorAppsArePresentAndSplit() {
        val originals = listOf(
            "NiceVPN 2.0" to "hajimiha177-boop/NiceVPN-2.0",
            "Future · 连接未来" to "hajimiha177-boop/Future",
            "NiceVPN" to "hajimiha177-boop/NiceVPN",
            "WangYiCha · 网易查" to "hajimiha177-boop/WangYiCha",
            "NetEnvMonitor · 网境通" to "hajimiha177-boop/NetEnvMonitor",
        )
        val modified = listOf(
            "SFA-Modified · SFA 修改版" to "hajimiha177-boop/SFA-Modified",
            "V2-Modified · V2 修改版" to "hajimiha177-boop/V2-Modified",
            "clash-modified · Clash 修改版" to "hajimiha177-boop/clash-modified",
        )
        assertEquals(5, ProxyCatalog.authorOriginals.size)
        assertEquals(3, ProxyCatalog.authorModified.size)
        assertEquals(8, ProxyCatalog.authorClients.size)
        originals.forEach { (name, repo) ->
            val client = clients.find { it.name == name }
            assertTrue("missing author original $name", client != null)
            assertEquals(repo, client!!.githubSlug)
            assertTrue(client.original)
            assertEquals(AuthorGroup.ORIGINAL, client.authorGroup)
            assertTrue(client.platforms.contains(Platform.ANDROID))
        }
        modified.forEach { (name, repo) ->
            val client = clients.find { it.name == name }
            assertTrue("missing author modified $name", client != null)
            assertEquals(repo, client!!.githubSlug)
            assertTrue(client.original)
            assertEquals(AuthorGroup.MODIFIED, client.authorGroup)
        }
        val apkRequired = listOf(
            "NiceVPN 2.0" to "https://raw.githubusercontent.com/hajimiha177-boop/NiceVPN-2.0/refs/heads/main/release/NiceVPN-2.0.apk",
            "Future · 连接未来" to "https://raw.githubusercontent.com/hajimiha177-boop/Future/refs/heads/main/release/Future.apk",
            "WangYiCha · 网易查" to "https://raw.githubusercontent.com/hajimiha177-boop/WangYiCha/refs/heads/main/release/WangYiCha.apk",
            "NetEnvMonitor · 网境通" to "https://raw.githubusercontent.com/hajimiha177-boop/NetEnvMonitor/refs/heads/main/release/NetEnvMonitor.apk",
        )
        apkRequired.forEach { (name, apk) ->
            assertEquals(apk, clients.first { it.name == name }.directApkUrl)
        }
        ProxyCatalog.authorClients.forEach { client ->
            assertTrue("${client.name} should expose a download or repo URL", !client.directApkUrl.isNullOrBlank() || !client.githubUrl.isNullOrBlank())
        }
    }

    @Test
    fun urlsAreValidHttps() {
        clients.forEach { client ->
            assertTrue("${client.id} homepage", isHttps(client.homepage))
            client.directApkUrl?.let { assertTrue("${client.id} apk", isHttps(it)) }
            client.githubUrl?.let { assertTrue("${client.id} github", isHttps(it)) }
            assertTrue(client.intro.isNotBlank())
            assertTrue(client.platforms.isNotEmpty())
            assertTrue(client.protocols.isNotEmpty())
        }
    }

    private fun isHttps(url: String): Boolean {
        val uri = URI(url)
        return uri.scheme == "https" && !uri.host.isNullOrBlank()
    }
}
