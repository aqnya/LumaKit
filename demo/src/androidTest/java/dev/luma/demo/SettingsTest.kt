package dev.luma.demo

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class SettingsTest {
    @Test fun bottomTabsSwitchPages() {
        ui.onNodeWithText("偏好").assertIsSelected()
        ui.onNodeWithText("体验").performClick().assertIsSelected()
        ui.onNodeWithText("液态玻璃 · 潮汐").assertExists()
        ui.onNodeWithText("体验").performTouchInput {
            swipe(center, center.copy(x = -center.x))
        }
        ui.onNodeWithText("偏好").assertIsSelected()
        ui.onNodeWithText("允许通知").assertExists()
    }

    @Test fun glassChangesBackdrop() {
        ui.onNodeWithText("组件体验").performScrollTo().performClick()
        ui.onNodeWithText("液态玻璃 · 潮汐").performScrollTo().performClick()
        ui.onNodeWithText("液态玻璃 · 落日").assertIsDisplayed()
    }

    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun resetRestoresDependentSwitch() {
        ui.onNodeWithText("允许通知").performScrollTo().performClick()
        ui.onNodeWithText("提示音").assertIsNotEnabled()
        ui.onNodeWithText("恢复默认设置").performScrollTo().performClick()
        ui.onNodeWithText("恢复").performClick()
        ui.onNodeWithText("允许通知").assertIsOn()
        ui.onNodeWithText("提示音").assertIsEnabled().assertIsOff()
    }

    @Test fun searchCanBeCleared() {
        ui.onNode(hasSetTextAction()).performTextInput("版本")
        ui.onNodeWithText("允许通知").assertDoesNotExist()
        ui.onNodeWithContentDescription("清空搜索").performClick()
        ui.onNodeWithText("允许通知").assertExists()
    }

    @Test fun galleryHandlesBoundariesAndNavigation() {
        ui.onNodeWithText("组件体验").performScrollTo().performClick()
        repeat(2) { ui.onNodeWithContentDescription("减少").performScrollTo().performClick() }
        ui.onNodeWithContentDescription("减少").assertIsNotEnabled()
        ui.onNodeWithText("背景音").performScrollTo().performClick()
        ui.onNodeWithText("细雨").performClick()
        ui.onNodeWithText("查看配置").performScrollTo().performClick()
        ui.onNodeWithText("1 分钟").assertExists()
        ui.onNodeWithText("细雨 · 60%").assertExists()
        ui.onNodeWithText("设置").performClick()
        ui.onNodeWithText("允许通知").assertExists()
    }
}
