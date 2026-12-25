package com.lordreset.fnb58

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The namespace is not the package of the activity, so a relative name in the manifest points at nothing. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StarterLaunchTest {
    @get:Rule val rule = createEmptyComposeRule()

    @Test fun theLauncherIconOpensTheApp() {
        val app = ApplicationProvider.getApplicationContext<android.content.Context>()
        val launch = app.packageManager.getLaunchIntentForPackage(app.packageName)!!
        assertEquals(MainActivity::class.java.name, launch.component!!.className)
        ActivityScenario.launch<MainActivity>(launch).use { rule.onNodeWithText("Good evening").assertIsDisplayed() }
    }
}
