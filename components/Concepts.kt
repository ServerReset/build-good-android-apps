package com.lordreset.fnb58.concepts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.ui.components.ActivityRings
import com.lordreset.fnb58.ui.components.BarChart
import com.lordreset.fnb58.ui.components.CouponField
import com.lordreset.fnb58.ui.components.AvailabilityCard
import com.lordreset.fnb58.ui.components.ChatInputBar
import com.lordreset.fnb58.ui.components.ChatListRow
import com.lordreset.fnb58.ui.components.CheckoutSummary
import com.lordreset.fnb58.ui.components.EmptyState
import com.lordreset.fnb58.ui.components.ExpressiveHero
import com.lordreset.fnb58.ui.components.GlassButton
import com.lordreset.fnb58.ui.components.GlassChip
import com.lordreset.fnb58.ui.components.GlassBuyBar
import com.lordreset.fnb58.ui.components.GlassPanel
import com.lordreset.fnb58.ui.components.GlassRole
import com.lordreset.fnb58.ui.components.GlassSearchField
import com.lordreset.fnb58.ui.components.GlassAlertDialog
import com.lordreset.fnb58.ui.components.GlassSegmented
import com.lordreset.fnb58.ui.components.GlassSlider
import com.lordreset.fnb58.ui.components.GlassStepper
import com.lordreset.fnb58.ui.components.GlassTopBar
import com.lordreset.fnb58.ui.components.Gauge
import com.lordreset.fnb58.ui.components.MessageBubble
import com.lordreset.fnb58.ui.components.MetricTile
import com.lordreset.fnb58.ui.components.OrderSummary
import com.lordreset.fnb58.ui.components.OrderLine
import com.lordreset.fnb58.ui.components.OrderTracking
import com.lordreset.fnb58.ui.components.PaymentFields
import com.lordreset.fnb58.ui.components.PillTabs
import com.lordreset.fnb58.ui.components.PlanCard
import com.lordreset.fnb58.ui.components.Space
import com.lordreset.fnb58.ui.components.buildTrackSteps
import com.lordreset.fnb58.ui.components.MusicQueue
import com.lordreset.fnb58.ui.components.GlassAction
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn

/** One concept app inside the showcase: a name, a one-line pitch, and the screen itself. */
data class Concept(val id: String, val title: String, val pitch: String, val screen: @Composable (onBack: () -> Unit) -> Unit)

/** The shared frame every concept screen sits in: top bar with back, then the concept's own content. */
@Composable
internal fun ConceptScaffold(title: String, subtitle: String?, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = Space.Roomy, end = Space.Roomy, top = Space.Vast + Space.Broad, bottom = Space.Vast + Space.Ledge),
            verticalArrangement = Arrangement.spacedBy(Space.Roomy),
            content = content,
        )
        GlassTopBar(title = title, subtitle = subtitle, onBack = onBack, modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    GlassPanel(style = GlassRole.PANEL, modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopStart) {
        Column(Modifier.padding(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Small), content = content)
    }
}

/** One confirmation dialog for every concept action that has no real backend. */
@Composable
private fun ConceptNotice(notice: MutableState<Pair<String, String>?>) {
    val current = notice.value
    if (current != null) {
        GlassAlertDialog(onDismissRequest = { notice.value = null }, title = current.first, text = { Text(current.second) }, buttons = {
            GlassButton("Done", onClick = { notice.value = null }, modifier = Modifier.fillMaxWidth())
        })
    }
}

// 1. Delivery ----------------------------------------------------------------

@Composable
private fun DeliveryScreen(onBack: () -> Unit) = ConceptScaffold("Delivery", "Arriving 18:40", onBack) {
    val notice = remember { mutableStateOf<Pair<String, String>?>(null) }
    ConceptNotice(notice)
    val steps = buildTrackSteps(listOf("Ordered", "Packed", "On the way", "Delivered"), listOf("18:02", "18:15", "18:22", null), lastDoneIndex = 2)
    var drop by remember { mutableStateOf(0) }
    var tip by remember { mutableStateOf(1) }
    Card { OrderTracking(steps) }
    Card {
        Column(verticalArrangement = Arrangement.spacedBy(Space.Small)) {
            Text("Leave it", style = MaterialTheme.typography.labelLarge)
            GlassSegmented(listOf("At the door", "Hand to me", "Front desk"), selected = drop, onSelect = { drop = it })
        }
    }
    Card {
        Column(verticalArrangement = Arrangement.spacedBy(Space.Small)) {
            Text("Tip your driver", style = MaterialTheme.typography.labelLarge)
            GlassSegmented(listOf("None", "$2", "$5"), selected = tip, onSelect = { tip = it })
        }
    }
    Card {
        OrderSummary(listOf(OrderLine("Margherita", 1199), OrderLine("Garlic bread", 450), OrderLine("Delivery", 299)) + listOf(0, 200, 500)[tip].let { if (it > 0) listOf(OrderLine("Driver tip", it.toLong())) else emptyList() }, taxCents = 176)
    }
    GlassButton("Message driver", onClick = { notice.value = "Driver" to "Message sent to your driver. They reply in the chat." }, modifier = Modifier.fillMaxWidth())
}

// 2. Blood glucose ---------------------------------------------------------

@Composable
private fun GlucoseScreen(onBack: () -> Unit) = ConceptScaffold("Glucose", "Last reading 8 min ago", onBack) {
    var window by remember { mutableStateOf(0) }
    var target by remember { mutableStateOf(0.6f) }
    GlassSegmented(listOf("Today", "Week", "Month"), selected = window, onSelect = { window = it })
    Card {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Gauge(value = 0.56f, label = "mmol/L", max = 1f, valueText = "5.6")
        }
    }
    Card {
        BarChart(values = listOf(0.62f, 0.55f, 0.71f, 0.58f, 0.66f, 0.49f, 0.56f), labels = listOf("M", "T", "W", "T", "F", "S", "S"))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        MetricTile(R.drawable.ic_monitoring, "Glucose", "5.6", "In range", MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f), unit = "mmol/L", trend = listOf(0.62f, 0.55f, 0.71f, 0.58f, 0.66f, 0.49f, 0.56f))
        MetricTile(R.drawable.ic_timer, "Time in range", "82", "% this week", MaterialTheme.colorScheme.secondaryContainer, Modifier.weight(1f), unit = "%")
    }
    GlassSlider(value = target, onValueChange = { target = it }, label = "Target", valueText = "${(target * 10 + 4).toInt() / 10f} mmol/L")
}

// 3. Airline -----------------------------------------------------------

@Composable
private fun AirlineScreen(onBack: () -> Unit) = ConceptScaffold("Flights", "Tue, 14 Jan", onBack) {
    val notice = remember { mutableStateOf<Pair<String, String>?>(null) }
    ConceptNotice(notice)
    var cabin by remember { mutableStateOf(0) }
    var passengers by remember { mutableStateOf(2) }
    Card {
        Text("LHR → JFK", style = MaterialTheme.typography.headlineSmall)
        Text("BA 117 · Seat 14A · Boarding 10:40", style = MaterialTheme.typography.bodyMedium)
        OrderTracking(buildTrackSteps(listOf("Check-in", "Security", "Gate", "Boarding"), listOf("done", "09:10", null, null), lastDoneIndex = 1))
    }
    GlassSegmented(listOf("Economy", "Premium", "Business"), selected = cabin, onSelect = { cabin = it })
    GlassStepper(value = passengers, onValueChange = { passengers = it }, label = "Passengers", range = 1..9)
    Card {
        OrderSummary(listOf(OrderLine("Economy × $passengers", 28900, passengers), OrderLine("Bags", 6000)), taxCents = 2400)
    }
    GlassButton("Book seats", onClick = { notice.value = "Booked" to "Seats held for 10 minutes. Check in from the trip card." }, modifier = Modifier.fillMaxWidth())
}

// 4. Store checkout ---------------------------------------------------------

@Composable
private fun CheckoutScreen(onBack: () -> Unit) = ConceptScaffold("Checkout", "2 items", onBack) {
    var expiry by remember { mutableStateOf("") }
    var iban by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf(1) }
    var coupon by remember { mutableStateOf("") }
    var applied by remember { mutableStateOf(false) }
    Card { CouponField(value = coupon, onValueChange = { coupon = it; applied = false }, onApply = { applied = coupon.trim().equals("SAVE10", ignoreCase = true) }) }
    Card {
        if (applied) CheckoutSummary(items = listOf("Desk lamp" to "$49.00", "Shipping" to "$5.00", "Coupon SAVE10" to "−$4.90"), total = "$49.10")
        else CheckoutSummary(items = listOf("Desk lamp" to "$49.00", "Shipping" to "$5.00"), total = "$54.00")
    }
    Card { PaymentFields(expiry = expiry, onExpiryChange = { expiry = it }, iban = iban, onIbanChange = { iban = it }) }
    GlassBuyBar(price = "$49.00", quantity = quantity, onQuantity = { quantity = it }, onBuy = {}, buyLabel = "Place order")
}

// 5. Ride-share --------------------------------------------------------------

@Composable
private fun RideScreen(onBack: () -> Unit) = ConceptScaffold("Ride", "Where to?", onBack) {
    val notice = remember { mutableStateOf<Pair<String, String>?>(null) }
    ConceptNotice(notice)
    var query by remember { mutableStateOf("") }
    var tier by remember { mutableStateOf(0) }
    GlassSearchField(query = query, onQueryChange = { query = it }, placeholder = "Where to?")
    GlassSegmented(listOf("Go", "Comfort", "XL"), selected = tier, onSelect = { tier = it })
    val pickup = listOf("4 min", "6 min", "9 min")[tier]
    val fare = listOf("$14", "$19", "$26")[tier]
    val seats = listOf("Up to 3", "Roomy", "Up to 6")[tier]
    Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        MetricTile(R.drawable.ic_directions_walk, "Pickup", pickup, "Nearby", MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f), trend = listOf(0.9f, 0.7f, 0.6f, 0.45f, 0.3f, 0.2f))
        MetricTile(R.drawable.ic_schedule, "Trip", fare, "18 min · $seats", MaterialTheme.colorScheme.tertiaryContainer, Modifier.weight(1f))
    }
    GlassButton("Request ${listOf("Go", "Comfort", "XL")[tier]} ride", onClick = { notice.value = "Requested" to "Finding your ${listOf("Go", "Comfort", "XL")[tier]} driver, about ${listOf("4", "6", "9")[tier]} minutes away." }, modifier = Modifier.fillMaxWidth())
}

// 6. Fitness -----------------------------------------------------------------

@Composable
private fun FitnessScreen(onBack: () -> Unit) = ConceptScaffold("Fitness", "Today", onBack) {
    var tab by remember { mutableStateOf(0) }
    var sets by remember { mutableStateOf(3) }
    PillTabs(listOf("Day", "Week"), selected = tab, onSelect = { tab = it })
    Card { ActivityRings(listOf(0.82f, 0.64f, 0.5f)) }
    GlassStepper(value = sets, onValueChange = { sets = it }, label = "Sets", range = 1..10)
    val minutes = 14 * sets
    if (tab == 0) {
        MetricTile(R.drawable.ic_fitness_center, "Workout", "$minutes", "minutes today", MaterialTheme.colorScheme.secondaryContainer, unit = "min")
    } else {
        MetricTile(R.drawable.ic_fitness_center, "Workout", "${minutes * 5}", "minutes this week", MaterialTheme.colorScheme.secondaryContainer, unit = "min", trend = listOf(0.3f, 0.5f, 0.4f, 0.8f, 0.6f, 0.9f, 0.7f))
    }
}

// 7. Banking -------------------------------------------------------------

@Composable
private fun BankingScreen(onBack: () -> Unit) = ConceptScaffold("Accounts", "Updated just now", onBack) {
    var tab by remember { mutableStateOf(0) }
    var account by remember { mutableStateOf(0) }
    var open by remember { mutableStateOf<Pair<String, String>?>(null) }
    GlassSegmented(listOf("Checking", "Savings"), selected = account, onSelect = { account = it })
    val balance = listOf("$4,812.40", "$18,060.00")[account]
    MetricTile(R.drawable.ic_payments, "Balance", balance, listOf("Checking", "Savings")[account], MaterialTheme.colorScheme.primaryContainer, trend = listOf(0.4f, 0.45f, 0.38f, 0.6f, 0.55f, 0.7f, 0.66f))
    PillTabs(listOf("Recent", "Upcoming"), selected = tab, onSelect = { tab = it })
    val current = open
    if (current != null) {
        GlassAlertDialog(onDismissRequest = { open = null }, title = current.first, text = { Text(current.second) }, buttons = {
            GlassButton("Done", onClick = { open = null }, modifier = Modifier.fillMaxWidth())
        })
    }
    Card {
        if (tab == 0) {
            ChatListRow("Coffee Co.", "Card payment", "−$4.50", onClick = { open = "Coffee Co." to "Card payment, 18:20, Rua Augusta. Categorised as Food & drink." })
            ChatListRow("Salary", "Deposit", "+$2,100.00", onClick = { open = "Salary" to "Deposit from Harbour Ltd, 28 Dec. Goes to Checking." })
            ChatListRow("Rent", "Scheduled 1 Feb", "−$1,250.00", onClick = { open = "Rent" to "Scheduled transfer on 1 Feb to Lake Lettings. You can edit or cancel it." })
        } else {
            ChatListRow("Rent", "1 Feb · Checking", "−$1,250.00", onClick = { open = "Rent" to "Scheduled transfer on 1 Feb to Lake Lettings." })
            ChatListRow("Gym", "3 Feb · Checking", "−$39.00", onClick = { open = "Gym" to "Monthly membership, charged on 3 Feb." })
        }
    }
}

// 8. Hotel -----------------------------------------------------------------

@Composable
private fun HotelScreen(onBack: () -> Unit) = ConceptScaffold("Stays", "Lisbon · 2 nights", onBack) {
    var guests by remember { mutableStateOf(2) }
    var price by remember { mutableStateOf(0.5f) }
    ExpressiveHero(eyebrow = "Featured", headline = "River view suite", supporting = "Breakfast included")
    GlassSlider(value = price, onValueChange = { price = it }, label = "Max price", valueText = "€${(120 + price * 200).toInt()}")
    GlassStepper(value = guests, onValueChange = { guests = it }, label = "Guests", range = 1..6)
    var room by remember { mutableStateOf(2) }
    GlassSegmented(listOf("Standard", "River view", "Suite"), selected = room, onSelect = { room = it })
    AvailabilityCard(slots = listOf(true, true, false, true, false, true, true))
    val plan = listOf(
        Triple("Standard", "€109", listOf("Queen bed", "Wi-Fi")),
        Triple("River view", "€159", listOf("River view", "Wi-Fi", "Breakfast")),
        Triple("Suite", "€189", listOf("River view", "Breakfast", "Late checkout")),
    )[room]
    PlanCard(title = plan.first, price = plan.second, period = "night", features = plan.third, onChoose = {}, highlighted = true, cta = "Book ${plan.first.lowercase()}")
}

// 9. Music -------------------------------------------------------------------

@Composable
private fun MusicScreen(onBack: () -> Unit) = ConceptScaffold("Now playing", "Glass Harbour", onBack) {
    var position by remember { mutableStateOf(0.3f) }
    var mode by remember { mutableStateOf(0) }
    ExpressiveHero(eyebrow = "Playing", headline = "Glass Harbour", supporting = "Noor Vale")
    GlassSlider(value = position, onValueChange = { position = it }, label = "Position", valueText = "1:21")
    GlassSegmented(listOf("Repeat", "Shuffle", "Radio"), selected = mode, onSelect = { mode = it })
    Card { MusicQueue(nowPlaying = "Glass Harbour", artist = "Noor Vale", upcoming = listOf("Low Sun", "Tidewater")) }
}

// 10. Chat ---------------------------------------------------------------------

@Composable
private fun ChatScreen(onBack: () -> Unit) = ConceptScaffold("Maya", "Active now", onBack) {
    var draft by remember { mutableStateOf("") }
    val sent = remember { mutableStateListOf<String>() }
    MessageBubble("Are we still on for Saturday?", mine = false, time = "18:02")
    MessageBubble("Yes! Bringing the big thermos", mine = true, time = "18:04")
    sent.forEach { MessageBubble(it, mine = true, time = "now") }
    ChatInputBar(value = draft, onValueChange = { draft = it }, onSend = { if (draft.isNotBlank()) { sent.add(draft.trim()); draft = "" } })
}

// 11. Calendar ----------------------------------------------------------------

@Composable
private fun CalendarScreen(onBack: () -> Unit) = ConceptScaffold("Calendar", "This week", onBack) {
    val notice = remember { mutableStateOf<Pair<String, String>?>(null) }
    ConceptNotice(notice)
    var day by remember { mutableStateOf(0) }
    GlassSegmented(listOf("Mon", "Tue", "Wed", "Thu", "Fri"), selected = day, onSelect = { day = it })
    val slots = listOf(
        listOf(true, false, true, true, false, false, true, true),
        listOf(false, true, true, false, true, true, false, true),
        listOf(true, true, false, false, true, true, true, false),
        listOf(false, false, true, true, true, false, true, true),
        listOf(true, true, true, false, false, true, true, true),
    )[day]
    AvailabilityCard(slots = slots)
    val agenda = listOf(
        listOf("Standup" to "09:30 · 15 min", "Lunch with Sam" to "12:30 · Cafe Lis"),
        listOf("Design review" to "11:00 · 45 min", "Gym" to "18:00 · 1 h"),
        listOf("Dentist" to "08:45 · 1 h", "Budget" to "15:00 · 30 min"),
        listOf("Team sync" to "10:00 · 30 min"),
        listOf("Plan the trip" to "14:00 · 1 h", "Drinks" to "19:30 · late"),
    )[day]
    Card {
        agenda.forEachIndexed { i, (title, detail) -> ChatListRow(title, detail, if (i == 0) "Next" else "", onClick = { notice.value = title to detail }) }
    }
}

// 12. Recipes ------------------------------------------------------------------

@Composable
private fun RecipesScreen(onBack: () -> Unit) = ConceptScaffold("Recipes", "Dinner for four", onBack) {
    val notice = remember { mutableStateOf<Pair<String, String>?>(null) }
    ConceptNotice(notice)
    var servings by remember { mutableStateOf(4) }
    var pick by remember { mutableStateOf(setOf("Vegetarian")) }
    Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        listOf("Vegetarian", "Quick", "Gluten free").forEach { label ->
            GlassChip(label, selected = label in pick, onSelectedChange = { on -> pick = if (on) pick + label else pick - label })
        }
    }
    GlassStepper(value = servings, onValueChange = { servings = it }, label = "Servings", range = 1..12)
    Card { ChatListRow("Lemon pasta", "20 min · easy", "★ 4.8", onClick = { notice.value = "Lemon pasta" to "20 min, easy. Saved to this week's plan." }) }
}

// 13. Weather ----------------------------------------------------------------

@Composable
private fun WeatherScreen(onBack: () -> Unit) = ConceptScaffold("Weather", "Lake district", onBack) {
    var unit by remember { mutableStateOf(0) }
    ExpressiveHero(eyebrow = "Now", headline = "14°", supporting = "Light rain from 17:00")
    PillTabs(listOf("°C", "°F"), selected = unit, onSelect = { unit = it })
    Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        MetricTile(R.drawable.ic_rainy, "Rain", "70", "chance today", MaterialTheme.colorScheme.tertiaryContainer, Modifier.weight(1f), unit = "%", trend = listOf(0.1f, 0.2f, 0.35f, 0.5f, 0.7f, 0.7f, 0.9f))
        MetricTile(R.drawable.ic_waves, "Wind", "12", "gusts 20", MaterialTheme.colorScheme.secondaryContainer, Modifier.weight(1f), unit = "km/h")
    }
}

// 14. Pharmacy -----------------------------------------------------------------

@Composable
private fun PharmacyScreen(onBack: () -> Unit) = ConceptScaffold("Prescriptions", "2 ready", onBack) {
    Card {
        OrderTracking(buildTrackSteps(listOf("Received", "Filling", "Ready", "Collected"), listOf("Mon", "Tue", null, null), lastDoneIndex = 1))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
        MetricTile(R.drawable.ic_favorite, "Refills", "2", "left", MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f))
    }
    EmptyState(R.drawable.ic_shield, "Nothing else due", "We will tell you when the next refill is ready.", actionLabel = "Set reminder", onAction = {})
}

// 15. Parking ------------------------------------------------------------------

@Composable
private fun ParkingScreen(onBack: () -> Unit) = ConceptScaffold("Parking", "Zone B · 2 h", onBack) {
    val notice = remember { mutableStateOf<Pair<String, String>?>(null) }
    ConceptNotice(notice)
    var hours by remember { mutableStateOf(2) }
    GlassStepper(value = hours, onValueChange = { hours = it }, label = "Hours", range = 1..8)
    Card { OrderSummary(listOf(OrderLine("Parking, $hours h", 450L * hours)), taxCents = 0) }
    GlassButton("Pay and park", onClick = { notice.value = "Paid" to "Parking paid for 2 h. Receipt sent to your email." }, modifier = Modifier.fillMaxWidth())
}

val concepts: List<Concept> = listOf(
    Concept("delivery", "Delivery", "Track an order and its courier") { DeliveryScreen(it) },
    Concept("glucose", "Glucose", "A reading, a range, a target") { GlucoseScreen(it) },
    Concept("airline", "Flights", "Seats, cabin and bags") { AirlineScreen(it) },
    Concept("checkout", "Checkout", "Summary, payment and a buy bar") { CheckoutScreen(it) },
    Concept("ride", "Ride", "Search, pick a tier, request") { RideScreen(it) },
    Concept("fitness", "Fitness", "Rings, sets and a day total") { FitnessScreen(it) },
    Concept("banking", "Accounts", "Balance and a transaction list") { BankingScreen(it) },
    Concept("hotel", "Stays", "Search, price, availability, rooms") { HotelScreen(it) },
    Concept("music", "Music", "Now playing and the queue") { MusicScreen(it) },
    Concept("chat", "Chat", "Bubbles and a composer") { ChatScreen(it) },
    Concept("calendar", "Calendar", "Week strip and availability") { CalendarScreen(it) },
    Concept("recipes", "Recipes", "Filters, servings and a list") { RecipesScreen(it) },
    Concept("weather", "Weather", "Hero reading and a few numbers") { WeatherScreen(it) },
    Concept("pharmacy", "Prescriptions", "Order status and a refill") { PharmacyScreen(it) },
    Concept("parking", "Parking", "Duration and pay") { ParkingScreen(it) },
)

/** The hub: pick a concept, the concept opens full screen, back returns here. */
@Composable
fun ConceptHub(onOpenGallery: () -> Unit) {
    var open by remember { mutableStateOf<Concept?>(null) }
    val current = open
    if (current != null) {
        current.screen { open = null }
    } else {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                contentPadding = PaddingValues(start = Space.Roomy, end = Space.Roomy, top = Space.Vast + Space.Broad, bottom = Space.Vast + Space.Ledge),
                verticalArrangement = Arrangement.spacedBy(Space.Small),
            ) {
                items(concepts) { c ->
                    GlassPanel(style = GlassRole.PANEL, modifier = Modifier.fillMaxWidth(), onClick = { open = c }, contentAlignment = Alignment.CenterStart) {
                        Column(Modifier.padding(Space.Roomy)) {
                            Text(c.title, style = MaterialTheme.typography.titleMedium)
                            Text(c.pitch, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            GlassTopBar(
                title = "Concept apps",
                subtitle = "${concepts.size} in one app",
                actions = listOf(GlassAction(R.drawable.ic_palette, "Glass gallery", onClick = onOpenGallery)),
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}
