package com.proxystore.app.data

object ApkAssetSelector {
    fun selectBestApk(assets: List<ReleaseAsset>): ReleaseAsset? {
        return assets
            .mapNotNull { asset ->
                val score = score(asset.name) ?: return@mapNotNull null
                asset to score
            }
            .maxWithOrNull(compareBy<Pair<ReleaseAsset, Int>> { it.second }.thenBy { it.first.size })
            ?.first
    }

    fun score(fileName: String): Int? {
        val name = fileName.lowercase()
        if (!name.endsWith(".apk")) return null
        if (name.endsWith(".apk.sig") || name.contains(".apk.")) return null
        if (isNonAndroidPackage(name)) return null

        var score = 10
        val arm64 = name.contains("arm64-v8a") ||
            name.contains("arm64_v8a") ||
            name.contains("aarch64") ||
            (name.contains("arm64") && !name.contains("armeabi"))
        val universal = name.contains("universal") || name.contains("all-arch") || name.contains("fat")
        if (arm64) score += 120
        if (universal) score += 90
        if (name.contains("release")) score += 8
        if (name.startsWith("sfa-") || name.contains("-sfa-") || name.contains("sfa_")) score += 25
        if (name.contains("android")) score += 6
        if (name.contains("fdroid")) score -= 18
        if (name.contains("legacy")) score -= 35
        if (name.contains("debug")) score -= 40
        if (name.contains("x86_64") || name.contains("x86-64") || name.contains("amd64")) score -= 50
        if (name.contains("x86") && !name.contains("x86_64")) score -= 55
        if (name.contains("armeabi-v7a") || name.contains("armeabi_v7a") || name.contains("armv7") || name.contains("arm7")) {
            score -= 45
        }
        if (name.contains("android9-10") || name.contains("android-5")) score -= 12
        if (name.contains("android11")) score += 4
        return score
    }

    private fun isNonAndroidPackage(name: String): Boolean {
        val blocked = listOf(
            "linux",
            "openwrt",
            "windows",
            "darwin",
            "macos",
            "apple",
            ".dmg",
            "ios",
        )
        return blocked.any { name.contains(it) }
    }
}
