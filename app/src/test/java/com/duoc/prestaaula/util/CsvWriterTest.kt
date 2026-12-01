package com.duoc.prestaaula.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvWriterTest {

    @Test fun separaColumnasConPuntoYComaYFilasConCrlf() {
        val csv = CsvWriter.toCsv(listOf(listOf("A", "B"), listOf("1", "2")))
        assertEquals("A;B\r\n1;2", csv)
    }

    @Test fun listaVacia_generaTextoVacio() {
        assertEquals("", CsvWriter.toCsv(emptyList()))
    }

    @Test fun textoSimple_noSeEntrecomilla() {
        assertEquals("Notebook Lenovo", CsvWriter.escape("Notebook Lenovo"))
    }

    @Test fun separadorEnElTexto_seEntrecomilla() {
        assertEquals("\"a;b\"", CsvWriter.escape("a;b"))
    }

    @Test fun comillasSeDuplican() {
        assertEquals("\"dijo \"\"hola\"\"\"", CsvWriter.escape("dijo \"hola\""))
    }

    @Test fun saltoDeLinea_seEntrecomilla() {
        assertEquals("\"linea1\nlinea2\"", CsvWriter.escape("linea1\nlinea2"))
    }

    @Test fun inyeccionDeFormulas_seNeutraliza() {
        listOf("=SUM(A1:A2)", "+1", "-1", "@cmd").forEach {
            assertEquals("'$it", CsvWriter.escape(it))
        }
    }

    @Test fun formulaConPuntoYComa_seNeutralizaYSeEntrecomilla() {
        assertEquals("\"'=A1;B1\"", CsvWriter.escape("=A1;B1"))
    }

    @Test fun textoVacio_sigueVacio() {
        assertEquals("", CsvWriter.escape(""))
    }

    @Test fun acentosYEnie_seConservan() {
        assertEquals("Año;Cámara", CsvWriter.toCsv(listOf(listOf("Año", "Cámara"))))
    }
}
