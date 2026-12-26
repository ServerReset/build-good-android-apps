package com.lordreset.fnb58

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.activity.ComponentActivity
import com.lordreset.fnb58.concepts.ConceptHub
import com.lordreset.fnb58.concepts.concepts
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.compose.runtime.Composable

/** Renders the concept hub and every concept screen, so each can be looked at. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h1600dp-xhdpi")
class ConceptShotsTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun everyConceptRenders() {
        var open by mutableStateOf<String?>(null)
        rule.setContent {
            TestTheme {
                val id = open
                if (id == null) ConceptHub(onOpenGallery = {}) else concepts.first { it.id == id }.screen { open = null }
            }
        }
        rule.waitForIdle()
        rule.onRoot().shoot("concept-hub")
        for (c in concepts) {
            open = c.id
            rule.waitForIdle()
            rule.onRoot().shoot("concept-${c.id}")
        }
    }
}
