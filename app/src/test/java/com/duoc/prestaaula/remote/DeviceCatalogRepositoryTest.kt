package com.duoc.prestaaula.remote

import com.duoc.prestaaula.data.remote.HttpFetcher
import com.duoc.prestaaula.data.repository.DeviceCatalogRepository
import com.duoc.prestaaula.domain.model.Outcome
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceCatalogRepositoryTest {

    private val search = """{"search":[
        {"id":"Q1","label":"ThinkPad T14","description":"laptop"},
        {"id":"Q2","label":"Epson EB-X06","description":"proyector"},
        {"id":"Q3","label":"Cosa","description":"un lugar"},
        {"id":"Q4","label":"Galaxy Tab","description":"tableta de Samsung"}]}"""
    private val claims = """{"entities":{
        "Q1":{"claims":{"P176":[{"mainsnak":{"datavalue":{"value":{"id":"Q50"}}}}],"P31":[{"mainsnak":{"datavalue":{"value":{"id":"Q60"}}}}]}},
        "Q2":{"claims":{"P176":[{"mainsnak":{"datavalue":{"value":{"id":"Q70"}}}}]}},
        "Q3":{"claims":{}},
        "Q4":{"claims":{}}}}"""
    private val labels = """{"entities":{
        "Q50":{"labels":{"en":{"value":"Lenovo"}}},
        "Q60":{"labels":{"es":{"value":"computadora portátil"}}},
        "Q70":{"labels":{"en":{"value":"Epson"}}}}}"""

    private class FakeFetcher(private val respond: (String) -> String) : HttpFetcher {
        val urls = mutableListOf<String>()
        override suspend fun get(url: String): String { urls += url; return respond(url) }
    }

    private fun fake() = FakeFetcher { url ->
        when {
            "wbsearchentities" in url -> search
            "props=claims" in url -> claims
            else -> labels
        }
    }

    @Test fun consultaMuyCorta_noLlamaALaRed() = runBlocking {
        val f = fake()
        val r = DeviceCatalogRepository(f).search("ab")
        assertTrue(r is Outcome.Failure)
        assertTrue(f.urls.isEmpty())
    }

    @Test fun combinaMarcaYTipoYDescartaLoQueNoEsUnEquipo() = runBlocking {
        val r = DeviceCatalogRepository(fake()).search("thinkpad") as Outcome.Success
        assertEquals(listOf("Q1", "Q2", "Q4"), r.value.map { it.id })
        val t14 = r.value[0]
        assertEquals("Lenovo", t14.brand)
        assertEquals("Notebook", t14.suggestedType)
        assertEquals("Epson", r.value[1].brand)
        assertEquals("Proyector", r.value[1].suggestedType)
        assertEquals("Tablet", r.value[2].suggestedType)
    }

    @Test fun sinResultados_devuelveListaVaciaSinMasLlamadas() = runBlocking {
        val f = FakeFetcher { """{"search":[]}""" }
        val r = DeviceCatalogRepository(f).search("zzzzzz") as Outcome.Success
        assertTrue(r.value.isEmpty())
        assertEquals(1, f.urls.size)
    }

    @Test fun usaLaApiPublicaDeWikidataConLaConsultaCodificada() = runBlocking {
        val f = fake()
        DeviceCatalogRepository(f).search("Epson EB X06")
        assertTrue(f.urls.first().startsWith("https://www.wikidata.org/w/api.php?action=wbsearchentities"))
        assertTrue(f.urls.first().contains("search=Epson+EB+X06"))
    }

    @Test fun errorDeRed_devuelveMensajeAmigable() = runBlocking {
        val r = DeviceCatalogRepository(FakeFetcher { throw IOException("sin conexión") }).search("thinkpad")
        assertEquals(
            "No se pudo consultar el catálogo. Revisa tu conexión a internet.",
            (r as Outcome.Failure).message
        )
    }

    @Test fun respuestaInesperada_noCierraLaApp() = runBlocking {
        val r = DeviceCatalogRepository(FakeFetcher { "<html>error</html>" }).search("thinkpad")
        assertTrue(r is Outcome.Success)
        assertTrue((r as Outcome.Success).value.isEmpty())
    }
}
