package com.proxystore.app

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.proxystore.app.data.CustomAirportStore
import com.proxystore.app.data.DownloadHistoryStore
import com.proxystore.app.data.FavoritesStore
import com.proxystore.app.data.GitHubReleaseClient
import com.proxystore.app.data.KeyValueStore
import com.proxystore.app.download.ApkDownloader
import java.io.File

class ProxyStoreApp : Application() {
    lateinit var prefsStore: KeyValueStore
        private set
    lateinit var favoritesStore: FavoritesStore
        private set
    lateinit var customAirportStore: CustomAirportStore
        private set
    lateinit var downloadHistoryStore: DownloadHistoryStore
        private set
    lateinit var gitHubReleaseClient: GitHubReleaseClient
        private set
    lateinit var apkDownloader: ApkDownloader
        private set

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("proxystore", Context.MODE_PRIVATE)
        prefsStore = SharedPreferencesStore(prefs)
        favoritesStore = FavoritesStore(prefsStore)
        customAirportStore = CustomAirportStore(prefsStore)
        downloadHistoryStore = DownloadHistoryStore(prefsStore)
        gitHubReleaseClient = GitHubReleaseClient()
        apkDownloader = ApkDownloader(
            http = GitHubReleaseClient.defaultClient(),
            downloadsDir = downloadsDir(),
        )
    }

    fun downloadsDir(): File {
        val external = getExternalFilesDir("Download")
        return external ?: File(filesDir, "downloads")
    }
}

class SharedPreferencesStore(
    private val prefs: SharedPreferences,
) : KeyValueStore {
    override fun get(key: String): String? = prefs.getString(key, null)

    override fun put(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
}
