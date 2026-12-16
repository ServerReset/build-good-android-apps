package com.lordreset.fnb58.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.R
import com.lordreset.fnb58.ui.components.AnimatedSlider
import com.lordreset.fnb58.ui.components.ExtendedFab
import com.lordreset.fnb58.ui.components.GlassAlertDialog
import com.lordreset.fnb58.ui.components.PressGrowthGroup
import com.lordreset.fnb58.ui.components.SkeletonBox
import com.lordreset.fnb58.ui.components.InfoTag
import com.lordreset.fnb58.ui.components.LocalGlassHazeState
import com.lordreset.fnb58.ui.components.MorphButton
import com.lordreset.fnb58.ui.components.MorphIconButton
import com.lordreset.fnb58.ui.components.PrimaryAction
import com.lordreset.fnb58.ui.components.PrimaryFab
import com.lordreset.fnb58.ui.components.SettingSwitchRow
import com.lordreset.fnb58.ui.components.SliderEnds
import com.lordreset.fnb58.ui.components.StudioTextField
import com.lordreset.fnb58.ui.theme.TileShape

/**
 * Component gallery (owner directive 2026-12-15): every standard component
 * the app ships, live and tappable in one scroll. Hidden entry: tap the
 * Settings version line 7 times. Everything here is the real component —
 * no mocks — so overnight polish happens against shipping code.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ComponentsGalleryScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onToast: (String) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val hazeState = LocalGlassHazeState.current
    var glassOn by remember { mutableStateOf(true) }
    var fabState by remember { mutableIntStateOf(0) }
    var chipIndex by remember { mutableIntStateOf(0) }
    var switchA by remember { mutableStateOf(true) }
    var switchB by remember { mutableStateOf(false) }
    var volts by remember { mutableFloatStateOf(20f) }
    var text by remember { mutableStateOf("") }
    var seg by remember { mutableIntStateOf(1) }
    var splitResult by remember { mutableStateOf("nothing tapped yet") }
    var menuOpen by remember { mutableStateOf(false) }
    var tabIndex by remember { mutableIntStateOf(0) }
    var range by remember { mutableStateOf(10f..30f) }
    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var checked by remember { mutableStateOf(true) }
    var radio by remember { mutableIntStateOf(0) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    val dateState = rememberDatePickerState()
    val timeState = rememberTimePickerState(initialHour = 9, initialMinute = 30, is24Hour = false)
    var showDrawer by remember { mutableStateOf(false) }
    var fabMenuOpen by remember { mutableStateOf(false) }
    var standaloneMenu by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
    Column(
        modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MorphButton(
                onClick = onBack,
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) { Text("Back") }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Components", style = MaterialTheme.typography.headlineSmall)
                Text("Live gallery — tap everything", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }

        GallerySection("Buttons") {
            MorphButton(onClick = {}) { Text("Filled") }
            MorphButton(
                onClick = {}, containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) { Text("Tonal") }
            MorphButton(
                onClick = {}, containerColor = androidx.compose.ui.graphics.Color.Transparent,
                activeContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                border = BorderStroke(1.dp, colors.outline),
                contentColor = colors.primary,
            ) { Text("Outlined") }
            MorphButton(
                onClick = {}, containerColor = androidx.compose.ui.graphics.Color.Transparent,
                activeContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = colors.primary,
            ) { Text("Text") }
            MorphButton(onClick = {}, enabled = false) { Text("Disabled") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MorphIconButton(onClick = {}, description = "Filled icon") {
                    Icon(painterResource(R.drawable.ic_flash_on), null)
                }
                MorphIconButton(onClick = {}, description = "Danger icon", filled = true, danger = true) {
                    Icon(painterResource(R.drawable.ic_stop), null)
                }
                BadgedBox(badge = { Badge { Text("3") } }) {
                    MorphIconButton(onClick = {}, description = "Badged") {
                        Icon(painterResource(R.drawable.ic_thermostat), null)
                    }
                }
            }
        }

        GallerySection("FABs — tap the FAB to cycle pair/record/stop") {
            SettingSwitchRow(
                icon = R.drawable.ic_flash_on, title = "Liquid glass",
                subtitle = "Applies to both FABs below", checked = glassOn,
                onCheckedChange = { glassOn = it },
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PrimaryFab(
                    primary = PrimaryAction(
                        icon = listOf(R.drawable.ic_bluetooth_searching, R.drawable.ic_fiber_manual_record, R.drawable.ic_stop)[fabState],
                        label = listOf("Pair", "Record", "Stop")[fabState],
                        onClick = { fabState = (fabState + 1) % 3 },
                    ),
                    glassFab = glassOn,
                    hazeState = if (glassOn) hazeState else null,
                )
                ExtendedFab(
                    primary = PrimaryAction(
                        icon = R.drawable.ic_fiber_manual_record, label = "Start logging",
                        onClick = { fabState = (fabState + 1) % 3 },
                    ),
                    glass = glassOn,
                    hazeState = if (glassOn) hazeState else null,
                )
            }
        }

        GallerySection("Chips & tags") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("QC2", "QC3", "FCP").forEachIndexed { i, label ->
                    FilterChip(
                        selected = chipIndex == i,
                        onClick = { chipIndex = i },
                        label = { Text(label) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text("Assist") })
                InfoTag("Live", R.drawable.ic_flash_on)
                InfoTag("USB", R.drawable.ic_usb)
            }
        }

        GallerySection("Switches & slider") {
            SettingSwitchRow(
                icon = R.drawable.ic_thermostat, title = "Temperature tint",
                subtitle = "Value colors follow the gradient", checked = switchA,
                onCheckedChange = { switchA = it },
            )
            SettingSwitchRow(
                icon = R.drawable.ic_flash_on, title = "Haptics",
                subtitle = null, checked = switchB,
                onCheckedChange = { switchB = it },
            )
            Text("VOLTAGE  ${volts.toInt()} V", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            AnimatedSlider(
                value = volts, onValueChange = { volts = it },
                valueRange = 0f..50f, steps = 49,
                modifier = Modifier.fillMaxWidth(),
            )
            SliderEnds("0 V", "50 V")
        }

        GallerySection("Text field") {
            StudioTextField(
                value = text, onValueChange = { text = it },
                label = "Device name", placeholder = "FNB58-XXXXXX",
                modifier = Modifier.fillMaxWidth(),
            )
        }

        GallerySection("Progress") {
            LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CircularWavyProgressIndicator()
                Text("Streaming…", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
        GallerySection("Segmented (PressGrowthGroup)") {
            PressGrowthGroup(Modifier.fillMaxWidth(), wrap = false, collapseTogether = true) {
                listOf("Day", "Week", "Month").forEachIndexed { i, label ->
                    toggleItem(
                        checked = seg == i,
                        label = label,
                        onSelect = { seg = i },
                        weight = 1f,
                    )
                }
            }
            Text("Selected: ${listOf("Day", "Week", "Month")[seg]}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }

        GallerySection("Split button + menu") {
            Box {
                SplitButtonLayout(
                    leadingButton = {
                        SplitButtonDefaults.LeadingButton(onClick = { splitResult = "Pair tapped" }) {
                            Text("Pair")
                        }
                    },
                    trailingButton = {
                        SplitButtonDefaults.TrailingButton(onClick = { menuOpen = true }) {
                            Icon(painterResource(R.drawable.ic_expand_more), null, Modifier.size(20.dp))
                        }
                    },
                )
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("USB meters") },
                        onClick = { splitResult = "USB meters"; menuOpen = false },
                    )
                    DropdownMenuItem(
                        text = { Text("Demo meter") },
                        onClick = { splitResult = "Demo meter"; menuOpen = false },
                    )
                }
            }
            Text(splitResult, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }

        GallerySection("Tabs (stock, in-page sub-navigation)") {
            TabRow(selectedTabIndex = tabIndex) {
                listOf("Overview", "Readings", "Events").forEachIndexed { i, label ->
                    Tab(
                        selected = tabIndex == i,
                        onClick = { tabIndex = i },
                        text = { Text(label) },
                    )
                }
            }
            Text("Tab ${tabIndex + 1} of 3", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }

        GallerySection("Range slider (stock)") {
            Text("Range ${range.start.toInt()}–${range.endInclusive.toInt()} V", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            RangeSlider(
                value = range,
                onValueChange = { range = it },
                valueRange = 0f..50f,
                steps = 49,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        GallerySection("Dialog & sheet") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MorphButton(onClick = { showDialog = true }) { Text("Open dialog") }
                MorphButton(
                    onClick = { showSheet = true },
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) { Text("Open sheet") }
            }
        }

        GallerySection("Skeleton loading") {
            SkeletonBox(Modifier.fillMaxWidth().height(20.dp))
            SkeletonBox(Modifier.fillMaxWidth(0.7f).height(20.dp))
            SkeletonBox(Modifier.fillMaxWidth().height(72.dp))
        }


        GallerySection("Selection (stock checkbox & radio)") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = checked, onCheckedChange = { checked = it })
                Text("Sync on connect", style = MaterialTheme.typography.bodyMedium)
            }
            listOf("USB", "Bluetooth LE", "Demo").forEachIndexed { i, label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = radio == i, onClick = { radio = i })
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        GallerySection("Pickers (stock date & time)") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MorphButton(onClick = { showDate = true }) { Text("Date") }
                MorphButton(
                    onClick = { showTime = true },
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) { Text("Time") }
            }
            val dateText = dateState.selectedDateMillis?.let { ms ->
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }.format(java.util.Date(ms))
            } ?: "none picked"
            Text("Date: $dateText", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Text("Time: %02d:%02d".format(timeState.hour, timeState.minute), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }

        GallerySection("Toast (app ToastState)") {
            MorphButton(onClick = { onToast("Gallery toast — fired live") }) { Text("Fire toast") }
        }

        GallerySection("FAB menu (custom pattern)") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (fabMenuOpen) {
                        MorphIconButton(onClick = { onToast("USB meters") }, description = "USB meters", filled = true) {
                            Icon(painterResource(R.drawable.ic_usb), null)
                        }
                        MorphIconButton(onClick = { onToast("Demo meter") }, description = "Demo meter", filled = true) {
                            Icon(painterResource(R.drawable.ic_flash_on), null)
                        }
                    }
                    ExtendedFab(
                        primary = PrimaryAction(
                            icon = R.drawable.ic_flash_on,
                            label = if (fabMenuOpen) "Close" else "Actions",
                            onClick = { fabMenuOpen = !fabMenuOpen },
                        ),
                        glass = glassOn,
                        hazeState = if (glassOn) hazeState else null,
                    )
                }
            }
        }

        GallerySection("Standalone menu") {
            Box {
                MorphButton(
                    onClick = { standaloneMenu = true },
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) { Text("Open menu") }
                DropdownMenu(expanded = standaloneMenu, onDismissRequest = { standaloneMenu = false }) {
                    DropdownMenuItem(text = { Text("Export CSV") }, onClick = { onToast("Export CSV"); standaloneMenu = false })
                    DropdownMenuItem(text = { Text("Share…") }, onClick = { onToast("Share"); standaloneMenu = false })
                    DropdownMenuItem(text = { Text("Delete") }, onClick = { onToast("Delete"); standaloneMenu = false })
                }
            }
        }

        GallerySection("Navigation drawer (stock)") {
            MorphButton(onClick = { showDrawer = true }) { Text("Open drawer") }
        }

        Spacer(Modifier.height(24.dp))

        if (showDialog) {
            GlassAlertDialog(
                onDismissRequest = { showDialog = false },
                title = "Delete this log?",
                text = { Text("Demo dialog through the app DialogLayer host, with the pop motion and scrim.") },
                buttons = {
                    MorphButton(
                        onClick = { showDialog = false },
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    ) { Text("Delete") }
                    MorphButton(
                        onClick = { showDialog = false },
                        containerColor = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) { Text("Cancel") }
                },
            )
        }
        if (showSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState,
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Sheet content", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Stock ModalBottomSheet demo — drag down or tap Close.", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    MorphButton(onClick = { showSheet = false }) { Text("Close") }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        if (showDate) {
            DatePickerDialog(
                onDismissRequest = { showDate = false },
                confirmButton = {
                    TextButton(onClick = { showDate = false }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDate = false }) { Text("Cancel") }
                },
            ) {
                DatePicker(state = dateState)
            }
        }
        if (showTime) {
            TimePickerDialog(
                onDismissRequest = { showTime = false },
                confirmButton = {
                    TextButton(onClick = { showTime = false }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showTime = false }) { Text("Cancel") }
                },
                title = { Text("Select time") },
            ) {
                TimePicker(state = timeState)
            }
        }
    }
        if (showDrawer) {
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            androidx.compose.runtime.LaunchedEffect(Unit) { drawerState.open() }
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    androidx.compose.material3.Surface(
                        Modifier.fillMaxHeight().width(300.dp),
                        color = colors.surfaceContainerLow,
                    ) {
                    Column(Modifier.statusBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Drawer", style = MaterialTheme.typography.titleMedium)
                        NavigationDrawerItem(
                            label = { Text("Meter") }, selected = true,
                            onClick = { showDrawer = false },
                        )
                        NavigationDrawerItem(
                            label = { Text("Settings") }, selected = false,
                            onClick = { showDrawer = false },
                        )
                    }
                    }
                },
            ) {
                androidx.compose.material3.Surface(Modifier.fillMaxSize(), color = colors.surface) {
                    Column(Modifier.statusBarsPadding().padding(20.dp)) {
                        Text("Content behind the drawer", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        MorphButton(onClick = { showDrawer = false }) { Text("Close drawer") }
                    }
                }
            }
        }
    }
}

@Composable
private fun GallerySection(title: String, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurfaceVariant)
    androidx.compose.material3.Surface(shape = TileShape, color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}
