package com.duoc.prestaaula.data.repository

import com.duoc.prestaaula.data.remote.DeviceSuggestion
import com.duoc.prestaaula.data.remote.DeviceTypeMapper
import com.duoc.prestaaula.data.remote.HttpFetcher
import com.duoc.prestaaula.data.remote.WikidataParser
import com.duoc.prestaaula.data.remote.WikidataUrls
import com.duoc.prestaaula.domain.model.Outcome
import java.io.IOException

/**
 * Consulta el catálogo público de Wikidata para sugerir marca y tipo al agregar un equipo.
 * Es solo una ayuda: el usuario siempre puede corregir los datos antes de guardar.
 */
class DeviceCatalogRepository(private val fetcher: HttpFetcher) {

    suspend fun search(query: String): Outcome<List<DeviceSuggestion>> {
        val text = query.trim()
        if (text.length < 3) return Outcome.Failure("Escribe al menos 3 letras para buscar")
        return try {
            val hits = WikidataParser.parseSearch(fetcher.get(WikidataUrls.search(text)))
            if (hits.isEmpty()) return Outcome.Success(emptyList())

            val info = WikidataParser.parseClaims(fetcher.get(WikidataUrls.claims(hits.map { it.id })))
            val relatedIds = info.values.flatMap { it.manufacturerIds + it.instanceOfIds }.distinct()
            val labels = if (relatedIds.isEmpty()) emptyMap()
            else WikidataParser.parseLabels(fetcher.get(WikidataUrls.labels(relatedIds)))

            val suggestions = hits.mapNotNull { hit ->
                val entity = info[hit.id]
                val brand = entity?.manufacturerIds?.firstNotNullOfOrNull { labels[it] }
                val kinds = entity?.instanceOfIds?.mapNotNull { labels[it] }.orEmpty()
                val type = DeviceTypeMapper.infer(hit.description, *kinds.toTypedArray())
                // Se descartan resultados que no parecen equipos (personas, películas, lugares...).
                if (brand == null && type == null) null
                else DeviceSuggestion(hit.id, hit.label, hit.description, brand, type)
            }
            Outcome.Success(suggestions)
        } catch (e: IOException) {
            Outcome.Failure("No se pudo consultar el catálogo. Revisa tu conexión a internet.")
        } catch (e: Exception) {
            Outcome.Failure("El catálogo en línea no respondió como se esperaba")
        }
    }
}
