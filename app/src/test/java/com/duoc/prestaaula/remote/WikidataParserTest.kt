package com.duoc.prestaaula.remote

import com.duoc.prestaaula.data.remote.WikidataParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WikidataParserTest {

    private val searchJson = """
        {"searchinfo":{"search":"thinkpad"},
         "search":[
           {"id":"Q111","title":"Q111","label":"ThinkPad T14","description":"laptop de Lenovo","match":{"type":"label","language":"es","text":"ThinkPad T14"}},
           {"id":"Q222","title":"Q222","description":"sin etiqueta","match":{"type":"alias","language":"es","text":"Alias X"}},
           {"title":"sin id","label":"descartado"}
         ],"success":1}
    """.trimIndent()

    private val claimsJson = """
        {"entities":{
          "Q111":{"type":"item","id":"Q111","claims":{
            "P176":[{"mainsnak":{"snaktype":"value","property":"P176","datavalue":{"value":{"entity-type":"item","id":"Q50"},"type":"wikibase-entityid"}}}],
            "P31":[{"mainsnak":{"snaktype":"value","property":"P31","datavalue":{"value":{"entity-type":"item","id":"Q3962"},"type":"wikibase-entityid"}}},
                   {"mainsnak":{"snaktype":"somevalue","property":"P31"}}]}},
          "Q222":{"type":"item","id":"Q222","claims":{}},
          "Q333":{"type":"item","id":"Q333"}
        }}
    """.trimIndent()

    private val labelsJson = """
        {"entities":{
          "Q50":{"id":"Q50","labels":{"en":{"language":"en","value":"Lenovo"}}},
          "Q3962":{"id":"Q3962","labels":{"es":{"language":"es","value":"computadora portátil"},"en":{"language":"en","value":"laptop"}}},
          "Q9":{"id":"Q9","labels":{"fr":{"language":"fr","value":"seul en français"}}},
          "Q8":{"id":"Q8"}
        }}
    """.trimIndent()

    @Test fun search_leeIdEtiquetaYDescripcion() {
        val hits = WikidataParser.parseSearch(searchJson)
        assertEquals(2, hits.size)
        assertEquals("Q111", hits[0].id)
        assertEquals("ThinkPad T14", hits[0].label)
        assertEquals("laptop de Lenovo", hits[0].description)
    }

    @Test fun search_sinEtiquetaUsaElTextoCoincidente() {
        assertEquals("Alias X", WikidataParser.parseSearch(searchJson)[1].label)
    }

    @Test fun search_jsonInvalidoODeOtraForma_devuelveVacio() {
        assertTrue(WikidataParser.parseSearch("no es json").isEmpty())
        assertTrue(WikidataParser.parseSearch("[]").isEmpty())
        assertTrue(WikidataParser.parseSearch("{}").isEmpty())
        assertTrue(WikidataParser.parseSearch("").isEmpty())
    }

    @Test fun claims_leeFabricanteYTipo() {
        val info = WikidataParser.parseClaims(claimsJson)
        assertEquals(listOf("Q50"), info.getValue("Q111").manufacturerIds)
        assertEquals(listOf("Q3962"), info.getValue("Q111").instanceOfIds)
    }

    @Test fun claims_ignoraValoresDesconocidosYItemsSinClaims() {
        val info = WikidataParser.parseClaims(claimsJson)
        assertTrue(info.getValue("Q222").manufacturerIds.isEmpty())
        assertTrue(info.getValue("Q333").instanceOfIds.isEmpty())
    }

    @Test fun claims_jsonInvalido_devuelveVacio() {
        assertTrue(WikidataParser.parseClaims("<html>").isEmpty())
    }

    @Test fun labels_prefiereEspanolLuegoInglesLuegoCualquiera() {
        val labels = WikidataParser.parseLabels(labelsJson)
        assertEquals("computadora portátil", labels["Q3962"])
        assertEquals("Lenovo", labels["Q50"])
        assertEquals("seul en français", labels["Q9"])
        assertNull(labels["Q8"])
    }
}
