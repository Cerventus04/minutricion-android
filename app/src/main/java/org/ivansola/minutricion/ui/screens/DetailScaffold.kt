package org.ivansola.minutricion.ui.screens

import org.ivansola.minutricion.ui.components.ambientBackground
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.LaunchedEffect
import org.ivansola.minutricion.ui.theme.Pal
import org.ivansola.minutricion.ui.components.GlassBackdrop
import org.ivansola.minutricion.ui.components.LiquidGlass
import org.ivansola.minutricion.ui.components.glass
import org.ivansola.minutricion.ui.components.glassControl
import org.ivansola.minutricion.ui.components.glassSource
import org.ivansola.minutricion.ui.components.rememberGlassBackdrop
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import java.time.LocalDate
import kotlinx.coroutines.launch

/**
 * Barra superior de las pantallas de detalle: una cápsula de cristal líquido flotante (botón atrás
 * + título) bajo la que pasa el contenido al desplazarse. Sin [backdrop] es solo vidrio translúcido.
 */
@Composable
fun DetailTopBar(title: String, onClose: () -> Unit, backdrop: GlassBackdrop? = null) {
    LiquidGlass(
        backdrop, CircleShape,
        Modifier.padding(horizontal = 12.dp, vertical = 10.dp).fillMaxWidth().height(52.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            org.ivansola.minutricion.ui.components.GlassCircleButton(
                Icons.Rounded.ArrowBackIosNew, onClose, backdrop = backdrop, size = 36.dp, iconSize = 15.dp)
            Spacer(Modifier.width(12.dp))
            Text(title, color = Pal.Text, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1)
        }
    }
}

/**
 * Pantalla de detalle a pantalla completa (Dialog) con barra superior y contenido scrollable.
 * `swipe` (opcional): deslizar lateralmente llama con +1 (derecha) o -1 (izquierda).
 */
@Composable
fun DetailScreen(
    title: String,
    onClose: () -> Unit,
    swipe: ((Int) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // decorFitsSystemWindows = false: el diálogo cubre también la barra de estado (si no, por ahí
    // asomaba la pantalla de atrás) y el contenido pasa por debajo, fundido con StatusBarScrim
    FullScreenDialog(onDismissRequest = onClose, edgeToEdge = true) {
        @Suppress("NAME_SHADOWING") val onClose = LocalDialogClose.current
        val backdrop = rememberGlassBackdrop()
        val sysTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val sysBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        var mod = Modifier.fillMaxSize()
        if (swipe != null) {
            mod = mod.pointerInput(Unit) {
                val threshold = 56.dp.toPx(); var total = 0f
                detectHorizontalDragGestures(
                    onDragStart = { total = 0f },
                    onDragEnd = { if (total > threshold) swipe(1) else if (total < -threshold) swipe(-1) },
                    onHorizontalDrag = { _, dx -> total += dx },
                )
            }
        }
        Box(mod) {
            Column(
                Modifier.fillMaxSize().glassSource(backdrop).ambientBackground()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState(), flingBehavior = org.ivansola.minutricion.ui.components.rememberFirmFling())
                    .padding(start = 12.dp, end = 12.dp, top = sysTop + 76.dp, bottom = sysBottom + 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
            org.ivansola.minutricion.ui.components.StatusBarScrim()
            Box(Modifier.padding(top = sysTop)) { DetailTopBar(title, onClose, backdrop) }
        }
    }
}

private val MESES = listOf("ene", "feb", "mar", "abr", "may", "jun",
    "jul", "ago", "sep", "oct", "nov", "dic")
private val MESES_FULL_C = listOf("Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio",
    "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre")
private val DIAS_C = listOf("lun", "mar", "mié", "jue", "vie", "sáb", "dom")

fun fechaDm(d: LocalDate) = "${d.dayOfMonth} ${MESES[d.monthValue - 1]}"
fun fechaLarga(d: LocalDate) = "${DIAS_C[d.dayOfWeek.value - 1]} ${d.dayOfMonth} ${MESES[d.monthValue - 1]}"
fun diaCorto(d: LocalDate) = "${DIAS_C[d.dayOfWeek.value - 1]} ${d.dayOfMonth}"
fun mesFull(month: Int) = MESES_FULL_C[month - 1]

/** Peso con hasta 2 decimales y sin ceros sobrantes: 67.85, 67.9, 68. Antes redondeaba a 1 decimal
 *  y 67,85 se veía (y se volvía a guardar desde el diálogo) como 67,9. */
fun fmtKg(x: Double): String =
    java.math.BigDecimal.valueOf(x).setScale(2, java.math.RoundingMode.HALF_UP)
        .stripTrailingZeros().toPlainString()

/**
 * Pantalla completa sobre la app (Dialog) que cubre TODA la pantalla, barras del sistema incluidas:
 * con el Dialog normal, por la franja de la barra de gestos (y arriba, la de estado) asomaba la
 * pantalla de atrás. Fondo negro de borde a borde; el contenido queda dentro de las barras y por
 * encima del teclado, salvo con [edgeToEdge] (lo gestiona él, p. ej. DetailScreen con su cristal).
 * Entrada: fundido + subida corta, 260 ms con ease-out fuerte (sin rebote: aparece por un toque).
 */
/**
 * Cierre ANIMADO de la pantalla completa en la que se está: los botones de atrás/cerrar de dentro
 * deben llamar a esto (no al onClose del padre a pelo), para que se vaya con la misma animación
 * que el gesto atrás. Fuera de un [FullScreenDialog] no hace nada.
 */
val LocalDialogClose = androidx.compose.runtime.staticCompositionLocalOf<() -> Unit> { {} }

/**
 * Capas de pantalla completa pintadas DENTRO de la ventana de la app (ver [FullScreenDialog]).
 * [OverlayLayer] las pinta encima de todo, en el orden en que se abrieron.
 */
class OverlayHost {
    internal val entries = androidx.compose.runtime.mutableStateListOf<OverlayEntry>()
}

class OverlayEntry {
    internal var content: @Composable () -> Unit by mutableStateOf({})
}

val LocalOverlayHost = androidx.compose.runtime.staticCompositionLocalOf<OverlayHost?> { null }

@Composable
fun OverlayLayer(host: OverlayHost) {
    host.entries.forEach { e -> androidx.compose.runtime.key(e) { e.content() } }
}

/**
 * [useWindow]: en un Dialog (ventana propia) como antes. Solo para las pantallas con cámara: la
 * vista previa es un SurfaceView y en una ventana aparte no hay dudas de cómo se compone.
 * Lo demás va como capa dentro de la ventana de la app: crear y quitar la ventana del Dialog
 * costaba ~55 ms al abrir y ~35 ms al cerrar cada ficha.
 */
@Composable
fun FullScreenDialog(
    onDismissRequest: () -> Unit,
    edgeToEdge: Boolean = false,
    useWindow: Boolean = false,
    content: @Composable () -> Unit,
) {
    val easeOut = androidx.compose.animation.core.CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    val enter = remember { androidx.compose.animation.core.Animatable(0f) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val dismiss = androidx.compose.runtime.rememberUpdatedState(onDismissRequest)
    var closing by remember { mutableStateOf(false) }
    // salida: el mismo camino de la entrada al revés (baja 28 dp y se funde), más corta (180 ms)
    val close: () -> Unit = remember {
        {
            if (!closing) {
                closing = true
                scope.launch {
                    enter.animateTo(0f, androidx.compose.animation.core.tween(180, easing = easeOut))
                    dismiss.value()
                }
            }
        }
    }
    val host = LocalOverlayHost.current
    if (host != null && !useWindow) {
        val entry = remember { OverlayEntry() }
        entry.content = {
            androidx.activity.compose.BackHandler { close() }
            LaunchedEffect(Unit) {
                enter.animateTo(1f, androidx.compose.animation.core.tween(260, easing = easeOut))
            }
            // el fondo negro cubre también las barras del sistema (la ventana va de borde a borde);
            // mientras entra o sale, el fundido deja ver la pantalla de atrás, como hacía el Dialog
            var mod = Modifier.fillMaxSize()
                .graphicsLayer { alpha = enter.value; translationY = (1f - enter.value) * 28.dp.toPx() }
                .background(androidx.compose.ui.graphics.Color.Black)
                // recibe los toques para que no lleguen a la pantalla de debajo
                .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
            if (!edgeToEdge) mod = mod.windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.ime))
            androidx.compose.runtime.CompositionLocalProvider(LocalDialogClose provides close) {
                Box(mod) { content() }
            }
        }
        androidx.compose.runtime.DisposableEffect(host) {
            host.entries.add(entry)
            onDispose { host.entries.remove(entry) }
        }
        return
    }
    Dialog(onDismissRequest = close,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // La ventana del Dialog NO llega a las franjas de las barras del sistema: Compose 1.7 la
        // redimensiona en cada layout al alto de Configuration.screenHeightDp (sin barras), así que
        // setLayout/fitInsetsTypes no sirven. Con la pantalla ya quieta, lo de detrás se oscurece
        // del todo (dim 1.0) y esas franjas quedan negras; mientras entra o sale, dim 0, para que el
        // fundido deje ver la pantalla de atrás en vez de un negro.
        val dialogView = androidx.compose.ui.platform.LocalView.current
        // derivedStateOf: leer enter.value aquí recomponía TODO el diálogo en cada fotograma de la
        // entrada; así solo recompone una vez, cuando termina.
        val entered by remember { androidx.compose.runtime.derivedStateOf { enter.value >= 0.999f } }
        val settled = entered && !closing
        androidx.compose.runtime.SideEffect {
            (dialogView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.let { w ->
                w.addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                w.setDimAmount(if (settled) 1f else 0f)
                @Suppress("DEPRECATION")
                w.navigationBarColor = android.graphics.Color.BLACK
                if (android.os.Build.VERSION.SDK_INT >= 29) w.isNavigationBarContrastEnforced = false
            }
        }
        LaunchedEffect(Unit) {
            enter.animateTo(1f, androidx.compose.animation.core.tween(260, easing = easeOut))
        }
        var mod = Modifier.fillMaxSize()
            .graphicsLayer { alpha = enter.value; translationY = (1f - enter.value) * 28.dp.toPx() }
            .background(androidx.compose.ui.graphics.Color.Black)
        if (!edgeToEdge) mod = mod.windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.ime))
        androidx.compose.runtime.CompositionLocalProvider(LocalDialogClose provides close) {
            Box(mod) { content() }
        }
    }
}
