package com.lordreset.fnb58.ui.components

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.hardware.usb.UsbDevice
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.BuildConfig
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.data.DiscoveredDevice
import com.lordreset.fnb58.data.MeterUiState
import com.lordreset.fnb58.data.Source
import com.lordreset.fnb58.data.hasBlePermissions
import com.lordreset.fnb58.ui.theme.StudioShape
import com.lordreset.fnb58.ui.theme.HeroShape
import com.lordreset.fnb58.ui.theme.SmallTileShape
import com.lordreset.fnb58.ui.theme.TileShape

private fun blePermissions(): Array<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

private fun bluetoothEnabled(context: Context) : Boolean = bluetoothEnabledBackend(context = context)

@android.annotation.SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceSheet(ui: MeterUiState, onDismiss: () -> Unit, onStartScan: () -> Unit, onStopScan: () -> Unit, onConnect: (String, String) -> Unit, onConnectDemo: () -> Unit, onDisconnect: () -> Unit, attachedUsbDevices: () -> List<UsbDevice> = { emptyList() }, onConnectUsb: (UsbDevice) -> Unit = {}) = DeviceSheetBackend(ui = ui, onDismiss = onDismiss, onStartScan = onStartScan, onStopScan = onStopScan, onConnect = onConnect, onConnectDemo = onConnectDemo, onDisconnect = onDisconnect, attachedUsbDevices = attachedUsbDevices, onConnectUsb = onConnectUsb)

@Composable
private fun ConnectedCard(ui: MeterUiState, onDisconnect: () -> Unit, onDismiss: () -> Unit) = ConnectedCardBackend(ui = ui, onDisconnect = onDisconnect, onDismiss = onDismiss)

@Composable
private fun PermissionCard(title: String, message: String, actionLabel: String, onAction: () -> Unit) = PermissionCardBackend(title = title, message = message, actionLabel = actionLabel, onAction = onAction)

@Composable
private fun ScanHint(scanning: Boolean) = ScanHintBackend(scanning = scanning)

@Composable
private fun DeviceRow(device: DiscoveredDevice, onConnect: () -> Unit) = DeviceRowBackend(device = device, onConnect = onConnect)

@Composable
private fun UsbDevicesCard(attachedUsbDevices: () -> List<UsbDevice>, onConnectUsb: (UsbDevice) -> Unit) = UsbDevicesCardBackend(attachedUsbDevices = attachedUsbDevices, onConnectUsb = onConnectUsb)

@Composable
private fun DemoCard(onConnectDemo: () -> Unit, connectedAsDemo: Boolean) = DemoCardBackend(onConnectDemo = onConnectDemo, connectedAsDemo = connectedAsDemo)

/** Case-insensitive substring filter over device name + address; blank query returns all. */
internal fun filterDevices(devices: List<DiscoveredDevice>, query: String) : List<DiscoveredDevice> = filterDevicesBackend(devices = devices, query = query)

@Composable
private fun NoDevicesMatch(query: String, onClear: () -> Unit) = NoDevicesMatchBackend(query = query, onClear = onClear)

// Backends: the bodies behind the one-line presets above.

@Composable
fun DeviceSheetBackend(ui: MeterUiState, onDismiss: () -> Unit, onStartScan: () -> Unit, onStopScan: () -> Unit, onConnect: (String, String) -> Unit, onConnectDemo: () -> Unit, onDisconnect: () -> Unit, attachedUsbDevices: () -> List<UsbDevice>, onConnectUsb: (UsbDevice) -> Unit) {
    val dialogHost = LocalDialogHost.current
    DisposableEffect(dialogHost) {
        if (dialogHost != null) dialogHost.sheetWindowsOpen++
        onDispose { if (dialogHost != null) dialogHost.sheetWindowsOpen-- }
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var granted by remember { mutableStateOf(hasBlePermissions(context)) }
    var btOn by remember { mutableStateOf(bluetoothEnabled(context)) }
    var showAll by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted = hasBlePermissions(context)
        if (granted) {
            if (bluetoothEnabled(context)) {
                btOn = true
                onStartScan()
            } else {
                runCatching { context.startActivity(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) }
            }
        }
    }
    val enableBtLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        btOn = bluetoothEnabled(context)
        if (btOn && granted) onStartScan()
    }

    LaunchedEffect(Unit) {
        if (ui.source == null) {
            if (!granted) {
                permissionLauncher.launch(blePermissions())
            } else if (!btOn) {
                runCatching { enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) }
            } else {
                onStartScan()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
    ) {
        GlassSheetShell(fallbackColor = colors.surfaceContainerLow) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.Wide)
                .padding(bottom = 30.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrandMark(size = 34.dp)
                Spacer(Modifier.width(Space.Compact))
                Column(Modifier.weight(1f)) {
                    Text("Pair FNB tester", style = MaterialTheme.typography.headlineSmall)
                    Text("Find and pair your real meter over Bluetooth LE", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(Space.Roomy))

            if (ui.source != null) {
                ConnectedCard(ui = ui, onDisconnect = onDisconnect, onDismiss = onDismiss)
                Spacer(Modifier.height(Space.Roomy))
            }

            UsbDevicesCard(
                attachedUsbDevices = attachedUsbDevices,
                onConnectUsb = onConnectUsb,
            )
            Spacer(Modifier.height(Space.Roomy))

            when {
                    !granted -> PermissionCard(
                        title = "Bluetooth permission needed",
                        message = "Android requires Nearby devices permission to scan for and talk to your FNB meter. Nothing leaves the phone.",
                        actionLabel = "Allow Bluetooth",
                        onAction = { permissionLauncher.launch(blePermissions()) },
                    )
                    !btOn -> PermissionCard(
                        title = "Bluetooth is off",
                        message = "Turn Bluetooth on so the app can find your FNB meter.",
                        actionLabel = "Turn on Bluetooth",
                        onAction = { runCatching { enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)) } },
                    )
                    else -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Nearby meters", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            if (ui.scan.scanning) {
                                CircularWavyProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = colors.primary,
                                    trackColor = colors.surfaceContainerHighest,
                                )
                                Spacer(Modifier.width(Space.Small))
                                Text("Scanning…", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                                Spacer(Modifier.width(Space.Small))
                                MorphButton(
                                    onClick = onStopScan,
                                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                                    activeContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                                    border = androidx.compose.foundation.BorderStroke(Space.Hairline, colors.outlineVariant),
                                    contentColor = colors.primary,
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Space.Roomy, vertical = Space.Small),
                                ) { Text("Stop") }
                            } else {
                                MorphButton(
                                    onClick = onStartScan,
                                    containerColor = colors.secondaryContainer,
                                    activeContainerColor = colors.secondaryContainer,
                                    contentColor = colors.onSecondaryContainer,
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Space.Roomy, vertical = Space.Small),
                                ) {
                                    Icon(painterResource(R.drawable.ic_refresh), null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(Space.Cozy))
                                    Text("Scan")
                                }
                            }
                        }
                        if (!ui.scan.error.isNullOrBlank()) {
                            Spacer(Modifier.height(Space.Compact))
                            Surface(shape = MaterialTheme.shapes.medium, color = colors.errorContainer, contentColor = colors.onErrorContainer) {
                                Row(Modifier.padding(Space.Medium), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(painterResource(R.drawable.ic_warning), null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(Space.Small))
                                    Text(ui.scan.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    if (!hasBlePermissions(context) || !bluetoothEnabled(context)) {
                                        Text(
                                            "Fix",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable {
                                                runCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }
                                            }.padding(Space.Cozy),
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(Space.Medium))
                        androidx.compose.material3.SearchBar(
                            inputField = {
                                androidx.compose.material3.SearchBarDefaults.InputField(
                                    query = query,
                                    onQueryChange = { query = it },
                                    onSearch = { query = it },
                                    expanded = false,
                                    onExpandedChange = {},
                                    placeholder = { Text("Filter by name or address") },
                                    leadingIcon = { Icon(painterResource(R.drawable.ic_search), null, Modifier.size(22.dp)) },
                                    trailingIcon = {
                                        if (query.isNotEmpty()) {
                                            MorphIconButton(onClick = { query = "" }, description = "Clear search") {
                                                Icon(painterResource(R.drawable.ic_close), null, Modifier.size(Space.Wide))
                                            }
                                        }
                                    },
                                )
                            },
                            expanded = false,
                            onExpandedChange = {},
                            modifier = Modifier.fillMaxWidth(),
                        ) { }
                        Spacer(Modifier.height(Space.Compact))
                        val fnbDevices = ui.scan.devices.filter { it.isFnb }
                        val otherDevices = ui.scan.devices.filterNot { it.isFnb }
                        val filtering = query.isNotBlank()
                        val visibleDevices = if (filtering) {
                            filterDevices(fnbDevices + otherDevices, query)
                        } else if (showAll) {
                            fnbDevices + otherDevices
                        } else {
                            fnbDevices
                        }
                        if (filtering) {
                            Text(
                                "${visibleDevices.size} match${if (visibleDevices.size == 1) "" else "es"} for \u201C$query\u201D",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = Space.Small),
                            )
                        }
                        if (visibleDevices.isEmpty()) {
                            if (filtering) {
                                NoDevicesMatch(query = query, onClear = { query = "" })
                            } else {
                                ScanHint(scanning = ui.scan.scanning)
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(Space.Compact)) {
                                visibleDevices.forEach { device ->
                                    DeviceRow(device = device, onConnect = { onConnect(device.address, device.name) })
                                }
                            }
                        }
                        if (!filtering && otherDevices.isNotEmpty()) {
                            MorphButton(onClick = { showAll = !showAll }, modifier = Modifier.padding(top = Space.Snug), containerColor = androidx.compose.ui.graphics.Color.Transparent, activeContainerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = colors.primary, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Space.Medium, vertical = Space.Cozy)) {
                                Icon(
                                    painterResource(if (showAll) R.drawable.ic_expand_more else R.drawable.ic_chevron_right),
                                    null,
                                    Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(Space.Cozy))
                                Text(
                                    if (showAll) "Hide other nearby BLE devices"
                                    else "Show ${otherDevices.size} other nearby BLE device${if (otherDevices.size == 1) "" else "s"}",
                                )
                            }
                        }
                        Spacer(Modifier.height(Space.Small))
                    }
                }

            if (BuildConfig.DEBUG) {
                DemoCard(onConnectDemo = onConnectDemo, connectedAsDemo = ui.source == Source.DEMO)
                Spacer(Modifier.height(Space.Trim))
            }
            Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh) {
                Row(Modifier.padding(Space.Medium), verticalAlignment = Alignment.Top) {
                    Icon(painterResource(R.drawable.ic_info), null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
                    Spacer(Modifier.width(Space.Small))
                    Text(
                        "For Bluetooth models: USB data mode and BLE streaming cannot run at once — if the meter isn't listed, unplug its PC cable, wake its screen, and scan again.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun ConnectedCardBackend(ui: MeterUiState, onDisconnect: () -> Unit, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = TileShape, color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
        Column(Modifier.padding(Space.Roomy)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = if (ui.source == Source.DEMO) R.drawable.ic_play_circle else R.drawable.ic_bluetooth,
                    container = colors.onSecondaryContainer.copy(alpha = 0.12f),
                    content = colors.onSecondaryContainer,
                )
                Spacer(Modifier.width(Space.Medium))
                Column(Modifier.weight(1f)) {
                    Text("Connected · ${ui.source?.label ?: "Meter"}", style = MaterialTheme.typography.labelMedium)
                    Text(ui.deviceName.ifBlank { "FNB meter" }, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(ui.phase.label, style = MaterialTheme.typography.bodySmall, color = colors.onSecondaryContainer.copy(alpha = 0.78f))
                }
            }
            Spacer(Modifier.height(Space.Medium))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Compact)) {
                MorphButton(onClick = onDisconnect, modifier = Modifier.weight(1f), containerColor = androidx.compose.ui.graphics.Color.Transparent, activeContainerColor = androidx.compose.ui.graphics.Color.Transparent, border = androidx.compose.foundation.BorderStroke(Space.Hairline, colors.outlineVariant), contentColor = colors.primary) {
                    Icon(painterResource(R.drawable.ic_link_off), null, Modifier.size(18.dp))
                    Spacer(Modifier.width(Space.Cozy))
                    Text("Disconnect")
                }
                MorphButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Done")
                }
            }
        }
    }
}

@Composable
private fun PermissionCardBackend(title: String, message: String, actionLabel: String, onAction: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = TileShape, color = colors.surfaceContainerHigh) {
        Column(Modifier.padding(18.dp)) {
            IconBadge(R.drawable.ic_bluetooth_searching)
            Spacer(Modifier.height(Space.Medium))
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(Space.Snug))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Trim))
            MorphButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
private fun ScanHintBackend(scanning: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = TileShape, color = colors.surfaceContainerLowest) {
        Column(Modifier.fillMaxWidth().padding(Space.Wide), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(72.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (scanning) {
                    ContainedLoadingIndicator(
                        modifier = Modifier.size(Space.Broad),
                        containerColor = colors.onPrimaryContainer.copy(alpha = 0.10f),
                        indicatorColor = colors.onPrimaryContainer,
                    )
                } else {
                    Icon(painterResource(R.drawable.ic_radar), null, Modifier.size(34.dp), tint = colors.onPrimaryContainer)
                }
            }
            Spacer(Modifier.height(Space.Medium))
            Text(
                if (scanning) "Listening for FNB advertisements…" else "No meters found yet",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(Space.Snug))
            Text(
                if (scanning) "Keep the meter awake and within a few metres." else "Tap Scan to look again, or try the demo below.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DeviceRowBackend(device: DiscoveredDevice, onConnect: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    // BLOO list-row press feedback: shape/color morph on press (corners
    // tighten 16dp -> 12dp, fill deepens toward primaryContainer).
    val rowInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val rowPress by expressivePressFraction(rowInteraction, true)
    val rowShape = RoundedCornerShape(
        androidx.compose.ui.unit.lerp(Space.Roomy, Space.Medium, rowPress),
    )
    val rowBase = if (device.isFnb) colors.primaryContainer.copy(alpha = 0.55f) else colors.surfaceContainerLowest
    val rowColor = androidx.compose.ui.graphics.lerp(rowBase, colors.primaryContainer.copy(alpha = 0.8f), rowPress)
    Surface(
        onClick = onConnect,
        interactionSource = rowInteraction,
        shape = rowShape,
        color = rowColor,
        modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
    ) {
        Row(Modifier.fillMaxWidth().padding(Space.Trim), verticalAlignment = Alignment.CenterVertically) {
            IconBadge(
                icon = R.drawable.ic_bluetooth,
                container = if (device.isFnb) colors.primary else colors.surfaceContainerHighest,
                content = if (device.isFnb) colors.onPrimary else colors.onSurfaceVariant,
                size = Space.Gap,
            )
            Spacer(Modifier.width(Space.Medium))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(device.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (device.isFnb) {
                        Spacer(Modifier.width(Space.Cozy))
                        Surface(shape = CircleShape, color = colors.primary, contentColor = colors.onPrimary) {
                            Text("FNB", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = Space.Cozy, vertical = Space.Hairline))
                        }
                    }
                }
                Text(device.address, style = MaterialTheme.typography.bodySmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace), color = colors.onSurfaceVariant)
            }
            SignalBars(rssi = device.rssi)
            Spacer(Modifier.width(Space.Small))
            MorphButton(
                onClick = onConnect,
                containerColor = colors.secondaryContainer,
                activeContainerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Space.Roomy, vertical = Space.Small),
            ) { Text("Pair") }
        }
    }
}

@Composable
private fun UsbDevicesCardBackend(attachedUsbDevices: () -> List<UsbDevice>, onConnectUsb: (UsbDevice) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var refreshTick by remember { mutableStateOf(0) }
    val devices = remember(refreshTick) { runCatching { attachedUsbDevices() }.getOrDefault(emptyList()) }
    Surface(shape = TileShape, color = colors.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(Space.Roomy)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(R.drawable.ic_usb, size = Space.Gap)
                Spacer(Modifier.width(Space.Medium))
                Column(Modifier.weight(1f)) {
                    Text("USB", style = MaterialTheme.typography.titleMedium)
                    Text("FNB58 · FNB48P/S · FNB48 · C1 · FNAC-28 over USB HID", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                MorphButton(
                    onClick = { refreshTick++ },
                    containerColor = colors.secondaryContainer,
                    activeContainerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Space.Roomy, vertical = Space.Small),
                ) {
                    Icon(painterResource(R.drawable.ic_refresh), null, Modifier.size(Space.Roomy))
                    Spacer(Modifier.width(Space.Cozy))
                    Text("Refresh")
                }
            }
            Spacer(Modifier.height(Space.Medium))
            if (devices.isEmpty()) {
                Text(
                    "No FNB meter attached over USB. Plug one in with a USB host (OTG) cable, then Refresh. Android will ask permission before Studio opens it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                devices.forEach { device ->
                    val model = com.lordreset.fnb58.data.FnbModel.forUsb(device.vendorId, device.productId) ?: com.lordreset.fnb58.data.FnbModel.forUsbName(runCatching { device.productName }.getOrNull(), runCatching { device.manufacturerName }.getOrNull())
                    Surface(
                        onClick = { onConnectUsb(device) },
                        shape = SmallTileShape,
                        color = colors.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth().padding(bottom = Space.Small).pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Row(Modifier.fillMaxWidth().padding(Space.Medium), verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(R.drawable.ic_usb, container = colors.primary, content = colors.onPrimary, size = Space.Gap)
                            Spacer(Modifier.width(Space.Medium))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    model?.displayName ?: runCatching { device.productName }.getOrNull() ?: "FNB meter",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    "%04X:%04X".format(device.vendorId, device.productId),
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            MorphButton(
                                onClick = { onConnectUsb(device) },
                                containerColor = colors.secondaryContainer,
                                activeContainerColor = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer,
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Space.Roomy, vertical = Space.Small),
                            ) { Text("Connect") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoCardBackend(onConnectDemo: () -> Unit, connectedAsDemo: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = HeroShape, color = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(R.drawable.ic_play_circle, container = colors.onTertiaryContainer.copy(alpha = 0.12f), content = colors.onTertiaryContainer, size = Space.Gap)
                Spacer(Modifier.width(Space.Medium))
                Column(Modifier.weight(1f)) {
                    Text("No meter on the desk?", style = MaterialTheme.typography.titleMedium)
                    Text("Drive a simulated FNB58 through the real wire protocol.", style = MaterialTheme.typography.bodySmall, color = colors.onTertiaryContainer.copy(alpha = 0.8f))
                }
            }
            Spacer(Modifier.height(Space.Medium))
            MorphButton(
                onClick = onConnectDemo,
                modifier = Modifier.fillMaxWidth(),
                containerColor = colors.onTertiaryContainer.copy(alpha = 0.12f),
                activeContainerColor = colors.onTertiaryContainer.copy(alpha = 0.12f),
                contentColor = colors.onTertiaryContainer,
            ) {
                Icon(painterResource(R.drawable.ic_play_circle), null, Modifier.size(18.dp))
                Spacer(Modifier.width(Space.Cozy))
                Text(if (connectedAsDemo) "Restart demo meter" else "Explore demo meter")
            }
        }
    }
}

@Composable
private fun NoDevicesMatchBackend(query: String, onClear: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = TileShape, color = colors.surfaceContainerLowest) {
        Column(Modifier.fillMaxWidth().padding(Space.Wide), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(painterResource(R.drawable.ic_search), null, Modifier.size(34.dp), tint = colors.onSurfaceVariant)
            Spacer(Modifier.height(Space.Compact))
            Text("No devices match \u201C$query\u201D", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(Space.Snug))
            Text(
                "Try a different name fragment or address, or clear the search.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(Space.Small))
            MorphButton(onClick = onClear, containerColor = androidx.compose.ui.graphics.Color.Transparent, activeContainerColor = androidx.compose.ui.graphics.Color.Transparent, contentColor = colors.primary) { Text("Clear search") }
        }
    }
}

// Backends: the bodies behind the one-line presets above.

private fun bluetoothEnabledBackend(context: Context) : Boolean {
    val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    return manager.adapter?.isEnabled == true
}

internal fun filterDevicesBackend(devices: List<DiscoveredDevice>, query: String) : List<DiscoveredDevice> {
    val q = query.trim()
    if (q.isEmpty()) return devices
    return devices.filter {
        it.name.contains(q, ignoreCase = true) || it.address.contains(q, ignoreCase = true)
    }
}
