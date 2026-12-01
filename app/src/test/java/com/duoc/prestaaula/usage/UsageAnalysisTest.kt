package com.duoc.prestaaula.usage

import com.duoc.prestaaula.data.local.entity.EquipmentEntity
import com.duoc.prestaaula.data.local.entity.LoanDetail
import com.duoc.prestaaula.data.local.entity.LoanEntity
import com.duoc.prestaaula.data.local.entity.LoanStatus
import com.duoc.prestaaula.data.local.entity.ReturnCondition
import com.duoc.prestaaula.domain.model.TimeBlocks
import com.duoc.prestaaula.domain.usage.TeacherRef
import com.duoc.prestaaula.domain.usage.UsageAnalysis
import com.duoc.prestaaula.domain.usage.UsagePeriod
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsageAnalysisTest {

    private fun loan(
        id: Long = 1,
        equipmentId: Long = 1,
        teacherId: Long = 1,
        teacher: String = "Ana Pérez",
        type: String = "Notebook",
        course: String = "5° A",
        day: Long = 100,
        block: Int = 1,
        status: LoanStatus = LoanStatus.DEVUELTA,
        condition: ReturnCondition? = null
    ) = LoanDetail(
        loan = LoanEntity(
            id = id, equipmentId = equipmentId, teacherId = teacherId, course = course,
            dateEpochDay = day, block = block, status = status, returnCondition = condition
        ),
        equipmentType = type,
        equipmentBrand = "Lenovo",
        equipmentCode = "NB-00$equipmentId",
        teacherName = teacher
    )

    // ---- incidencias y filtros ----

    @Test fun isIncident_soloCuandoLaDevolucionNoFueEnBuenEstado() {
        assertFalse(UsageAnalysis.isIncident(loan(condition = null)))
        assertFalse(UsageAnalysis.isIncident(loan(condition = ReturnCondition.BUEN_ESTADO)))
        assertTrue(UsageAnalysis.isIncident(loan(condition = ReturnCondition.CON_DANOS)))
        assertTrue(UsageAnalysis.isIncident(loan(condition = ReturnCondition.INCOMPLETO)))
    }

    @Test fun inPeriod_sieteDiasIncluyeHoyYSeisDiasAtras() {
        val today = 1000L
        assertTrue(UsageAnalysis.inPeriod(1000, UsagePeriod.SEMANA, today))
        assertTrue(UsageAnalysis.inPeriod(994, UsagePeriod.SEMANA, today))
        assertFalse(UsageAnalysis.inPeriod(993, UsagePeriod.SEMANA, today))
    }

    @Test fun inPeriod_excluyeFechasFuturas() {
        assertFalse(UsageAnalysis.inPeriod(1001, UsagePeriod.DIAS_30, 1000))
    }

    @Test fun inPeriod_todoNoFiltra() {
        assertTrue(UsageAnalysis.inPeriod(-5000, UsagePeriod.TODO, 1000))
        assertTrue(UsageAnalysis.inPeriod(9000, UsagePeriod.TODO, 1000))
    }

    @Test fun inPeriod_treintaYNoventaDias() {
        assertTrue(UsageAnalysis.inPeriod(971, UsagePeriod.DIAS_30, 1000))
        assertFalse(UsageAnalysis.inPeriod(970, UsagePeriod.DIAS_30, 1000))
        assertTrue(UsageAnalysis.inPeriod(911, UsagePeriod.DIAS_90, 1000))
        assertFalse(UsageAnalysis.inPeriod(910, UsagePeriod.DIAS_90, 1000))
    }

    @Test fun valid_descartaLasCanceladas() {
        val list = listOf(
            loan(id = 1, status = LoanStatus.CANCELADA),
            loan(id = 2, status = LoanStatus.RESERVADA),
            loan(id = 3, status = LoanStatus.DEVUELTA)
        )
        assertEquals(listOf(2L, 3L), UsageAnalysis.valid(list).map { it.loan.id })
    }

    // ---- por docente ----

    @Test fun byTeacher_cuentaReservasDevueltasCanceladasEIncidencias() {
        val loans = listOf(
            loan(id = 1, teacherId = 1, status = LoanStatus.DEVUELTA, condition = ReturnCondition.BUEN_ESTADO),
            loan(id = 2, teacherId = 1, status = LoanStatus.DEVUELTA, condition = ReturnCondition.CON_DANOS),
            loan(id = 3, teacherId = 1, status = LoanStatus.CANCELADA),
            loan(id = 4, teacherId = 1, status = LoanStatus.RESERVADA)
        )
        val t = UsageAnalysis.byTeacher(loans, emptyList()).single()
        assertEquals(3, t.total)
        assertEquals(2, t.returned)
        assertEquals(1, t.cancelled)
        assertEquals(1, t.incidents)
    }

    @Test fun byTeacher_incluyeDocentesSinReservasConCeros() {
        val loans = listOf(loan(teacherId = 1, teacher = "Ana Pérez"))
        val teachers = listOf(TeacherRef(1, "Ana Pérez"), TeacherRef(2, "Carlos Rojas"))
        val result = UsageAnalysis.byTeacher(loans, teachers)
        assertEquals(2, result.size)
        val idle = result.first { it.teacherId == 2L }
        assertEquals(0, idle.total)
        assertEquals(0, idle.incidents)
    }

    @Test fun byTeacher_ordenaPorUsoYLuegoPorNombre() {
        val loans = listOf(
            loan(id = 1, teacherId = 1, teacher = "Zoe Díaz"),
            loan(id = 2, teacherId = 2, teacher = "Ana Pérez"),
            loan(id = 3, teacherId = 3, teacher = "Beto Soto"),
            loan(id = 4, teacherId = 3, teacher = "Beto Soto")
        )
        val names = UsageAnalysis.byTeacher(loans, emptyList()).map { it.name }
        assertEquals(listOf("Beto Soto", "Ana Pérez", "Zoe Díaz"), names)
    }

    @Test fun byTeacher_sinDatos_listaVacia() {
        assertTrue(UsageAnalysis.byTeacher(emptyList(), emptyList()).isEmpty())
    }

    // ---- por curso y tipo ----

    @Test fun byCourse_agrupaSinDistinguirMayusculasNiEspacios() {
        val loans = listOf(
            loan(id = 1, course = "5° A"),
            loan(id = 2, course = " 5° a "),
            loan(id = 3, course = "6° B")
        )
        val result = UsageAnalysis.byCourse(loans)
        assertEquals(2, result.size)
        assertEquals(2, result.first().value)
        assertEquals("5° A", result.first().label)
    }

    @Test fun byCourse_cursoEnBlancoSeMuestraComoSinCurso() {
        val result = UsageAnalysis.byCourse(listOf(loan(course = "  ")))
        assertEquals("Sin curso", result.single().label)
    }

    @Test fun byType_cuentaYOrdenaDeMayorAMenor() {
        val loans = listOf(
            loan(id = 1, type = "Tablet"),
            loan(id = 2, type = "Notebook"),
            loan(id = 3, type = "Notebook")
        )
        val result = UsageAnalysis.byType(loans)
        assertEquals(listOf("Notebook", "Tablet"), result.map { it.label })
        assertEquals(listOf(2, 1), result.map { it.value })
    }

    // ---- por bloque y semana ----

    @Test fun byBlock_devuelveUnaFilaPorBloqueEnOrden() {
        val loans = listOf(loan(block = 1), loan(block = 1), loan(block = 3))
        val result = UsageAnalysis.byBlock(loans)
        assertEquals(TimeBlocks.all.size, result.size)
        assertEquals(TimeBlocks.all.map { it.label }, result.map { it.label })
        assertEquals(2, result[0].value)
        assertEquals(0, result[1].value)
        assertEquals(1, result[2].value)
    }

    @Test fun weekly_agrupaPorSemanaIsoYOrdenaDeAntiguaAReciente() {
        val monday = LocalDate.of(2026, 11, 23).toEpochDay()   // semana 48
        val loans = listOf(
            loan(id = 1, day = monday + 7),     // semana 49
            loan(id = 2, day = monday),         // semana 48
            loan(id = 3, day = monday + 4)      // semana 48
        )
        val result = UsageAnalysis.weekly(loans)
        assertEquals(listOf("Semana 48 de 2026", "Semana 49 de 2026"), result.map { it.label })
        assertEquals(listOf(2, 1), result.map { it.value })
    }

    @Test fun weekly_cambioDeAnioOrdenaCorrectamente() {
        val dec = LocalDate.of(2026, 12, 28).toEpochDay()   // semana 53 de 2026
        val jan = LocalDate.of(2027, 1, 5).toEpochDay()     // semana 1 de 2027
        val result = UsageAnalysis.weekly(listOf(loan(id = 1, day = jan), loan(id = 2, day = dec)))
        assertEquals(listOf("Semana 53 de 2026", "Semana 1 de 2027"), result.map { it.label })
    }

    // ---- ranking de equipos ----

    @Test fun equipmentRanking_ordenaPorReservasEIncluyeEquiposSinUso() {
        val equipment = listOf(
            EquipmentEntity(id = 1, type = "Notebook", brand = "Lenovo", internalCode = "NB-001"),
            EquipmentEntity(id = 2, type = "Tablet", brand = "Samsung", internalCode = "TB-001"),
            EquipmentEntity(id = 3, type = "Proyector", brand = "Epson", internalCode = "PY-001")
        )
        val loans = listOf(
            loan(id = 1, equipmentId = 2),
            loan(id = 2, equipmentId = 2),
            loan(id = 3, equipmentId = 1)
        )
        val ranking = UsageAnalysis.equipmentRanking(loans, equipment)
        assertEquals(listOf(2L, 1L, 3L), ranking.map { it.equipment.id })
        assertEquals(listOf(2, 1, 0), ranking.map { it.total })
    }

    @Test fun equipmentRanking_sinEquipos_listaVacia() {
        assertTrue(UsageAnalysis.equipmentRanking(listOf(loan()), emptyList()).isEmpty())
    }
}
