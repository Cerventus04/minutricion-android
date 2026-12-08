package org.ivansola.minutricion.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import org.ivansola.minutricion.ui.theme.Pal
import kotlin.math.roundToInt

/*
 * Cristal líquido (estilo iOS 26) en Compose 1.7, sin librerías: el contenido de la pantalla se
 * graba en una GraphicsLayer ([glassSource]) y cada pieza de cristal ([LiquidGlass]) vuelve a
 * pintar el trozo que tiene debajo con tres efectos encadenados:
 *   desenfoque (Android 12+) -> más saturación -> refracción de lente en el borde (AGSL, Android 13+).
 * En Android 11 o anterior no hay RenderEffect: el cristal queda como un vidrio esmerilado opaco.
 *
 * Las tarjetas normales NO muestrean nada (sería repintar la pantalla por cada tarjeta): usan
 * [glass], vidrio translúcido con canto iluminado sobre el fondo ambiental [ambientBackground],
 * que ya está desenfocado de por sí y es lo que da color a través del cristal.
 */

/**
 * Fondo de la app: negro puro, como Apple Music. Sin resplandores de colores: el color que se ve a
 * través del cristal es el del propio contenido (barras, iconos, gráficas) al pasar por debajo.
 */
fun Modifier.ambientBackground(): Modifier = drawBehind { drawRect(Color.Black) }

/**
 * Degradado negro detrás de la barra de estado (como Apple Music): lo que sube al desplazar se
 * funde bajo la hora y la batería en vez de montarse con ellas. Va encima del contenido.
 */
@Composable
fun StatusBarScrim(modifier: Modifier = Modifier) {
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(
        modifier.fillMaxWidth().height(top + 18.dp).background(
            Brush.verticalGradient(0f to Color.Black, 0.6f to Color.Black.copy(alpha = 0.85f), 1f to Color.Transparent)
        )
    )
}

/** Superficie del contenido (tarjetas, filas, fichas): gris sólido sobre el negro, como Apple Music. */
val SurfaceColor = Color(0xFF161618)

/**
 * Superficie de CONTENIDO. Como en iOS 26, el cristal es solo para la capa flotante de controles
 * ([LiquidGlass], [glassControl]); el contenido va sólido. Si las tarjetas también fueran
 * "vidrio" sobre negro solo se verían grises y el cristal de verdad no se distinguiría de ellas.
 * (Se llama glass por historia; tint y fill ya no se usan.)
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.glass(
    shape: Shape,
    tint: Color = Color.White,
    fill: Float = 0.06f,
    rim: Float = 0.30f,
): Modifier = this
    .clip(shape)
    // relieve: sólido, más claro arriba (donde da la luz) que abajo, brillo en la mitad superior
    // y canto iluminado en diagonal; opaco, para que el cristal flotante se distinga de él
    .background(Brush.verticalGradient(listOf(Color(0xFF1F1F22), Color(0xFF111113))))
    .background(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.045f), 0.45f to Color.Transparent))
    .border(0.8.dp, glassRim(rim), shape)

/**
 * Control pequeño de cristal DENTRO de una pieza [LiquidGlass] (botón atrás, burbuja de la pestaña):
 * vidrio claro con brillo especular arriba y canto iluminado.
 */
fun Modifier.glassControl(shape: Shape, fill: Float = 0.06f, rim: Float = 0.5f): Modifier = this
    .clip(shape)
    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = fill * 1.5f), Color.White.copy(alpha = fill * 0.6f))))
    .border(0.8.dp, glassEdge(rim), shape)

/**
 * Canto de las piezas de CRISTAL (LiquidGlass, glassControl): línea fina de color UNIFORME, sin
 * degradado (Ivan, 03/12). El degradado diagonal [glassRim] queda solo para el relieve de las tarjetas.
 */
fun glassEdge(rim: Float): Color = Color.White.copy(alpha = rim * 0.3f)

/** Canto del cristal: luz en las esquinas opuestas, casi nada en los lados. */
fun glassRim(rim: Float): Brush = Brush.linearGradient(
    0f to Color.White.copy(alpha = rim),
    0.32f to Color.White.copy(alpha = rim * 0.12f),
    0.68f to Color.White.copy(alpha = rim * 0.05f),
    1f to Color.White.copy(alpha = rim * 0.45f),
)

/**
 * Interruptor del efecto (Ajustes > Efecto cristal líquido). Apagado, las piezas flotantes no
 * muestrean el fondo: quedan como vidrio esmerilado sin desenfoque ni refracción, que no cuesta GPU.
 */
object GlassPrefs {
    var enabled by mutableStateOf(true)
}

/** Lo que hay detrás del cristal flotante: se rellena con [glassSource]. */
@Stable
class GlassBackdrop internal constructor(internal val layer: GraphicsLayer) {
    internal var origin = Offset.Zero
}

@Composable
fun rememberGlassBackdrop(): GlassBackdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { GlassBackdrop(layer) }
}

/** Graba lo que pinta este nodo (y todo lo que va a su derecha en la cadena) para el cristal. */
fun Modifier.glassSource(backdrop: GlassBackdrop): Modifier = this
    .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
    .drawWithContent {
        if (!GlassPrefs.enabled) { drawContent(); return@drawWithContent }
        backdrop.layer.record { this@drawWithContent.drawContent() }
        drawLayer(backdrop.layer)
    }

private class GlassFx {
    var pos = Offset.Zero
    var key: Any? = null
    var effect: RenderEffect? = null
}

/**
 * Pieza de cristal líquido flotante. Debe estar FUERA del árbol que graba [glassSource] (si no,
 * se grabaría a sí misma). [backdrop] null = solo vidrio translúcido.
 */
@Composable
fun LiquidGlass(
    backdrop: GlassBackdrop?,
    shape: Shape,
    modifier: Modifier = Modifier,
    blur: Dp = 7.dp,
    refraction: Dp = 26.dp,
    tint: Color = Color(0x46000000),
    rim: Float = 0.62f,
    cornerRadius: Dp? = null,
    drawRim: Boolean = true,
    /** Solo refracta el canto de ABAJO: para piezas pegadas arriba y a los lados de la pantalla
     *  (tira de semana), donde una lente en esos cantos parecía una cápsula. */
    bottomEdgeOnly: Boolean = false,
    /** Luz interior del canto (0 = sin ella). Ver más abajo. */
    rimLight: Float = 1f,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    val fxLayer = rememberGraphicsLayer()
    val fx = remember { GlassFx() }
    val sampling = backdrop != null && GlassPrefs.enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Box(
        modifier
            .onGloballyPositioned { fx.pos = it.positionInRoot() }
            .drawBehind {
                val outline = shape.createOutline(size, layoutDirection, this)
                val clip = Path().apply { addOutline(outline) }
                if (sampling && backdrop != null) {
                    val m = refraction.toPx().roundToInt() + 2
                    val blurPx = blur.toPx()
                    val radius = cornerRadius?.toPx()?.coerceAtMost(outlineRadius(size)) ?: outlineRadius(size)
                    val key = listOf(size, m, blurPx, radius, bottomEdgeOnly)
                    // Lo de detrás se muestrea a MEDIA resolución (FX_SCALE): sale desenfocado de
                    // todos modos, así que no se nota, y el desenfoque y la lente procesan 4 veces
                    // menos píxeles. Los cantos y el borde se siguen pintando a resolución completa.
                    val k = FX_SCALE
                    if (fx.key != key) {
                        fx.key = key
                        fx.effect = GlassEffects.build(size * k, m * k, blurPx * k, refraction.toPx() * k,
                            radius * k, bottomEdgeOnly)
                    }
                    fxLayer.renderEffect = fx.effect
                    val rel = fx.pos - backdrop.origin
                    fxLayer.record(IntSize(((size.width + 2 * m) * k).roundToInt(), ((size.height + 2 * m) * k).roundToInt())) {
                        scale(k, k, pivot = Offset.Zero) {
                            translate(-rel.x + m, -rel.y + m) { drawLayer(backdrop.layer) }
                        }
                    }
                    // base negra opaca: lo grabado es transparente donde no hay nada, y por esos huecos
                    // asomaba NÍTIDO el contenido real de debajo (cantos de tarjetas a través del cristal)
                    drawPath(clip, Color.Black)
                    clipPath(clip) {
                        translate(-m.toFloat(), -m.toFloat()) { scale(1f / k, 1f / k, pivot = Offset.Zero) { drawLayer(fxLayer) } }
                    }
                    drawPath(clip, tint)   // tono NEGRO (Ivan): sin capa blanca encima
                } else {
                    // sin RenderEffect: vidrio esmerilado casi opaco, para que el texto se lea
                    drawPath(clip, Color(0xEE16161A))
                }
                // brillo especular: luz arriba que se apaga a media altura, y un reflejo suave abajo
                drawPath(clip, Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.09f), 0.45f to Color.Transparent,
                    0.8f to Color.Transparent, 1f to Color.White.copy(alpha = 0.03f)))
                // REFRACCIÓN OSCURA (Ivan, 04/12: nada de luz blanca). Sobre negro liso la lente no
                // tiene nada que doblar, así que el grosor del vidrio se dibuja con el propio negro:
                // el cuerpo se aclara apenas (como un vidrio ahumado que recoge algo de luz) y hacia
                // el canto se hunde en negro con un degradado interior, como el borde de una lente
                // que curva la oscuridad de detrás. Más hondo abajo a la derecha, lejos de la luz.
                if (rimLight > 0f && Build.VERSION.SDK_INT >= 28) drawIntoCanvas { cv ->
                    val nc = cv.nativeCanvas
                    val path = clip.asAndroidPath()
                    val depth = 9.5f.dp.toPx()
                    if (!bottomEdgeOnly) {
                        // cuerpo: gris humo muy leve, algo más claro arriba
                        nc.drawPath(path, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                            shader = android.graphics.LinearGradient(0f, 0f, 0f, size.height,
                                android.graphics.Color.argb((26 * rimLight).toInt(), 200, 205, 215),
                                android.graphics.Color.argb((8 * rimLight).toInt(), 200, 205, 215),
                                android.graphics.Shader.TileMode.CLAMP)
                        })
                    }
                    val edge = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        maskFilter = android.graphics.BlurMaskFilter(depth, android.graphics.BlurMaskFilter.Blur.INNER)
                        shader = if (bottomEdgeOnly) null else android.graphics.LinearGradient(
                            0f, 0f, size.width * 0.6f, size.height,
                            android.graphics.Color.argb((100 * rimLight).toInt(), 0, 0, 0),
                            android.graphics.Color.argb((170 * rimLight).toInt(), 0, 0, 0),
                            android.graphics.Shader.TileMode.CLAMP)
                        if (bottomEdgeOnly) color = android.graphics.Color.argb((140 * rimLight).toInt(), 0, 0, 0)
                    }
                    // pieza pegada arriba y a los lados (tira de semana): solo el canto de abajo
                    if (bottomEdgeOnly) { nc.save(); nc.clipRect(0f, size.height - depth * 2.5f, size.width, size.height) }
                    nc.drawPath(path, edge)
                    if (bottomEdgeOnly) nc.restore()
                }
            }
            .then(if (drawRim) Modifier.border(0.8.dp, glassEdge(rim), shape) else Modifier),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/** Escala a la que se muestrea y procesa lo de detrás del cristal (ver LiquidGlass). */
private const val FX_SCALE = 0.5f

/** Radio de esquina para el shader: las piezas de cristal son cápsulas o casi. */
private fun outlineRadius(size: Size) = minOf(size.width, size.height) / 2f

private object GlassEffects {
    fun build(size: Size, margin: Float, blurPx: Float, refractPx: Float, radius: Float, bottomOnly: Boolean): RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        val blur = android.graphics.RenderEffect.createBlurEffect(
            blurPx, blurPx, android.graphics.Shader.TileMode.CLAMP)
        // refracción 0 = solo desenfoque (barras pegadas al borde de la pantalla)
        val out = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && refractPx >= 1f)
            // la lente ya aplica la saturación (SATURATION) a cada muestra: una pasada menos
            android.graphics.RenderEffect.createChainEffect(lens(size, margin, refractPx, radius, bottomOnly), blur)
        else android.graphics.RenderEffect.createColorFilterEffect(
            android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix().apply { setSaturation(SATURATION) }),
            blur)
        return out.asComposeRenderEffect()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun lens(size: Size, margin: Float, refractPx: Float, radius: Float, bottomOnly: Boolean): android.graphics.RenderEffect {
        val sh = RuntimeShader(LENS_AGSL)
        sh.setFloatUniform("box", size.width, size.height)
        sh.setFloatUniform("margin", margin)
        sh.setFloatUniform("radius", radius)
        sh.setFloatUniform("band", refractPx)
        sh.setFloatUniform("saturation", SATURATION)
        // la caja de la lente se alarga arriba y a los lados fuera de la pantalla: esos cantos no refractan
        val ext = if (bottomOnly) 4000f else 0f
        sh.setFloatUniform("extX", ext)
        sh.setFloatUniform("extTop", ext)
        return android.graphics.RenderEffect.createRuntimeShaderEffect(sh, "content")
    }

    /**
     * Lente en el canto: a menos de `band` px del borde el fondo se muestrea desplazado hacia
     * dentro, cada vez más cuanto más cerca del borde (curva cuadrática), como el grueso de un
     * vidrio redondeado. Con un pelín de aberración cromática (R y B separados) en ese mismo canto.
     */
    private const val SATURATION = 1.6f

    private const val LENS_AGSL = """
        uniform shader content;
        uniform float2 box;
        uniform float margin;
        uniform float radius;
        uniform float band;
        uniform float extX;
        uniform float extTop;
        uniform float saturation;

        // = ColorMatrix.setSaturation (mismos pesos); vale en premultiplicado porque no tiene
        // término constante, y se recorta a [0, alfa] como el filtro de color de Android.
        half4 sat(half4 c) {
            half l = dot(c.rgb, half3(0.213, 0.715, 0.072));
            return half4(clamp(mix(half3(l), c.rgb, half(saturation)), 0.0, c.a), c.a);
        }

        float sdBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b + r;
            return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
        }

        half4 main(float2 coord) {
            float2 hb = float2(box.x + 2.0 * extX, box.y + extTop) * 0.5;
            float2 p = coord - margin - float2(hb.x - extX, hb.y - extTop);
            float d = sdBox(p, hb, radius);
            if (d > 0.0) { return sat(content.eval(coord)); }
            float t = clamp(1.0 + d / band, 0.0, 1.0);
            float e = 1.0;
            float2 n = float2(
                sdBox(p + float2(e, 0.0), hb, radius) - sdBox(p - float2(e, 0.0), hb, radius),
                sdBox(p + float2(0.0, e), hb, radius) - sdBox(p - float2(0.0, e), hb, radius));
            n = n / max(length(n), 0.0001);
            float2 off = -n * (t * t * band * 0.9);
            half4 g = sat(content.eval(coord + off));
            half r = sat(content.eval(coord + off * 1.12)).r;
            half b = sat(content.eval(coord + off * 0.88)).b;
            return half4(r, g.g, b, g.a);
        }
    """
}

/** [glassSource] como función, para usarlo con nombre completo sin importar la extensión. */
fun glassSourceModifier(backdrop: GlassBackdrop): Modifier = Modifier.glassSource(backdrop)

/**
 * Botón redondo de cristal (atrás, cerrar). Con [backdrop] es cristal líquido de verdad sobre lo que
 * tenga debajo; sin él, vidrio esmerilado con la misma luz de canto, que se lee igual sobre negro.
 */
@Composable
fun GlassCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = null,
    size: Dp = 40.dp,
    iconSize: Dp = 17.dp,
) {
    LiquidGlass(
        backdrop, androidx.compose.foundation.shape.CircleShape,
        modifier.size(size).clip(androidx.compose.foundation.shape.CircleShape)
            .clickable(onClick = onClick),
        blur = 6.dp, refraction = size / 3, tint = Color(0x40000000), rim = 0.55f,
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(icon, null, tint = Pal.Text, modifier = Modifier.size(iconSize))
    }
}

/**
 * Control de cristal en tono OSCURO (burbuja de la pestaña activa): vidrio ahumado más oscuro que la
 * barra que lo lleva, con el mismo canto que se hunde en negro que [LiquidGlass], en vez del relleno
 * blanco de [glassControl]. Ivan, 05/12: nada blanco en el cristal.
 */
fun Modifier.glassControlDark(shape: Shape, rim: Float = 0.45f): Modifier = this
    .clip(shape)
    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.30f), Color.Black.copy(alpha = 0.55f))))
    .drawBehind {
        if (Build.VERSION.SDK_INT < 28) return@drawBehind
        val path = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawBehind)) }
        drawIntoCanvas { cv ->
            cv.nativeCanvas.drawPath(path.asAndroidPath(), android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                maskFilter = android.graphics.BlurMaskFilter(7.dp.toPx(), android.graphics.BlurMaskFilter.Blur.INNER)
                color = android.graphics.Color.argb(150, 0, 0, 0)
            })
        }
    }
    .border(0.8.dp, glassEdge(rim), shape)
