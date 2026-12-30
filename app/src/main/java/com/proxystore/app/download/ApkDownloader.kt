package com.proxystore.app.download

import com.proxystore.app.data.DownloadStatus
import com.proxystore.app.data.DownloadTask
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import kotlin.coroutines.coroutineContext

class ApkDownloader(
    private val http: OkHttpClient,
    private val downloadsDir: File,
) {
    suspend fun download(
        task: DownloadTask,
        onProgress: (DownloadTask) -> Unit,
    ): DownloadTask = withContext(Dispatchers.IO) {
        downloadsDir.mkdirs()
        val target = File(downloadsDir, task.fileName)
        val tmp = File(downloadsDir, task.fileName + ".part")
        var current = task.copy(status = DownloadStatus.RUNNING, downloadedBytes = 0L, error = null)
        onProgress(current)
        val request = Request.Builder()
            .url(task.url)
            .header("User-Agent", "ProxyStore/1.0.0")
            .build()
        try {
            http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("下载失败 HTTP ${response.code}")
                }
                val body = response.body ?: throw IOException("空响应")
                val total = body.contentLength()
                current = current.copy(totalBytes = total)
                onProgress(current)
                body.byteStream().use { input ->
                    tmp.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var read: Int
                        var downloaded = 0L
                        var lastEmit = 0L
                        while (input.read(buffer).also { read = it } != -1) {
                            coroutineContext.ensureActive()
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmit > 120 || downloaded == total) {
                                current = current.copy(downloadedBytes = downloaded, totalBytes = total)
                                onProgress(current)
                                lastEmit = now
                            }
                        }
                        current = current.copy(downloadedBytes = downloaded, totalBytes = if (total > 0) total else downloaded)
                    }
                }
            }
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            current.copy(
                status = DownloadStatus.SUCCESS,
                filePath = target.absolutePath,
                downloadedBytes = target.length(),
                totalBytes = target.length(),
            ).also(onProgress)
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            tmp.delete()
            current.copy(status = DownloadStatus.CANCELLED, error = "已取消").also(onProgress)
            throw cancelled
        } catch (error: Exception) {
            tmp.delete()
            current.copy(status = DownloadStatus.FAILED, error = error.message ?: "下载失败").also(onProgress)
        }
    }
}
