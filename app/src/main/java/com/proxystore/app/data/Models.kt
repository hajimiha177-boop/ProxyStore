package com.proxystore.app.data

enum class SourceKind { OPEN, CLOSED }

enum class Popularity { MAINSTREAM, NICHE }

enum class Platform(val label: String) {
    ANDROID("Android"),
    IOS("iOS"),
    WINDOWS("Windows"),
    MACOS("macOS"),
    LINUX("Linux"),
}

enum class CatalogSection {
    MAINSTREAM_OPEN,
    MAINSTREAM_CLOSED,
    NICHE,
    AUTHOR_ORIGINAL,
    AUTHOR_MODIFIED,
}

enum class AuthorGroup {
    ORIGINAL,
    MODIFIED,
}

enum class ClientFilter(val label: String) {
    ALL("全部"),
    MAINSTREAM("主流"),
    NICHE("冷门"),
    OPEN("开源"),
    CLOSED("闭源"),
    ANDROID_ONLY("仅看 Android"),
    ORIGINAL("原创"),
    AUTHOR("作者专栏"),
}

enum class AirportCategory(val label: String) {
    IEPL("IEPL/IPLC 专线"),
    VETERAN("老牌综合"),
    RELAY("中转性价比"),
    PAYG("按量不限时"),
    CUSTOM("我的自建"),
}

enum class AirportFilter(val label: String) {
    ALL("全部"),
    IEPL("IEPL/IPLC 专线"),
    VETERAN("老牌综合"),
    RELAY("中转性价比"),
    PAYG("按量不限时"),
    CUSTOM("我的自建"),
}

data class ProxyClient(
    val id: String,
    val name: String,
    val intro: String,
    val homepage: String,
    val githubOwner: String? = null,
    val githubRepo: String? = null,
    val directApkUrl: String? = null,
    val source: SourceKind,
    val popularity: Popularity,
    val original: Boolean = false,
    val authorGroup: AuthorGroup? = null,
    val platforms: List<Platform>,
    val protocols: List<String>,
    val tags: List<String> = emptyList(),
    val section: CatalogSection,
) {
    val githubSlug: String?
        get() = if (githubOwner != null && githubRepo != null) "$githubOwner/$githubRepo" else null

    val githubUrl: String?
        get() = githubSlug?.let { "https://github.com/$it" }

    val releasesUrl: String?
        get() = githubSlug?.let { "https://github.com/$it/releases" }

    val supportsLiveGithubRelease: Boolean
        get() = source == SourceKind.OPEN &&
            githubOwner != null &&
            githubRepo != null &&
            platforms.contains(Platform.ANDROID)

    val searchBlob: String
        get() = buildString {
            append(name).append(' ')
            append(intro).append(' ')
            append(protocols.joinToString(" ")).append(' ')
            append(tags.joinToString(" ")).append(' ')
            append(platforms.joinToString(" ") { it.label }).append(' ')
            githubSlug?.let { append(it).append(' ') }
            if (original) append("原创 作者 ")
            if (authorGroup == AuthorGroup.MODIFIED) append("修改版 ")
        }.lowercase()
}

data class Airport(
    val id: String,
    val name: String,
    val category: AirportCategory,
    val lineType: String,
    val formats: List<String>,
    val intro: String,
    val url: String,
    val subscriptionNote: String = "",
    val custom: Boolean = false,
)

data class ReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val size: Long = 0L,
)

data class LatestRelease(
    val tagName: String,
    val publishedAt: String,
    val htmlUrl: String,
    val assets: List<ReleaseAsset>,
    val selectedApk: ReleaseAsset?,
)

enum class DownloadStatus { QUEUED, RUNNING, SUCCESS, FAILED, CANCELLED }

data class DownloadTask(
    val id: String,
    val title: String,
    val url: String,
    val fileName: String,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = -1L,
    val filePath: String? = null,
    val error: String? = null,
) {
    val progress: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}
