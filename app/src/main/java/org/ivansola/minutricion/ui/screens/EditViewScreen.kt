package org.ivansola.minutricion.ui.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import org.ivansola.minutricion.ui.components.glass
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.ivansola.minutricion.data.Db
import org.ivansola.minutricion.ui.components.MealBadge
import org.ivansola.minutricion.ui.theme.Pal

private val EXTRAS = listOf("Desayuno", "Comida", "Merienda", "Cena", "Snack 1", "Snack 2")

/** Editar Vista: interruptores para mostrar/ocultar cada comida del diario (no borra registros). */
@Composable
fun EditViewScreen(onClose: () -> Unit, onChanged: () -> Unit) {
    var refresh by remember { mutableIntStateOf(0) }
    val meals = remember(refresh) { Db.getMeals() }
    val catalog = remember(refresh) {
        val out = meals.toMutableList()
        EXTRAS.forEach { if (it !in out) out.add(it) }
        out
    }

    fun toggle(meal: String, on: Boolean) {
        val cur = Db.getMeals()
        val next = when {
            on && meal !in cur -> catalog.filter { it in cur || it == meal }
            !on && meal in cur -> if (cur.size <= 1) cur else cur.filter { it != meal }
            else -> cur
        }
        Db.setMeals(next)
        refresh++
        onChanged()
    }

    DetailScreen("Editar vista", onClose) {
        Text("Elige qué comidas aparecen en tu diario.", color = Pal.Sub, fontSize = 13.sp,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 2.dp))
        Text("Comidas · ${meals.size} de ${catalog.size} visibles", color = Pal.Text,
            fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(start = 4.dp, top = 6.dp))
        // lista agrupada como los Ajustes de iOS: cada fila entera se toca, el interruptor va al final
        Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(18.dp))) {
            catalog.forEachIndexed { i, meal ->
                val on = meal in meals
                val locked = on && meals.size <= 1     // siempre ha de quedar al menos una comida
                if (i > 0) Box(Modifier.padding(start = 56.dp).fillMaxWidth().height(0.6.dp)
                    .background(Color.White.copy(alpha = 0.07f)))
                Row(
                    Modifier.fillMaxWidth().clickable(enabled = !locked) { toggle(meal, !on) }
                        .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MealBadge(meal, size = 30.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(meal, color = if (on) Pal.Text else Pal.Sub,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            when { locked -> "Siempre queda al menos una"; on -> "Visible en el diario"; else -> "Oculta" },
                            color = Pal.Sub, fontSize = 12.sp,
                        )
                    }
                    Switch(
                        checked = on,
                        enabled = !locked,
                        onCheckedChange = { toggle(meal, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Pal.Bg,
                            checkedTrackColor = Pal.Yellow,
                            checkedBorderColor = Color.Transparent,
                            uncheckedThumbColor = Pal.Sub,
                            uncheckedTrackColor = Color(0xFF2A2A2E),
                            uncheckedBorderColor = Color.Transparent,
                            disabledCheckedTrackColor = Pal.Yellow.copy(alpha = 0.45f),
                            disabledCheckedThumbColor = Pal.Bg,
                        ),
                    )
                }
            }
        }
        Row(Modifier.padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.Top) {
            Text("ⓘ", color = Pal.Sub, fontSize = 13.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                "Ocultar una comida no borra sus registros: vuelven a aparecer al activarla de nuevo.",
                color = Pal.Sub, fontSize = 12.sp,
            )
        }
    }
}
