package com.lordreset.fnb58

import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.data.AppSettings
import com.lordreset.fnb58.data.ThemeMode
import com.lordreset.fnb58.ui.components.*
import com.lordreset.fnb58.ui.theme.Fnb58Theme
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

private val shots: File? = System.getProperty("shots")?.let { File(it).apply { mkdirs() } }

/** Theme, motion, type size and direction the way a device would set them. */
@Composable
internal fun TestTheme(dark: Boolean = false, font: Float = 1f, rtl: Boolean = false, still: Boolean = false, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(d.density, font),
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalReduceMotion provides still,
    ) {
        Fnb58Theme(AppSettings(themeMode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT, palette = com.lordreset.fnb58.ui.components.PaletteSource.STUDIO), content)
    }
}

internal fun SemanticsNodeInteraction.shoot(name: String) {
    val dir = shots ?: return
    File(dir, "$name.png").outputStream().use { captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
}

/** Every catalogue entry, drawn in both themes, then squeezed: 320dp wide, 200% type, right to left. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h1600dp-xhdpi")
class GlassPartsTest(private val index: Int, private val title: String) {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{1}")
        fun parts() = glassParts().mapIndexed { i, p -> arrayOf<Any>(i, p.title) }
    }

    private val file = "%02d-%s".format(index, title.lowercase().replace(Regex("[^a-z0-9]+"), "-"))

    private fun show(name: String, dark: Boolean = false, font: Float = 1f, rtl: Boolean = false, width: Int = 411, glass: Boolean = true) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            TestTheme(dark, font, rtl) {
                // Each part at another hour, so all five sets of colour are looked at.
                val hour = LakeHour.entries[index % 5]
                LakeTheme(hour) { GlassHost(glassEnabled = glass, backdrop = { LakeScene(hour, cabin = false, scroll = { 2000f }) }) {
                    Box(Modifier.width(width.dp).testTag("part").padding(16.dp)) { glassParts()[index].content() }
                } }
            }
        }
        rule.mainClock.advanceTimeBy(2500)
        rule.onNodeWithTag("part").shoot("$name/$file")
    }

    init { shots?.let { d -> listOf("light", "dark", "tight", "flat").forEach { File(d, it).mkdirs() } } }

    @Test fun light() { show("light"); targets() }
    @Test fun dark() = show("dark", dark = true)
    @Test fun tight() { show("tight", font = 2f, rtl = true, width = 320); targets() }
    @Test fun flat() = show("flat", glass = false)

    /** Everything you can tap is at least 48dp both ways, and says what it is. */
    private fun targets() {
        val floor = with(rule.density) { 47.5.dp.toPx() }
        val bad = rule.onAllNodes(hasClickAction() and hasAnyAncestor(hasTestTag("part"))).fetchSemanticsNodes().filter { it.config.getOrNull(SemanticsProperties.Disabled) == null }.flatMap { n ->
            val said = (n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }).joinToString()
            buildList {
                if (said.isBlank() && n.config.getOrNull(SemanticsProperties.EditableText) == null) add("unnamed at ${n.boundsInRoot}")
                val t = n.touchBoundsInRoot
                // A node scrolled right out of view has no bounds to judge.
                if (n.boundsInRoot.isEmpty) return@buildList
                if (t.width < floor || t.height < floor) add("“$said” is ${t.width / rule.density.density} x ${t.height / rule.density.density} dp")
            }
        }
        assertTrue("$title: $bad", bad.isEmpty())
    }
}

/** The five demo apps at the sizes and settings people really use. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [35])
class GlassScreensTest(private val demo: GlassDemo) {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun demos() = GlassDemo.entries.map { arrayOf<Any>(it) }
    }

    private fun show(name: String, dark: Boolean = false, font: Float = 1f, rtl: Boolean = false, glass: Boolean = true) {
        shots?.let { File(it, "screens").mkdirs() }
        rule.mainClock.autoAdvance = false
        rule.setContent { TestTheme(dark, font, rtl) { GlassGalleryScreen(start = demo, glass = glass) } }
        rule.mainClock.advanceTimeBy(2500)
        rule.onRoot().shoot("screens/${demo.name.lowercase()}-$name")
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun phoneLight() = show("phone-light")
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun phoneDark() = show("phone-dark", dark = true)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun phoneFlat() = show("phone-flat", glass = false)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun smallBigType() = show("small-big-type", font = 2f)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun phoneRtl() = show("phone-rtl", rtl = true)
    /** The rest of each page, a screenful at a time. */
    private fun scrolled(name: String, dark: Boolean) {
        show("$name-0", dark)
        repeat(3) { i ->
            rule.onRoot().performTouchInput { swipe(Offset(width * 0.03f, height * 0.72f), Offset(width * 0.03f, height * 0.18f), 700) }
            rule.mainClock.advanceTimeBy(1600)
            rule.onRoot().shoot("screens/${demo.name.lowercase()}-$name-${i + 1}")
        }
    }
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun phoneScrolledLight() = scrolled("scroll-light", false)
    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi") fun phoneScrolledDark() = scrolled("scroll-dark", true)
    @Test @Config(qualifiers = "w800dp-h1280dp-hdpi") fun tablet() = show("tablet")
    @Test @Config(qualifiers = "w1280dp-h800dp-hdpi") fun desktop() = show("desktop", dark = true)
}
