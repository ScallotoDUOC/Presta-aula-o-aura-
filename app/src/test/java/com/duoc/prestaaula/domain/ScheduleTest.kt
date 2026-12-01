package com.duoc.prestaaula.domain

import com.duoc.prestaaula.domain.model.EquipmentTypes
import com.duoc.prestaaula.domain.model.TimeBlocks
import com.duoc.prestaaula.domain.model.WeekDays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleTest {

    @Test fun bloques_estanNumeradosDesdeUnoYSinRepetir() {
        val numbers = TimeBlocks.all.map { it.number }
        assertEquals((1..numbers.size).toList(), numbers)
    }

    @Test fun bloques_labelConocido() {
        assertTrue(TimeBlocks.label(1).startsWith("Bloque 1"))
    }

    @Test fun bloques_labelDeUnBloqueInexistente() {
        assertEquals("Bloque 99", TimeBlocks.label(99))
    }

    @Test fun dias_deLunesAViernes() {
        assertEquals(listOf(1, 2, 3, 4, 5), WeekDays.numbers)
        assertEquals("Lunes", WeekDays.name(1))
        assertEquals("Viernes", WeekDays.name(5))
        assertEquals("Día 7", WeekDays.name(7))
    }

    @Test fun tiposDeEquipo_incluyenLosDelCatalogoBase() {
        assertTrue(EquipmentTypes.all.containsAll(listOf("Notebook", "Tablet", "Proyector", "Cable HDMI")))
        assertEquals(EquipmentTypes.all.size, EquipmentTypes.all.toSet().size)
    }
}
