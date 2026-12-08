package org.ivansola.minutricion.ui.components

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.math.abs

/**
 * Inercia del desplazamiento de TODA la app. La de serie de Android se sentía «resbaladiza» (Ivan,
 * 04/12): un deslizamiento normal recorría más de lo esperado. Esta usa la misma curva de frenado
 * del sistema (spline), pero arranca con el 70 % de la velocidad del dedo: recorre bastante menos
 * (la distancia crece más que la velocidad) y se para antes, sin que el arranque se note más lento.
 */
private const val VELOCITY_SCALE = 0.70f

private class FirmFling(private val decay: DecayAnimationSpec<Float>) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        val v0 = initialVelocity * VELOCITY_SCALE
        if (abs(v0) < 1f) return initialVelocity
        var left = v0
        var last = 0f
        AnimationState(0f, v0).animateDecay(decay) {
            val delta = value - last
            val consumed = scrollBy(delta)
            last = value
            left = velocity
            // tope de la lista: se corta y la velocidad que sobra pasa al rebote de borde
            if (abs(delta - consumed) > 0.5f) cancelAnimation()
        }
        return left / VELOCITY_SCALE
    }
}

@Composable
fun rememberFirmFling(): FlingBehavior {
    val decay = rememberSplineBasedDecay<Float>()
    return remember(decay) { FirmFling(decay) }
}
