package com.proxystore.app.data

import org.json.JSONObject

object GitHubReleaseParser {
    fun parse(json: String): LatestRelease {
        val obj = JSONObject(json)
        val assetsJson = obj.optJSONArray("assets")
        val assets = buildList {
            if (assetsJson != null) {
                for (i in 0 until assetsJson.length()) {
                    val item = assetsJson.getJSONObject(i)
                    add(
                        ReleaseAsset(
                            name = item.optString("name"),
                            downloadUrl = item.optString("browser_download_url"),
                            size = item.optLong("size"),
                        ),
                    )
                }
            }
        }
        return LatestRelease(
            tagName = obj.optString("tag_name"),
            publishedAt = obj.optString("published_at"),
            htmlUrl = obj.optString("html_url"),
            assets = assets,
            selectedApk = ApkAssetSelector.selectBestApk(assets),
        )
    }
}
