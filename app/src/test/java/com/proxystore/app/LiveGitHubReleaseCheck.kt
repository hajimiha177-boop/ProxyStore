package com.proxystore.app

import com.proxystore.app.data.GitHubReleaseClient
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

class LiveGitHubReleaseCheck {
    @Test
    fun liveSelectorResolvesApkUrlsForThreeAndroidClients() {
        val enabled = System.getenv("LIVE_GITHUB") == "1" || System.getProperty("live.github") == "true"
        assumeTrue(enabled)
        val client = GitHubReleaseClient()
        val repos = listOf(
            "2dust" to "v2rayNG",
            "chen08209" to "FlClash",
            "MetaCubeX" to "ClashMetaForAndroid",
        )
        repos.forEach { (owner, repo) ->
            val release = client.fetchLatest(owner, repo)
            val apk = release.selectedApk
            assertNotNull("$owner/$repo missing apk, tag=${release.tagName}", apk)
            assertTrue(apk!!.downloadUrl.startsWith("https://"))
            assertTrue(apk.name.endsWith(".apk"))
            println("LIVE $owner/$repo ${release.tagName} -> ${apk.name} ${apk.downloadUrl}")
        }
    }
}
