package dev.luma.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.launch

/** The caller owns navigation state and handles system back. */
@Composable
fun LumaPush(showDetail: Boolean, modifier: Modifier = Modifier,
             root: @Composable () -> Unit, detail: @Composable () -> Unit) {
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
    val timing = tween<IntOffset>(380, easing = CubicBezierEasing(.22f, .82f, .28f, 1f))
    AnimatedContent(showDetail, modifier, transitionSpec = {
        if (targetState) {
            slideInHorizontally(timing) { sign * it } togetherWith
                (slideOutHorizontally(timing) { -sign * it / 3 } + fadeOut(tween(350), targetAlpha = .72f))
        } else {
            (slideInHorizontally(timing) { -sign * it / 3 } + fadeIn(tween(350), initialAlpha = .72f))
                .togetherWith(slideOutHorizontally(timing) { sign * it })
                .apply { targetContentZIndex = -1f }
        }
    }, label = "push") { showing ->
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (showing) detail() else root()
        }
    }
}

@Composable
fun LumaBanner(message: String, visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(visible, modifier,
        enter = slideInVertically(spring(.76f, 450f)) { -it } + fadeIn(),
        exit = slideOutVertically(tween(190)) { -it } + fadeOut(tween(150))) {
        Surface(Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            shape = CircleShape, shadowElevation = 6.dp) {
            Text(message, Modifier.padding(22.dp, 12.dp), fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumaActionSheet(title: String, actions: List<String>, onSelect: (Int) -> Unit,
                    onDismiss: () -> Unit, destructiveIndex: Int? = null, cancel: String = "取消") {
    require(actions.isNotEmpty() && (destructiveIndex == null || destructiveIndex in actions.indices))
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }
    fun close(callback: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch {
            try {
                state.hide()
                if (!state.isVisible) callback()
            } finally {
                closing = false
            }
        }
    }
    ModalBottomSheet(onDismissRequest = { if (!closing) onDismiss() }, sheetState = state,
        containerColor = androidx.compose.ui.graphics.Color.Transparent, dragHandle = null) {
        Column(Modifier.padding(12.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LumaGroup {
                Text(title, Modifier.align(Alignment.CenterHorizontally).padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                actions.forEachIndexed { index, label ->
                    LumaDivider(0.dp)
                    TextButton({ close { onSelect(index) } }, Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                        Text(label, fontSize = 19.sp, color = if (index == destructiveIndex)
                            MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                    }
                }
            }
            LumaGroup {
                TextButton({ close(onDismiss) }, Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
                    Text(cancel, fontWeight = FontWeight.SemiBold, fontSize = 19.sp)
                }
            }
        }
    }
}
