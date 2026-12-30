package dev.luma.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*

@Composable
fun LumaStepper(value: Int, onChange: (Int) -> Unit, modifier: Modifier = Modifier,
                range: IntRange = 0..99, decrease: String = "减少", increase: String = "增加") {
    require(value in range)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        AnimatedContent(value, transitionSpec = {
            val sign = if (targetState > initialState) 1 else -1
            (slideInVertically(tween(180)) { it * sign } + fadeIn(tween(140))) togetherWith
                (slideOutVertically(tween(180)) { -it * sign } + fadeOut(tween(140)))
        }, label = "count") { number -> Text(number.toString(), fontSize = 17.sp) }
        Spacer(Modifier.width(14.dp))
        Row(Modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton({ onChange(value - 1) }, enabled = value > range.first) {
                Text("−", Modifier.clearAndSetSemantics { contentDescription = decrease }, fontSize = 22.sp)
            }
            VerticalDivider(Modifier.height(20.dp), 1.dp)
            IconButton({ onChange(value + 1) }, enabled = value < range.last) {
                Text("+", Modifier.clearAndSetSemantics { contentDescription = increase }, fontSize = 22.sp)
            }
        }
    }
}

@Composable
fun LumaProgress(value: Float, modifier: Modifier = Modifier) {
    val fraction = value.coerceIn(0f, 1f)
    val fill by animateFloatAsState(fraction, spring(1f, 360f), label = "progress")
    Box(modifier.progressSemantics(fraction).fillMaxWidth().height(5.dp)
        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fill).background(MaterialTheme.colorScheme.primary, CircleShape))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumaSlider(value: Float, onChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    val dragging by source.collectIsDraggedAsState()
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (dragging || pressed) 1.12f else 1f,
        spring(.72f, 700f), label = "slider")
    Slider(value = value, onValueChange = onChange, modifier = modifier, interactionSource = source,
        thumb = {
            Box(Modifier.size(28.dp).scale(scale).shadow(3.dp, CircleShape).background(Color.White, CircleShape))
        }, track = { state ->
            Box(Modifier.fillMaxWidth().height(5.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(state.value.coerceIn(0f, 1f))
                    .background(MaterialTheme.colorScheme.primary, CircleShape))
            }
        })
}

@Composable
fun LumaDisclosure(title: String, expanded: Boolean, onChange: (Boolean) -> Unit,
                   modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
    val angle by animateFloatAsState(if (expanded) 90f * direction else 0f, spring(.8f, 550f), label = "arrow")
    Column(modifier) {
        Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { onChange(!expanded) }
            .semantics { stateDescription = if (expanded) "已展开" else "已收起" }
            .heightIn(min = 52.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), fontSize = 17.sp)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.rotate(angle),
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AnimatedVisibility(expanded, enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()) {
            Column(Modifier.fillMaxWidth(), content = content)
        }
    }
}

@Composable
fun LumaBadge(text: String, modifier: Modifier = Modifier) {
    Box(modifier.background(Color(0xFFFF3B30), CircleShape).defaultMinSize(22.dp, 22.dp)
        .padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
    }
}
