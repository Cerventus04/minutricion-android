package org.ivansola.minutricion.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

/** Cálculos de las estadísticas de Progreso (sin Android: se prueban con tests de JVM). */
object Stats {
    /** kcal que equivalen aproximadamente a 1 kg de peso corporal. */
    const val KCAL_PER_KG = 7700.0

    /**
     * Ritmo de cambio de peso en kg/semana: pendiente de la recta de regresión sobre los registros
     * (no "último menos primero", que un solo pesaje con agua de más descuadra). null si hay menos
     * de dos registros o abarcan menos de 3 días.
     */
    fun weeklyRate(points: List<Pair<String, Double>>): Double? {
        if (points.size < 2) return null
        val d0 = LocalDate.parse(points.first().first)
        val xs = points.map { ChronoUnit.DAYS.between(d0, LocalDate.parse(it.first)).toDouble() }
        if (xs.last() - xs.first() < 3) return null
        val ys = points.map { it.second }
        val mx = xs.average()
        val my = ys.average()
        val sxx = xs.sumOf { (it - mx) * (it - mx) }
        if (sxx == 0.0) return null
        val sxy = xs.indices.sumOf { (xs[it] - mx) * (ys[it] - my) }
        return sxy / sxx * 7.0
    }

    /** Cambio de peso en los últimos [days] días: último registro menos el más cercano a esa fecha. */
    fun changeOver(points: List<Pair<String, Double>>, days: Long, today: LocalDate): Double? {
        val last = points.lastOrNull() ?: return null
        val since = today.minusDays(days).toString()
        val ref = points.lastOrNull { it.first <= since } ?: points.firstOrNull { it.first >= since }
        if (ref == null || ref.first == last.first) return null
        return last.second - ref.second
    }

    fun bmi(kg: Double?, cm: Double?): Double? =
        if (kg == null || cm == null || cm < 50) null else kg / ((cm / 100) * (cm / 100))

    fun bmiLabel(bmi: Double): String = when {
        bmi < 18.5 -> "Bajo peso"
        bmi < 25 -> "Normal"
        bmi < 30 -> "Sobrepeso"
        else -> "Obesidad"
    }

    /**
     * Semanas hasta el peso objetivo al ritmo REAL de la tendencia. null si no hay ritmo o si la
     * tendencia va en sentido contrario al objetivo (no llegarías nunca).
     */
    fun weeksToTarget(cur: Double?, target: Double?, rate: Double?): Int? {
        if (cur == null || target == null || rate == null || abs(rate) < 0.02) return null
        val diff = target - cur
        if (abs(diff) < 0.05) return 0
        if ((diff < 0) != (rate < 0)) return null
        return ceil(diff / rate).toInt()
    }

    /** Reparto de las kcal de los macros en % (proteína, carbohidratos, grasa); suma 100. */
    fun macroSplit(m: Macros): Triple<Int, Int, Int>? {
        val p = m.protein * 4
        val c = m.carbs * 4
        val f = m.fat * 9
        val t = p + c + f
        if (t <= 0) return null
        val pp = (p / t * 100).roundToInt()
        val cc = (c / t * 100).roundToInt()
        return Triple(pp, cc, 100 - pp - cc)
    }

    /** Media de kcal de los días con algo registrado (0 si ninguno). */
    fun avgLogged(values: List<Double>): Double {
        val l = values.filter { it > 0 }
        return if (l.isEmpty()) 0.0 else l.average()
    }
}
