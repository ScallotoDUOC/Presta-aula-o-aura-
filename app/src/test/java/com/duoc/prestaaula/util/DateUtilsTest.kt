package com.duoc.prestaaula.util

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DateUtilsTest {

    @Test fun format_usaDiaMesAnio() {
        val epoch = LocalDate.of(2026, 11, 30).toEpochDay()
        assertEquals("30/11/2026", DateUtils.format(epoch))
    }

    @Test fun format_rellenaConCeros() {
        assertEquals("05/01/2026", DateUtils.format(LocalDate.of(2026, 1, 5).toEpochDay()))
    }

    @Test fun today_coincideConElCalendario() {
        val before = LocalDate.now().toEpochDay()
        val value = DateUtils.today()
        val after = LocalDate.now().toEpochDay()
        assertTrue(value in before..after)
    }

    @Test fun utc_ida_y_vuelta() {
        listOf(0L, 1L, 20_000L, -1L, -365L).forEach {
            assertEquals(it, DateUtils.fromUtcMillis(DateUtils.toUtcMillis(it)))
        }
    }

    @Test fun fromUtcMillis_redondeaHaciaAbajoEnNegativos() {
        assertEquals(-1L, DateUtils.fromUtcMillis(-1L))
    }

    @Test fun toUtcMillis_unDiaSonVeinticuatroHoras() {
        assertEquals(86_400_000L, DateUtils.toUtcMillis(1))
    }
}
