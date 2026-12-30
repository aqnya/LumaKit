package dev.luma.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog

private val palette @Composable get() = MaterialTheme.colorScheme

@Composable
fun LumaTheme(
    dark: Boolean = isSystemInDarkTheme(),
    tint: Color = if (dark) Color(0xFF0A84FF) else Color(0xFF007AFF),
    content: @Composable () -> Unit
) {
    val colors = if (dark) darkColorScheme(
        background = Color.Black, surface = Color(0xFF1C1C1E),
        surfaceVariant = Color(0xFF363638), onSurface = Color.White,
        onSurfaceVariant = Color(0xFFAEAEB2), error = Color(0xFFFF453A)
    ) else lightColorScheme(
        background = Color(0xFFF2F2F7), surface = Color.White,
        surfaceVariant = Color(0xFFE3E3E8), onSurface = Color.Black,
        onSurfaceVariant = Color(0xFF68686D), error = Color(0xFFD70015)
    )
    MaterialTheme(colorScheme = colors.copy(
        primary = tint, onPrimary = Color.White, onBackground = colors.onSurface,
        outlineVariant = colors.onSurface.copy(alpha = .14f)
    ), content = content)
}

@Composable
fun LumaLargeTitle(title: String, modifier: Modifier = Modifier) {
    Text(title, modifier, color = palette.onBackground, fontSize = 34.sp,
        lineHeight = 41.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.7).sp)
}

@Composable
fun LumaGroup(modifier: Modifier = Modifier, header: String? = null,
              footer: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth()) {
        header?.let { Caption(it) }
        Surface(shape = RoundedCornerShape(14.dp), color = palette.surface) {
            Column(Modifier.fillMaxWidth(), content = content)
        }
        footer?.let { Caption(it) }
    }
}

@Composable
private fun Caption(value: String) {
    Text(value, Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
        color = palette.onSurfaceVariant, fontSize = 13.sp, lineHeight = 18.sp)
}

@Composable
fun LumaDivider(inset: Dp = 16.dp) {
    HorizontalDivider(Modifier.padding(start = inset), Dp.Hairline, palette.outlineVariant)
}

@Composable
fun LumaRow(title: String, modifier: Modifier = Modifier, value: String? = null,
            leading: (@Composable () -> Unit)? = null, onClick: (() -> Unit)? = null) {
    val action = if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick)
    Row(modifier.fillMaxWidth().then(action).heightIn(min = 50.dp).padding(16.dp, 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        leading?.invoke()
        Text(title, Modifier.weight(1f), fontSize = 17.sp)
        value?.let { Text(it, Modifier.weight(1f, fill = false), color = palette.onSurfaceVariant, textAlign = TextAlign.End) }
        if (onClick != null) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
            Modifier.size(21.dp), tint = palette.onSurfaceVariant.copy(alpha = .65f))
    }
}

@Composable
fun LumaToggle(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit,
               modifier: Modifier = Modifier, enabled: Boolean = true) {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    val stretch by animateDpAsState(if (down) 6.dp else 0.dp, spring(.85f, 950f), label = "stretch")
    val offset by animateDpAsState(if (checked) 20.dp else 0.dp, spring(.77f, 740f), label = "thumb")
    val track by animateColorAsState(if (checked) Color(0xFF34C759) else palette.surfaceVariant, label = "track")
    Row(modifier.fillMaxWidth().toggleable(checked, source, null, enabled, Role.Switch, onCheckedChange)
        .heightIn(min = 52.dp).padding(16.dp, 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        val opacity = if (enabled) 1f else .45f
        Text(title, Modifier.weight(1f), fontSize = 17.sp, color = palette.onSurface.copy(alpha = opacity))
        Box(Modifier.size(51.dp, 31.dp).background(track.copy(alpha = opacity), CircleShape).padding(2.dp)) {
            Box(Modifier.offset(x = offset - stretch * (offset.value / 20f)).size(27.dp + stretch, 27.dp).shadow(2.dp, CircleShape).background(Color.White, CircleShape))
        }
    }
}

@Composable
fun LumaSegments(items: List<String>, selected: Int, onSelect: (Int) -> Unit,
                 modifier: Modifier = Modifier) {
    require(selected in items.indices)
    val position by animateFloatAsState(selected.toFloat(), spring(.82f, 600f), label = "segment")
    val shape = RoundedCornerShape(9.dp)
    Box(modifier.fillMaxWidth().selectableGroup()
        .background(palette.surfaceVariant, RoundedCornerShape(12.dp)).padding(3.dp)) {
        BoxWithConstraints(Modifier.matchParentSize()) {
            val segmentWidth = constraints.maxWidth.toFloat() / items.size
            Box(Modifier.fillMaxHeight().fillMaxWidth(1f / items.size)
                .offset { IntOffset((segmentWidth * position).toInt(), 0) }
                .shadow(2.dp, shape).background(palette.surface, shape))
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            items.forEachIndexed { index, item ->
                val active = index == selected
                Box(Modifier.weight(1f).fillMaxHeight().clip(shape)
                    .selectable(active, role = Role.Tab) { onSelect(index) }
                    .heightIn(min = 48.dp).padding(4.dp), contentAlignment = Alignment.Center) {
                    Text(item, color = palette.onSurface, fontSize = 14.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
fun LumaSearch(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier,
               hint: String = "搜索", clearLabel: String = "清空搜索") {
    BasicTextField(value, onChange, modifier.fillMaxWidth(), singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.onSurface, fontSize = 17.sp),
        cursorBrush = SolidColor(palette.primary)) { input ->
        Row(Modifier.background(palette.surfaceVariant, RoundedCornerShape(12.dp))
            .heightIn(min = 48.dp).padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Search, null, tint = palette.onSurfaceVariant)
            Box(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                if (value.isEmpty()) Text(hint, color = palette.onSurfaceVariant)
                input()
            }
            if (value.isNotEmpty()) IconButton(onClick = { onChange("") }) {
                Icon(Icons.Filled.Close, clearLabel, tint = palette.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun LumaButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
               enabled: Boolean = true, destructive: Boolean = false) {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (down) .965f else 1f,
        if (down) tween(85) else spring(.62f, 580f), label = "press")
    Button(onClick, modifier.fillMaxWidth().heightIn(min = 52.dp).scale(scale), enabled,
        interactionSource = source,
        shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(
            containerColor = if (destructive) palette.error else palette.primary, contentColor = palette.onPrimary)) {
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun LumaAlert(title: String, message: String, onDismiss: () -> Unit, onConfirm: () -> Unit,
              confirm: String = "确定", cancel: String = "取消", destructive: Boolean = false) {
    Dialog(onDismissRequest = onDismiss) {
        val zoom = remember { Animatable(1.12f) }
        LaunchedEffect(Unit) { zoom.animateTo(1f, spring(.82f, 600f)) }
        Surface(Modifier.width(290.dp).scale(zoom.value), shape = RoundedCornerShape(18.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, Modifier.padding(16.dp, 16.dp, 16.dp, 4.dp), fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp, textAlign = TextAlign.Center)
                Text(message, Modifier.padding(16.dp, 0.dp, 16.dp, 18.dp), fontSize = 14.sp, textAlign = TextAlign.Center)
                LumaDivider(0.dp)
                Row(Modifier.height(IntrinsicSize.Min)) {
                    TextButton(onDismiss, Modifier.weight(1f)) { Text(cancel, fontSize = 16.sp) }
                    VerticalDivider(thickness = Dp.Hairline)
                    TextButton(onConfirm, Modifier.weight(1f)) {
                        Text(confirm, color = if (destructive) palette.error else palette.primary,
                            fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
