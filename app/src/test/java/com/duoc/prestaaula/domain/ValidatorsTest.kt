package com.duoc.prestaaula.domain

import com.duoc.prestaaula.domain.validation.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    // ---- correo ----
    @Test fun email_valido() = assertNull(Validators.email("docente@marcelapaz.cl"))
    @Test fun email_conEspaciosAlrededor_seAcepta() = assertNull(Validators.email("  docente@marcelapaz.cl "))
    @Test fun email_vacio() = assertEquals("Ingresa tu correo electrónico", Validators.email("   "))
    @Test fun email_sinArroba() = assertNotNull(Validators.email("docente.marcelapaz.cl"))
    @Test fun email_sinDominio() = assertNotNull(Validators.email("docente@"))
    @Test fun email_sinExtension() = assertNotNull(Validators.email("docente@colegio"))

    // ---- contraseñas ----
    @Test fun loginPassword_vacia() = assertNotNull(Validators.loginPassword(""))
    @Test fun loginPassword_conTexto() = assertNull(Validators.loginPassword("x"))
    @Test fun newPassword_valida() = assertNull(Validators.newPassword("Docente123"))
    @Test fun newPassword_corta() = assertEquals("Debe tener al menos 8 caracteres", Validators.newPassword("Abc123"))
    @Test fun newPassword_sinMayuscula() = assertEquals("Debe incluir una letra mayúscula", Validators.newPassword("docente123"))
    @Test fun newPassword_sinMinuscula() = assertEquals("Debe incluir una letra minúscula", Validators.newPassword("DOCENTE123"))
    @Test fun newPassword_sinNumero() = assertEquals("Debe incluir un número", Validators.newPassword("DocenteAbc"))
    @Test fun confirmPassword_iguales() = assertNull(Validators.confirmPassword("Abc12345", "Abc12345"))
    @Test fun confirmPassword_distintas() = assertEquals("Las contraseñas no coinciden", Validators.confirmPassword("Abc12345", "Abc12346"))
    @Test fun confirmPassword_vacia() = assertNotNull(Validators.confirmPassword("Abc12345", ""))

    // ---- nombre ----
    @Test fun personName_valido() = assertNull(Validators.personName("Ana Pérez"))
    @Test fun personName_conTildesYEnie() = assertNull(Validators.personName("Íñigo Núñez"))
    @Test fun personName_soloUnNombre() = assertEquals("Ingresa nombre y apellido", Validators.personName("Ana"))
    @Test fun personName_conNumeros() = assertEquals("Solo se permiten letras y espacios", Validators.personName("Ana Pe3rez"))
    @Test fun personName_muyCorto() = assertEquals("Debe tener al menos 3 caracteres", Validators.personName("Al"))
    @Test fun personName_vacio() = assertNotNull(Validators.personName("  "))

    // ---- equipo ----
    @Test fun equipmentType_vacio() = assertNotNull(Validators.equipmentType(""))
    @Test fun equipmentType_valido() = assertNull(Validators.equipmentType("Notebook"))
    @Test fun brand_valida() = assertNull(Validators.brand("Lenovo"))
    @Test fun brand_muyCorta() = assertNotNull(Validators.brand("A"))
    @Test fun brand_muyLarga() = assertEquals("Máximo 30 caracteres", Validators.brand("x".repeat(31)))
    @Test fun internalCode_valido() = assertNull(Validators.internalCode("NB-001"))
    @Test fun internalCode_minusculasSeAceptan() = assertNull(Validators.internalCode("nb-001"))
    @Test fun internalCode_sinGuion() = assertNotNull(Validators.internalCode("NB001"))
    @Test fun internalCode_pocosDigitos() = assertNotNull(Validators.internalCode("NB-01"))
    @Test fun internalCode_vacio() = assertEquals("Ingresa el código interno", Validators.internalCode(""))
    @Test fun equipmentNotes_enElLimite() = assertNull(Validators.equipmentNotes("x".repeat(120)))
    @Test fun equipmentNotes_sobreElLimite() = assertNotNull(Validators.equipmentNotes("x".repeat(121)))

    // ---- reserva ----
    @Test fun course_valido() = assertNull(Validators.course("5° Básico A"))
    @Test fun course_vacio() = assertNotNull(Validators.course(""))
    @Test fun course_muyLargo() = assertNotNull(Validators.course("x".repeat(31)))

    @Test fun reservationDate_hoy() = assertNull(Validators.reservationDate(100, 100))
    @Test fun reservationDate_pasada() = assertEquals("La fecha no puede ser anterior a hoy", Validators.reservationDate(99, 100))
    @Test fun reservationDate_ultimoDiaPermitido() = assertNull(Validators.reservationDate(160, 100))
    @Test fun reservationDate_masDe60Dias() = assertNotNull(Validators.reservationDate(161, 100))

    // ---- devolución ----
    @Test fun observations_opcionalVacia() = assertNull(Validators.observations("", required = false))
    @Test fun observations_obligatoriaVacia() = assertNotNull(Validators.observations("", required = true))
    @Test fun observations_obligatoriaCorta() = assertEquals("Describe con al menos 10 caracteres", Validators.observations("roto", required = true))
    @Test fun observations_obligatoriaValida() = assertNull(Validators.observations("Pantalla rota en la esquina", required = true))
    @Test fun observations_demasiadoLarga() = assertNotNull(Validators.observations("x".repeat(201), required = false))
    @Test fun photo_obligatoriaSinRuta() = assertNotNull(Validators.photo(null, required = true))
    @Test fun photo_obligatoriaRutaEnBlanco() = assertNotNull(Validators.photo("  ", required = true))
    @Test fun photo_obligatoriaConRuta() = assertNull(Validators.photo("/fotos/a.jpg", required = true))
    @Test fun photo_noObligatoria() = assertNull(Validators.photo(null, required = false))

    // ---- disponibilidad y bloqueos ----
    @Test fun availabilityRange_valido() = assertNull(Validators.availabilityRange(2, 4))
    @Test fun availabilityRange_unSoloBloque() = assertNull(Validators.availabilityRange(3, 3))
    @Test fun availabilityRange_invertido() = assertNotNull(Validators.availabilityRange(4, 2))
    @Test fun blockReason_valido() = assertNull(Validators.blockReason("Pantalla en reparación"))
    @Test fun blockReason_vacio() = assertEquals("Indica el motivo", Validators.blockReason(""))
    @Test fun blockReason_corto() = assertNotNull(Validators.blockReason("abc"))
    @Test fun blockReason_largo() = assertNotNull(Validators.blockReason("x".repeat(121)))
    @Test fun blockPeriod_valido() = assertNull(Validators.blockPeriod(100, 110, 100))
    @Test fun blockPeriod_inicioPasado() = assertNotNull(Validators.blockPeriod(99, 110, 100))
    @Test fun blockPeriod_finAntesDelInicio() = assertNotNull(Validators.blockPeriod(105, 104, 100))
    @Test fun blockPeriod_maximoUnAnio() = assertNull(Validators.blockPeriod(100, 465, 100))
    @Test fun blockPeriod_masDeUnAnio() = assertNotNull(Validators.blockPeriod(100, 466, 100))
}
