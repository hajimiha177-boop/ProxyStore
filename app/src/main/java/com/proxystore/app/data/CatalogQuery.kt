package com.proxystore.app.data

object CatalogQuery {
    fun filterClients(
        clients: List<ProxyClient>,
        query: String,
        filter: ClientFilter,
    ): List<ProxyClient> {
        val needle = query.trim().lowercase()
        return clients.filter { client ->
            matchesFilter(client, filter) && matchesQuery(client, needle)
        }
    }

    fun matchesFilter(client: ProxyClient, filter: ClientFilter): Boolean = when (filter) {
        ClientFilter.ALL -> true
        ClientFilter.MAINSTREAM -> client.popularity == Popularity.MAINSTREAM && !client.original
        ClientFilter.NICHE -> client.popularity == Popularity.NICHE && !client.original
        ClientFilter.OPEN -> client.source == SourceKind.OPEN
        ClientFilter.CLOSED -> client.source == SourceKind.CLOSED
        ClientFilter.ANDROID_ONLY -> client.platforms.contains(Platform.ANDROID)
        ClientFilter.ORIGINAL, ClientFilter.AUTHOR -> client.original
    }

    fun matchesQuery(client: ProxyClient, needle: String): Boolean {
        if (needle.isEmpty()) return true
        return client.searchBlob.contains(needle)
    }

    fun filterAirports(
        airports: List<Airport>,
        query: String,
        filter: AirportFilter,
    ): List<Airport> {
        val needle = query.trim().lowercase()
        return airports.filter { airport ->
            val categoryOk = when (filter) {
                AirportFilter.ALL -> true
                AirportFilter.IEPL -> airport.category == AirportCategory.IEPL
                AirportFilter.VETERAN -> airport.category == AirportCategory.VETERAN
                AirportFilter.RELAY -> airport.category == AirportCategory.RELAY
                AirportFilter.PAYG -> airport.category == AirportCategory.PAYG
                AirportFilter.CUSTOM -> airport.custom || airport.category == AirportCategory.CUSTOM
            }
            val queryOk = needle.isEmpty() ||
                airport.name.lowercase().contains(needle) ||
                airport.intro.lowercase().contains(needle) ||
                airport.lineType.lowercase().contains(needle) ||
                airport.formats.any { it.lowercase().contains(needle) } ||
                airport.url.lowercase().contains(needle)
            categoryOk && queryOk
        }
    }
}
