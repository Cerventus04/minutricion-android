package org.ivansola.minutricion.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Respuesta al pulsar, para TODO lo que es clicable (LocalIndication): el elemento encoge un poco
 * en cuanto el dedo apoya (no al soltar) y vuelve con un muelle sin rebote al levantarlo.
 * Antes la app no respondía a nada al tocar (NoIndication): sin ripple ni movimiento.
 * Encoge más un botón pequeño (6 %) que una tarjeta ancha (2 %): en algo grande, 6 % marea.
 */
object PressScale : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = PressScaleNode(interactionSource)
    override fun equals(other: Any?): Boolean = other === this
    override fun hashCode(): Int = 0x5ca1e
}

private class PressScaleNode(private val source: InteractionSource) : Modifier.Node(), DrawModifierNode {
    /** 0 = suelto, 1 = pulsado del todo. */
    private val progress = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect { i ->
                when (i) {
                    is PressInteraction.Press -> launch {
                        progress.animateTo(1f, tween(90, easing = FastOutSlowInEasing)) { invalidateDraw() }
                    }
                    is PressInteraction.Release, is PressInteraction.Cancel -> launch {
                        progress.animateTo(0f, spring(dampingRatio = 1f, stiffness = 700f)) { invalidateDraw() }
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        val p = progress.value
        if (p <= 0.001f) { drawContent(); return }
        val depth = if (size.minDimension < 120.dp.toPx()) 0.06f else 0.02f
        val s = 1f - depth * p
        scale(s) { this@draw.drawContent() }
    }
}
