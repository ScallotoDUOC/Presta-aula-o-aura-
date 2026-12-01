package com.duoc.prestaaula.util

/** Escritura de archivos CSV compatibles con Excel. Lógica pura, sin dependencias de Android. */
object CsvWriter {
    /** Separador ';' (el que usa Excel en configuración regional chilena) y saltos de línea CRLF. */
    fun toCsv(rows: List<List<String>>): String =
        rows.joinToString("\r\n") { row -> row.joinToString(";") { escape(it) } }

    fun escape(value: String): String {
        // Evita que Excel interprete texto escrito por usuarios como una fórmula.
        val safe = if (value.isNotEmpty() && value[0] in "=+-@") "'$value" else value
        val needsQuotes = safe.any { it == ';' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }
}
