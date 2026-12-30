package com.proxystore.app

import com.proxystore.app.data.ApkAssetSelector
import com.proxystore.app.data.GitHubReleaseParser
import com.proxystore.app.data.ReleaseAsset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApkAssetSelectorTest {
    @Test
    fun prefersArm64OverUniversalAndOtherAbis() {
        val selected = ApkAssetSelector.selectBestApk(
            listOf(
                asset("app-armeabi-v7a.apk"),
                asset("app-universal.apk"),
                asset("app-arm64-v8a.apk"),
                asset("app-x86_64.apk"),
                asset("app-arm64-v8a.apk.sig"),
            ),
        )
        assertEquals("app-arm64-v8a.apk", selected?.name)
    }

    @Test
    fun fallsBackToUniversalWhenArm64Missing() {
        val selected = ApkAssetSelector.selectBestApk(
            listOf(
                asset("client-x86.apk"),
                asset("client-universal-release.apk"),
                asset("client-armeabi-v7a.apk"),
            ),
        )
        assertEquals("client-universal-release.apk", selected?.name)
    }

    @Test
    fun prefersOfficialArm64OverFdroid() {
        val selected = ApkAssetSelector.selectBestApk(
            listOf(
                asset("v2rayNG_2.3.15-fdroid_arm64-v8a.apk"),
                asset("v2rayNG_2.3.15_universal.apk"),
                asset("v2rayNG_2.3.15_arm64-v8a.apk"),
            ),
        )
        assertEquals("v2rayNG_2.3.15_arm64-v8a.apk", selected?.name)
    }

    @Test
    fun skipsLinuxAndOpenwrtApkNamedPackages() {
        val selected = ApkAssetSelector.selectBestApk(
            listOf(
                asset("sing-box_1.14.12_linux_aarch64.apk"),
                asset("sing-box_1.14.12_openwrt_aarch64_generic.apk"),
                asset("SFA-1.14.12-universal.apk"),
                asset("SFA-1.14.12-arm64-v8a.apk"),
                asset("SFA-1.14.12-legacy-android-5-arm64-v8a.apk"),
            ),
        )
        assertEquals("SFA-1.14.12-arm64-v8a.apk", selected?.name)
    }

    @Test
    fun prefersNonLegacyArm64() {
        val selected = ApkAssetSelector.selectBestApk(
            listOf(
                asset("Exclave-0.17.86-legacy-arm64-v8a.apk"),
                asset("Exclave-0.17.86-arm64-v8a.apk"),
            ),
        )
        assertEquals("Exclave-0.17.86-arm64-v8a.apk", selected?.name)
    }

    @Test
    fun returnsNullWhenNoApk() {
        assertNull(ApkAssetSelector.selectBestApk(listOf(asset("notes.txt"), asset("app.aab"))))
    }

    @Test
    fun parserSelectsApkFromGithubJson() {
        val json = """
            {
              "tag_name": "v1.2.3",
              "published_at": "2026-01-02T00:00:00Z",
              "html_url": "https://github.com/example/app/releases/tag/v1.2.3",
              "assets": [
                {"name": "app-x86.apk", "browser_download_url": "https://example.com/x86.apk", "size": 10},
                {"name": "app-universal.apk", "browser_download_url": "https://example.com/universal.apk", "size": 20},
                {"name": "app-arm64-v8a.apk", "browser_download_url": "https://example.com/arm64.apk", "size": 15}
              ]
            }
        """.trimIndent()
        val release = GitHubReleaseParser.parse(json)
        assertEquals("v1.2.3", release.tagName)
        assertNotNull(release.selectedApk)
        assertEquals("https://example.com/arm64.apk", release.selectedApk!!.downloadUrl)
        assertTrue(release.selectedApk!!.name.contains("arm64"))
    }

    private fun asset(name: String) = ReleaseAsset(name, "https://example.com/$name", 1L)
}
