package com.proxystore.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.proxystore.app.data.Airport
import com.proxystore.app.data.AirportCatalog
import com.proxystore.app.data.AirportCategory
import com.proxystore.app.data.AirportFilter
import com.proxystore.app.data.CatalogQuery
import com.proxystore.app.data.ClientFilter
import com.proxystore.app.data.DownloadStatus
import com.proxystore.app.data.DownloadTask
import com.proxystore.app.data.LatestRelease
import com.proxystore.app.data.ProxyCatalog
import com.proxystore.app.data.ProxyClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class StoreUiState(
    val query: String = "",
    val clientFilter: ClientFilter = ClientFilter.ALL,
    val airportQuery: String = "",
    val airportFilter: AirportFilter = AirportFilter.ALL,
    val favoriteClients: Set<String> = emptySet(),
    val favoriteAirports: Set<String> = emptySet(),
    val customAirports: List<Airport> = emptyList(),
    val downloads: List<DownloadTask> = emptyList(),
    val selectedClientId: String? = null,
    val release: LatestRelease? = null,
    val releaseLoading: Boolean = false,
    val releaseError: String? = null,
    val snackbar: String? = null,
)

class ProxyStoreViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ProxyStoreApp
    private val jobs = mutableMapOf<String, Job>()

    private val _state = MutableStateFlow(
        StoreUiState(
            favoriteClients = app.favoritesStore.favoriteClientIds(),
            favoriteAirports = app.favoritesStore.favoriteAirportIds(),
            customAirports = app.customAirportStore.list(),
            downloads = app.downloadHistoryStore.list().reversed(),
        ),
    )
    val state: StateFlow<StoreUiState> = _state

    fun setQuery(value: String) = _state.update { it.copy(query = value) }
    fun setClientFilter(filter: ClientFilter) = _state.update { it.copy(clientFilter = filter) }
    fun setAirportQuery(value: String) = _state.update { it.copy(airportQuery = value) }
    fun setAirportFilter(filter: AirportFilter) = _state.update { it.copy(airportFilter = filter) }
    fun consumeSnackbar() = _state.update { it.copy(snackbar = null) }
    fun showMessage(message: String) = _state.update { it.copy(snackbar = message) }

    fun visibleClients(): List<ProxyClient> {
        val s = _state.value
        return CatalogQuery.filterClients(ProxyCatalog.clients, s.query, s.clientFilter)
    }

    fun allAirports(): List<Airport> = AirportCatalog.curated + _state.value.customAirports

    fun visibleAirports(): List<Airport> {
        val s = _state.value
        return CatalogQuery.filterAirports(allAirports(), s.airportQuery, s.airportFilter)
    }

    fun openClient(id: String) {
        _state.update { it.copy(selectedClientId = id, release = null, releaseError = null, releaseLoading = false) }
        val client = ProxyCatalog.byId(id) ?: return
        if (client.supportsLiveGithubRelease) {
            refreshRelease(client)
        }
    }

    fun closeClient() = _state.update {
        it.copy(selectedClientId = null, release = null, releaseError = null, releaseLoading = false)
    }

    fun refreshRelease(client: ProxyClient) {
        val owner = client.githubOwner ?: return
        val repo = client.githubRepo ?: return
        viewModelScope.launch {
            _state.update { it.copy(releaseLoading = true, releaseError = null) }
            try {
                val release = app.gitHubReleaseClient.fetchLatest(owner, repo)
                _state.update { it.copy(release = release, releaseLoading = false) }
            } catch (error: Exception) {
                _state.update {
                    it.copy(
                        releaseLoading = false,
                        releaseError = error.message ?: "无法获取最新版本",
                    )
                }
            }
        }
    }

    fun toggleClientFavorite(id: String) {
        val next = app.favoritesStore.toggleClient(id)
        _state.update { it.copy(favoriteClients = next) }
    }

    fun toggleAirportFavorite(id: String) {
        val next = app.favoritesStore.toggleAirport(id)
        _state.update { it.copy(favoriteAirports = next) }
    }

    fun addCustomAirport(name: String, category: AirportCategory, url: String, note: String) {
        if (name.isBlank() || url.isBlank()) {
            showMessage("请填写机场名称和网址")
            return
        }
        app.customAirportStore.add(name, category, url, note)
        _state.update { it.copy(customAirports = app.customAirportStore.list(), snackbar = "已添加自建机场") }
    }

    fun deleteCustomAirport(id: String) {
        app.customAirportStore.delete(id)
        _state.update { it.copy(customAirports = app.customAirportStore.list(), snackbar = "已删除自建机场") }
    }

    fun startDownload(title: String, url: String) {
        val fileName = sanitizeFileName(title) + ".apk"
        val task = DownloadTask(
            id = UUID.randomUUID().toString(),
            title = title,
            url = url,
            fileName = fileName,
            status = DownloadStatus.QUEUED,
        )
        upsertDownload(task)
        val job = viewModelScope.launch {
            app.apkDownloader.download(task) { progress ->
                upsertDownload(progress)
                app.downloadHistoryStore.upsert(progress)
            }
        }
        jobs[task.id] = job
        job.invokeOnCompletion { jobs.remove(task.id) }
        showMessage("开始下载 $title")
    }

    fun cancelDownload(id: String) {
        jobs[id]?.cancel()
        _state.update { state ->
            state.copy(
                downloads = state.downloads.map {
                    if (it.id == id && it.status == DownloadStatus.RUNNING) {
                        it.copy(status = DownloadStatus.CANCELLED, error = "已取消")
                    } else it
                },
            )
        }
    }

    fun retryDownload(task: DownloadTask) {
        startDownload(task.title, task.url)
    }

    private fun upsertDownload(task: DownloadTask) {
        _state.update { state ->
            val others = state.downloads.filterNot { it.id == task.id }
            state.copy(downloads = listOf(task) + others)
        }
    }

    private fun sanitizeFileName(title: String): String {
        return title.replace(Regex("[^A-Za-z0-9._\\-\\u4e00-\\u9fff]+"), "_").ifBlank { "app" }
    }
}
