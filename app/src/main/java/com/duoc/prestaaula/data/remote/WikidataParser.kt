package com.duoc.prestaaula.data.remote

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

data class SearchHit(val id: String, val label: String, val description: String)

data class EntityInfo(val manufacturerIds: List<String>, val instanceOfIds: List<String>)

/** Interpreta las respuestas JSON de la API de Wikidata. Lógica pura: no usa red ni Android. */
object WikidataParser {
    private const val MANUFACTURER = "P176"
    private const val INSTANCE_OF = "P31"

    private fun root(json: String): JsonObject? =
        runCatching { JsonParser.parseString(json) }.getOrNull()?.takeIf { it.isJsonObject }?.asJsonObject

    private fun JsonElement?.str(): String? =
        if (this != null && this.isJsonPrimitive) this.asString else null

    /** Respuesta de `action=wbsearchentities`. */
    fun parseSearch(json: String): List<SearchHit> {
        val array = root(json)?.getAsJsonArray("search") ?: return emptyList()
        return array.mapNotNull { el ->
            val o = el.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            val id = o.get("id").str() ?: return@mapNotNull null
            val label = (o.get("label").str() ?: o.get("match")?.asJsonObject?.get("text").str()) ?: return@mapNotNull null
            SearchHit(id, label, o.get("description").str() ?: "")
        }
    }

    /** Respuesta de `action=wbgetentities&props=claims`: fabricante (P176) y "es un" (P31) de cada ítem. */
    fun parseClaims(json: String): Map<String, EntityInfo> {
        val entities = root(json)?.getAsJsonObject("entities") ?: return emptyMap()
        return entities.entrySet().associate { (id, value) ->
            val claims = value.takeIf { it.isJsonObject }?.asJsonObject?.getAsJsonObject("claims")
            id to EntityInfo(claimIds(claims, MANUFACTURER), claimIds(claims, INSTANCE_OF))
        }
    }

    private fun claimIds(claims: JsonObject?, property: String): List<String> {
        val array = claims?.getAsJsonArray(property) ?: return emptyList()
        return array.mapNotNull { claim ->
            claim.takeIf { it.isJsonObject }?.asJsonObject
                ?.getAsJsonObject("mainsnak")
                ?.getAsJsonObject("datavalue")
                ?.getAsJsonObject("value")
                ?.get("id").str()
        }
    }

    /** Respuesta de `action=wbgetentities&props=labels`: nombre de cada ítem (español, o inglés si falta). */
    fun parseLabels(json: String): Map<String, String> {
        val entities = root(json)?.getAsJsonObject("entities") ?: return emptyMap()
        val result = mutableMapOf<String, String>()
        for ((id, value) in entities.entrySet()) {
            val labels = value.takeIf { it.isJsonObject }?.asJsonObject?.getAsJsonObject("labels") ?: continue
            val text = labels.getAsJsonObject("es")?.get("value").str()
                ?: labels.getAsJsonObject("en")?.get("value").str()
                ?: labels.entrySet().firstOrNull()?.value?.takeIf { it.isJsonObject }?.asJsonObject?.get("value").str()
            if (text != null) result[id] = text
        }
        return result
    }
}
