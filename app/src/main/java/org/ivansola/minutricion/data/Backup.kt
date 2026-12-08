package org.ivansola.minutricion.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Exportar e importar datos. Todo pasa por el selector de archivos del sistema (SAF): el usuario
 * elige dónde guardar o qué abrir (Drive, Descargas, USB…) y la app no necesita permisos.
 *
 *  - Copia completa (.db): la base tal cual. Es lo único que se puede volver a importar entero.
 *  - Hoja de cálculo (.zip con CSV): diario, peso y mis alimentos, para Excel o Sheets.
 *  - Importar copia (.db): sustituye TODO; antes guarda la base actual para poder deshacerlo.
 *  - Importar pesos (.csv): fecha + kg, de una báscula u otra app; se suman a los que haya.
 */
object Backup {
    private const val UNDO_NAME = "antes_de_importar.db"

    fun suggestedName(ext: String) =
        "MiNutricion_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "." + ext

    fun exportDb(context: Context, uri: Uri) {
        val src = Db.flushedFile()
        context.contentResolver.openOutputStream(uri, "wt").use { out ->
            requireNotNull(out) { "no se pudo escribir el archivo" }
            src.inputStream().use { it.copyTo(out) }
        }
    }

    fun exportCsvZip(context: Context, uri: Uri) {
        context.contentResolver.openOutputStream(uri, "wt").use { raw ->
            requireNotNull(raw) { "no se pudo escribir el archivo" }
            ZipOutputStream(raw).use { zip ->
                fun file(name: String, header: List<String>, rows: List<List<Any?>>) {
                    zip.putNextEntry(ZipEntry(name))
                    // BOM: sin él Excel abre los acentos rotos
                    val sb = StringBuilder("﻿").append(csvLine(header))
                    rows.forEach { sb.append(csvLine(it)) }
                    zip.write(sb.toString().toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                }
                file("diario.csv",
                    listOf("fecha", "comida", "alimento", "gramos", "kcal", "proteinas", "carbohidratos", "grasas", "incluido"),
                    Db.query("SELECT day, meal, name, grams, kcal, protein, carbs, fat, included FROM entries ORDER BY day, id") { c ->
                        listOf(c.getString(0), c.getString(1), c.getString(2), c.getDouble(3), c.getDouble(4),
                            c.getDouble(5), c.getDouble(6), c.getDouble(7), if (c.getInt(8) != 0) "sí" else "no")
                    })
                file("peso.csv", listOf("fecha", "kg"),
                    Db.query("SELECT day, kg FROM weights ORDER BY day") { c -> listOf(c.getString(0), c.getDouble(1)) })
                file("mis_alimentos.csv",
                    listOf("nombre", "kcal_100g", "proteinas_100g", "carbohidratos_100g", "grasas_100g", "codigo_barras"),
                    Db.query("SELECT name, kcal, protein, carbs, fat, barcode FROM foods WHERE user_created = 1 ORDER BY name") { c ->
                        listOf(c.getString(0), c.getDouble(1), c.getDouble(2), c.getDouble(3), c.getDouble(4),
                            if (c.isNull(5)) "" else c.getString(5))
                    })
            }
        }
    }

    /** CSV con `;` y coma decimal: es lo que Excel en español abre bien con doble clic. */
    private fun csvLine(cells: List<Any?>): String = cells.joinToString(";", postfix = "\r\n") { v ->
        when (v) {
            null -> ""
            is Double -> if (v % 1.0 == 0.0) v.toLong().toString()
                         else "%.2f".format(java.util.Locale.US, v).trimEnd('0').trimEnd('.').replace('.', ',')
            else -> v.toString().let { t ->
                if (t.any { it == ';' || it == '"' || it == '\n' }) "\"" + t.replace("\"", "\"\"") + "\"" else t
            }
        }
    }

    /** Resultado de mirar una copia antes de importarla (para enseñarlo en la confirmación). */
    data class Preview(val file: File, val entries: Int, val days: Int, val weights: Int, val foods: Int,
                       val firstDay: String?, val lastDay: String?)

    /**
     * Copia el archivo elegido a la caché y comprueba que es una base de Mi Nutrición de verdad:
     * que SQLite la abre, que pasa el chequeo de integridad y que tiene las tablas del diario.
     */
    fun inspect(context: Context, uri: Uri): Preview {
        val tmp = File(context.cacheDir, "importar.db")
        context.contentResolver.openInputStream(uri).use { inp ->
            requireNotNull(inp) { "no se pudo leer el archivo" }
            tmp.outputStream().use { inp.copyTo(it) }
        }
        val head = tmp.inputStream().use { s -> ByteArray(16).also { s.read(it) } }
        require(String(head, Charsets.US_ASCII).startsWith("SQLite format 3")) {
            "no es una copia de Mi Nutrición (.db)"
        }
        val d = SQLiteDatabase.openDatabase(tmp.path, null, SQLiteDatabase.OPEN_READONLY)
        try {
            val ok = d.rawQuery("PRAGMA quick_check", null).use { it.moveToFirst() && it.getString(0) == "ok" }
            require(ok) { "la copia está dañada" }
            val tables = d.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null)
                .use { c -> buildSet { while (c.moveToNext()) add(c.getString(0)) } }
            require("entries" in tables && "foods" in tables) { "no es una copia de Mi Nutrición" }
            fun count(sql: String) = d.rawQuery(sql, null).use { if (it.moveToFirst()) it.getInt(0) else 0 }
            val range = d.rawQuery("SELECT MIN(day), MAX(day) FROM entries", null).use {
                if (it.moveToFirst()) it.getString(0) to it.getString(1) else null to null
            }
            return Preview(
                tmp,
                entries = count("SELECT COUNT(*) FROM entries"),
                days = count("SELECT COUNT(DISTINCT day) FROM entries"),
                weights = if ("weights" in tables) count("SELECT COUNT(*) FROM weights") else 0,
                foods = count("SELECT COUNT(*) FROM foods"),
                firstDay = range.first, lastDay = range.second,
            )
        } finally {
            d.close()
        }
    }

    /** Sustituye los datos por los de la copia, guardando antes los actuales para poder deshacerlo. */
    fun restore(context: Context, preview: Preview) {
        Db.flushedFile().copyTo(File(context.filesDir, UNDO_NAME), overwrite = true)
        Db.replaceWith(context, preview.file)
        preview.file.delete()
    }

    fun canUndo(context: Context) = File(context.filesDir, UNDO_NAME).exists()

    /** Vuelve a la base que había antes de la última importación. */
    fun undo(context: Context) {
        val undo = File(context.filesDir, UNDO_NAME)
        require(undo.exists()) { "no hay ninguna importación que deshacer" }
        val tmp = File(context.cacheDir, "deshacer.db")
        undo.copyTo(tmp, overwrite = true)
        Db.replaceWith(context, tmp)
        tmp.delete()
        undo.delete()
    }

    /**
     * Pesos desde un CSV: una fila por pesaje con fecha y kg en cualquier orden de columnas que se
     * pueda reconocer (la primera fecha y el primer número plausible de la fila). Acepta `,` `;` o
     * tabulador, fechas 2026-01-31 / 31/01/2026 / 31-01-2026 y coma o punto decimal. Las filas que
     * no se entienden (cabecera incluida) se saltan. Devuelve (importados, saltados).
     */
    fun importWeightsCsv(context: Context, uri: Uri): Pair<Int, Int> {
        val text = context.contentResolver.openInputStream(uri).use { inp ->
            requireNotNull(inp) { "no se pudo leer el archivo" }
            inp.readBytes().toString(Charsets.UTF_8).removePrefix("﻿")
        }
        val parsed = parseWeights(text)
        parsed.ok.forEach { (day, kg) -> Db.setWeight(day, kg) }
        return parsed.ok.size to parsed.skipped
    }

    data class ParsedWeights(val ok: List<Pair<String, Double>>, val skipped: Int)

    private val DATE_FORMATS = listOf("yyyy-MM-dd", "d/M/yyyy", "d-M-yyyy", "d.M.yyyy", "yyyy/M/d")
        .map { DateTimeFormatter.ofPattern(it) }

    fun parseWeights(text: String): ParsedWeights {
        val ok = linkedMapOf<String, Double>()
        var skipped = 0
        text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
            val sep = when {
                ';' in line -> ";"
                '\t' in line -> "\t"
                else -> ","
            }
            val cells = line.split(sep).map { it.trim().trim('"') }
            // con "," de separador, "72,5" se habría partido en dos: se junta si toca
            val date = cells.firstNotNullOfOrNull { c -> parseDate(c.substringBefore(' ')) }
            val nums = if (sep == ",") rejoinDecimal(cells) else cells
            val kg = nums.firstNotNullOfOrNull { c ->
                c.replace(',', '.').toDoubleOrNull()?.takeIf { it in 20.0..400.0 }
            }
            if (date != null && kg != null) ok[date.toString()] = kg else skipped++
        }
        return ParsedWeights(ok.toList(), skipped)
    }

    private fun parseDate(s: String): LocalDate? = DATE_FORMATS.firstNotNullOfOrNull { f ->
        runCatching { LocalDate.parse(s, f) }.getOrNull()
    }

    private fun rejoinDecimal(cells: List<String>): List<String> {
        val out = mutableListOf<String>()
        var i = 0
        while (i < cells.size) {
            val a = cells[i]
            val b = cells.getOrNull(i + 1)
            if (b != null && a.all { it.isDigit() } && a.isNotEmpty() && b.all { it.isDigit() } &&
                b.length in 1..2 && parseDate(a) == null) {
                out += "$a.$b"; i += 2
            } else {
                out += a; i++
            }
        }
        return out
    }
}
