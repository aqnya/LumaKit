package dev.luma.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.luma.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Settings() }
    }
}

@Composable
private fun ComponentActivity.Settings() {
    var gallery by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    BackHandler(gallery) { gallery = false }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var notifications by rememberSaveable { mutableStateOf(true) }
    var sounds by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var reset by rememberSaveable { mutableStateOf(false) }
    val dark = when (mode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    fun matches(label: String) = label.contains(query.trim(), ignoreCase = true)
    SideEffect {
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    LumaTheme(dark) {
        val source = rememberLumaBackdrop()
        val focus = LocalFocusManager.current
        val keyboard = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        val clearance = if (keyboard) 0.dp else 88.dp
        Box(Modifier.fillMaxSize()) {
            LumaPush(gallery, Modifier.fillMaxSize().lumaBackdrop(source), root = {
                Column(Modifier.safeDrawingPadding().verticalScroll(scroll).padding(bottom = clearance)
                    .padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    LumaLargeTitle("设置")
                    LumaSearch(query, { query = it })
                    if (matches("外观 跟随系统 浅色 深色")) {
                        LumaSegments(listOf("跟随系统", "浅色", "深色"), mode, { mode = it })
                    }
                    if (matches("组件体验 动画")) {
                        LumaGroup {
                            LumaRow("组件体验", leading = { LumaBadge("新") }) {
                                gallery = true
                            }
                        }
                    }
                    val showPush = matches("通知 允许通知")
                    val showSound = matches("通知 提示音")
                    if (showPush || showSound) {
                        LumaGroup(header = "通知", footer = "此处的设置仅用于预览组件。") {
                            if (showPush) LumaToggle("允许通知", notifications, { notifications = it })
                            if (showPush && showSound) LumaDivider()
                            if (showSound) LumaToggle("提示音", sounds, { sounds = it }, enabled = notifications)
                        }
                    }
                    if (matches("关于 组件库 LumaKit 版本")) {
                        LumaGroup(header = "关于") {
                            LumaRow("组件库", value = "LumaKit")
                            LumaDivider()
                            LumaRow("版本", value = "0.2.0")
                        }
                    }
                    if (query.isNotEmpty()) LumaButton("清空搜索", { query = "" })
                    else LumaButton("恢复默认设置", { reset = true })
                }
            }) { Gallery(clearance) { gallery = false } }
            if (!keyboard) {
                LumaBottomBar(
                    source = source,
                    items = listOf(LumaTab("偏好", Icons.Filled.Settings),
                        LumaTab("体验", GalleryIcon)),
                    selected = if (gallery) 1 else 0,
                    onSelect = {
                        focus.clearFocus()
                        gallery = it == 1
                    },
                    modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding()
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
        if (reset) LumaAlert("恢复默认设置？", "外观和通知选项将恢复为初始值。",
            onDismiss = { reset = false }, onConfirm = {
                mode = 0
                notifications = true
                sounds = false
                reset = false
            }, confirm = "恢复", destructive = true)
    }
}

private val GalleryIcon by lazy {
    ImageVector.Builder("Gallery", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            for (x in listOf(2f, 13f)) for (y in listOf(2f, 13f)) {
                moveTo(x + 2.5f, y)
                horizontalLineTo(x + 6.5f)
                curveTo(x + 8f, y, x + 9f, y + 1f, x + 9f, y + 2.5f)
                verticalLineTo(y + 6.5f)
                curveTo(x + 9f, y + 8f, x + 8f, y + 9f, x + 6.5f, y + 9f)
                horizontalLineTo(x + 2.5f)
                curveTo(x + 1f, y + 9f, x, y + 8f, x, y + 6.5f)
                verticalLineTo(y + 2.5f)
                curveTo(x, y + 1f, x + 1f, y, x + 2.5f, y)
                close()
            }
        }
    }.build()
}
