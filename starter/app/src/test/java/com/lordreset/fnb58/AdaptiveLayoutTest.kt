package com.lordreset.fnb58

import com.lordreset.fnb58.ui.components.AdaptiveState
import com.lordreset.fnb58.ui.components.HingeLayout
import com.lordreset.fnb58.ui.components.LayoutMode
import com.lordreset.fnb58.ui.components.contentMaxWidthForWidth
import com.lordreset.fnb58.ui.components.layoutModeForWidth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import androidx.compose.ui.unit.dp

/**
 * Reflow rules behind every BLOO screen: the three width classes and the
 * single-column cap that grows with the window. Pure Kotlin, no Compose.
 */
class AdaptiveLayoutTest {
    @Test
    fun widthClassesFollowMaterialBreakpoints() {
        assertEquals(LayoutMode.COMPACT, layoutModeForWidth(320f))
        assertEquals(LayoutMode.COMPACT, layoutModeForWidth(599f))
        assertEquals(LayoutMode.MEDIUM, layoutModeForWidth(600f))
        assertEquals(LayoutMode.MEDIUM, layoutModeForWidth(839f))
        assertEquals(LayoutMode.EXPANDED, layoutModeForWidth(840f))
        assertEquals(LayoutMode.EXPANDED, layoutModeForWidth(2560f))
    }

    @Test
    fun contentCapGrowsWithTheWindow() {
        assertEquals(680.dp, contentMaxWidthForWidth(411f))   // phone portrait
        assertEquals(760.dp, contentMaxWidthForWidth(600f))   // small tablet / fold
        assertEquals(900.dp, contentMaxWidthForWidth(840f))   // tablet
        assertEquals(1040.dp, contentMaxWidthForWidth(1200f)) // large tablet
        assertEquals(1180.dp, contentMaxWidthForWidth(1600f)) // desktop class
        assertEquals(1180.dp, contentMaxWidthForWidth(2560f)) // capped, no endless lines
    }

    @Test
    fun derivedLayoutDecisions() {
        val compact = AdaptiveState(LayoutMode.COMPACT, 411f, 914f, HingeLayout())
        assertFalse(compact.isWide)
        assertFalse(compact.railExpanded)
        assertFalse(compact.useTwoPaneLogs)
        assertFalse(compact.useTwoPaneMeter)
        assertEquals(680.dp, compact.contentMaxWidth)

        val medium = AdaptiveState(LayoutMode.MEDIUM, 720f, 1200f, HingeLayout())
        assertTrue(medium.isWide)
        assertFalse(medium.railExpanded)
        assertTrue(medium.useTwoPaneLogs)
        assertFalse(medium.useTwoPaneMeter)

        val expanded = AdaptiveState(LayoutMode.EXPANDED, 1080f, 900f, HingeLayout())
        assertTrue(expanded.railExpanded)
        assertTrue(expanded.useTwoPaneMeter)
    }

    @Test
    fun hingePromotesTwoPaneOnUnfoldedDevices() {
        val opened = AdaptiveState(
            LayoutMode.MEDIUM, 700f, 800f,
            HingeLayout(isVerticalSeparating = true, verticalWidth = 32.dp, label = "Fold · vertical hinge"),
        )
        assertTrue(opened.hinge.isFoldableHalfOpened)
        assertTrue(opened.hinge.twoPane)
        assertTrue(opened.useTwoPaneMeter)
        assertEquals("Fold · vertical hinge", opened.hinge.label)
    }
}
