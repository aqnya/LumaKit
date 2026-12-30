package dev.luma.demo

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class SettingsTest {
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
}
