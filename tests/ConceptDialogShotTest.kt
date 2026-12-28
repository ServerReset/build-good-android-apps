package com.lordreset.fnb58

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.lordreset.fnb58.concepts.ConceptHub
import com.lordreset.fnb58.concepts.concepts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Opens the Ride concept and taps Request, so the notice dialog can be looked at. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h1600dp-xhdpi")
class ConceptDialogShotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun rideRequestDialogRenders() {
        var open by mutableStateOf<String?>(null)
        rule.setContent {
            TestTheme {
                val id = open
                if (id == null) ConceptHub(onOpenGallery = {}) else concepts.first { it.id == id }.screen { open = null }
            }
        }
        rule.waitForIdle()
        open = "ride"
        rule.waitForIdle()
        rule.onNodeWithText("Request Go ride").performClick()
        rule.waitForIdle()
        rule.onRoot().shoot("concept-ride-dialog")
    }
}
