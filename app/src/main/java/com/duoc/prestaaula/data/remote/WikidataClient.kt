package com.duoc.prestaaula.data.remote

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Obtiene texto desde una URL. Se separa en una interfaz para poder probar el repositorio sin internet. */
fun interface HttpFetcher {
    suspend fun get(url: String): String
}

class HttpUrlFetcher : HttpFetcher {
    override suspend fun get(url: String): String = withContext(Dispatchers.IO) {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("User-Agent", "PrestaAula/1.0 (app escolar de prestamo de equipos)")
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode !in 200..299) {
                throw java.io.IOException("Código HTTP ${connection.responseCode}")
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}

/** Construcción de las direcciones de la API pública de Wikidata (https://www.wikidata.org/w/api.php). */
object WikidataUrls {
    private const val BASE = "https://www.wikidata.org/w/api.php"

    private fun enc(value: String) = URLEncoder.encode(value, "UTF-8")

    fun search(query: String, limit: Int = 10): String =
        "$BASE?action=wbsearchentities&search=${enc(query)}&language=es&uselang=es&type=item&limit=$limit&format=json"

    fun claims(ids: List<String>): String =
        "$BASE?action=wbgetentities&ids=${enc(ids.joinToString("|"))}&props=claims&format=json"

    fun labels(ids: List<String>): String =
        "$BASE?action=wbgetentities&ids=${enc(ids.joinToString("|"))}&props=labels&languages=es|en&format=json"
}
