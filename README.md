# LumaKit

以 iOS 设置页为参考的 Android Jetpack Compose 组件库。最低 Android 6.0（API 23）。示例应用的通知选项只控制界面状态。

## 运行

使用 JDK 17、Android SDK Platform 35 和 Android Studio 打开项目，选择 demo 运行。命令行构建使用随附的 Gradle Wrapper。

```sh
./gradlew :lumakit:assembleRelease :demo:assembleDebug
# 连接设备或启动模拟器后运行交互测试
./gradlew :demo:connectedDebugAndroidTest
```

输出为 lumakit/build/outputs/aar/lumakit-release.aar 和 demo/build/outputs/apk/debug/demo-debug.apk。GitHub Actions 工作流会编译应用、库和测试 APK，实际交互测试需要设备。

## 接入已有 Compose 应用

复制 lumakit 目录，在 settings.gradle.kts 中加入 `include(":lumakit")`，在应用 dependencies 中加入 `implementation(project(":lumakit"))`。根项目需声明 Android Library 和 Kotlin Compose 插件，版本可参考根 build.gradle.kts。单独使用 AAR 时需要另行声明库模块的依赖。

```kotlin
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import dev.luma.ui.*

@Composable
fun Preferences() {
    var enabled by rememberSaveable { mutableStateOf(true) }
    LumaTheme {
        LumaGroup(header = "偏好设置") {
            LumaToggle("消息提醒", enabled, { enabled = it })
            LumaDivider()
            LumaRow("语言", value = "简体中文")
        }
    }
}
```

LumaTheme 默认跟随系统，可传 dark 和 tint。页面背景使用 MaterialTheme.colorScheme.background。LumaLargeTitle 用于页面标题。LumaRow 传入 onClick 后显示箭头。LumaSegments 要求 selected 为有效下标。LumaSearch 支持自定义提示和清空描述。LumaButton 和 LumaAlert 支持 destructive。弹窗的确认、取消和关闭状态由调用方管理。

## 0.2.0 动效与组件

从示例首页进入「组件体验」。调整专注时长可观察数字滚动和进度条跟随，点击背景音可打开操作面板，展开配置可检查当前选项。计时与音频只展示界面状态。

| API | 行为 |
| --- | --- |
| LumaPush | 根页和详情页按布局方向滑动，根页移动三分之一屏。调用方管理返回事件及页面状态 |
| LumaStepper | 在指定整数范围内加减，触及边界自动禁用按钮 |
| LumaSlider | 接受 0f 到 1f 的值，拖动时放大圆形滑块 |
| LumaProgress | 同一范围内以阻尼弹簧跟随目标值 |
| LumaDisclosure | 同步旋转箭头、伸缩内容并调整透明度 |
| LumaBadge | 短文本或数字角标 |
| LumaActionSheet | 支持下拉关闭、取消和危险操作标红，选择或取消后由调用方移除面板 |
| LumaBanner | 放在 Box 顶部，通过 visible 控制进出，调用方控制时长 |

原有开关、分段选择、主按钮、弹窗保留函数签名。开关按下时拉伸，分段选中背景连续滑动，主按钮松手回弹，弹窗从 112% 缩至原始尺寸。
