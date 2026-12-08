package org.ivansola.minutricion.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.ivansola.minutricion.ui.theme.Pal

/** Dato suelto en una pastilla de cristal: etiqueta pequeña, valor grande y una nota opcional. */
@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier, note: String? = null,
             valueColor: Color = Pal.Text, noteColor: Color = Pal.Sub) {
    Column(
        modifier.glass(RoundedCornerShape(16.dp), fill = 0.05f, rim = 0.24f)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(label, color = Pal.Sub, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
        if (note != null) Text(note, color = noteColor, fontSize = 11.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

/** Rejilla de [StatTile] a dos columnas. Cada elemento es (etiqueta, valor, nota, color del valor). */
@Composable
fun StatGrid(items: List<StatItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach {
                    StatTile(it.label, it.value, Modifier.weight(1f), it.note, it.color, it.noteColor)
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

data class StatItem(
    val label: String,
    val value: String,
    val note: String? = null,
    val color: Color = Pal.Text,
    val noteColor: Color = Pal.Sub,
)

/**
 * Barra apilada del reparto de kcal entre proteína, carbohidratos y grasa, con la leyenda debajo.
 */
@Composable
fun MacroSplitBar(p: Int, c: Int, f: Int, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)) {
            listOf(p to Pal.Protein, c to Pal.Carbs, f to Pal.Fat).forEach { (v, col) ->
                if (v > 0) Box(Modifier.weight(v.toFloat()).fillMaxHeight().background(col))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Legend("Prot. $p %", Pal.Protein)
            Legend("Carb. $c %", Pal.Carbs)
            Legend("Grasa $f %", Pal.Fat)
        }
    }
}

@Composable
private fun Legend(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(text, color = Pal.Sub, fontSize = 11.sp)
    }
}

/**
 * Barras de medias semanales (las últimas N semanas) con la banda del objetivo en discontinua.
 * La última barra (semana actual) va en amarillo; las sin datos quedan como un punto.
 */
@Composable
fun WeeklyAvgBars(values: List<Int>, labels: List<String>, target: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val n = values.size
        if (n == 0) return@Canvas
        val lblH = 16.dp.toPx()
        val valH = 14.dp.toPx()
        val h = size.height - lblH - valH
        val maxV = (values + target).max().coerceAtLeast(1).toFloat() * 1.05f
        val slot = size.width / n
        val bw = slot * 0.56f
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER
            textSize = 10.sp.toPx(); color = Pal.Sub.toArgb()
        }
        if (target > 0) {
            val y = valH + h * (1 - target / maxV)
            drawLine(Pal.Green.copy(alpha = 0.7f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
        }
        values.forEachIndexed { i, v ->
            val cx = slot * i + slot / 2
            val col = if (i == n - 1) Pal.Yellow else Color.White.copy(alpha = 0.32f)
            if (v > 0) {
                val bh = (h * v / maxV).coerceAtLeast(3f)
                drawRoundRect(col, Offset(cx - bw / 2, valH + h - bh), Size(bw, bh),
                    CornerRadius(bw / 3, bw / 3))
                drawContext.canvas.nativeCanvas.drawText(
                    if (v >= 1000) "%.1fk".format(v / 1000f).replace('.', ',') else "$v",
                    cx, valH + h - bh - 4.dp.toPx(), paint)
            } else {
                drawCircle(Pal.Track, 2.dp.toPx(), Offset(cx, valH + h - 2.dp.toPx()))
            }
            drawContext.canvas.nativeCanvas.drawText(labels[i], cx, size.height - 3.dp.toPx(), paint)
        }
    }
}
