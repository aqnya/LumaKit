package dev.luma.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt

data class LumaTab(val label: String, val icon: ImageVector)

/** Place over a sibling with lumaBackdrop. The caller owns selection and window insets. */
@Composable
fun LumaBottomBar(
    source: LumaBackdrop,
    items: List<LumaTab>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    require(selected in items.indices)
    val colors = MaterialTheme.colorScheme
    val direction = LocalLayoutDirection.current
    val count = items.size
    val select by rememberUpdatedState(onSelect)
    var drag by remember(count, selected) { mutableStateOf<Float?>(null) }
    val target = drag ?: selected.toFloat()
    val position by animateFloatAsState(target, spring(.81f, 720f), label = "tab position")
    val stretch by animateFloatAsState(if (drag == null) 1f else 1.07f,
        spring(.7f, 550f), label = "tab stretch")

    LumaGlass(source, modifier, radius = 60.dp, blur = 14.dp, refraction = 7.dp) {
        BoxWithConstraints(Modifier.fillMaxWidth().background(colors.surface.copy(alpha = .64f))
            .padding(5.dp).selectableGroup().pointerInput(count, selected, direction) {
                fun indexAt(x: Float): Float {
                    val fraction = x / size.width.coerceAtLeast(1)
                    val start = if (direction == LayoutDirection.Rtl) 1f - fraction else fraction
                    return (start * count - .5f).coerceIn(0f, count - 1f)
                }
                detectHorizontalDragGestures(
                    onDragStart = { drag = indexAt(it.x) },
                    onDragCancel = { drag = null },
                    onDragEnd = {
                        val index = drag?.roundToInt()
                        drag = null
                        if (index != null && index != selected) select(index)
                    }
                ) { change, _ ->
                    change.consume()
                    drag = indexAt(change.position.x)
                }
            }) {
            val width = constraints.maxWidth.toFloat() / count
            Box(Modifier.matchParentSize()) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(1f / count)
                    .offset { IntOffset((width * position).roundToInt(), 0) }
                    .scale(stretch, 1f)
                    .background(colors.onSurface.copy(alpha = .085f), CircleShape)
                    .border(Dp.Hairline, Color.White.copy(alpha = .36f), CircleShape))
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                items.forEachIndexed { index, item ->
                    val active = index == selected
                    val highlighted = index == target.roundToInt()
                    val tint by animateColorAsState(
                        if (highlighted) colors.primary else colors.onSurface, label = "tab tint")
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val scale by animateFloatAsState(if (pressed) .91f else 1f,
                        spring(.62f, 600f), label = "tab press")
                    Column(Modifier.weight(1f).fillMaxHeight().heightIn(min = 54.dp)
                        .selectable(active, interaction, null, role = Role.Tab) { select(index) }
                        .scale(scale).padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        Icon(item.icon, null, Modifier.size(25.dp), tint = tint)
                        Text(item.label, color = tint, fontSize = 11.sp, lineHeight = 15.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
