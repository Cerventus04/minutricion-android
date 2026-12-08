package org.ivansola.minutricion

import org.ivansola.minutricion.data.Backup
import org.ivansola.minutricion.data.Macros
import org.ivansola.minutricion.data.Stats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StatsTest {

    @Test
    fun ritmoSemanalPorRegresion() {
        // -0,1 kg/día exacto -> -0,7 kg/semana
        val pts = (0..14).map { LocalDate.of(2026, 11, 1).plusDays(it.toLong()).toString() to 80.0 - it * 0.1 }
        assertEquals(-0.7, Stats.weeklyRate(pts)!!, 1e-9)
        // un pesaje suelto con agua de más casi no mueve la pendiente
        val ruido = pts.toMutableList().also { it[7] = it[7].first to it[7].second + 1.5 }
        assertEquals(-0.7, Stats.weeklyRate(ruido)!!, 0.05)
        assertNull(Stats.weeklyRate(pts.take(1)))
        assertNull(Stats.weeklyRate(pts.take(2)))   // 1 día: muy poco para hablar de ritmo
    }

    @Test
    fun cambioEnLosUltimosDias() {
        val pts = listOf("2026-11-01" to 80.0, "2026-11-20" to 79.0, "2026-12-01" to 78.2)
        assertEquals(-0.8, Stats.changeOver(pts, 7, LocalDate.of(2026, 12, 1))!!, 1e-9)
        assertEquals(-1.8, Stats.changeOver(pts, 30, LocalDate.of(2026, 12, 1))!!, 1e-9)
    }

    @Test
    fun semanasHastaObjetivoSoloSiVaEnBuenaDireccion() {
        assertEquals(10, Stats.weeksToTarget(80.0, 75.0, -0.5))
        assertNull(Stats.weeksToTarget(80.0, 75.0, 0.3))   // subiendo: no se llega
        assertEquals(0, Stats.weeksToTarget(75.0, 75.0, -0.5))
    }

    @Test
    fun repartoDeMacrosSuma100() {
        val (p, c, f) = Stats.macroSplit(Macros(0.0, 150.0, 200.0, 70.0))!!
        assertEquals(100, p + c + f)
        assertEquals(30, p)   // 600 de 2030 kcal
        assertNull(Stats.macroSplit(Macros()))
    }

    @Test
    fun pesosDesdeCsvDeVariosFormatos() {
        val csv = """
            fecha;kg
            2026-11-01;80,4
            02/11/2026;80.1
            Date,Weight
            2026-11-03,79,9
            2026-11-04,79.7
            2026-11-05	79.5
            basura sin fecha
            2026-11-06;9999
        """.trimIndent()
        val r = Backup.parseWeights(csv)
        assertEquals(
            listOf("2026-11-01" to 80.4, "2026-11-02" to 80.1, "2026-11-03" to 79.9,
                "2026-11-04" to 79.7, "2026-11-05" to 79.5),
            r.ok)
        assertEquals(4, r.skipped)   // dos cabeceras, la basura y un peso imposible
    }
}
