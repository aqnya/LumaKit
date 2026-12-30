package dev.luma.ui

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Stable
class LumaBackdrop internal constructor(internal val layer: GraphicsLayer) {
    internal var origin by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberLumaBackdrop(): LumaBackdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { LumaBackdrop(layer) }
}

/** Attach to one background sibling drawn before the glass, outside its paint modifiers. */
fun Modifier.lumaBackdrop(source: LumaBackdrop): Modifier {
    if (Build.VERSION.SDK_INT < 31) return this
    return onGloballyPositioned { source.origin = it.positionInRoot() }
        .drawWithContent {
            source.layer.record { this@drawWithContent.drawContent() }
            drawLayer(source.layer)
        }
}

@Composable
fun LumaGlass(
    source: LumaBackdrop,
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    blur: Dp = 4.dp,
    refraction: Dp = 9.dp,
    content: @Composable BoxScope.() -> Unit
) {
    GlassSurface(source, modifier, radius, blur, refraction, 5.dp, content)
}

@Composable
internal fun GlassSurface(
    source: LumaBackdrop,
    modifier: Modifier,
    radius: Dp,
    blur: Dp,
    refraction: Dp,
    elevation: Dp,
    content: @Composable BoxScope.() -> Unit
) {
    require(listOf(radius, blur, refraction).all { it.value.isFinite() && it.value >= 0f })
    val shape = RoundedCornerShape(radius)
    val surface = MaterialTheme.colorScheme.surface
    val rim = Brush.linearGradient(listOf(Color.White.copy(alpha = .85f),
        Color.White.copy(alpha = .1f), Color.White.copy(alpha = .55f)))
    val lens = if (Build.VERSION.SDK_INT >= 31) {
        glassLens(source, radius, blur, refraction)
    } else Modifier
    Box(modifier.shadow(elevation, shape).clip(shape)
        .border(1.dp, rim, shape).then(lens)
        .background(surface.copy(alpha = if (Build.VERSION.SDK_INT >= 31) .38f else .78f)),
        content = content)
}

@RequiresApi(31)
@Composable
private fun glassLens(source: LumaBackdrop, radius: Dp, blur: Dp, refraction: Dp): Modifier {
    val lens = rememberGraphicsLayer()
    var origin by remember { mutableStateOf(Offset.Zero) }
    return Modifier.onGloballyPositioned { origin = it.positionInRoot() }
        .drawWithCache {
            val sigma = blur.toPx()
            val haze = if (sigma > 0f) RenderEffect.createBlurEffect(
                sigma, sigma, Shader.TileMode.CLAMP
            ) else null
            val half = size.minDimension / 2f
            val effect = if (Build.VERSION.SDK_INT >= 33 && half > 0 && refraction.value > 0) {
                refract(size.width, size.height, minOf(radius.toPx(), half),
                    minOf(refraction.toPx(), half * .45f), haze)
            } else haze
            lens.renderEffect = effect?.asComposeRenderEffect()
            onDrawWithContent {
                val offset = source.origin - origin
                lens.record {
                    translate(offset.x, offset.y) { drawLayer(source.layer) }
                }
                drawLayer(lens)
                drawContent()
            }
        }
}

@RequiresApi(33)
private fun refract(w: Float, h: Float, radius: Float, depth: Float, haze: RenderEffect?): RenderEffect {
    val shader = RuntimeShader(LENS_SHADER).apply {
        setFloatUniform("extent", w, h)
        setFloatUniform("radius", radius)
        setFloatUniform("depth", depth)
    }
    val lens = RenderEffect.createRuntimeShaderEffect(shader, "backdrop")
    return if (haze == null) lens else RenderEffect.createChainEffect(lens, haze)
}

// Rounded rectangle distance and outward normal. Bend samples inward near the rim.
private const val LENS_SHADER = """
uniform shader backdrop;
uniform float2 extent;
uniform float radius;
uniform float depth;

half4 main(float2 p) {
    float2 v = p - extent * 0.5;
    float2 q = abs(v) - extent * 0.5 + radius;
    float2 corner = max(q, float2(0.0));
    float d = length(corner) + min(max(q.x, q.y), 0.0) - radius;
    float2 axis = q.x > q.y ? float2(1.0, 0.0) : float2(0.0, 1.0);
    float2 n = sign(v) * (length(corner) > 0.001 ? normalize(corner) : axis);
    float edge = 1.0 - smoothstep(0.0, depth * 2.0, -d);
    float2 uv = p - n * depth * edge * edge;
    half4 c = backdrop.eval(uv);
    float light = dot(n, float2(-0.6, -0.8));
    float shine = pow(abs(light), 6.0) * edge * edge * 0.45;
    return half4(mix(c.rgb, half3(c.a), half(shine)), c.a);
}
"""
