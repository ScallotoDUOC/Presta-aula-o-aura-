package com.duoc.prestaaula.domain

import com.duoc.prestaaula.data.local.entity.Role
import com.duoc.prestaaula.domain.model.Permissions
import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionsTest {

    @Test fun canEditEquipment_porRol() {
        val expected = mapOf(
            Role.DOCENTE to false,
            Role.ENCARGADO_CRA to true,
            Role.JEFE_UTP to false,
            Role.JEFE_ADMIN to true
        )
        Role.entries.forEach { assertEquals("rol $it", expected[it], Permissions.canEditEquipment(it)) }
    }

    @Test fun isAdmin_soloElJefeAdministrador() {
        Role.entries.forEach { assertEquals("rol $it", it == Role.JEFE_ADMIN, Permissions.isAdmin(it)) }
    }

    @Test fun canViewUsage_utpYAdministrador() {
        val expected = mapOf(
            Role.DOCENTE to false,
            Role.ENCARGADO_CRA to false,
            Role.JEFE_UTP to true,
            Role.JEFE_ADMIN to true
        )
        Role.entries.forEach { assertEquals("rol $it", expected[it], Permissions.canViewUsage(it)) }
    }

    @Test fun utp_noPuedeEditarNiAdministrar() {
        assertEquals(false, Permissions.canEditEquipment(Role.JEFE_UTP))
        assertEquals(false, Permissions.isAdmin(Role.JEFE_UTP))
    }
}
