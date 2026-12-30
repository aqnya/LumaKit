package dev.luma.demo

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.*
import dev.luma.ui.*
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
internal fun Gallery(clearance: Dp, onBack: () -> Unit) {
    var minutes by rememberSaveable { mutableIntStateOf(3) }
    var volume by rememberSaveable { mutableFloatStateOf(.6f) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var sheet by rememberSaveable { mutableStateOf(false) }
    var sound by rememberSaveable { mutableIntStateOf(0) }
    val sounds = listOf("海浪", "细雨", "松林", "静音")
    var notice by remember { mutableIntStateOf(0) }
    LaunchedEffect(notice) {
        if (notice > 0) {
            delay(1800)
            notice = 0
        }
    }
    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
        Column {
            TextButton(onBack) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null)
                Text("设置", fontSize = 17.sp)
            }
            Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = clearance).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)) {
                LumaLargeTitle("组件体验")
                GlassPreview()
                LumaGroup(header = "专注计时 · 预览") {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("时长（分钟）", Modifier.weight(1f))
                            LumaStepper(minutes, { minutes = it }, range = 1..10)
                        }
                        LumaProgress(minutes / 10f)
                    }
                    LumaDivider()
                    LumaRow("背景音", value = sounds[sound]) { sheet = true }
                    LumaDivider()
                    Column(Modifier.padding(16.dp, 10.dp)) {
                        Text("音量  ${(volume * 100).roundToInt()}%", fontSize = 17.sp)
                        LumaSlider(volume, { volume = it })
                    }
                }
                LumaGroup {
                    LumaDisclosure("查看配置", expanded, { expanded = it }) {
                        LumaDivider()
                        LumaRow("专注时长", value = "$minutes 分钟")
                        LumaRow("声音", value = if (sound == 3) "静音" else
                            "${sounds[sound]} · ${(volume * 100).roundToInt()}%")
                    }
                }
                LumaButton("预览提示", { notice++ }, Modifier.padding(bottom = 28.dp))
            }
        }
        LumaBanner("专注 $minutes 分钟 · ${sounds[sound]}", notice > 0,
            Modifier.align(Alignment.TopCenter).padding(top = 8.dp))
    }
    if (sheet) LumaActionSheet("选择背景音", sounds, onSelect = {
        sound = it
        sheet = false
    }, onDismiss = { sheet = false }, destructiveIndex = 3)
}

@Composable
private fun GlassPreview() {
    val source = rememberLumaBackdrop()
    var sunset by rememberSaveable { mutableStateOf(false) }
    val colors = if (sunset) listOf(Color(0xFF8427AF), Color(0xFFFF586F), Color(0xFFFFB94E))
        else listOf(Color(0xFF4431AC), Color(0xFF0077DA), Color(0xFF00C6AC))
    Box(Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize().lumaBackdrop(source)) {
            drawRect(Brush.linearGradient(colors))
            for (i in -1..9) {
                val x = size.width * i / 8f
                drawLine(Color.White.copy(alpha = .32f),
                    Offset(x, 0f),
                    Offset(x - size.height * .55f, size.height),
                    5.dp.toPx())
            }
        }
        LumaGlass(source, Modifier.fillMaxWidth(.76f), radius = 36.dp) {
            Box(Modifier.fillMaxWidth().clickable { sunset = !sunset }.padding(vertical = 20.dp),
                contentAlignment = Alignment.Center) {
                Text(if (sunset) "液态玻璃 · 落日" else "液态玻璃 · 潮汐",
                    color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp)
            }
        }
    }
}
