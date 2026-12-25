package com.lordreset.fnb58

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.ui.components.*
import com.lordreset.fnb58.ui.screens.ComponentsGalleryScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Real taps, drags, keys and screen-reader actions on the glass kit, in a real composition. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi")
class GlassUiTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private fun host(rtl: Boolean = false, still: Boolean = false, content: @Composable () -> Unit) = rule.setContent {
        TestTheme(rtl = rtl, still = still) { GlassHost { Box(Modifier.padding(24.dp)) { content() } } }
    }
    private fun name(s: String) = rule.onNodeWithContentDescription(s)
    private fun press(k: Key) = rule.onRoot().performKeyInput { pressKey(k) }
    private fun back() = rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }.also { rule.waitForIdle() }

    // ---- Controls ----

    @Test fun segmentedTapAndDrag() {
        var at by mutableIntStateOf(0)
        host { GlassSegmented(listOf("Day", "Week", "Month"), at, { at = it }) }
        rule.onNodeWithText("Month").performClick(); rule.waitForIdle()
        assertEquals(2, at)
        rule.onNodeWithText("Month").performTouchInput { down(center); repeat(12) { moveBy(Offset(-width / 6f, 0f)); advanceEventTime(16) }; up() }
        rule.waitForIdle(); assertEquals("dragged back to the first", 0, at)
        rule.onNodeWithText("Day").assertIsSelected()
    }

    @Test fun segmentedMirrorsInRtl() {
        var at by mutableIntStateOf(0)
        host(rtl = true) { GlassSegmented(listOf("Day", "Week", "Month"), at, { at = it }) }
        val day = rule.onNodeWithText("Day").fetchSemanticsNode().boundsInRoot
        val month = rule.onNodeWithText("Month").fetchSemanticsNode().boundsInRoot
        assertTrue(day.left > month.left)
        rule.onNodeWithText("Month").performClick(); rule.waitForIdle(); assertEquals(2, at)
    }

    @Test fun switchTogglesByTapAndSaysSo() {
        var on by mutableStateOf(false)
        host { GlassSwitch(on, { on = it }, "Sync") }
        name("Sync").assertIsOff().performClick(); rule.waitForIdle()
        assertTrue(on); name("Sync").assertIsOn()
    }

    @Test fun sliderTapDragKeysAndSpeech() {
        var v by mutableFloatStateOf(0.5f)
        host { GlassSlider(v, { v = it }, "Volume") }
        name("Volume").performTouchInput { click(Offset(width * 0.25f, centerY)) }; rule.waitForIdle()
        assertEquals(0.25f, v, 0.03f)
        name("Volume").performTouchInput { swipeRight(startX = width * 0.25f, endX = width * 0.8f, durationMillis = 300) }; rule.waitForIdle()
        assertTrue("dragged to $v", v > 0.6f)
        name("Volume").performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }; rule.waitForIdle()
        assertEquals(0.5f, v, 0.001f)
        name("Volume").performSemanticsAction(SemanticsActions.RequestFocus)
        press(Key.DirectionRight); assertEquals(0.55f, v, 0.001f)
        press(Key.MoveEnd); assertEquals(1f, v, 0f)
    }

    @Test fun sliderMirrorsInRtl() {
        var v by mutableFloatStateOf(0.5f)
        host(rtl = true) { GlassSlider(v, { v = it }, "Volume") }
        name("Volume").performTouchInput { click(Offset(width * 0.25f, centerY)) }; rule.waitForIdle()
        assertEquals(0.75f, v, 0.03f)
        name("Volume").performSemanticsAction(SemanticsActions.RequestFocus)
        press(Key.DirectionRight); assertEquals(0.70f, v, 0.03f)
    }

    @Test fun disabledSliderStaysPut() {
        var v by mutableFloatStateOf(0.5f)
        host { GlassSlider(v, { v = it }, "Volume", enabled = false) }
        name("Volume").assertIsNotEnabled().performTouchInput { click(Offset(width * 0.1f, centerY)) }; rule.waitForIdle()
        assertEquals(0.5f, v, 0f)
    }

    @Test fun stepperStopsAtItsEnds() {
        var n by mutableIntStateOf(2)
        host { GlassStepper(n, { n = it }, "Guests", range = 1..3) }
        val up = rule.onAllNodes(hasClickAction()).onLast(); val down = rule.onAllNodes(hasClickAction()).onFirst()
        up.performClick(); up.assertIsNotEnabled(); assertEquals(3, n)
        down.performClick(); down.performClick(); down.assertIsNotEnabled(); assertEquals(1, n)
    }

    // ---- Navigation ----

    private val tabs = listOf(GlassDestination(R.drawable.ic_home, "Home"), GlassDestination(R.drawable.ic_chat, "Chat", badge = 3), GlassDestination(R.drawable.ic_shopping_cart, "Shop"))

    @Test fun tabsAreNamedSelectableAndFold() {
        var at by mutableIntStateOf(0); var small by mutableStateOf(false)
        host { GlassTabBar(tabs, at, { at = it }, minimized = small, onRestore = { small = false }) }
        name("Home").assertIsSelected().assertHasClickAction()
        name("Chat, 3 new").performClick(); rule.waitForIdle(); assertEquals(1, at)
        small = true; rule.waitForIdle()
        name("Chat, show all tabs").performClick(); rule.waitForIdle()
        name("Home").assertExists()
    }

    @Test fun fabMenuOpensActsAndCloses() {
        var open by mutableStateOf(false); var did = ""
        host { GlassFabMenu(open, { open = it }, listOf(GlassAction(R.drawable.ic_edit, "Note") { did = "Note" })) }
        name("Create").performClick(); rule.waitForIdle(); assertTrue(open)
        rule.onNode(hasClickAction() and (hasText("Note") or hasContentDescription("Note"))).performClick(); rule.waitForIdle()
        assertEquals("Note", did); assertEquals(false, open)
    }

    // ---- Overlays ----

    @Test fun menuActsThenCloses() {
        var open by mutableStateOf(false); var did = ""
        host { GlassMenu(open, { open = false }, listOf(GlassMenuItem("Edit", R.drawable.ic_edit) { did = "Edit" }, GlassMenuItem("Locked", enabled = false) { did = "no" })) { GlassButton("More", { open = true }) } }
        rule.onNodeWithText("More").performClick(); rule.waitForIdle()
        rule.onNodeWithText("Locked").performClick(); rule.waitForIdle(); assertEquals("", did)
        rule.onNodeWithText("Edit").performClick(); rule.waitForIdle()
        assertEquals("Edit", did); rule.onNodeWithText("Edit").assertDoesNotExist()
    }

    @Test fun menuClosesOnBackAndOutsideTap() {
        var open by mutableStateOf(true)
        host { GlassMenu(open, { open = false }, listOf(GlassMenuItem("Edit") {})) { GlassButton("More", { open = true }) } }
        rule.waitForIdle(); back(); rule.waitForIdle(); assertEquals(false, open)
        open = true; rule.waitForIdle()
        rule.onRoot().performTouchInput { click(Offset(width - 10f, height - 10f)) }; rule.waitForIdle()
        assertEquals(false, open)
    }

    @Test fun modalHidesThePageFromScreenReaders() {
        var open by mutableStateOf(false)
        host { Column { Text("Behind"); GlassAlert(open, { open = false }, "Delete?", "Gone for good.", "Delete", {}) } }
        rule.onNodeWithText("Behind").assertExists()
        open = true; rule.waitForIdle()
        rule.onNodeWithText("Behind").assertDoesNotExist(); rule.onNodeWithText("Delete?").assertExists()
        rule.onNodeWithText("Cancel").performClick(); rule.waitForIdle()
        assertEquals(false, open); rule.onNodeWithText("Behind").assertExists()
    }

    @Test fun alertConfirmsOnce() {
        var open by mutableStateOf(true); var hits = 0
        host { GlassAlert(open, { open = false }, "Delete?", "Gone for good.", "Delete", { hits++ }) }
        rule.waitForIdle(); rule.onNodeWithText("Delete").performClick(); rule.waitForIdle()
        assertEquals(1, hits); assertEquals(false, open)
    }

    @Test fun sheetClosesByBackScrimAndSwipe() {
        var open by mutableStateOf(true)
        host { GlassSheet(open, { open = false }, "Trip") { Text("Platform 4") } }
        rule.waitForIdle(); back(); rule.waitForIdle(); assertEquals(false, open)
        open = true; rule.waitForIdle(); rule.onNodeWithText("Platform 4").assertIsDisplayed()
        rule.onRoot().performTouchInput { click(Offset(centerX, 20f)) }; rule.waitForIdle(); assertEquals(false, open)
        open = true; rule.waitForIdle()
        rule.onNodeWithText("Trip").performTouchInput { swipe(center, Offset(centerX, centerY + 1200f), 250) }; rule.waitForIdle()
        assertEquals("flung down", false, open)
    }

    @Test fun sheetFollowsTheFinger() {
        host { GlassSheet(true, {}, "Trip") { Text("Platform 4"); Box(Modifier.size(100.dp, 1200.dp)) } }
        rule.waitForIdle()
        val top = { rule.onNodeWithText("Trip").fetchSemanticsNode().boundsInRoot.top }
        val was = top()
        rule.onNodeWithText("Trip").performTouchInput { down(center); repeat(20) { moveBy(Offset(0f, -20f)) } }
        rule.waitForIdle()
        assertEquals("400px of finger is 400px of sheet, less the touch slop", was - 400f, top(), 60f)
        rule.onNodeWithText("Trip").performTouchInput { up() }
    }

    @Test fun bannerSwipesAway() {
        var on by mutableStateOf(true)
        host { GlassBanner(on, { on = false }, "Hello", "There", linger = 0) }
        rule.waitForIdle(); rule.onNodeWithText("Hello").performTouchInput { down(center); repeat(10) { moveBy(Offset(0f, -12f)) }; up() }; rule.waitForIdle()
        assertEquals(false, on)
    }

    @Test fun bannerLeavesByItselfAndUndoRunsOut() {
        var banner by mutableStateOf(true); var late = 0; var undone = 0; var bar by mutableStateOf(true)
        rule.mainClock.autoAdvance = false
        host { GlassBanner(banner, { banner = false }, "Hello", "There", linger = 1000); GlassUndoBar(bar, "Deleted", { undone++; bar = false }, { late++; bar = false }, millis = 2000) }
        rule.mainClock.advanceTimeBy(600); rule.onNodeWithText("Hello").assertExists()
        rule.mainClock.advanceTimeBy(1200); assertEquals(false, banner)
        rule.mainClock.advanceTimeBy(1500); assertEquals(1, late); assertEquals(0, undone)
    }

    @Test fun undoUndoes() {
        var undone = 0; var bar by mutableStateOf(true)
        rule.mainClock.autoAdvance = false
        host { GlassUndoBar(bar, "Deleted", { undone++; bar = false }, { bar = false }) }
        rule.mainClock.advanceTimeBy(500); rule.onNodeWithText("Undo").performClick(); rule.mainClock.advanceTimeBy(500)
        assertEquals(1, undone); assertEquals(false, bar)
    }

    @Test fun tourWalksToItsEnd() {
        var at by mutableIntStateOf(0)
        host { GlassTour(listOf(TourStop(Rect(40f, 40f, 200f, 120f), "One", "First."), TourStop(Rect(40f, 400f, 200f, 480f), "Two", "Second.")), at, { at = it }, { at = -1 }) }
        rule.waitForIdle(); rule.onNodeWithText("One").assertExists()
        rule.onNodeWithText("Next").performClick(); rule.waitForIdle(); rule.onNodeWithText("Two").assertExists()
        rule.onNodeWithText("Got it").performClick(); rule.waitForIdle(); assertEquals(-1, at)
    }

    @Test fun overlaysOpenWithMotionOff() {
        var open by mutableStateOf(false)
        host(still = true) { GlassSheet(open, { open = false }, "Trip") { Text("Platform 4") } }
        open = true; rule.waitForIdle(); rule.onNodeWithText("Platform 4").assertIsDisplayed()
        back(); rule.waitForIdle(); rule.onNodeWithText("Platform 4").assertDoesNotExist()
    }

    // ---- Inputs ----

    @Test fun swipeToConfirmNeedsTheWholeWay() {
        var paid = 0
        host { SwipeToConfirm("Slide to pay", { paid++ }, Modifier.testTag("pay"), doneLabel = "Paid") }
        rule.onNodeWithTag("pay").performTouchInput { swipe(Offset(40f, centerY), Offset(width * 0.5f, centerY), 300) }; rule.waitForIdle()
        assertEquals("halfway springs back", 0, paid)
        rule.onNodeWithTag("pay").performTouchInput { swipe(Offset(40f, centerY), Offset(width - 5f, centerY), 400) }; rule.waitForIdle()
        assertEquals(1, paid)
    }

    @Test fun swipeToConfirmWorksWithoutSwiping() {
        var paid = 0
        host { SwipeToConfirm("Slide to pay", { paid++ }, Modifier.testTag("pay")) }
        rule.onNodeWithTag("pay").performSemanticsAction(SemanticsActions.OnClick); rule.waitForIdle()
        rule.onNodeWithTag("pay").performSemanticsAction(SemanticsActions.OnClick); rule.waitForIdle()
        assertEquals("only once", 1, paid)
    }

    @Test fun dialTurnsByFingerKeyAndSpeech() {
        var v by mutableFloatStateOf(20f)
        host { DialKnob(v, { v = it }, 10f..30f, "Heating") }
        name("Heating").performSemanticsAction(SemanticsActions.SetProgress) { it(25f) }; rule.waitForIdle(); assertEquals(25f, v, 0.01f)
        name("Heating").performTouchInput { swipe(Offset(centerX, 20f), Offset(20f, centerY), 400) }; rule.waitForIdle()
        assertTrue("turned down to $v", v < 18f)
        val was = v
        name("Heating").performSemanticsAction(SemanticsActions.RequestFocus); press(Key.DirectionUp); rule.waitForIdle()
        assertTrue(v > was)
    }

    @Test fun wheelSettlesOnARow() {
        var at by mutableIntStateOf(3)
        host { WheelPicker(List(20) { "Row $it" }, at, { at = it }, "Rows", Modifier.testTag("wheel")) }
        rule.onNodeWithTag("wheel").performTouchInput { swipeUp(startY = height * 0.7f, endY = height * 0.3f, durationMillis = 500) }; rule.waitForIdle()
        assertTrue("moved on to $at", at > 3)
    }

    @Test fun autocompleteFillsIn() {
        var city by mutableStateOf("")
        host { AutocompleteField(city, { city = it }, listOf("Lisbon", "London"), "City") }
        rule.onNode(hasSetTextAction()).performTextInput("lis"); rule.waitForIdle()
        rule.onNode(hasClickAction() and hasText("Lisbon")).performClick(); rule.waitForIdle()
        assertEquals("Lisbon", city); rule.onNode(hasClickAction() and hasText("London")).assertDoesNotExist()
    }

    @Test fun composerSendsOnlyWords() {
        var text by mutableStateOf(""); var sent = 0
        host { GlassComposer(text, { text = it }, { sent++; text = "" }, onAttach = {}) }
        name("Send").assertDoesNotExist()
        rule.onNode(hasSetTextAction()).performTextInput("Hi"); rule.waitForIdle()
        name("Send").performClick(); rule.waitForIdle()
        assertEquals(1, sent); assertEquals("", text)
    }

    // ---- Content ----

    @Test fun boardMovesFromTheMenu() {
        var b by mutableStateOf(mapOf("To do" to listOf(BoardTask("1", "Write")), "Done" to emptyList()))
        host { BoardView(b, { id, to -> b = moveCard(b, id, to) }) }
        name("Move Write").performClick(); rule.waitForIdle()
        rule.onNodeWithText("Move to Done").performClick(); rule.waitForIdle()
        assertEquals(listOf("1"), b.getValue("Done").map { it.id })
    }

    @Test fun chartsHaveATable() {
        host { TrendChart("Visitors", listOf("Jan", "Feb"), listOf(ChartSeries("App", listOf(10f, 20f)))) }
        name("Show as table").performClick(); rule.waitForIdle()
        rule.onNodeWithText("Feb", substring = true).assertExists(); name("Show chart").assertExists()
    }

    @Test fun deckSortsByButtonAndSwipe() {
        var deck by mutableStateOf(listOf("A", "B", "C")); val said = mutableListOf<Pair<String, Boolean>>()
        host { SwipeDeck(deck, { t, keep -> said += t to keep; deck = deck - t }, Modifier.testTag("deck")) { Text("card $it") } }
        name("Keep").performClick(); rule.waitForIdle()
        rule.onNodeWithTag("deck").performTouchInput { swipe(Offset(centerX, 200f), Offset(10f, 200f), 150) }; rule.waitForIdle()
        assertEquals(listOf("A" to true, "B" to false), said)
    }

    @Test fun treeOpensAndSelects() {
        var open by mutableStateOf(emptySet<String>()); var hit = ""
        host { TreeView(listOf(TreeNode("d", "Docs", children = listOf(TreeNode("p", "Plan")))), open, { open = it }, onSelect = { hit = it.id }) }
        rule.onNodeWithText("Plan").assertDoesNotExist()
        rule.onNodeWithText("Docs").performClick(); rule.waitForIdle()
        rule.onNodeWithText("Plan").performClick(); rule.waitForIdle(); assertEquals("p", hit)
    }

    // ---- The demo app, end to end ----

    @Test fun galleryWalk() {
        rule.mainClock.autoAdvance = false
        fun wait() = rule.mainClock.advanceTimeBy(1500)
        rule.setContent { TestTheme { GlassGalleryScreen() } }; wait()
        for (t in listOf("Listen", "Chat, 3 new", "Shop", "Parts", "Home")) { rule.onNode(hasContentDescription(t) and hasClickAction()).performClick(); wait() }
        name("Quick settings").performClick(); wait(); rule.onNodeWithText("Wi-Fi").assertExists()
        rule.onRoot().shoot("open-sheet"); back(); wait()
        name("Search").performClick(); wait(); rule.onRoot().shoot("open-search"); back(); wait()
        name("Notifications").performClick(); wait(); rule.onRoot().shoot("open-banner")
    }

    /** Pictures of what only exists once opened. */
    @Test fun openedOverlays() {
        rule.mainClock.autoAdvance = false
        var which by mutableStateOf("")
        val items = listOf(GlassMenuItem("Edit", R.drawable.ic_edit, "Ctrl+E") {}, GlassMenuItem("Show grid", R.drawable.ic_grid_view, checked = true, dividerAfter = true) {}, GlassMenuItem("Delete", R.drawable.ic_delete, destructive = true) {})
        var dark by mutableStateOf(false)
        rule.setContent {
            TestTheme(dark = dark) { LakeTheme(LakeHour.DAWN) {
                GlassHost(backdrop = { LakeScene(LakeHour.DAWN) }, content = {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        GlassMenu(which == "menu", { }, items) { GlassButton("Open menu", {}) }
                        GlassPopover(which == "popover", { }, "What is this?", content = { Text("A bubble of glass that grows out of whatever you tapped.") }) { GlassButton("Open popover", {}) }
                        GlassMediaCard("Night Swim", "New from Noor Vale")
                        ExpressiveGroup(listOf(GroupRow("Salt Air", "Noor Vale", R.drawable.ic_music_note, value = "3:00"), GroupRow("Paper Boats", "Noor Vale", R.drawable.ic_music_note, value = "3:17")))
                        GlassFabMenu(which == "fab", {}, listOf(GlassAction(R.drawable.ic_image, "Photo") {}, GlassAction(R.drawable.ic_edit, "Note") {}))
                    }
                    GlassAlert(which == "alert", {}, "Delete 3 photos?", "They stay in Bin for 30 days.", "Delete", {}, destructive = true, icon = R.drawable.ic_delete)
                    GlassActionSheet(which == "actions", {}, "This photo", items)
                    GlassUndoBar(which == "undo", "Photo deleted", {}, {})
                    GlassTour(listOf(TourStop(Rect(40f, 40f, 260f, 136f), "Start here", "This button opens the menu.")), if (which == "tour") 0 else -1, {}, {})
                })
            } }
        }
        for (d in listOf(false, true)) for (w in listOf("menu", "popover", "fab", "alert", "actions", "undo", "tour")) {
            rule.runOnIdle { dark = d; which = w }; rule.waitForIdle(); rule.mainClock.advanceTimeBy(1200)
            rule.onRoot().shoot("open-$w-${if (d) "dark" else "light"}")
            rule.runOnIdle { which = "" }; rule.waitForIdle(); rule.mainClock.advanceTimeBy(1200)
        }
    }

    /** The older library screen still opens and scrolls to its foot without a crash. */
    @Test fun classicGalleryScrollsToItsEnd() {
        rule.mainClock.autoAdvance = false
        rule.setContent { TestTheme(still = true) { ComponentsGalleryScreen(onBack = {}) } }
        rule.mainClock.advanceTimeBy(1000); rule.onRoot().shoot("classic-top")
        val list = rule.onAllNodes(hasScrollToIndexAction()).onFirst()
        val rows = list.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.CollectionInfo].rowCount
        for (i in 0 until maxOf(rows, 1)) { list.performScrollToIndex(i); rule.mainClock.advanceTimeBy(100) }
        repeat(60) { rule.onRoot().performTouchInput { swipeUp(durationMillis = 40) }; rule.mainClock.advanceTimeBy(300); if (it % 12 == 3) rule.onRoot().shoot("classic-$it") }
    }

    @Test fun lookSwitchTurnsEveryPartToMaterialAndBack() {
        var glass by mutableStateOf(true); var seen: Boolean? = null
        rule.setContent { TestTheme(still = true) { GlassHost(glassEnabled = glass) { seen = glassOn(); Column { GlassLookPicker(glass, { glass = it }); GlassSegmented(listOf("A", "B"), 0, {}); GlassSwitch(true, {}, "S") } } } }
        rule.runOnIdle { assertEquals(true, seen) }
        rule.onNodeWithText("Material", useUnmergedTree = true).performClick()
        rule.runOnIdle { assertEquals(false, seen); assertEquals(false, glass) }
        rule.onNodeWithContentDescription("S").assertIsOn()
        rule.onNodeWithText("Liquid glass", useUnmergedTree = true).performClick()
        rule.runOnIdle { assertEquals(true, glass) }
    }

    @Test fun materialSegmentsStillSelect() {
        var at by mutableStateOf(0)
        rule.setContent { TestTheme(still = true) { GlassHost(glassEnabled = false) { GlassSegmented(listOf("A", "B", "C"), at, { at = it }) } } }
        rule.onNodeWithText("C").performClick(); rule.runOnIdle { assertEquals(2, at) }
        rule.onNodeWithText("C").assertIsSelected()
    }

    @Test fun wheelSaysWhatItLandedOn() {
        var won = -1
        rule.setContent { TestTheme(still = true) { GlassHost { SpinWheel(listOf("Tea", "Cake", "Hat"), { won = it }, draw = { 1 }) } } }
        rule.onNodeWithText("Spin").performClick()
        rule.runOnIdle { assertEquals(1, won) }
        rule.onNodeWithText("You won Cake").assertIsDisplayed()
    }

    @Test fun scratchingRevealsAndSoDoesTalkBack() {
        var open by mutableStateOf(false)
        rule.setContent { TestTheme(still = true) { GlassHost { ScratchCard(open, { open = true }) { Text("Prize") } } } }
        rule.onNodeWithText("Prize").assertDoesNotExist()
        val card = rule.onNodeWithContentDescription("Scratch card, covered")
        card.performTouchInput { down(center); for (row in 0..6) { val y = height * row / 6f; moveTo(Offset(if (row % 2 == 0) 0f else width.toFloat(), y)); for (k in 1..12) moveTo(Offset(width * (if (row % 2 == 0) k else 12 - k) / 12f, y)) }; up() }
        rule.runOnIdle { assertEquals(true, open) }
        rule.onNodeWithText("Prize").assertIsDisplayed()
        rule.runOnIdle { open = false }
        rule.onNodeWithContentDescription("Scratch card, covered").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        rule.runOnIdle { assertEquals(true, open) }
    }

    @Test fun reactionsTapSlideAndClear() {
        var r by mutableStateOf<Int?>(null)
        rule.setContent { TestTheme(still = true) { GlassHost { Box(Modifier.testTag("bar")) { ReactionBar(r, { r = it }) } } } }
        rule.onNodeWithContentDescription("Party").performClick(); rule.runOnIdle { assertEquals(2, r) }
        rule.onNodeWithContentDescription("Party").performClick(); rule.runOnIdle { assertEquals(null, r) }
        rule.onNodeWithTag("bar").performTouchInput { down(Offset(width * 0.1f, height * 0.7f)); for (k in 1..10) moveTo(Offset(width * (0.1f + 0.08f * k), height * 0.7f)); up() }
        rule.runOnIdle { assertEquals(5, r) }
    }

    @Test fun ratingTapsAndSlides() {
        var v by mutableStateOf(0)
        rule.setContent { TestTheme(still = true) { GlassHost { Box(Modifier.testTag("stars")) { ShapeRating(v, { v = it }) } } } }
        rule.onNodeWithContentDescription("3 stars").performClick(); rule.runOnIdle { assertEquals(3, v) }
        rule.onNodeWithTag("stars").performTouchInput { down(Offset(width * 0.1f, centerY)); for (k in 1..10) moveTo(Offset(width * (0.1f + 0.085f * k), centerY)); up() }
        rule.runOnIdle { assertEquals(5, v) }
    }

    @Test fun glassDropFollowsTheFinger() {
        rule.setContent { TestTheme(still = true) { GlassHost { GlassLoupe(Modifier.size(320.dp, 260.dp)) { CoverArt("x") } } } }
        val drop = rule.onNodeWithContentDescription("Glass drop, drag to move")
        val was = drop.fetchSemanticsNode().positionInRoot
        drop.performTouchInput { down(center); repeat(8) { moveBy(Offset(-10f, 5f)) }; up() }
        val now = drop.fetchSemanticsNode().positionInRoot
        assertTrue("moved ${now - was}", now.x < was.x - 40f && now.y > was.y + 15f)
    }

    /** The lens and the slider thumb while a finger holds them: these only exist mid-gesture, so catch them there. */
    @Test fun heldGlass() {
        rule.mainClock.autoAdvance = false
        rule.setContent { TestTheme { GlassHost { Column(Modifier.padding(20.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(24.dp)) {
            Box(Modifier.testTag("seg")) { GlassSegmented(listOf("Day", "Week", "Month"), 0, {}) }
            GlassSlider(0.5f, {}, "V")
            Box(Modifier.testTag("tabs")) { GlassTabBar(listOf(GlassDestination(R.drawable.ic_home, "Home"), GlassDestination(R.drawable.ic_chat, "Chat", 3), GlassDestination(R.drawable.ic_search, "Find")), 0, {}) }
        } } } }
        rule.mainClock.advanceTimeBy(800)
        listOf("seg" to 0.17f, "tabs" to 0.17f).forEach { (tag, x) ->
            rule.onNodeWithTag(tag).performTouchInput { down(Offset(width * x, centerY)); repeat(6) { moveBy(Offset(width * 0.035f, 0f)) } }
            rule.mainClock.advanceTimeBy(400); rule.onRoot().shoot("held-$tag")
            rule.onNodeWithTag(tag).performTouchInput { up() }; rule.mainClock.advanceTimeBy(800)
        }
        rule.onNodeWithContentDescription("V").performTouchInput { down(center); repeat(6) { moveBy(Offset(width * 0.03f, 0f)) } }
        rule.mainClock.advanceTimeBy(700); rule.onRoot().shoot("held-slider")
    }

    @Test fun pebbleOpensFromItsWholeHeaderAndSaysSo() {
        var open by mutableStateOf(false); var hits = 0
        rule.setContent { TestTheme(still = true) { GlassHost { Pebble("Charge", R.drawable.ic_electric_bolt, expanded = open, onToggle = { open = !open }, actions = listOf(ClusterButton("Start") { hits++ })) { Text("Inside") } } } }
        rule.onNodeWithText("Inside").assertDoesNotExist()
        rule.onNodeWithText("Charge").performClick(); rule.runOnIdle { assertEquals(true, open) }
        rule.onNodeWithText("Inside").assertIsDisplayed()
        rule.onNodeWithText("Start").performClick(); rule.runOnIdle { assertEquals(1, hits); assertEquals("an action must not also toggle", true, open) }
        rule.onNodeWithContentDescription("Collapse").performClick(); rule.runOnIdle { assertEquals(false, open) }
        rule.onNodeWithText("Inside").assertDoesNotExist()
    }

    @Test fun warmCoolStepsBothWaysAndStops() {
        var v by mutableStateOf(0)
        rule.setContent { TestTheme(still = true) { GlassHost { WarmCoolSlider(v, { v = it }, "Seat") } } }
        rule.onNodeWithText("Off").assertExists()
        repeat(5) { rule.onNodeWithContentDescription("Lower Seat").performClick() }
        rule.runOnIdle { assertEquals(-3, v) }; rule.onNodeWithText("High cool").assertExists()
        rule.onNodeWithContentDescription("Lower Seat").assertIsNotEnabled()
        repeat(4) { rule.onNodeWithContentDescription("Raise Seat").performClick() }
        rule.runOnIdle { assertEquals(1, v) }; rule.onNodeWithText("Low heat").assertExists()
    }

    @Test fun searchPillOpensTypesAndCloses() {
        var q by mutableStateOf(""); var open by mutableStateOf(false)
        rule.setContent { TestTheme(still = true) { GlassHost { GlassSearchPill(q, { q = it }, open, { open = it }, Modifier.testTag("pill")) } } }
        rule.onNodeWithContentDescription("Search").performClick(); rule.runOnIdle { assertEquals(true, open) }
        rule.onNodeWithContentDescription("Search").performTextInput("lamp"); rule.runOnIdle { assertEquals("lamp", q) }
        rule.onNodeWithContentDescription("Close search").performClick(); rule.runOnIdle { assertEquals("", q); assertEquals(false, open) }
    }

    @Test fun pullingDownRefreshes() {
        var n = 0
        rule.setContent { TestTheme(still = true) { GlassHost { GlassPullRefresh(false, { n++ }, Modifier.size(320.dp, 500.dp).testTag("page")) { androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxSize()) { items(40) { Text("Row $it") } } } } } }
        rule.onNodeWithTag("page").performTouchInput { swipeDown(startY = 20f, endY = 460f, durationMillis = 400) }
        rule.runOnIdle { assertEquals(1, n) }
    }

    @Test fun rollingDigitsKeepTheirOrderInRtl() {
        rule.setContent { TestTheme(rtl = true) { GlassHost { RollingNumber("64", androidx.compose.ui.text.TextStyle.Default, androidx.compose.ui.graphics.Color.Black) } } }
        val six = rule.onNodeWithText("6", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val four = rule.onNodeWithText("4", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(six.left < four.left)
    }

    @Test fun carHonksAndSaysHowFullItIs() {
        var honks by mutableStateOf(0)
        rule.setContent { TestTheme { GlassHost { RoadTripCar(0.64f, true, honks = honks, onHonk = { honks++ }) } } }
        rule.mainClock.autoAdvance = false
        rule.onNodeWithContentDescription("Your car, 64% and charging").assertHasClickAction().performClick()
        rule.mainClock.advanceTimeBy(400)
        assertEquals(1, honks); rule.onRoot().shoot("held-honk")
    }

    @Test fun lampIsASwitchAndItsColoursAreAChoice() {
        var on by mutableStateOf(false); var tint by mutableStateOf(0)
        rule.setContent { TestTheme(still = true) { GlassHost { Column {
            GlowLamp(on, { on = it }, androidx.compose.ui.graphics.Color.Red, Modifier.size(200.dp), "Lamp")
            BloomSwatches(listOf("Red" to androidx.compose.ui.graphics.Color.Red, "Blue" to androidx.compose.ui.graphics.Color.Blue), tint, { tint = it })
        } } } }
        rule.onNodeWithContentDescription("Lamp").assertIsOff().performClick().assertIsOn()
        rule.onNodeWithContentDescription("Blue").assertIsNotSelected().performClick().assertIsSelected()
        rule.onNodeWithContentDescription("Red").assertIsNotSelected()
    }

    @Test fun priceRangeMovesByFingerAndFollowsItsValue() {
        var r by mutableStateOf(60f..180f)
        rule.setContent { TestTheme(still = true) { GlassHost { HistogramRange(listOf(1, 3, 6, 11, 6, 3), r, { r = it }, 0f..300f, "Price", Modifier.testTag("range")) } } }
        rule.onNodeWithTag("range").performTouchInput { swipe(Offset(width * 0.6f, height - 24f), Offset(width * 0.8f, height - 24f), 300) }
        rule.runOnIdle { assertEquals(60f, r.start, 0.5f); assertTrue("end went to ${r.endInclusive}", r.endInclusive in 215f..265f); r = 30f..90f }
        rule.onNodeWithText("30 to 90").assertExists()
    }

    @Test fun aShortSheetHasNoEmptyGlass() {
        rule.setContent { TestTheme(still = true) { GlassHost { GlassSheet(true, {}, "Trip") { Box(Modifier.size(100.dp, 60.dp).testTag("body")) } } } }
        rule.waitForIdle()
        val left = rule.onRoot().fetchSemanticsNode().boundsInRoot.bottom - rule.onNodeWithTag("body").fetchSemanticsNode().boundsInRoot.bottom
        assertTrue("$left px below the content", left < with(rule.density) { 60.dp.toPx() })
    }

    @Test fun aShortSheetFollowsTheFingerDown() {
        rule.setContent { TestTheme(still = true) { GlassHost { GlassSheet(true, {}, "Trip") { Box(Modifier.size(100.dp, 200.dp)) } } } }
        fun top() = rule.onNodeWithText("Trip").fetchSemanticsNode().boundsInRoot.top
        rule.waitForIdle(); val before = top()
        rule.onNodeWithText("Trip").performTouchInput { down(center); repeat(10) { moveBy(Offset(0f, 12f)) } }
        rule.waitForIdle()
        assertTrue("moved ${top() - before}", top() - before in 80f..121f)
    }

    @Test fun livelyMoments() {
        rule.mainClock.autoAdvance = false
        var flipped by mutableStateOf(false); var picked by mutableStateOf<Int?>(null)
        rule.setContent { TestTheme { GlassHost { Column(Modifier.padding(20.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(20.dp)) {
            FlipCard(flipped, { flipped = !flipped }, Modifier.testTag("flip"), front = { androidx.compose.material3.Text("Front") }, back = { androidx.compose.material3.Text("Back") })
            QuizCard("Most moons?", listOf("Jupiter", "Saturn"), 1, picked, { picked = it })
            SwipeToConfirm("Slide to pay", {}, Modifier.testTag("pay"), doneLabel = "Paid")
        } } } }
        rule.mainClock.advanceTimeBy(900)
        rule.onNodeWithTag("pay").performTouchInput { down(Offset(40f, centerY)); repeat(10) { moveBy(Offset(width * 0.05f, 0f)) } }
        rule.onNodeWithTag("flip").performSemanticsAction(SemanticsActions.OnClick)
        rule.mainClock.advanceTimeBy(130); rule.onRoot().shoot("held-lively-1")
        rule.onNodeWithTag("pay").performTouchInput { repeat(8) { moveBy(Offset(width * 0.05f, 0f)) }; up() }
        rule.onNodeWithText("Saturn").performSemanticsAction(SemanticsActions.OnClick)
        rule.mainClock.advanceTimeBy(260); rule.onRoot().shoot("held-lively-2")
        assertEquals(1, picked); assertEquals(true, flipped)
        rule.onNodeWithContentDescription("Paid").assertExists()
    }

    @Test fun aDragStillCountsAsHeld() {
        val seen = mutableListOf<Boolean>()
        rule.setContent { TestTheme(still = true) { Box(Modifier.size(300.dp, 60.dp).testTag("track").heldProbe { seen += it }) } }
        rule.onNodeWithTag("track").performTouchInput { down(center); repeat(8) { moveBy(Offset(10f, 0f)) } }
        rule.runOnIdle { assertEquals("dragging is holding", true, seen.last()) }
        rule.onNodeWithTag("track").performTouchInput { up() }
        rule.runOnIdle { assertEquals(false, seen.last()) }
    }
}

@androidx.compose.runtime.Composable
private fun Modifier.heldProbe(onHeld: (Boolean) -> Unit): Modifier =
    this.trackInput(0.5f, {}, 0f..1f, 0, "Track", "half", true, false, androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, onHeld = onHeld)
