package org.ivansola.minutricion.ui

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalDensity
import org.ivansola.minutricion.ui.components.GlassBackdrop
import org.ivansola.minutricion.ui.components.LiquidGlass
import org.ivansola.minutricion.ui.components.ambientBackground
import org.ivansola.minutricion.ui.components.glass
import org.ivansola.minutricion.ui.components.glassControlDark
import org.ivansola.minutricion.ui.components.glassSource
import org.ivansola.minutricion.ui.components.rememberGlassBackdrop
import org.ivansola.minutricion.R
import org.ivansola.minutricion.ui.components.MdiIcon
import org.ivansola.minutricion.ui.screens.AjustesScreen
import org.ivansola.minutricion.ui.screens.DiarioScreen
import org.ivansola.minutricion.ui.screens.ProgresoScreen
import org.ivansola.minutricion.ui.theme.Pal

private enum class Tab(val label: String, val icon: String) {
    Diario("Diario", "book-open-variant"),
    Progreso("Progreso", "chart-line"),
    Ajustes("Ajustes", "cog"),
}

/** Indication vacía: elimina el "ripple" de TODOS los `clickable` de la app. */
private object NoIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        object : Modifier.Node(), DrawModifierNode {
            override fun ContentDrawScope.draw() = drawContent()
        }
    override fun equals(other: Any?): Boolean = other === this
    override fun hashCode(): Int = -1
}

@Composable
fun App() {
    var tab by remember { mutableStateOf(Tab.Diario) }
    /** Sube al importar una copia: rehace todas las pantallas con los datos nuevos. */
    var dataVersion by remember { mutableIntStateOf(0) }
    // Veces que se ha vuelto al Diario: al volver relee la BD (lo cambiado en Progreso/Ajustes).
    var diarioVisits by remember { mutableIntStateOf(0) }
    var progresoVisits by remember { mutableIntStateOf(0) }
    // Progreso se crea en su primera visita y desde entonces sigue vivo, como el Diario.
    var progresoOpened by remember { mutableStateOf(false) }
    LaunchedEffect(tab) {
        if (tab == Tab.Diario) diarioVisits++
        if (tab == Tab.Progreso) progresoVisits++
    }
    // Precarga los datos de Progreso en segundo plano cuando el arranque ya ha pintado.
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1500)
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            org.ivansola.minutricion.ui.screens.ProgresoData.get()
        }
    }
    val backdrop = rememberGlassBackdrop()
    val density = LocalDensity.current
    val top = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val navBottom = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    // el contenido pasa POR DEBAJO de la barra flotante (para que el cristal tenga algo que
    // refractar), así que se le deja hueco abajo: barra + margen + barra del sistema
    val inner = PaddingValues(top = top, bottom = navBottom + BAR_HEIGHT + 14.dp)

    val overlays = remember { org.ivansola.minutricion.ui.screens.OverlayHost() }
    CompositionLocalProvider(LocalIndication provides org.ivansola.minutricion.ui.components.PressScale,
        org.ivansola.minutricion.ui.screens.LocalOverlayHost provides overlays) {
        Box(Modifier.fillMaxSize().background(Pal.Bg)) {
            Box(Modifier.fillMaxSize().glassSource(backdrop).ambientBackground()) {
                key(dataVersion) {
                    // El Diario NO se destruye al cambiar de pestaña: reconstruirlo (tres días, tira de
                    // semana, cristal) costaba ~90 ms al volver. Oculto no se mide, ni pinta, ni recibe
                    // toques; las otras pestañas sí se crean al entrar, como antes.
                    Box(Modifier.fillMaxSize().keepAlive(tab == Tab.Diario)) {
                        DiarioScreen(inner, diarioVisits)
                    }
                    if (progresoOpened || tab == Tab.Progreso) {
                        Box(Modifier.fillMaxSize().keepAlive(tab == Tab.Progreso)) {
                            ProgresoScreen(inner, progresoVisits)
                        }
                    }
                    when (tab) {
                        Tab.Diario, Tab.Progreso -> {}
                        Tab.Ajustes -> AjustesScreen(inner, onSaved = { tab = Tab.Diario },
                            onDataReplaced = { dataVersion++ })
                    }
                }
            }
            org.ivansola.minutricion.ui.components.StatusBarScrim()
            GlassNavBar(
                backdrop, tab, { if (it == Tab.Progreso) progresoOpened = true; tab = it },
                Modifier.align(Alignment.BottomCenter)
                    .padding(start = 18.dp, end = 18.dp, bottom = navBottom + 10.dp),
            )
            // fichas a pantalla completa (FullScreenDialog), encima de todo
            org.ivansola.minutricion.ui.screens.OverlayLayer(overlays)
        }
    }
}

private val BAR_HEIGHT = 62.dp

/**
 * Deja la pestaña compuesta, medida y en su propia capa; si no está activa, la aparta fuera de la
 * pantalla (no se ve ni recibe toques). Al volver solo se mueve la capa: sin volver a medir ni a
 * grabar el dibujo de toda la pestaña, que era lo que costaba ~10-14 ms al cambiar de pestaña.
 */
private fun Modifier.keepAlive(active: Boolean): Modifier = this.then(
    Modifier.layout { m, c ->
        val p = m.measure(c)
        layout(p.width, p.height) {
            if (active) p.placeWithLayer(0, 0) else p.placeWithLayer(-p.width * 2, 0)
        }
    }
)

/**
 * Barra de pestañas flotante de cristal líquido: una cápsula que refracta lo que pasa por debajo,
 * y dentro una burbuja más clara que se desliza (con muelle) hasta la pestaña elegida.
 */
@Composable
private fun GlassNavBar(backdrop: GlassBackdrop, current: Tab, onSelect: (Tab) -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(BAR_HEIGHT / 2)
    val index by animateFloatAsState(
        current.ordinal.toFloat(),
        spring(dampingRatio = 0.9f, stiffness = 520f), label = "tab",
    )
    LiquidGlass(backdrop, shape, modifier.fillMaxWidth().height(BAR_HEIGHT)) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(5.dp)) {
            val w = maxWidth / Tab.entries.size
            Box(
                Modifier.offset(x = w * index).width(w).fillMaxHeight()
                    .glassControlDark(RoundedCornerShape(50))
            )
            Row(Modifier.fillMaxSize()) {
                Tab.entries.forEach { t ->
                    NavItem(t, t == current, Modifier.weight(1f).fillMaxHeight()) { onSelect(t) }
                }
            }
        }
    }
}

@Composable
private fun NavItem(tab: Tab, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color by animateColorAsState(if (active) Pal.Yellow else Pal.Text.copy(alpha = 0.62f), label = "c")
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        MdiIcon(tab.icon, size = 21.dp, color = color)
        Spacer(Modifier.height(2.dp))
        Text(tab.label, color = color, fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
    }
}
