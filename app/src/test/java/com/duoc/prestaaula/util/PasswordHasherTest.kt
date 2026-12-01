package com.duoc.prestaaula.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PasswordHasherTest {

    @Test fun hash_esDeterministico() {
        assertEquals(PasswordHasher.hash("Docente123"), PasswordHasher.hash("Docente123"))
    }

    @Test fun hash_distingueMayusculas() {
        assertNotEquals(PasswordHasher.hash("Docente123"), PasswordHasher.hash("docente123"))
    }

    @Test fun hash_tiene64CaracteresHexadecimales() {
        val h = PasswordHasher.hash("cualquier cosa")
        assertEquals(64, h.length)
        assertEquals(h.lowercase(), h)
        assertFalse(h.any { !it.isDigit() && it !in 'a'..'f' })
    }

    @Test fun hash_noContieneLaClaveOriginal() {
        assertFalse(PasswordHasher.hash("Docente123").contains("Docente123"))
    }

    @Test fun hash_valorConocidoSha256() {
        // SHA-256 de "abc"
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            PasswordHasher.hash("abc")
        )
    }
}
