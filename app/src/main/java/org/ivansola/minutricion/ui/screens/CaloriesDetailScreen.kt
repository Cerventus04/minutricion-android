package org.ivansola.minutricion.ui.screens

import org.ivansola.minutricion.ui.components.glass
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.ivansola.minutricion.data.Db
import org.ivansola.minutricion.data.Logic
import org.ivansola.minutricion.ui.components.AppCard
import org.ivansola.minutricion.ui.components.CalorieBars
import org.ivansola.minutricion.ui.theme.Pal
import org.ivansola.minutricion.data.Macros
import org.ivansola.minutricion.data.Stats
import org.ivansola.minutricion.ui.components.MacroRowBar
import org.ivansola.minutricion.ui.components.MacroSplitBar
import org.ivansola.minutricion.ui.components.StatGrid
import org.ivansola.minutricion.ui.components.StatItem
import org.ivansola.minutricion.ui.components.WeeklyAvgBars
import androidx.compose.foundation.layout.Column
import java.time.LocalDate
import kotlin.math.roundToInt

private fun miles(n: Int) = "%,d".format(n).replace(",", ".")

/** Detalle de Calorías: navegación por semana, barras con valores/eje y lista por día. */
@Composable
fun CaloriesDetailScreen(onClose: () -> Unit) {
    var weekOffset by remember { mutableIntStateOf(0) }
    val today = remember { LocalDate.now() }
    val meals = remember { Db.getMeals() }
    val targets = remember { Logic.targets() }

    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong()).plusWeeks(weekOffset.toLong())
    val week = (0..6).map { monday.plusDays(it.toLong()) }
    DetailScreen("Calorías", onClose, swipe = { dir ->
        if (dir > 0) weekOffset-- else if (weekOffset < 0) weekOffset++
    }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            NavArrowC(Icons.Rounded.ChevronLeft, tint = Pal.Text) { weekOffset-- }
            Text("${fechaDm(week.first())} – ${fechaDm(week.last())}", color = Pal.Text,
                fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f))
            NavArrowC(Icons.Rounded.ChevronRight, tint = if (weekOffset >= 0) Pal.Sub else Pal.Text) {
                if (weekOffset < 0) weekOffset++
            }
        }
        // cambio de semana con deslizamiento corto + fundido (flechas o gesto): antes saltaba en seco
        androidx.compose.animation.AnimatedContent(
            targetState = weekOffset,
            transitionSpec = {
                val d = if (targetState > initialState) 1 else -1
                (androidx.compose.animation.slideInHorizontally(androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.CubicBezierEasing(0.23f, 1f, 0.32f, 1f))) { d * it / 6 } +
                    androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(200))) togetherWith
                    (androidx.compose.animation.slideOutHorizontally(androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.CubicBezierEasing(0.23f, 1f, 0.32f, 1f))) { -d * it / 6 } +
                        androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(140)))
            },
            label = "week",
        ) { off ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CaloriesWeek(off, today, meals, targets)
            }
        }
    }
}

/** Todo lo que depende de la semana elegida (para animarlo entero al cambiar de semana). */
@Composable
private fun androidx.compose.foundation.layout.ColumnScope.CaloriesWeek(
    weekOffset: Int, today: LocalDate, meals: List<String>, targets: org.ivansola.minutricion.data.Targets?,
) {
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong()).plusWeeks(weekOffset.toLong())
    val week = (0..6).map { monday.plusDays(it.toLong()) }
    // 8 semanas hasta la elegida: la semana, la anterior (comparación) y la tendencia
    val totals = remember(weekOffset) {
        Db.dailyTotals(monday.minusWeeks(7).toString(), week.last().toString(), meals)
    }
    fun tot(d: LocalDate) = totals[d.toString()] ?: Macros()
    val kvals = week.map { tot(it).kcal.roundToInt() }
    val logged = week.filter { tot(it).kcal > 0 }
    val avg = Stats.avgLogged(week.map { tot(it).kcal }).roundToInt()
    val prevAvg = Stats.avgLogged((1..7).map { tot(monday.minusDays(it.toLong())).kcal }).roundToInt()
    val lo = targets?.let { (it.kcal * 0.9).roundToInt() } ?: 0
    val hi = targets?.let { (it.kcal * 1.1).roundToInt() } ?: 0
    val hiIdx = if (weekOffset == 0) today.dayOfWeek.value - 1 else -1
    val weekly = (7 downTo 0).map { w ->
        val m = monday.minusWeeks(w.toLong())
        Stats.avgLogged((0..6).map { tot(m.plusDays(it.toLong())).kcal }).roundToInt()
    }
    val weeklyLabels = (7 downTo 0).map { w -> monday.minusWeeks(w.toLong()).let { "${it.dayOfMonth}/${it.monthValue}" } }
    val n = logged.size.coerceAtLeast(1)
    val macroAvg = Macros(
        avg.toDouble(),
        logged.sumOf { tot(it).protein } / n,
        logged.sumOf { tot(it).carbs } / n,
        logged.sumOf { tot(it).fat } / n,
    )

    run {
        AppCard(padding = 16.dp) {
            Text("Promedio Semanal", color = Pal.Sub, fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Text("${miles(avg)} kcal", color = Pal.Text, fontWeight = FontWeight.Bold, fontSize = 24.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            if (targets != null && avg > 0) {
                val (st, sc) = when {
                    avg in lo..hi -> "En objetivo" to Pal.Green
                    avg > hi -> "Por encima" to Pal.Red
                    else -> "Por debajo" to Pal.Yellow
                }
                Text(st, color = sc, fontWeight = FontWeight.Bold, fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Text("Objetivo: ${miles(lo)} - ${miles(hi)} kcal", color = Pal.Sub, fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(6.dp))
            CalorieBars(kvals, lo, hi, hiIdx, Modifier.fillMaxWidth().height(220.dp))
        }

        Text("Resumen de la semana", color = Pal.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        val items = mutableListOf<StatItem>()
        items += StatItem("Días registrados", "${logged.size} / 7")
        if (targets != null) {
            val ok = logged.count { tot(it).kcal.roundToInt() in lo..hi }
            items += StatItem("Días en objetivo", "$ok / ${logged.size}",
                color = if (logged.isNotEmpty() && ok * 2 >= logged.size) Pal.Green else Pal.Text)
        }
        items += StatItem("Total consumido", "${miles(kvals.sum())} kcal")
        if (targets != null && logged.isNotEmpty()) {
            // balance solo de los días registrados: un día sin apuntar no es un día de ayuno
            val bal = logged.sumOf { tot(it).kcal - targets.kcal }.roundToInt()
            val kg = bal / Stats.KCAL_PER_KG
            items += StatItem("Balance vs objetivo", "${if (bal > 0) "+" else ""}${miles(bal)} kcal",
                note = "≈ ${if (kg > 0) "+" else ""}${String.format(java.util.Locale.ROOT, "%.2f", kg)} kg",
                color = if (bal > 0) Pal.Orange else Pal.Avg)
        }
        if (prevAvg > 0 && avg > 0) {
            val d = avg - prevAvg
            items += StatItem("vs semana anterior", "${if (d > 0) "+" else ""}${miles(d)} kcal/día",
                note = "antes ${miles(prevAvg)} kcal")
        }
        if (logged.isNotEmpty()) {
            val max = logged.maxBy { tot(it).kcal }
            val min = logged.minBy { tot(it).kcal }
            items += StatItem("Día más alto", "${miles(tot(max).kcal.roundToInt())} kcal", note = diaCorto(max))
            items += StatItem("Día más bajo", "${miles(tot(min).kcal.roundToInt())} kcal", note = diaCorto(min))
        }
        StatGrid(items)

        if (logged.isNotEmpty()) {
            AppCard(padding = 16.dp) {
                Text("Macros · media diaria", color = Pal.Text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                MacroRowBar("Proteínas", goalText(macroAvg.protein, targets?.protein),
                    frac(macroAvg.protein, targets?.protein), Pal.Protein)
                Spacer(Modifier.height(8.dp))
                MacroRowBar("Carbohidratos", goalText(macroAvg.carbs, targets?.carbs),
                    frac(macroAvg.carbs, targets?.carbs), Pal.Carbs)
                Spacer(Modifier.height(8.dp))
                MacroRowBar("Grasas", goalText(macroAvg.fat, targets?.fat),
                    frac(macroAvg.fat, targets?.fat), Pal.Fat)
                Stats.macroSplit(macroAvg)?.let { (p, c, f) ->
                    Spacer(Modifier.height(12.dp))
                    Text("Reparto de las calorías", color = Pal.Sub, fontSize = 11.sp)
                    Spacer(Modifier.height(6.dp))
                    MacroSplitBar(p, c, f)
                }
            }
        }

        AppCard(padding = 16.dp) {
            Text("Últimas 8 semanas · media diaria", color = Pal.Text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            WeeklyAvgBars(weekly, weeklyLabels, targets?.kcal ?: 0, Modifier.fillMaxWidth().height(150.dp))
        }

        Text("Por día", color = Pal.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        week.forEachIndexed { i, d ->
            val v = kvals[i]
            val t = tot(d)
            val col = when {
                v > 0 && lo > 0 && hi > 0 -> if (v in lo..hi) Pal.Green else if (v > hi) Pal.Red else Pal.Yellow
                else -> Pal.Text
            }
            Row(
                Modifier.fillMaxWidth().glass(RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(diaCorto(d), color = Pal.Text, fontSize = 13.sp)
                    if (v > 0) Text(
                        "P ${t.protein.roundToInt()} · C ${t.carbs.roundToInt()} · G ${t.fat.roundToInt()} g",
                        color = Pal.Sub, fontSize = 11.sp)
                }
                Text(if (v > 0) "${miles(v)} kcal" else "—", color = col, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

private fun goalText(v: Double, goal: Int?) =
    if (goal != null && goal > 0) "${v.roundToInt()} / $goal g" else "${v.roundToInt()} g"

private fun frac(v: Double, goal: Int?) = if (goal != null && goal > 0) (v / goal).toFloat() else 0f

@Composable
private fun NavArrowC(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, onClick: () -> Unit) {
    Box(Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp))
    }
}
