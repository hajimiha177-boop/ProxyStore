package com.proxystore.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class FavoritesStore(private val store: KeyValueStore) {
    fun favoriteClientIds(): Set<String> = readSet(KEY_CLIENTS)

    fun favoriteAirportIds(): Set<String> = readSet(KEY_AIRPORTS)

    fun toggleClient(id: String): Set<String> = toggle(KEY_CLIENTS, id)

    fun toggleAirport(id: String): Set<String> = toggle(KEY_AIRPORTS, id)

    fun isClientFavorite(id: String): Boolean = favoriteClientIds().contains(id)

    fun isAirportFavorite(id: String): Boolean = favoriteAirportIds().contains(id)

    private fun toggle(key: String, id: String): Set<String> {
        val next = readSet(key).toMutableSet()
        if (!next.add(id)) next.remove(id)
        store.put(key, JSONArray(next.toList()).toString())
        return next
    }

    private fun readSet(key: String): Set<String> {
        val raw = store.get(key) ?: return emptySet()
        return try {
            val array = JSONArray(raw)
            buildSet {
                for (i in 0 until array.length()) add(array.getString(i))
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    companion object {
        const val KEY_CLIENTS = "favorite_clients"
        const val KEY_AIRPORTS = "favorite_airports"
    }
}

class CustomAirportStore(private val store: KeyValueStore) {
    fun list(): List<Airport> {
        val raw = store.get(KEY) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    add(fromJson(array.getJSONObject(i)))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun add(
        name: String,
        category: AirportCategory,
        url: String,
        subscriptionNote: String,
    ): Airport {
        val airport = Airport(
            id = "custom-" + UUID.randomUUID().toString(),
            name = name.trim(),
            category = category,
            lineType = category.label,
            formats = listOf("Clash", "sing-box", "Shadowrocket", "V2Ray"),
            intro = subscriptionNote.ifBlank { "用户自建机场条目，可随时编辑或删除。" },
            url = url.trim(),
            subscriptionNote = subscriptionNote.trim(),
            custom = true,
        )
        persist(list() + airport)
        return airport
    }

    fun delete(id: String) {
        persist(list().filterNot { it.id == id })
    }

    private fun persist(items: List<Airport>) {
        val array = JSONArray()
        items.forEach { array.put(toJson(it)) }
        store.put(KEY, array.toString())
    }

    private fun toJson(airport: Airport): JSONObject = JSONObject()
        .put("id", airport.id)
        .put("name", airport.name)
        .put("category", airport.category.name)
        .put("url", airport.url)
        .put("note", airport.subscriptionNote)
        .put("intro", airport.intro)

    private fun fromJson(obj: JSONObject): Airport {
        val category = runCatching { AirportCategory.valueOf(obj.optString("category")) }
            .getOrDefault(AirportCategory.CUSTOM)
        val note = obj.optString("note")
        return Airport(
            id = obj.optString("id"),
            name = obj.optString("name"),
            category = category,
            lineType = category.label,
            formats = listOf("Clash", "sing-box", "Shadowrocket", "V2Ray"),
            intro = obj.optString("intro").ifBlank { note.ifBlank { "用户自建机场条目" } },
            url = obj.optString("url"),
            subscriptionNote = note,
            custom = true,
        )
    }

    companion object {
        const val KEY = "custom_airports"
    }
}

class DownloadHistoryStore(private val store: KeyValueStore) {
    fun list(): List<DownloadTask> {
        val raw = store.get(KEY) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        DownloadTask(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            url = obj.optString("url"),
                            fileName = obj.optString("fileName"),
                            status = runCatching { DownloadStatus.valueOf(obj.optString("status")) }
                                .getOrDefault(DownloadStatus.SUCCESS),
                            downloadedBytes = obj.optLong("downloadedBytes"),
                            totalBytes = obj.optLong("totalBytes"),
                            filePath = obj.optString("filePath").ifBlank { null },
                            error = obj.optString("error").ifBlank { null },
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun upsert(task: DownloadTask) {
        val next = list().filterNot { it.id == task.id } + task
        persist(next.takeLast(40))
    }

    private fun persist(items: List<DownloadTask>) {
        val array = JSONArray()
        items.forEach { task ->
            array.put(
                JSONObject()
                    .put("id", task.id)
                    .put("title", task.title)
                    .put("url", task.url)
                    .put("fileName", task.fileName)
                    .put("status", task.status.name)
                    .put("downloadedBytes", task.downloadedBytes)
                    .put("totalBytes", task.totalBytes)
                    .put("filePath", task.filePath ?: "")
                    .put("error", task.error ?: ""),
            )
        }
        store.put(KEY, array.toString())
    }

    companion object {
        const val KEY = "download_history"
    }
}
