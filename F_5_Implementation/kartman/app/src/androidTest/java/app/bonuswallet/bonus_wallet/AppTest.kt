package app.bonuswallet.bonus_wallet

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

// Debug installs under a separate application ID, isolating these checks from real cards.
/** Exercises Kartman's main flows in an Android Compose test. */
class AppTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /** Creates, edits, and deletes cards, restores a backup, and verifies persisted settings. */
    @Test fun createEditDeleteAndSettings() {
        compose.onNodeWithContentDescription("Add card").performClick()
        compose.onNodeWithText("Store name").performTextInput("Compose test store")
        compose.onNodeWithText("Number / code content").performTextInput("001234567890")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Compose test store").assertExists()
        compose.onNodeWithText("Save card").performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithTag("card-count").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Compose test store").performClick()
        compose.onNodeWithText("Copy number").assertExists()
        compose.onNodeWithContentDescription("Edit card").performClick()
        compose.onNodeWithText("Edit card").performClick()
        compose.onNodeWithText("Compose test store").performTextReplacement("Edited Compose store")
        compose.onNodeWithText("Save card").performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Copy number").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Edit card").performClick()
        compose.onNodeWithText("Delete card").performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Copy number").assertExists()
        compose.onNodeWithContentDescription("Edit card").performClick()
        compose.onNodeWithText("Delete card").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithTag("card-count").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Add card").performClick()
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().uiAutomation
            .grantRuntimePermission(compose.activity.packageName, android.Manifest.permission.CAMERA)
        compose.onNodeWithText("Scan barcode").performClick()
        compose.onNodeWithText("Flashlight").assertExists()
        compose.onNodeWithText("Enter manually").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Settings").performClick()
        val backup = """{"version":1,"cards":[{"id":"new","name":"Legacy card","number":"00012345","category":"Продукты","color":4292473778,"codeType":"code128","note":""}]}"""
        compose.onNodeWithText("Restore from backup").performClick()
        compose.onNodeWithText("JSON").performTextInput(backup)
        compose.onNodeWithText("Validate and continue").performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Restore cards?").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Restore from backup").performClick()
        compose.onNodeWithText("Validate and continue").performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Restore cards?").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Restore").performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Restore cards?").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithText("Cards").performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Legacy card").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Legacy card").performClick()
        compose.onNodeWithContentDescription("Edit card").performClick()
        compose.onNodeWithText("Edit card").performClick()
        compose.onNodeWithText("00012345").assertExists()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Settings").performClick()
        compose.onNode(isToggleable()).assertIsOn().performClick()
        compose.waitUntil(10000) {
            compose.onAllNodes(hasText("English") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("English").performClick()
        compose.onNodeWithText("Русский").performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Тёмная тема").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Тёмная тема").assertExists()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Тёмная тема").assertExists()
        compose.onNode(isToggleable()).assertIsOff()
    }
}
