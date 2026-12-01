package com.duoc.prestaaula.data.remote

import com.duoc.prestaaula.domain.model.EquipmentTypes
import java.text.Normalizer

/** Deduce el tipo de equipo del colegio a partir de los textos que entrega el catálogo. Lógica pura. */
object DeviceTypeMapper {
    private val rules: List<Pair<String, List<String>>> = listOf(
        "Cable HDMI" to listOf("hdmi"),
        "Proyector" to listOf("proyector", "projector"),
        "Tablet" to listOf("tablet", "tableta", "ipad"),
        "Notebook" to listOf("laptop", "notebook", "portatil", "ultrabook", "chromebook", "netbook"),
        "Parlante" to listOf("parlante", "altavoz", "speaker", "altoparlante")
    )

    fun infer(vararg texts: String?): String? {
        val haystack = normalize(texts.filterNotNull().joinToString(" "))
        if (haystack.isBlank()) return null
        for ((type, words) in rules) {
            if (words.any { haystack.contains(it) } && type in EquipmentTypes.all) return type
        }
        return null
    }

    private fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
}
