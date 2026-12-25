package com.lordreset.fnb58.ui.components

import com.lordreset.fnb58.ui.theme.StudioShape

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.lordreset.fnb58.core.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*
import androidx.compose.foundation.lazy.*
import androidx.compose.ui.input.nestedscroll.nestedScroll

/*
 * The glass gallery: five small apps built only from the kit (does it work
 * TOGETHER?) and a catalogue of every kit component (does each one work?).
 */

private val Tabs = listOf(
    GlassDestination(R.drawable.ic_home, "Home"),
    GlassDestination(R.drawable.ic_headphones, "Listen"),
    GlassDestination(R.drawable.ic_chat, "Chat", 3),
    GlassDestination(R.drawable.ic_shopping_cart, "Shop"),
    GlassDestination(R.drawable.ic_grid_view, "Parts"),
)

/** Each tab is the same lake at another hour. */
private val Hours = listOf(LakeHour.DUSK, LakeHour.NIGHT, LakeHour.DAWN, LakeHour.NOON, LakeHour.BLUE)

/** Screens of the gallery, in tab order. */
enum class GlassDemo { HOME, LISTEN, CHAT, SHOP, PARTS }

@Composable
fun GlassGalleryScreen(modifier: Modifier = Modifier, start: GlassDemo = GlassDemo.HOME, glass: Boolean = true, onGlassChange: (Boolean) -> Unit = {}, onOpenClassic: (() -> Unit)? = null) = GlassGalleryScreenBackend(modifier = modifier, start = start, glass = glass, onGlassChange = onGlassChange, onOpenClassic = onOpenClassic)

@Stable
internal class DemoState {
    var sheet by mutableStateOf(false)
    var banner by mutableStateOf(false)
    var attach by mutableStateOf(false)
    var call by mutableStateOf(false)
    var undo by mutableStateOf(false)
    var search by mutableStateOf(false)
    var query by mutableStateOf("")
    var wifi by mutableStateOf(true)
    var focus by mutableStateOf(false)
    var torch by mutableStateOf(false)
    var bluetooth by mutableStateOf(true)
    var bright by mutableFloatStateOf(0.7f)
    var volume by mutableFloatStateOf(0.4f)
    val track = NowPlaying("Glass Harbour", "Noor Vale", 214_000)
    var playing by mutableStateOf(true)
    var position by mutableFloatStateOf(0.38f)
    var draft by mutableStateOf("")
    var quantity by mutableIntStateOf(1)
    var activity by mutableStateOf(false)
    var mood by mutableFloatStateOf(0.86f)
    var reaction by mutableStateOf<Int?>(0)
    var scratched by mutableStateOf(false)
    var locked by mutableStateOf(true)
    var charging by mutableStateOf(true)
    var limit by mutableFloatStateOf(80f)
    var warmth by mutableFloatStateOf(21f)
    var preset by mutableIntStateOf(0)
    var seat by mutableIntStateOf(2)
    var open by mutableStateOf(setOf("hero"))
    var refreshing by mutableStateOf(false)
    var honks by mutableIntStateOf(0)
    var flashes by mutableIntStateOf(0)
    var lamp by mutableStateOf(true)
    var tint by mutableIntStateOf(0)
    fun lock() { locked = !locked; flashes++ }
    fun flip(id: String) { open = if (id in open) open - id else open + id }
    var stars by mutableIntStateOf(4)
    val sent = mutableStateListOf(
        false to "Are we still on for the lake on Saturday?", false to "Forecast looks great", true to "Yes! Bringing the big thermos",
        true to "And the good biscuits", false to "You are the best kind of friend",
    )
    fun send() { if (draft.isNotBlank()) { sent += true to draft.trim(); draft = "" } }
}

@Composable
internal fun rememberDemoState(): DemoState = remember { DemoState() }

@Composable
private fun DemoOverlays(d: DemoState) = DemoOverlaysBackend(d = d)

@Composable
private fun ControlCentre(d: DemoState) = ControlCentreBackend(d = d)

@Composable
private fun DemoColumn(pad: PaddingValues, gap: androidx.compose.ui.unit.Dp = Space.Roomy, content: LazyListScope.() -> Unit) = DemoColumnBackend(pad = pad, gap = gap, content = content)

@Composable
private fun HomeDemo(d: DemoState, pad: PaddingValues) = HomeDemoBackend(d = d, pad = pad)

/** The opening: a line worth reading, the car on its road, and what is in the battery. */
@Composable
private fun RoadTrip(d: DemoState) = RoadTripBackend(d = d)

@Composable
private fun DemoCar(d: DemoState, modifier: Modifier = Modifier) = DemoCarBackend(d = d, modifier = modifier)

@Composable
private fun DemoHero(d: DemoState) = DemoHeroBackend(d = d)

@Composable
private fun DemoLock(d: DemoState) = DemoLockBackend(d = d)

@Composable
private fun DemoCharge(d: DemoState) = DemoChargeBackend(d = d)

@Composable
private fun DemoClimate(d: DemoState) = DemoClimateBackend(d = d)

@Composable
private fun ListenDemo(d: DemoState, pad: PaddingValues) = ListenDemoBackend(d = d, pad = pad)

@Composable
private fun ChatDemo(d: DemoState, pad: PaddingValues) = ChatDemoBackend(d = d, pad = pad)

@Composable
private fun ShopDemo(d: DemoState, pad: PaddingValues) = ShopDemoBackend(d = d, pad = pad)


/** One catalogue entry. [title] names it for tests and screenshots; the gallery does not show it. */
class GlassPart(val title: String, val content: @Composable () -> Unit)

/** The parts, one after another and nothing else: they should explain themselves. */
@Composable
private fun PartsDemo(pad: PaddingValues, glass: Boolean, onGlass: (Boolean) -> Unit) = PartsDemoBackend(pad = pad, glass = glass, onGlass = onGlass)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Flow(content: @Composable () -> Unit) = FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.Medium), verticalArrangement = Arrangement.spacedBy(Space.Medium)) { content() }

/** Every kit component, live, with state that works. The screenshot tests walk this same list. */
fun glassParts() : List<GlassPart> = glassPartsBackend()

@Composable
private fun HeroPebbleDemo() = HeroPebbleDemoBackend()


@Composable
private fun GlowLampDemo() = GlowLampDemoBackend()


@Composable
private fun PebbleRowDemo() = PebbleRowDemoBackend()


@Composable
private fun PebbleOpenDemo() = PebbleOpenDemoBackend()


@Composable
private fun PebbleClimateDemo() = PebbleClimateDemoBackend()


@Composable
private fun SearchPillDemo() = SearchPillDemoBackend()


@Composable
private fun GlassDropDemo() = GlassDropDemoBackend()


@Composable
private fun BigActionDemo() = BigActionDemoBackend()


@Composable
private fun SplitActionDemo() = SplitActionDemoBackend()


@Composable
private fun ShapeTogglesDemo() = ShapeTogglesDemoBackend()


@Composable
private fun ReactionsDemo() = ReactionsDemoBackend()


@Composable
private fun ShapeRatingDemo() = ShapeRatingDemoBackend()


@Composable
private fun MoodPickerDemo() = MoodPickerDemoBackend()


@Composable
private fun PrizeWheelDemo() = PrizeWheelDemoBackend()


@Composable
private fun ScratchCardDemo() = ScratchCardDemoBackend()


@Composable
private fun LevelAndWavyBarDemo() = LevelAndWavyBarDemoBackend()


@Composable
private fun ShapeCarouselDemo() = ShapeCarouselDemoBackend()


@Composable
private fun ButtonsDemo() = ButtonsDemoBackend()


@Composable
private fun IconButtonsAndClusterDemo() = IconButtonsAndClusterDemoBackend()


@Composable
private fun SegmentedControlDemo() = SegmentedControlDemoBackend()


@Composable
private fun ChipsDemo() = ChipsDemoBackend()


@Composable
private fun SwitchAndStepperDemo() = SwitchAndStepperDemoBackend()


@Composable
private fun SlidersDemo() = SlidersDemoBackend()


@Composable
private fun ControlTilesAndLevelsDemo() = ControlTilesAndLevelsDemoBackend()


@Composable
private fun MenuAndPopoverDemo() = MenuAndPopoverDemoBackend()


@Composable
private fun SheetActionSheetAlertDemo() = SheetActionSheetAlertDemoBackend()


@Composable
private fun BannerAndUndoDemo() = BannerAndUndoDemoBackend()


@Composable
private fun LiveActivityDemo() = LiveActivityDemoBackend()


@Composable
private fun TourDemo() = TourDemoBackend()


@Composable
private fun TabBarDemo() = TabBarDemoBackend()


@Composable
private fun SearchFieldAndAccessoryBarDemo() = SearchFieldAndAccessoryBarDemoBackend()


@Composable
private fun PageDotsDemo() = PageDotsDemoBackend()


@Composable
private fun FabMenuDemo() = FabMenuDemoBackend()


@Composable
private fun CallBarDemo() = CallBarDemoBackend()


@Composable
private fun SideRailDemo() = SideRailDemoBackend()


@Composable
private fun HeroDemo() = HeroDemoBackend()


@Composable
private fun ConnectedGroupDemo() = ConnectedGroupDemoBackend()


@Composable
private fun StatsGoalAndAvatarsDemo() = StatsGoalAndAvatarsDemoBackend()


@Composable
private fun AchievementsAndPodiumDemo() = AchievementsAndPodiumDemoBackend()


@Composable
private fun QuizAndFlipCardDemo() = QuizAndFlipCardDemoBackend()


@Composable
private fun EmptyStateDemo() = EmptyStateDemoBackend()


@Composable
private fun FieldsDemo() = FieldsDemoBackend()


@Composable
private fun WheelPickersDemo() = WheelPickersDemoBackend()


@Composable
private fun DialDemo() = DialDemoBackend()


@Composable
private fun ColourWheelDemo() = ColourWheelDemoBackend()


@Composable
private fun XyPadDemo() = XyPadDemoBackend()


@Composable
private fun SwipeToConfirmDemo() = SwipeToConfirmDemoBackend()


@Composable
private fun RangeWithHistogramDemo() = RangeWithHistogramDemoBackend()


@Composable
private fun DropZoneDemo() = DropZoneDemoBackend()


@Composable
private fun SaveBarDemo() = SaveBarDemoBackend()


@Composable
private fun TrendChartDemo() = TrendChartDemoBackend()


@Composable
private fun StackedAreaChartDemo() = StackedAreaChartDemoBackend()


@Composable
private fun GroupedBarChartDemo() = GroupedBarChartDemoBackend()


@Composable
private fun RadarChartDemo() = RadarChartDemoBackend()


@Composable
private fun FunnelChartDemo() = FunnelChartDemoBackend()


@Composable
private fun TreemapDemo() = TreemapDemoBackend()


@Composable
private fun ScatterAndBubbleChartDemo() = ScatterAndBubbleChartDemoBackend()


@Composable
private fun CandlestickChartDemo() = CandlestickChartDemoBackend()


@Composable
private fun GanttChartDemo() = GanttChartDemoBackend()


@Composable
private fun BulletChartDemo() = BulletChartDemoBackend()


@Composable
private fun TreeDemo() = TreeDemoBackend()


@Composable
private fun AlphabetListDemo() = AlphabetListDemoBackend()


@Composable
private fun ListTailsAndJumpDemo() = ListTailsAndJumpDemoBackend()


@Composable
private fun MasonryDemo() = MasonryDemoBackend()


@Composable
private fun SwipeDeckDemo() = SwipeDeckDemoBackend()


@Composable
private fun DayScheduleDemo() = DayScheduleDemoBackend()


@Composable
private fun BoardDemo() = BoardDemoBackend()


@Composable
private fun PaywallDemo() = PaywallDemoBackend()


@Composable
private fun ConsentDemo() = ConsentDemoBackend()


@Composable
private fun StatusBoardDemo() = StatusBoardDemoBackend()


@Composable
private fun WhatSNewDemo() = WhatSNewDemoBackend()


@Composable
private fun PassAndQrCodeDemo() = PassAndQrCodeDemoBackend()

// Backends: the bodies behind the one-line presets above.

@Composable
fun GlassGalleryScreenBackend(modifier: Modifier, start: GlassDemo, glass: Boolean, onGlassChange: (Boolean) -> Unit, onOpenClassic: (() -> Unit)?) {
    var tab by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(start.ordinal) }
    val scroll = rememberGlassScrollState()
    val demo = rememberDemoState()
    val hour = Hours[tab]
    LakeTheme(hour) { BoxWithConstraints(modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp
        val expanded = maxWidth >= 1100.dp
        GlassHost(
            glassEnabled = glass,
            backdrop = { LakeScene(hour, cabin = tab != 0, scroll = { scroll.depth }) },
            chrome = {
                if (!wide || tab in listOf(0, 2, 3)) GlassEdgeFade(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + GlassChrome.bottomFade(tab, wide))
                GlassTopBar(
                    listOf("Good evening", "Listen", "Maya Lindqvist", "Shop", "Parts")[tab],
                    scrim = !scroll.atTop,
                    subtitle = if (tab == 2) "Active now" else null,
                    // The look switch is on every screen: flip it and watch the same app change material.
                    actions = listOf(GlassAction(if (glass) R.drawable.ic_liquid_glass else R.drawable.ic_auto_awesome, if (glass) "Turn glass off" else "Turn glass on") { onGlassChange(!glass) }) + when (tab) {
                        0 -> listOf(GlassAction(R.drawable.ic_notifications, "Notifications", badge = 2) { demo.banner = true }, GlassAction(R.drawable.ic_tune, "Quick settings") { demo.sheet = true })
                        2 -> listOf(GlassAction(R.drawable.ic_call, "Call") { demo.call = true })
                        4 -> listOfNotNull(
                            onOpenClassic?.let { GlassAction(R.drawable.ic_view_agenda, "Component library", onClick = it) },
                        )
                        else -> emptyList()
                    },
                )
                if (wide) {
                    GlassSideRail(Tabs, tab, { tab = it; scroll.reset() }, Modifier.align(Alignment.CenterStart).padding(start = Space.Roomy), expanded)
                }
                Column(
                    Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)).padding(horizontal = Space.Roomy, vertical = Space.Medium)
                        .padding(start = if (wide) (if (expanded) 236.dp else 92.dp) else Space.None).widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(Space.Compact),
                ) {
                    when (tab) {
                        0 -> GlassMiniPlayer(demo.track, demo.position, demo.playing, { demo.playing = !demo.playing }, { demo.position = 0f }, { tab = 1; scroll.reset() })
                        2 -> GlassComposer(demo.draft, { demo.draft = it }, { demo.send() }, onAttach = { demo.attach = true })
                        3 -> GlassBuyBar("$" + 129 * demo.quantity, demo.quantity, { demo.quantity = it }, { demo.undo = true }, buyLabel = "Add")
                    }
                    if (!wide) {
                        GlassTabBar(
                            Tabs, tab, { tab = it; scroll.reset() }, minimized = scroll.minimized, onRestore = { scroll.restore() },
                            accessory = GlassAction(R.drawable.ic_search, "Search") { demo.search = true },
                        )
                    }
                }
            },
        ) {
            val inset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val foot = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val pad = PaddingValues(
                start = if (wide) (if (expanded) 256.dp else 112.dp) else Space.Roomy, end = Space.Roomy, top = inset + 84.dp,
                bottom = foot + GlassChrome.bottomReserve(tab, wide),
            )
            Box(Modifier.fillMaxSize().nestedScroll(scroll.connection)) {
                AnimatedContent(tab, transitionSpec = { (fadeIn(tween(Timing.FAST, Timing.DELAY_SHORT)) + scaleIn(tween(Timing.STANDARD, Timing.DELAY_SHORT), 0.97f)) togetherWith fadeOut(tween(Timing.TAP)) }, label = "demo") { t ->
                    when (GlassDemo.entries[t]) {
                        GlassDemo.HOME -> HomeDemo(demo, pad)
                        GlassDemo.LISTEN -> ListenDemo(demo, pad)
                        GlassDemo.CHAT -> ChatDemo(demo, pad)
                        GlassDemo.SHOP -> ShopDemo(demo, pad)
                        GlassDemo.PARTS -> PartsDemo(pad, glass, onGlassChange)
                    }
                }
            }
            DemoOverlays(demo)
        }
    }    }
}

@Composable
private fun DemoOverlaysBackend(d: DemoState) {
    GlassSheet(d.sheet, { d.sheet = false }, "Quick settings") { ControlCentre(d) }
    GlassBanner(d.banner, { d.banner = false }, "Parcel at the door", "Left with your neighbour at 14:20", R.drawable.ic_local_shipping, "View")
    GlassActionSheet(
        d.attach, { d.attach = false }, "Add to message",
        listOf(GlassMenuItem("Photo", R.drawable.ic_image) {}, GlassMenuItem("Location", R.drawable.ic_location_on) {}, GlassMenuItem("Clear draft", R.drawable.ic_delete, destructive = true, enabled = d.draft.isNotEmpty()) { d.draft = "" }),
    )
    GlassAlert(d.call, { d.call = false }, "Call Maya?", "Maya is active now on two devices.", "Call", {}, icon = R.drawable.ic_call)
    GlassUndoBar(d.undo, "Added to cart", { d.undo = false }, { d.undo = false }, bottomInset = 200.dp)
    GlassPresence(d.search, modal = true) { p ->
        androidx.activity.compose.BackHandler { d.search = false }
        GlassScrim(p) { d.search = false }
        Column(Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars).padding(Space.Roomy).widthIn(max = 560.dp).graphicsLayer { alpha = p.value.coerceIn(0f, 1f); translationY = (1f - p.value) * -Space.Gap.toPx() }.semantics { paneTitle = "Search" }, verticalArrangement = Arrangement.spacedBy(Space.Compact)) {
            GlassSearchField(d.query, { d.query = it }, placeholder = "Search everything", trailing = GlassAction(R.drawable.ic_mic, "Voice search") {})
            val hits = rankSuggestions(d.query.ifEmpty { "a" }, listOf("Aurora lamp", "Alpine playlist", "Maya Lindqvist", "Harbour tickets", "Glass Harbour"))
            GlassPanel(style = GlassRole.PANEL_THICK, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Space.Small).fillMaxWidth()) {
                    if (hits.isEmpty()) Text("No matches for “${d.query}”", Modifier.padding(Space.Roomy), style = MaterialTheme.typography.bodyLarge)
                    hits.forEachIndexed { i, it -> Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(GlassPill).clickable(role = Role.Button) { d.search = false }.padding(horizontal = Space.Trim), verticalAlignment = Alignment.CenterVertically) { ShapeBadge(R.drawable.ic_history, tone = ShapeTone.entries[i % 3], size = 38.dp); Text(it, Modifier.padding(start = Space.Trim), style = MaterialTheme.typography.bodyLarge) } }
                }
            }
        }
    }
}

@Composable
private fun ControlCentreBackend(d: DemoState) {
    Row(horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.Medium)) {
            GlassControlTile(R.drawable.ic_wifi, "Wi-Fi", d.wifi, { d.wifi = it }, Modifier.fillMaxWidth(), if (d.wifi) "Lakehouse" else "Off")
            GlassControlTile(R.drawable.ic_bluetooth, "Bluetooth", d.bluetooth, { d.bluetooth = it }, Modifier.fillMaxWidth())
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
            GlassLevel(d.bright, { d.bright = it }, R.drawable.ic_light_mode, "Brightness", Modifier.weight(1f))
            GlassLevel(d.volume, { d.volume = it }, R.drawable.ic_volume_up, "Volume", Modifier.weight(1f))
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
        GlassControlTile(R.drawable.ic_do_not_disturb_on, "Focus", d.focus, { d.focus = it }, Modifier.weight(1f))
        GlassControlTile(R.drawable.ic_flashlight_on, "Torch", d.torch, { d.torch = it }, Modifier.weight(1f))
    }
}

@Composable
private fun DemoColumnBackend(pad: PaddingValues, gap: androidx.compose.ui.unit.Dp, content: LazyListScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(Modifier.fillMaxHeight().widthIn(max = 1040.dp).fillMaxWidth(), contentPadding = pad, verticalArrangement = Arrangement.spacedBy(gap), content = content)
    }
}

@Composable
private fun HomeDemoBackend(d: DemoState, pad: PaddingValues) {
    LaunchedEffect(d.refreshing) { if (d.refreshing) { kotlinx.coroutines.delay(Timing.REFRESH); d.refreshing = false } }
    GlassPullRefresh(d.refreshing, { d.refreshing = true }, Modifier.fillMaxSize(), pad.calculateTopPadding()) {
        DemoColumn(pad, Space.Medium) {
            item { RoadTrip(d) }
            item { DemoLock(d) }
            item { DemoCharge(d) }
            item { DemoClimate(d) }
            item {
                Row(Modifier.padding(top = Space.Snug), horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
                    ShapeStat("8,432", "Steps", Modifier.weight(1f), R.drawable.ic_directions_walk, "Further than the ducks")
                    ShapeStat("7h 20", "Sleep", Modifier.weight(1f), R.drawable.ic_bedtime, "18 min less", good = false, tone = ShapeTone.TERTIARY)
                }
            }
            item { MoodPicker(d.mood, { d.mood = it }) }
            item { WeatherNow("Lakehouse", 19, "Clear until late", R.drawable.ic_sunny, listOf(Triple("18:00", R.drawable.ic_sunny, 19), Triple("19:00", R.drawable.ic_partly_cloudy_day, 18), Triple("20:00", R.drawable.ic_partly_cloudy_day, 16), Triple("21:00", R.drawable.ic_bedtime, 14), Triple("22:00", R.drawable.ic_bedtime, 13), Triple("23:00", R.drawable.ic_rainy, 12))) }
        }
    }
}

@Composable
private fun ShopDemoBackend(d: DemoState, pad: PaddingValues) {
    var chips by remember { mutableStateOf(setOf("In stock")) }
    var price by remember { mutableStateOf(40f..160f) }
    DemoColumn(pad) {
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                GlowLamp(d.lamp, { d.lamp = it }, Art.LampTints[d.tint].second, Modifier.size(300.dp), "Aurora lamp")
                GlassPanel(style = GlassRole.SHEET, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = Space.Small, vertical = Space.Roomy), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Aurora lamp", Modifier.semantics { heading() }, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
                        Text(if (d.lamp) "Moths included" else "Tap to wake it up", style = MaterialTheme.typography.titleMedium)
                        BloomSwatches(Art.LampTints, d.tint, { d.tint = it; d.lamp = true }, Modifier.padding(top = Space.Small))
                    }
                }
            }
        }
        item { ExpressiveHero("This week only", "20% off lighting", supporting = "Ends Sunday at midnight", tone = ShapeTone.VIVID) }
        item { ScratchCard(d.scratched, { d.scratched = true }, hint = "Scratch for a treat") { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("Free delivery", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold); Text("Code TIDE", style = MaterialTheme.typography.titleMedium) } } }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                listOf("In stock", "Under $100", "Handmade", "Dimmable").forEach { l -> GlassChip(l, l in chips, { chips = if (it) chips + l else chips - l }) }
            }
        }
        item { Surface(shape = RoundedCornerShape(StudioShape.Huge), color = MaterialTheme.colorScheme.surfaceContainerLow) { HistogramRange(listOf(2, 5, 9, 14, 18, 15, 11, 7, 4, 2, 1, 1), price, { price = it }, 0f..240f, "Price", Modifier.padding(Space.Wide)) { "$" + it.roundToInt() } } }
        item { ShapeRating(d.stars, { d.stars = it }, Modifier.fillMaxWidth(), label = "Rate the lamp") }
        item { PassCard("Harbour Lights", "Sat 14 June, 19:30", "https://example.com/t/8F2K-19", listOf("Seat" to "F 12", "Gate" to "B", "Guest" to "Maya L")) }
    }
}

@Composable
private fun PartsDemoBackend(pad: PaddingValues, glass: Boolean, onGlass: (Boolean) -> Unit) {
    val parts = remember { glassParts() }
    DemoColumn(pad, Space.Deep) {
        item(key = "look") { GlassLookPicker(glass, onGlass) }
        items(parts, key = { it.title }) { it.content() }
    }
}

@Composable
private fun HeroPebbleDemoBackend() {
 DemoHero(rememberDemoState()) 
}

@Composable
private fun GlowLampDemoBackend() {
 val d = rememberDemoState(); Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) { GlowLamp(d.lamp, { d.lamp = it }, Art.LampTints[d.tint].second, Modifier.size(260.dp)); BloomSwatches(Art.LampTints, d.tint, { d.tint = it }) } 
}

@Composable
private fun PebbleRowDemoBackend() {
 DemoLock(rememberDemoState()) 
}

@Composable
private fun PebbleOpenDemoBackend() {
 DemoCharge(rememberDemoState().also { LaunchedEffect(Unit) { it.open += "charge" } }) 
}

@Composable
private fun PebbleClimateDemoBackend() {
 DemoClimate(rememberDemoState().also { LaunchedEffect(Unit) { it.open += "climate" } }) 
}

@Composable
private fun SearchPillDemoBackend() {
 var q by remember { mutableStateOf("") }; var o by remember { mutableStateOf(false) }; GlassSearchPill(q, { q = it }, o, { o = it }) 
}

@Composable
private fun GlassDropDemoBackend() {
 GlassLoupe(Modifier.fillMaxWidth().height(260.dp)) { LakeScene(LakeHour.DUSK, dark = true); Text("Drag the drop. Everything under it bends.", Modifier.align(Alignment.Center).padding(Space.Deep), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center) } 
}

@Composable
private fun BigActionDemoBackend() {
 BigAction("Let's go", {}, icon = R.drawable.ic_rocket_launch, celebrate = true) 
}

@Composable
private fun SplitActionDemoBackend() {
 SplitAction("Send now", {}, listOf(GlassMenuItem("Send later", R.drawable.ic_schedule) {}, GlassMenuItem("Save draft", R.drawable.ic_edit) {}), icon = R.drawable.ic_rocket_launch) 
}

@Composable
private fun ShapeTogglesDemoBackend() {
 val on = remember { mutableStateListOf(true, false, true, false) }; Flow { listOf(Triple(R.drawable.ic_favorite, "Favourite", MaterialShapes.Heart), Triple(R.drawable.ic_notifications, "Alerts", MaterialShapes.Cookie9Sided), Triple(R.drawable.ic_lightbulb, "Lamp", MaterialShapes.VerySunny), Triple(R.drawable.ic_dark_mode, "Night", MaterialShapes.Clover4Leaf)).forEachIndexed { i, (icon, l, s) -> ShapeToggle(icon, l, on[i], { on[i] = it }, shape = s) } } 
}

@Composable
private fun ReactionsDemoBackend() {
 var r by remember { mutableStateOf<Int?>(2) }; ReactionBar(r, { r = it }) 
}

@Composable
private fun ShapeRatingDemoBackend() {
 var v by remember { mutableIntStateOf(4) }; ShapeRating(v, { v = it }, Modifier.fillMaxWidth()) 
}

@Composable
private fun MoodPickerDemoBackend() {
 var m by remember { mutableFloatStateOf(0.9f) }; MoodPicker(m, { m = it }) 
}

@Composable
private fun PrizeWheelDemoBackend() {
 SpinWheel(listOf("Sticker", "10% off", "Coffee", "Try again", "Tote bag", "Free ship"), {}) 
}

@Composable
private fun ScratchCardDemoBackend() {
 var r by remember { mutableStateOf(false) }; ScratchCard(r, { r = true }) { Text("You found it!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold) } 
}

@Composable
private fun LevelAndWavyBarDemoBackend() {
 Column(verticalArrangement = Arrangement.spacedBy(Space.Roomy)) { LevelCard(7, 1840, 2400); WavyBar(0.35f, label = "Upload") } 
}

@Composable
private fun ShapeCarouselDemoBackend() {
 ShapeCarousel(listOf("Tidewater", "Low Sun", "Driftwood", "Foxglove", "Marram"), { it }, {}) { CoverArt(it) } 
}

@Composable
private fun ButtonsDemoBackend() {
        Flow { GlassButton("Continue", {}, tone = GlassTone.PROMINENT); GlassButton("Share", {}, icon = R.drawable.ic_share); GlassButton("Delete", {}, icon = R.drawable.ic_delete, tone = GlassTone.DANGER); GlassButton("Unavailable", {}, enabled = false) }
    
}

@Composable
private fun IconButtonsAndClusterDemoBackend() {
        Flow { GlassIconButton(R.drawable.ic_search, "Search", {}); GlassIconButton(R.drawable.ic_notifications, "Alerts", {}, badge = 128); GlassButtonCluster(listOf(GlassAction(R.drawable.ic_undo, "Undo") {}, GlassAction(R.drawable.ic_redo, "Redo", false) {}, GlassAction(R.drawable.ic_share, "Share") {})) }
    
}

@Composable
private fun SegmentedControlDemoBackend() {
 var i by remember { mutableIntStateOf(1) }; GlassSegmented(listOf("Day", "Week", "Month"), i, { i = it }) 
}

@Composable
private fun ChipsDemoBackend() {
 var on by remember { mutableStateOf(true) }; Flow { GlassChip("Nearby", on, { on = it }); GlassChip("Open now", !on, { on = !it }, icon = R.drawable.ic_schedule) } 
}

@Composable
private fun SwitchAndStepperDemoBackend() {
 var on by remember { mutableStateOf(true) }; var n by remember { mutableIntStateOf(2) }; Flow { GlassSwitch(on, { on = it }, "Sync"); GlassSwitch(!on, { on = !it }, "Backup"); GlassStepper(n, { n = it }, "Guests", range = 1..8) } 
}

@Composable
private fun SlidersDemoBackend() {
 var v by remember { mutableFloatStateOf(0.4f) }; var s by remember { mutableFloatStateOf(2f) }; Column { GlassSlider(v, { v = it }, "Volume"); GlassSlider(s, { s = it }, "Rating", range = 0f..5f, steps = 4, valueText = "${s.roundToInt()} of 5") } 
}

@Composable
private fun ControlTilesAndLevelsDemoBackend() {
 Column(verticalArrangement = Arrangement.spacedBy(Space.Medium)) { ControlCentre(rememberDemoState()) } 
}

@Composable
private fun MenuAndPopoverDemoBackend() {
        var menu by remember { mutableStateOf(false) }; var pop by remember { mutableStateOf(false) }; var grid by remember { mutableStateOf(true) }
        Flow {
            GlassMenu(menu, { menu = false }, listOf(GlassMenuItem("Edit", R.drawable.ic_edit, "Ctrl+E") {}, GlassMenuItem("Show grid", R.drawable.ic_grid_view, checked = grid, dividerAfter = true) { grid = !grid }, GlassMenuItem("Delete", R.drawable.ic_delete, destructive = true) {})) { GlassButton("Open menu", { menu = true }, icon = R.drawable.ic_more_vert) }
            GlassPopover(pop, { pop = false }, "What is this?", content = { Text("A bubble of glass that grows out of whatever you tapped.", style = MaterialTheme.typography.bodyLarge) }) { GlassButton("Open popover", { pop = true }, icon = R.drawable.ic_info) }
        }
    
}

@Composable
private fun SheetActionSheetAlertDemoBackend() {
        var a by remember { mutableIntStateOf(0) }
        Flow { GlassButton("Sheet", { a = 1 }); GlassButton("Actions", { a = 2 }); GlassButton("Alert", { a = 3 }) }
        GlassSheet(a == 1, { a = 0 }, "Trip details") { ExpressiveGroup(listOf(GroupRow("Departs", "Platform 4", R.drawable.ic_schedule, value = "10:42"), GroupRow("Arrives", "Harbour", R.drawable.ic_location_on, value = "12:15"))) }
        GlassActionSheet(a == 2, { a = 0 }, "This photo", listOf(GlassMenuItem("Share", R.drawable.ic_share) {}, GlassMenuItem("Delete", R.drawable.ic_delete, destructive = true) {}))
        GlassAlert(a == 3, { a = 0 }, "Delete 3 photos?", "They stay in Bin for 30 days.", "Delete", {}, destructive = true, icon = R.drawable.ic_delete)
    
}

@Composable
private fun BannerAndUndoDemoBackend() {
        var b by remember { mutableStateOf(false) }; var u by remember { mutableStateOf(false) }
        Flow { GlassButton("Show banner", { b = true }); GlassButton("Show undo", { u = true }) }
        GlassBanner(b, { b = false }, "Maya is calling", "Swipe up to dismiss", R.drawable.ic_call); GlassUndoBar(u, "Photo deleted", { u = false }, { u = false }, bottomInset = 120.dp)
    
}

@Composable
private fun LiveActivityDemoBackend() {
 var o by remember { mutableStateOf(false) }; GlassLiveActivity(R.drawable.ic_timer, "Pasta", "4:12", o, { o = it }, progress = 0.6f) { Text("Stir once more, then rest for a minute.", style = MaterialTheme.typography.bodyLarge) } 
}

@Composable
private fun TourDemoBackend() {
        var at by remember { mutableIntStateOf(-1) }; var box by remember { mutableStateOf(Rect.Zero) }
        Box(Modifier.onGloballyPositioned { box = it.boundsInRoot() }) { GlassButton("Start tour", { at = 0 }, icon = R.drawable.ic_rocket_launch) }
        GlassTour(listOf(TourStop(box, "Start here", "This button begins the tour."), TourStop(box, "That's all", "You can replay it any time.")), at, { at = it }, { at = -1 })
    
}

@Composable
private fun TabBarDemoBackend() {
 var i by remember { mutableIntStateOf(0) }; var small by remember { mutableStateOf(false) }; GlassTabBar(Tabs.take(4), i, { i = it }, minimized = small, onRestore = { small = false }, accessory = GlassAction(R.drawable.ic_keyboard_arrow_down, "Fold bar") { small = !small }) 
}

@Composable
private fun SearchFieldAndAccessoryBarDemoBackend() {
        var q by remember { mutableStateOf("Harbour") }
        Column(verticalArrangement = Arrangement.spacedBy(Space.Medium)) {
            GlassSearchField(q, { q = it })
            GlassAccessoryBar(listOf(R.drawable.ic_format_bold to "Bold", R.drawable.ic_format_italic to "Italic", R.drawable.ic_format_underlined to "Underline", R.drawable.ic_format_list_bulleted to "List", R.drawable.ic_link to "Link", R.drawable.ic_image to "Image").map { (i, l) -> GlassAction(i, l) {} }, done = {})
        }
    
}

@Composable
private fun PageDotsDemoBackend() {
 var p by remember { mutableIntStateOf(1) }; val at by animateFloatAsState(p.toFloat(), motion(Feel.STANDARD), label = "dots"); Flow { GlassPageDots(5, at); GlassButton("Next page", { p = (p + 1) % 5 }) } 
}

@Composable
private fun FabMenuDemoBackend() {
 var o by remember { mutableStateOf(false) }; Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { GlassFabMenu(o, { o = it }, listOf(GlassAction(R.drawable.ic_image, "Photo") {}, GlassAction(R.drawable.ic_edit, "Note") {}, GlassAction(R.drawable.ic_mic, "Voice memo") {})) } 
}

@Composable
private fun CallBarDemoBackend() {
 var m by remember { mutableStateOf(true) }; var v by remember { mutableStateOf(false) }; var s by remember { mutableStateOf(false) }; GlassCallBar(m, { m = it }, v, { v = it }, s, { s = it }, {}) 
}

@Composable
private fun SideRailDemoBackend() {
 var i by remember { mutableIntStateOf(1) }; Row(horizontalArrangement = Arrangement.spacedBy(Space.Roomy)) { GlassSideRail(Tabs.take(3), i, { i = it }); GlassSideRail(Tabs.take(3), i, { i = it }, expanded = true) } 
}

@Composable
private fun HeroDemoBackend() {
 ExpressiveHero("Tonight", "Clear skies", supporting = "Perseids peak at 02:00") 
}

@Composable
private fun ConnectedGroupDemoBackend() {
 var on by remember { mutableStateOf(true) }; ExpressiveGroup(listOf(GroupRow("Notifications", "Sounds, badges", R.drawable.ic_notifications, onClick = {}), GroupRow("Dark theme", "Follow the system", R.drawable.ic_dark_mode, ShapeTone.TERTIARY, checked = on, onCheckedChange = { on = it }), GroupRow("Language", null, R.drawable.ic_language, ShapeTone.SECONDARY, value = "English"))) 
}

@Composable
private fun StatsGoalAndAvatarsDemoBackend() {
        Column(verticalArrangement = Arrangement.spacedBy(Space.Roomy)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Medium)) { ShapeStat("$4,210", "Saved", Modifier.weight(1f), R.drawable.ic_payments, "8% up"); ShapeStat("32", "Orders", Modifier.weight(1f), R.drawable.ic_inventory_2, tone = ShapeTone.TERTIARY) }
            Flow { ShapeGoal(0.64f, "Water goal"); listOf("Maya Lindqvist", "Sam Oduya", "Noor Vale", "Kai").forEach { ShapeAvatar(it, size = Space.Ledge) } }
        }
    
}

@Composable
private fun AchievementsAndPodiumDemoBackend() {
 Column(verticalArrangement = Arrangement.spacedBy(Space.Roomy)) { Flow { AchievementBadge("First win", icon = R.drawable.ic_trophy); AchievementBadge("30 days", icon = R.drawable.ic_local_fire_department); AchievementBadge("All stars", unlocked = false, icon = R.drawable.ic_star) }; Podium(listOf("Maya", "Sam", "Noor"), listOf("2,410", "2,180", "1,960")) } 
}

@Composable
private fun QuizAndFlipCardDemoBackend() {
 var p by remember { mutableStateOf<Int?>(0) }; var f by remember { mutableStateOf(false) }; Column(verticalArrangement = Arrangement.spacedBy(Space.Roomy)) { QuizCard("Which planet has the most moons?", listOf("Jupiter", "Saturn", "Neptune"), 1, p, { p = it }); FlipCard(f, { f = !f }, front = { Text("el puerto", style = MaterialTheme.typography.headlineMedium) }, back = { Text("the harbour", style = MaterialTheme.typography.headlineMedium) }) } 
}

@Composable
private fun EmptyStateDemoBackend() {
 ExpressiveEmpty(R.drawable.ic_inventory_2, "No orders yet", "When you buy something it shows up here.") { GlassButton("Browse the shop", {}, tone = GlassTone.PROMINENT) } 
}

@Composable
private fun FieldsDemoBackend() {
        var a by remember { mutableStateOf("Maya Lindqvist") }; var b by remember { mutableStateOf("maya@") }; var n by remember { mutableStateOf("") }; var city by remember { mutableStateOf("lis") }; var set by remember { mutableStateOf(setOf("Email", "Push")) }
        Column(verticalArrangement = Arrangement.spacedBy(Space.Medium)) {
            ExpressiveField(a, { a = it }, "Name"); ExpressiveField(b, { b = it }, "Email", error = "That email is missing its ending")
            ExpressiveField(n, { n = it }, "Note", placeholder = "Anything we should know?", minLines = 3, maxChars = 120)
            AutocompleteField(city, { city = it }, listOf("Lisbon", "Lisburn", "Minneapolis", "London"), "City"); MultiSelectField(listOf("Email", "Push", "Text message"), set, { set = it }, "Notify me by")
        }
    
}

@Composable
private fun WheelPickersDemoBackend() {
 var h by remember { mutableIntStateOf(9) }; var m by remember { mutableIntStateOf(30) }; WheelTimePicker(h, m, { x, y -> h = x; m = y }) 
}

@Composable
private fun DialDemoBackend() {
 var v by remember { mutableFloatStateOf(21f) }; Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { DialKnob(v, { v = it }, 15f..28f, "Heating", steps = 25, caption = "degrees", format = { ((it * 2).roundToInt() / 2f).toString().removeSuffix(".0") }) } 
}

@Composable
private fun ColourWheelDemoBackend() {
 var h by remember { mutableFloatStateOf(210f) }; var s by remember { mutableFloatStateOf(0.7f) }; Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { ColorWheel(h, s, { x, y -> h = x; s = y }) } 
}

@Composable
private fun XyPadDemoBackend() {
 var x by remember { mutableFloatStateOf(0.3f) }; var y by remember { mutableFloatStateOf(0.4f) }; XYPad(x, y, { a, b -> x = a; y = b }, "Tone and warmth") 
}

@Composable
private fun SwipeToConfirmDemoBackend() {
 SwipeToConfirm("Slide to pay $48", {}, doneLabel = "Paid") 
}

@Composable
private fun RangeWithHistogramDemoBackend() {
 var r by remember { mutableStateOf(60f..180f) }; HistogramRange(listOf(1, 3, 6, 11, 16, 14, 9, 5, 3, 1), r, { r = it }, 0f..240f, "Price per night") { "$" + it.roundToInt() } 
}

@Composable
private fun DropZoneDemoBackend() {
 var f by remember { mutableStateOf(listOf("lake-house-contract-signed.pdf")) }; DropZone("Add your documents", "PDF or JPG, up to 20 MB", { f = f + "scan-${f.size + 1}.jpg" }, files = f, onRemove = { f = f - it }) 
}

@Composable
private fun SaveBarDemoBackend() {
 SaveBar(true, {}, {}) 
}

@Composable
private fun TrendChartDemoBackend() {
 TrendChart("Visitors", listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun"), listOf(ChartSeries("App", listOf(4200f, 5100f, 4900f, 6800f, 7400f, 9100f)), ChartSeries("Web", listOf(6100f, 5800f, 6400f, 6000f, 5700f, 5900f))), subtitle = "People per month") 
}

@Composable
private fun StackedAreaChartDemoBackend() {
 TrendChart("Storage", listOf("Mon", "Tue", "Wed", "Thu", "Fri"), listOf(ChartSeries("Photos", listOf(20f, 24f, 26f, 31f, 34f)), ChartSeries("Video", listOf(12f, 12f, 18f, 19f, 26f)), ChartSeries("Files", listOf(6f, 7f, 7f, 8f, 8f))), subtitle = "Gigabytes used", stacked = true) 
}

@Composable
private fun GroupedBarChartDemoBackend() {
 GroupedBarChart("Sales by quarter", listOf("Q1", "Q2", "Q3", "Q4"), listOf(ChartSeries("2025", listOf(120f, 150f, 135f, 190f)), ChartSeries("2026", listOf(140f, 165f, 180f, 230f))), subtitle = "Thousands of dollars") 
}

@Composable
private fun RadarChartDemoBackend() {
 RadarChart("Training balance", listOf("Speed", "Power", "Reach", "Focus", "Stamina"), listOf(ChartSeries("You", listOf(7f, 6f, 8f, 5f, 7f)), ChartSeries("Team", listOf(6f, 7f, 5f, 7f, 6f))), 10f) 
}

@Composable
private fun FunnelChartDemoBackend() {
 FunnelChart("Checkout", listOf(ChartSlice("Viewed", 12400f), ChartSlice("Added to cart", 5200f), ChartSlice("Paid", 2100f)), subtitle = "Last 30 days") 
}

@Composable
private fun TreemapDemoBackend() {
 TreemapChart("Spending", listOf(ChartSlice("Rent", 1400f), ChartSlice("Food", 620f), ChartSlice("Travel", 380f), ChartSlice("Fun", 240f), ChartSlice("Bills", 210f), ChartSlice("Other", 90f)), subtitle = "This month", format = { "$" + compactNumber(it) }) 
}

@Composable
private fun ScatterAndBubbleChartDemoBackend() {
 ScatterChart("Price and rating", listOf(ScatterPoint(20f, 3.1f, "Pebble", 0.1f), ScatterPoint(45f, 3.9f, "Drift", 0.4f), ScatterPoint(80f, 4.2f, "Aurora", 0.9f), ScatterPoint(110f, 4.6f, "Halo", 0.5f), ScatterPoint(150f, 4.4f, "Prism", 0.2f)), "Price", "Rating", subtitle = "Bigger dots sold more") 
}

@Composable
private fun CandlestickChartDemoBackend() {
 CandlestickChart("LAKE", listOf(Candle("Mon", 42f, 46f, 41f, 45f), Candle("Tue", 45f, 47f, 43f, 44f), Candle("Wed", 44f, 45f, 39f, 40f), Candle("Thu", 40f, 44f, 40f, 43f), Candle("Fri", 43f, 49f, 42f, 48f), Candle("Mon", 48f, 50f, 46f, 47f), Candle("Tue", 47f, 53f, 47f, 52f))) 
}

@Composable
private fun GanttChartDemoBackend() {
 GanttChart("Launch plan", listOf(GanttTask("Design", 0, 2, 1f), GanttTask("Build", 1, 5, 0.6f), GanttTask("Test", 4, 6, 0.1f), GanttTask("Launch", 6, 7)), listOf("W1", "W2", "W3", "W4", "W5", "W6", "W7"), now = 3.4f) 
}

@Composable
private fun BulletChartDemoBackend() {
 Column(verticalArrangement = Arrangement.spacedBy(Space.Roomy)) { BulletChart("Revenue", 270f, 250f, 300f); BulletChart("Sign-ups", 140f, 220f, 300f) } 
}

@Composable
private fun TreeDemoBackend() {
 var o by remember { mutableStateOf(setOf("docs")) }; var s by remember { mutableStateOf<String?>("plan") }; TreeView(listOf(TreeNode("docs", "Documents", children = listOf(TreeNode("plan", "Launch plan"), TreeNode("old", "Archive", children = listOf(TreeNode("n1", "Notes"))))), TreeNode("pics", "Pictures", children = listOf(TreeNode("p1", "Lake", R.drawable.ic_image)))), o, { o = it }, selected = s, onSelect = { s = it.id }) 
}

@Composable
private fun AlphabetListDemoBackend() {
 AlphabetList(listOf("Ada", "Amir", "Bea", "Cleo", "Dario", "Edda", "Finn", "Gus", "Hana", "Ines", "Jules", "Kai", "Lars", "Maya", "Noor", "Otis", "Priya", "Quinn", "Rosa", "Sam", "Tove", "Uma", "Viggo", "Wren", "Zadie"), Modifier.fillMaxWidth().height(480.dp)) 
}

@Composable
private fun ListTailsAndJumpDemoBackend() {
 Column { Flow { JumpToLatest(true, 4, {}); JumpToLatest(true, 0, {}) }; ListFooter(ListTail.LOADING, {}); ListFooter(ListTail.ERROR, {}); ListFooter(ListTail.END, {}) } 
}

@Composable
private fun MasonryDemoBackend() {
 Masonry(Modifier.fillMaxWidth()) { listOf(120, 180, 150, 96, 140, 110).forEachIndexed { i, h -> Box(Modifier.height(h.dp).clip(RoundedCornerShape(StudioShape.Sheet))) { CoverArt("tile $i of six") } } } 
}

@Composable
private fun SwipeDeckDemoBackend() {
 var deck by remember { mutableStateOf(listOf("Lake house", "City loft", "Tree cabin", "Harbour flat")) }; SwipeDeck(deck, { it, _ -> deck = deck - it }, empty = { ExpressiveEmpty(R.drawable.ic_check, "That's everyone", "Nothing left to sort.") }) { CoverArt(it); Text(it, Modifier.align(Alignment.BottomStart).padding(Space.Wide).clip(GlassPill).background(MaterialTheme.colorScheme.surface).padding(horizontal = 18.dp, vertical = Space.Small), style = MaterialTheme.typography.titleLarge) } 
}

@Composable
private fun DayScheduleDemoBackend() {
 DaySchedule(listOf(DayEvent("Stand-up", 9 * 60, 9 * 60 + 30), DayEvent("Design review", 10 * 60, 11 * 60 + 30, ShapeTone.TERTIARY, "Room 4"), DayEvent("Call with Sam", 10 * 60 + 30, 11 * 60 + 30, ShapeTone.SECONDARY), DayEvent("Lunch", 12 * 60 + 30, 13 * 60 + 30, ShapeTone.NEUTRAL)), from = 9, to = 14, now = 11 * 60 + 45) 
}

@Composable
private fun BoardDemoBackend() {
 var b by remember { mutableStateOf(mapOf("To do" to listOf(BoardTask("1", "Write the invite", "Copy", "Maya Lindqvist"), BoardTask("2", "Book the boat", null, "Sam Oduya")), "Doing" to listOf(BoardTask("3", "Fix the dock light", "Home")), "Done" to emptyList())) }; BoardView(b, { id, to -> b = moveCard(b, id, to) }) 
}

@Composable
private fun PaywallDemoBackend() {
 var p by remember { mutableIntStateOf(1) }; Paywall("Unlock every tide table", listOf(R.drawable.ic_download to "Use it offline", R.drawable.ic_notifications to "Storm alerts"), listOf(PaywallPlan("Monthly", "$4", "a month"), PaywallPlan("Yearly", "$36", "a year", "Save 25%")), p, { p = it }, {}, {}) 
}

@Composable
private fun ConsentDemoBackend() {
 ConsentCard("Your choice", "We use cookies to remember your settings and to see which pages help.", {}, {}, {}) 
}

@Composable
private fun StatusBoardDemoBackend() {
 StatusBoard(listOf("Website" to List(24) { ServiceHealth.UP }, "Payments" to List(24) { if (it in 14..15) ServiceHealth.DOWN else if (it > 20) ServiceHealth.SLOW else ServiceHealth.UP })) 
}

@Composable
private fun WhatSNewDemoBackend() {
 WhatsNew(listOf(Release("2.4", "12 June", listOf("New" to "Tide alerts for saved places", "Better" to "Maps load twice as fast")), Release("2.3", "2 May", listOf("Fixed" to "Widgets update after a restart")))) 
}

@Composable
private fun PassAndQrCodeDemoBackend() {
 PassCard("Harbour Lights", "Sat 14 June, 19:30", "https://example.com/t/8F2K-19", listOf("Seat" to "F 12", "Gate" to "B", "Guest" to "Maya L")) 
}

// Backends: the bodies behind the one-line presets above.

@Composable
private fun RoadTripBackend(d: DemoState) = Column {
    AnimatedContent(d.locked, transitionSpec = { (fadeIn(tween(Timing.STANDARD, Timing.DELAY_MEDIUM)) + slideInVertically { it / 3 }) togetherWith fadeOut(tween(Timing.PRESS)) }, label = "headline") { locked ->
        Text(
            if (locked) "214 miles.\nGo catch\nthat sunset." else "Hop in.\nThe dog is\ndriving.",
            Modifier.fillMaxWidth().padding(horizontal = Space.Snug).semantics { heading() }, style = MaterialTheme.typography.displayMedium.copy(lineHeight = 1.08.em), maxLines = 3, softWrap = false,
            // Three lines whatever the phone: a narrow one gets smaller letters, not more lines.
            autoSize = TextAutoSize.StepBased(26.sp, MaterialTheme.typography.displayMedium.fontSize, 1.sp),
        )
    }
    DemoCar(d, Modifier.padding(top = Space.Compact))
    GlassPanel(style = GlassRole.TILE, modifier = Modifier.fillMaxWidth().padding(top = Space.Compact)) {
        Column(Modifier.padding(start = Space.Wide, end = Space.Wide, top = Space.Medium, bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
                RollingNumber("64%", MaterialTheme.typography.displaySmall, LocalContentColor.current)
                Text(if (d.charging) "Full at 21:40" else "Unplugged", style = MaterialTheme.typography.titleMedium)
            }
            LevelBar(0.64f, limit = d.limit / 100f, live = d.charging, height = 26.dp, track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f), label = "Battery")
        }
    }
}

@Composable
private fun DemoCarBackend(d: DemoState, modifier: Modifier) = RoadTripCar(
    0.64f, d.charging, modifier, d.flashes, d.honks, (d.warmth - 16f) / 12f, onHonk = { d.honks++ },
)

@Composable
private fun DemoHeroBackend(d: DemoState) = HeroPebble(
    "My car", R.drawable.ic_bolt, 0.64f, "hero" in d.open, { d.flip("hero") }, side = "214 mi", status = if (d.charging) "Charging" else "Parked", limit = d.limit / 100f, live = d.charging, art = { DemoCar(d) },
)

@Composable
private fun DemoLockBackend(d: DemoState) = Pebble(
    if (d.locked) "Locked" else "Open", if (d.locked) R.drawable.ic_lock else R.drawable.ic_lock_open,
    actions = listOf(
        ClusterButton(icon = R.drawable.ic_flash_on, description = "Flash the lights") { d.flashes++ },
        ClusterButton(icon = R.drawable.ic_notifications, description = "Sound the horn") { d.honks++ },
        ClusterButton(if (d.locked) "Unlock" else "Lock", if (d.locked) R.drawable.ic_lock_open else R.drawable.ic_lock) { d.lock() },
    ),
    shape = if (d.locked) MaterialShapes.Cookie4Sided else MaterialShapes.Sunny,
)

@Composable
private fun DemoChargeBackend(d: DemoState) = Pebble(
    "Charge", R.drawable.ic_bolt, summary = if (d.charging) "Full at 21:40" else "Not charging", expanded = "charge" in d.open, onToggle = { d.flip("charge") },
    actions = listOf(ClusterButton(if (d.charging) "Stop" else "Start", active = false) { d.charging = !d.charging }),
    tone = ShapeTone.VIVID, shape = MaterialShapes.Cookie12Sided,
) {
    ButtonCluster(listOf(ClusterButton("Home limit", R.drawable.ic_home, value = "${d.limit.roundToInt()}%", weight = 1f) {}, ClusterButton("Set") {}), Modifier.fillMaxWidth())
    GlassSlider(d.limit, { d.limit = it }, "Home limit", range = 50f..100f, steps = 4, valueText = "${d.limit.roundToInt()}%")
}

@Composable
private fun DemoClimateBackend(d: DemoState) = Pebble(
    "Climate", R.drawable.ic_thermostat, summary = "${d.warmth.roundToInt()}° inside", expanded = "climate" in d.open, onToggle = { d.flip("climate") },
    tone = ShapeTone.PRIMARY, shape = MaterialShapes.Clover4Leaf,
) {
    // The number, the slider and the car's windows all take the colour of the air.
    val heat = (d.warmth - 16f) / 12f
    BigValue(d.warmth, { d.warmth = it }, "Inside", 16f..28f, 11, valueText = "${d.warmth.roundToInt()}°", accent = (if (isDarkSurface()) Art.WarmthOnDark else Art.WarmthOnLight).let { lerp(it.first, it.second, heat) })
    listOf("Morning" to "21°", "Frosty" to "25°").forEachIndexed { i, (name, at) ->
        ButtonCluster(listOf(ClusterButton(name, if (i == 0) R.drawable.ic_sunny else R.drawable.ic_waves, value = at, weight = 1f, active = d.preset == i) { d.preset = i }, ClusterButton(icon = R.drawable.ic_edit, description = "Edit $name") {}), Modifier.fillMaxWidth())
    }
    WarmCoolSlider(d.seat, { d.seat = it }, "Driver seat")
}

@Composable
private fun ListenDemoBackend(d: DemoState, pad: PaddingValues) = DemoColumn(pad) {
    item { GlassNowPlaying(d.track, (d.position * d.track.lengthMs).toLong(), d.playing, { d.playing = !d.playing }, { d.position = it.toFloat() / d.track.lengthMs }, { d.position = 0f }, { d.position = 0f }) }
    item { ShapeCarousel(listOf("Tidewater", "Low Sun", "Driftwood", "Foxglove", "Marram"), { it }, { d.position = 0f }) { CoverArt(it) } }
    item { GlassMediaCard("Night Swim", "New from Noor Vale", liked = d.torch, onLikedChange = { d.torch = it }) { LakeScene(LakeHour.NIGHT, dark = true, alive = false) } }
    item { ExpressiveGroup(listOf("Salt Air", "Paper Boats", "Slow Tide", "Lantern").mapIndexed { i, t -> GroupRow(t, "Noor Vale", R.drawable.ic_music_note, ShapeTone.entries[i % 3], value = playTime(180_000L + i * 17_000), onClick = {}) }, title = "Up next") }
}

@Composable
private fun ChatDemoBackend(d: DemoState, pad: PaddingValues) = DemoColumn(pad) {
    val who = d.sent.map { it.first }
    item {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            d.sent.forEachIndexed { i, (mine, text) ->
                val (first, last) = bubbleRun(who, i)
                RunBubble(text, mine, first, last, Modifier.padding(top = if (first) Space.Compact else Space.None), if (mine) "Read 18:04" else "18:02", if (i == 3) "❤ 1" else null)
            }
        }
    }
    item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { ReactionBar(d.reaction, { d.reaction = it }) } }
    item { GlassMediaCard("Lake house", "Saturday, 10:00", liked = true, onLikedChange = {}) { LakeScene(LakeHour.DUSK, dark = false, alive = false) } }
}

fun glassPartsBackend() : List<GlassPart> = listOf(
    GlassPart("Hero pebble", ::HeroPebbleDemo),
    GlassPart("Glow lamp", ::GlowLampDemo),
    GlassPart("Pebble row", ::PebbleRowDemo),
    GlassPart("Pebble open", ::PebbleOpenDemo),
    GlassPart("Pebble climate", ::PebbleClimateDemo),
    GlassPart("Search pill", ::SearchPillDemo),
    GlassPart("Glass drop", ::GlassDropDemo),
    GlassPart("Big action", ::BigActionDemo),
    GlassPart("Split action", ::SplitActionDemo),
    GlassPart("Shape toggles", ::ShapeTogglesDemo),
    GlassPart("Reactions", ::ReactionsDemo),
    GlassPart("Shape rating", ::ShapeRatingDemo),
    GlassPart("Mood picker", ::MoodPickerDemo),
    GlassPart("Prize wheel", ::PrizeWheelDemo),
    GlassPart("Scratch card", ::ScratchCardDemo),
    GlassPart("Level and wavy bar", ::LevelAndWavyBarDemo),
    GlassPart("Shape carousel", ::ShapeCarouselDemo),
    GlassPart("Buttons", ::ButtonsDemo),
    GlassPart("Icon buttons and cluster", ::IconButtonsAndClusterDemo),
    GlassPart("Segmented control", ::SegmentedControlDemo),
    GlassPart("Chips", ::ChipsDemo),
    GlassPart("Switch and stepper", ::SwitchAndStepperDemo),
    GlassPart("Sliders", ::SlidersDemo),
    GlassPart("Control tiles and levels", ::ControlTilesAndLevelsDemo),
    GlassPart("Menu and popover", ::MenuAndPopoverDemo),
    GlassPart("Sheet, action sheet, alert", ::SheetActionSheetAlertDemo),
    GlassPart("Banner and undo", ::BannerAndUndoDemo),
    GlassPart("Live activity", ::LiveActivityDemo),
    GlassPart("Tour", ::TourDemo),
    GlassPart("Tab bar", ::TabBarDemo),
    GlassPart("Search field and accessory bar", ::SearchFieldAndAccessoryBarDemo),
    GlassPart("Page dots", ::PageDotsDemo),
    GlassPart("FAB menu", ::FabMenuDemo),
    GlassPart("Call bar", ::CallBarDemo),
    GlassPart("Side rail", ::SideRailDemo),
    GlassPart("Hero", ::HeroDemo),
    GlassPart("Connected group", ::ConnectedGroupDemo),
    GlassPart("Stats, goal and avatars", ::StatsGoalAndAvatarsDemo),
    GlassPart("Achievements and podium", ::AchievementsAndPodiumDemo),
    GlassPart("Quiz and flip card", ::QuizAndFlipCardDemo),
    GlassPart("Empty state", ::EmptyStateDemo),
    GlassPart("Fields", ::FieldsDemo),
    GlassPart("Wheel pickers", ::WheelPickersDemo),
    GlassPart("Dial", ::DialDemo),
    GlassPart("Colour wheel", ::ColourWheelDemo),
    GlassPart("XY pad", ::XyPadDemo),
    GlassPart("Swipe to confirm", ::SwipeToConfirmDemo),
    GlassPart("Range with histogram", ::RangeWithHistogramDemo),
    GlassPart("Drop zone", ::DropZoneDemo),
    GlassPart("Save bar", ::SaveBarDemo),
    GlassPart("Trend chart", ::TrendChartDemo),
    GlassPart("Stacked area chart", ::StackedAreaChartDemo),
    GlassPart("Grouped bar chart", ::GroupedBarChartDemo),
    GlassPart("Radar chart", ::RadarChartDemo),
    GlassPart("Funnel chart", ::FunnelChartDemo),
    GlassPart("Treemap", ::TreemapDemo),
    GlassPart("Scatter and bubble chart", ::ScatterAndBubbleChartDemo),
    GlassPart("Candlestick chart", ::CandlestickChartDemo),
    GlassPart("Gantt chart", ::GanttChartDemo),
    GlassPart("Bullet chart", ::BulletChartDemo),
    GlassPart("Tree", ::TreeDemo),
    GlassPart("Alphabet list", ::AlphabetListDemo),
    GlassPart("List tails and jump", ::ListTailsAndJumpDemo),
    GlassPart("Masonry", ::MasonryDemo),
    GlassPart("Swipe deck", ::SwipeDeckDemo),
    GlassPart("Day schedule", ::DayScheduleDemo),
    GlassPart("Board", ::BoardDemo),
    GlassPart("Paywall", ::PaywallDemo),
    GlassPart("Consent", ::ConsentDemo),
    GlassPart("Status board", ::StatusBoardDemo),
    GlassPart("What's new", ::WhatSNewDemo),
    GlassPart("Pass and QR code", ::PassAndQrCodeDemo),
)
