package dev.danielc.fudge.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.danielc.fudge.BackgroundViewModel
import dev.danielc.fudge.Device
import dev.danielc.fudge.ModuleManifest
import dev.danielc.fudge.ModuleProperty
import dev.danielc.fudge.PakStorageType
import dev.danielc.fudge.StorageInfo
import dev.danielc.fudge.WebViewHTML
import dev.danielc.fudge.Widget
import dev.danielc.fudge.longToFileSize
import dev.danielc.fudge.ui.DynamicScaffold
import dev.danielc.fudge.ui.DynamicScaffoldNavBarItem
import dev.danielc.fudge.ui.IntGridGraph
import dev.danielc.fudge.ui.PreviewPixel9ProDark
import dev.danielc.fudge.ui.theme.FudgeRippleConfig
import dev.danielc.fudge.ui.theme.FudgeTheme
import dev.danielc.fudge.ui.theme.errorButtonColors
import fantasyfudge.app.generated.resources.Res
import fantasyfudge.app.generated.resources.baseline_settings_24
import fantasyfudge.app.generated.resources.baseline_terminal_24
import fantasyfudge.app.generated.resources.baseline_usb_24
import fantasyfudge.app.generated.resources.disconnect
import fantasyfudge.app.generated.resources.execute
import fantasyfudge.app.generated.resources.firmware_version
import fantasyfudge.app.generated.resources.outline_arrow_forward_24
import fantasyfudge.app.generated.resources.outline_battery_android_0_24
import fantasyfudge.app.generated.resources.outline_battery_android_frame_1_24
import fantasyfudge.app.generated.resources.outline_battery_android_frame_2_24
import fantasyfudge.app.generated.resources.outline_battery_android_frame_3_24
import fantasyfudge.app.generated.resources.outline_battery_android_frame_4_24
import fantasyfudge.app.generated.resources.outline_battery_android_frame_5_24
import fantasyfudge.app.generated.resources.outline_battery_android_frame_6_24
import fantasyfudge.app.generated.resources.outline_battery_android_frame_full_24
import fantasyfudge.app.generated.resources.outline_bluetooth_24
import fantasyfudge.app.generated.resources.outline_close_24
import fantasyfudge.app.generated.resources.outline_developer_board_24
import fantasyfudge.app.generated.resources.outline_device_thermostat_24
import fantasyfudge.app.generated.resources.outline_home_24
import fantasyfudge.app.generated.resources.outline_humidity_percentage_24
import fantasyfudge.app.generated.resources.outline_lightbulb_2_24
import fantasyfudge.app.generated.resources.outline_numbers_24
import fantasyfudge.app.generated.resources.outline_photo_library_24
import fantasyfudge.app.generated.resources.outline_refresh_24
import fantasyfudge.app.generated.resources.outline_save_24
import fantasyfudge.app.generated.resources.outline_sd_card_24
import fantasyfudge.app.generated.resources.outline_sim_card_download_24
import fantasyfudge.app.generated.resources.outline_smart_display_24
import fantasyfudge.app.generated.resources.outline_wifi_24
import fantasyfudge.app.generated.resources.save
import fantasyfudge.app.generated.resources.saved
import fantasyfudge.app.generated.resources.terminal_command
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.round
import kotlin.time.Duration.Companion.milliseconds

data class DashboardState(
    val widgets: List<Widget> = emptyList(),
    val batteryLevelMain: Int? = null,
    val batteryLevelLeft: Int? = null,
    val batteryLevelRight: Int? = null,
    val nameOfDevice: String? = null,
    val temperatureCenticelsius: Int? = null,
    val humidityPercentage: Int? = null,
    val firmwareVersion: String? = null,
    // TODO: This is never set
    val connectionType: ModuleManifest.Transport? = null,
    val isSaved: Boolean = false,
)

open class DashboardModel(
    val manifest: ModuleManifest,
    initialState: DashboardState? = null,
    val storageDevices: StateFlow<List<StorageInfo>>,
): BackgroundViewModel() {
    private val _state = MutableStateFlow(initialState ?: DashboardState())
    val state = _state.asStateFlow()
    val paneStatusMap = MutableStateFlow<Map<String, Float>>(emptyMap())

    open suspend fun propChanged(pane: Widget) {}
    open fun disconnect() {}
    open fun runCommand(line: String) {}
    open fun save() {}
    open suspend fun onStorageDeviceClicked(name: String) {}

    fun setSaved() { _state.update { it.copy(isSaved = true) } }
    fun setProperty(type: ModuleProperty, value: String) {
        scope.launch(Dispatchers.IO) {
            _state.update { currentState ->
                when (type) {
                    ModuleProperty.NAME_OF_DEVICE -> currentState.copy(nameOfDevice = value)
                    ModuleProperty.FIRMWARE_VERSION -> currentState.copy(firmwareVersion = value)
                    else -> currentState
                }
            }
        }
    }
    fun setProperty(type: ModuleProperty, value: Int) {
        scope.launch(Dispatchers.IO) {
            _state.update { currentState ->
                when (type) {
                    ModuleProperty.TEMPERATURE -> currentState.copy(temperatureCenticelsius = value)
                    ModuleProperty.HUMIDITY -> currentState.copy(humidityPercentage = value)
                    ModuleProperty.BATTERY_LEFT -> currentState.copy(batteryLevelLeft = value)
                    ModuleProperty.BATTERY_MAIN -> currentState.copy(batteryLevelMain = value)
                    ModuleProperty.BATTERY_RIGHT -> currentState.copy(batteryLevelRight = value)
                    else -> currentState
                }
            }
        }
    }
    fun setDashboardPane(pane: Widget) {
        scope.launch(Dispatchers.IO) {
            _state.update { currentState ->
                val existing = currentState.widgets.find { it.args.name == pane.args.name }
                val list = currentState.widgets.toMutableList()
                if (existing != null) {
                    list[currentState.widgets.indexOf(existing)] = pane
                    currentState.copy(widgets = list)
                } else {
                    currentState.copy(widgets = list + pane)
                }
            }
        }
    }
    fun updateSettingPane(pane: Widget) {
        scope.launch(Dispatchers.IO) {
            setDashboardPane(pane)
            propChanged(pane)
        }
    }
}

data class PaneState(
    val color: PaneState.Color = PaneState.Color.SECONDARY,
    val text: String? = null,
    val icon: DrawableResource? = null,
    val onClick: () -> Unit = {},
    val content: (@Composable () -> Unit)? = null,
    val fillMaxWidth: Boolean = false,
    val progress: Float? = null
) {
    enum class Color {
        PRIMARY,
        SECONDARY,
        TERTIARY,
        ERROR,
        NEUTRAL,
    }
}


@PreviewPixel9ProDark
@Composable
private fun PreviewDashboardCamera() {
    val manifest = ModuleManifest(name = "Fujifilm", targets = listOf(ModuleManifest.Target(deviceId = Device.PROFESSIONAL_CAMERA)))
    var state by remember { mutableStateOf(
        DashboardModel(manifest, DashboardState(
            nameOfDevice = "Fujifilm X-T5",
            batteryLevelMain = 48,
            firmwareVersion = "4.31",
            widgets = listOf(
                Widget.Button(Widget.Properties("x", "Foo")),
                Widget.BooleanWidget(Widget.Properties("x", "Foo"), value = true),
                Widget.MarkdownWidget(Widget.Properties("sts", "Status"), "Hello", true))
        ), storageDevices = MutableStateFlow(listOf(StorageInfo(
            storageName = "Card 1",
            nFiles = 320,
            sizeBytes = 64000000000L,
            usedBytes = 30000000000L
        ), StorageInfo(
            storageName = "Card 2",
            nFiles = 67,
            sizeBytes = 128000000000L,
            usedBytes = 30000000000L
        ))).asStateFlow())
    ) }
    return FudgeTheme {
        DynamicScaffold(topBar = {}, navBarItems = listOf(
            DynamicScaffoldNavBarItem(label = { Text("Dashboard") }, onClick = {}, icon = { Icon(painterResource(Res.drawable.outline_home_24), contentDescription = null) }, selected = true),
            DynamicScaffoldNavBarItem(label = { Text("Gallery") }, onClick = {}, icon = { Icon(painterResource(Res.drawable.outline_photo_library_24), contentDescription = null) }, selected = false),
            DynamicScaffoldNavBarItem(label = { Text("Liveview") }, onClick = {}, icon = { Icon(painterResource(Res.drawable.outline_smart_display_24), contentDescription = null) }, selected = false),
        )) { innerPadding ->
            Dashboard(Modifier.padding(innerPadding), state)
        }
    }
}

private fun budsState(): DashboardModel {
    val manifest = ModuleManifest(name = "CMF Nothing", description = "Supports", targets = listOf(ModuleManifest.Target(deviceId = Device.EARBUDS)))
    return DashboardModel(manifest, DashboardState(
        nameOfDevice = "CMF Buds Pro 2",
        firmwareVersion = "5.0",
        batteryLevelMain = 50,
        batteryLevelLeft = 20,
        batteryLevelRight = 70,
        widgets = listOf(
            Widget.BooleanWidget(
                Widget.Properties("ll", "Low Lag Mode"),
                value = true
            ),
            Widget.BooleanWidget(
                Widget.Properties("be", "Bass Enhancement"),
                value = false
            ),
//            Widget.IntSetting(
//               Widget.Properties("st", "Something"),
//                value = 123
//            ),
            Widget.ComboboxWidget(
                Widget.Properties("temp", "Noise Cancelling"),
                index = 0,
                options = listOf("Adaptive")
            ),
//            Widget.Graph(
//                Widget.Properties("temp", "Graph"),
//                points = intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 8, 7, 6, 5, 4, 5, 7, 8, 5)
//            ),
        )
    ), storageDevices = MutableStateFlow(emptyList<StorageInfo>()).asStateFlow())
}

//@PreviewPixel9ProDark
@Composable
private fun PreviewDashboardBuds() {
    var state by remember { mutableStateOf(budsState()) }
    return FudgeTheme {
        Scaffold(
            content = { innerPadding ->
                Dashboard(Modifier.padding(innerPadding), state)
            }
        )
    }
}

@Composable fun BoxScope.PaneProgressbar(progress: Float) {
    Box(Modifier.fillMaxWidth().align(Alignment.BottomStart).background(MaterialTheme.colorScheme.inversePrimary)) {
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(5.dp))
    }
}

@Composable
private fun DashboardPane(modifier: Modifier = Modifier, bg: Color, fg: Color, onClick: () -> Unit, progress: Float? = null, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalRippleConfiguration provides if (bg == MaterialTheme.colorScheme.surfaceContainer) LocalRippleConfiguration.current else FudgeRippleConfig(Color.White)) {
        Box(
            modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .indication(
                indication = ripple(),
                interactionSource = remember { MutableInteractionSource() }
            )
        ) {
            content()
            progress?.let {
                PaneProgressbar(it)
            }
        }
    }
}

private fun getBatteryStatusIcon(percent: Int): DrawableResource {
    return when (percent) {
        0 -> Res.drawable.outline_battery_android_0_24
        in 1..13 -> Res.drawable.outline_battery_android_frame_1_24
        in 14..44 -> Res.drawable.outline_battery_android_frame_2_24
        in 45..58 -> Res.drawable.outline_battery_android_frame_3_24
        in 59..72 -> Res.drawable.outline_battery_android_frame_4_24
        in 73..86 -> Res.drawable.outline_battery_android_frame_5_24
        in 87..99 -> Res.drawable.outline_battery_android_frame_6_24
        100 -> Res.drawable.outline_battery_android_frame_full_24
        else -> Res.drawable.outline_battery_android_0_24
    }
}

data class PaneBatteryStatus(
    val name: String,
    val percent: Int,
)

private fun BatteryListPane(batteries: List<PaneBatteryStatus>): PaneState {
    return PaneState(PaneState.Color.NEUTRAL, content = {
        Text("Battery Status", color = MaterialTheme.colorScheme.onSurface)
        Row(Modifier.fillMaxWidth()) {
            for (b in batteries) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(painterResource(getBatteryStatusIcon(b.percent)), contentDescription = null)
                    Text("${b.percent}%", style = MaterialTheme.typography.labelSmall)
                    Text(b.name, style = MaterialTheme.typography.labelSmall, fontStyle = FontStyle.Italic)
                }
            }
        }
    })
}

@Composable
private fun SettingsDialog(model: DashboardModel, close: () -> Unit = {}) {
    Dialog(onDismissRequest = {
        close()
    }) {
        Card(modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.5f), shape = RoundedCornerShape(16.dp),) {
            Column(Modifier
                .fillMaxSize()
                .padding(10.dp)) {
                var terminalCommand by remember { mutableStateOf("help") }
                TextField(
                    leadingIcon = {
                        Icon(painterResource(Res.drawable.baseline_terminal_24), contentDescription = null)
                    },
                    value = terminalCommand,
                    onValueChange = { terminalCommand = it },
                    label = { Text(stringResource(Res.string.terminal_command)) }
                )
                Button(onClick = {model.runCommand(terminalCommand)}) {
                    Text(stringResource(Res.string.execute))
                }
            }
        }
    }
}

@Composable
private fun DropdownDialog(close: () -> Unit = {}, comboboxSetting: Widget.ComboboxWidget, onSelect: (Int) -> Unit = {}) {
    Dialog(onDismissRequest = {
        close()
    }) {
        Card(modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.5f)) {
            Text(comboboxSetting.args.title, modifier = Modifier.padding(10.dp))
            LazyColumn {
                itemsIndexed(comboboxSetting.options) { i, item ->
                    Box(Modifier
                        .fillMaxWidth()
                        .clickable(onClick = {
                            onSelect(i)
                        })
                        .background(
                            if (i == comboboxSetting.index) MaterialTheme.colorScheme.surfaceContainer.copy(
                                0.5f
                            ) else MaterialTheme.colorScheme.surfaceContainer
                        )) {
                        Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewPane(state: DashboardState, model: DashboardModel, showSettings: () -> Unit) {
    Box(modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                state.nameOfDevice?.let { name ->
                    if (model.manifest.targets.isNotEmpty())
                        Icon(
                            painter = painterResource(model.manifest.targets[0].deviceId.getIcon()),
                            contentDescription = null
                        )
                    Text(
                        name,
                        fontSize = 25.sp,
                        modifier = Modifier.padding(5.dp)
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, alignment = Alignment.End)) {
                    state.batteryLevelMain?.let {
                        Icon(
                            painter = painterResource(getBatteryStatusIcon(it)),
                            contentDescription = null,
                        )
                    }
                    val icon = when (state.connectionType) {
                        ModuleManifest.Transport.BLUETOOTH -> Res.drawable.outline_bluetooth_24
                        ModuleManifest.Transport.USB -> Res.drawable.baseline_usb_24
                        else -> Res.drawable.outline_wifi_24
                    }
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                    )
                }
            }
            if (state.firmwareVersion != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(painter = painterResource(Res.drawable.outline_developer_board_24), contentDescription = null)
                    Text(stringResource(Res.string.firmware_version, state.firmwareVersion))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(onClick = showSettings) {
                    Icon(painterResource(Res.drawable.baseline_settings_24), contentDescription = null)
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = { model.save() }, modifier = Modifier, enabled = !state.isSaved) {
                    Icon(painterResource(Res.drawable.outline_save_24), contentDescription = null)
                    Spacer(Modifier.width(2.dp))
                    Text(if (state.isSaved) stringResource(Res.string.saved) else stringResource(Res.string.save))
                }
                Button(onClick = { model.disconnect() }, modifier = Modifier, colors = errorButtonColors()) {
                    Icon(painterResource(Res.drawable.outline_close_24), contentDescription = null)
                    Spacer(Modifier.width(2.dp))
                    Text(stringResource(Res.string.disconnect))
                }
            }
        }
    }
}

@Composable
private fun CardPane(e: StorageInfo, model: DashboardModel) {
    Box(Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        .clickable(onClick = { CoroutineScope(Dispatchers.IO).launch { model.onStorageDeviceClicked(e.storageName) } })
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(Modifier.padding(5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (e.type == PakStorageType.PAK_LIVE_QUEUE) {
                    Icon(painterResource(Res.drawable.outline_sim_card_download_24), contentDescription = null)
                } else {
                    Icon(painterResource(Res.drawable.outline_sd_card_24), contentDescription = null)
                }
                Text(e.storageName)
                Spacer(Modifier.weight(1f))
                if (e.sizeBytes != null && e.usedBytes != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(progress = { e.usedBytes.toFloat() / e.sizeBytes })
                        val percent = ((e.usedBytes.toFloat() / e.sizeBytes) * 100).toInt()
                        Text(
                            "${percent}% of ${longToFileSize(e.sizeBytes)} used",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                if (e.currentStatus != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(e.currentStatus, fontStyle = FontStyle.Italic, textAlign = TextAlign.Center)
                        if (e.currentProgress != null) LinearProgressIndicator(progress = { e.currentProgress.toFloat() / 100 })
                    }
                }
            }
            Text("${e.nFiles} files")
            //Text("7 downloaded")
        }
    }
}

@Composable
private fun RenderPanes(model: DashboardModel, panes: List<PaneState>) {
    val storageDevices by model.storageDevices.collectAsStateWithLifecycle()
    fun processDashboardItems(items: List<PaneState>): List<Pair<PaneState, PaneState?>> {
        val rows = mutableListOf<Pair<PaneState, PaneState?>>()
        val pendingHalves = mutableListOf<PaneState>()

        fun flushHalves() {
            if (pendingHalves.size == 2) {
                rows.add(Pair(pendingHalves[0], pendingHalves[1]))
                pendingHalves.clear()
            } else if (pendingHalves.size == 1) {
                rows.add(Pair(pendingHalves[0], null))
                pendingHalves.clear()
            }
        }

        for (item in items) {
            if (item.fillMaxWidth) {
                flushHalves()
                rows.add(Pair(item, null))
            } else {
                pendingHalves.add(item)
                if (pendingHalves.size == 2) {
                    flushHalves()
                }
            }
        }
        flushHalves()
        return rows
    }

    val rows = remember(panes) { processDashboardItems(panes) }

    @Composable
    fun RenderPane(pane: PaneState, modifier: Modifier = Modifier) {
        var bg: Color
        var fg: Color
        when (pane.color) {
            PaneState.Color.PRIMARY -> {
                bg = MaterialTheme.colorScheme.primary
                fg = MaterialTheme.colorScheme.onPrimary
            }
            PaneState.Color.SECONDARY -> {
                bg = MaterialTheme.colorScheme.secondary
                fg = MaterialTheme.colorScheme.onSecondary
            }
            PaneState.Color.ERROR -> {
                bg = MaterialTheme.colorScheme.error
                fg = MaterialTheme.colorScheme.onError
            }
            PaneState.Color.NEUTRAL -> {
                bg = MaterialTheme.colorScheme.surfaceContainer
                fg = MaterialTheme.colorScheme.onSurface
            }
            PaneState.Color.TERTIARY -> {
                bg = MaterialTheme.colorScheme.tertiary
                fg = MaterialTheme.colorScheme.onTertiary
            }
        }
        DashboardPane(
            modifier.fillMaxHeight(),
            bg = bg,
            fg = fg,
            progress = pane.progress,
            onClick = pane.onClick,
            content = {
                if (pane.content == null) {
                    Row(Modifier.fillMaxSize().padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        if (pane.icon != null) {
                            Icon(
                                painter = painterResource(pane.icon),
                                contentDescription = null,
                                tint = fg,
                            )
                        }
                        Text(pane.text.orEmpty(), color = fg)
                    }
                } else {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        pane.content()
                    }
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = {
            items(storageDevices) {
                CardPane(it, model)
            }
            items(rows) { (left, right) ->
                if (right == null) {
                    RenderPane(left, Modifier.fillMaxWidth())
                } else {
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RenderPane(left, Modifier.weight(1f))
                        RenderPane(right, Modifier.weight(1f))
                    }
                }
            }
        }
    )
}

@Composable
fun Dashboard(modifier: Modifier = Modifier, model: DashboardModel) {
    val state by model.state.collectAsStateWithLifecycle()
    var showSettings by remember { mutableStateOf(false) }
    var selectedDropdown by remember { mutableStateOf<Widget.ComboboxWidget?>(null) }
    val statusMap by model.paneStatusMap.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    if (showSettings) {
        SettingsDialog(model, close = {
            showSettings = false
        })
    }
    selectedDropdown?.let { setting ->
        DropdownDialog({
            selectedDropdown = null
        }, setting, { i ->
            model.updateSettingPane(setting.copy(index = i))
            coroutineScope.launch {
                delay(150.milliseconds)
                selectedDropdown = null
            }
        })
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Column(
            modifier = modifier
                .padding(10.dp)
                .widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OverviewPane(state, model, { showSettings = true })
            val panes = mutableListOf<PaneState>()

            val batteries = mutableListOf<PaneBatteryStatus>()
            state.batteryLevelLeft?.let { level -> batteries.add(PaneBatteryStatus("Left", level)) }
            state.batteryLevelMain?.let { level -> batteries.add(PaneBatteryStatus("Base", level)) }
            state.batteryLevelRight?.let { level ->  batteries.add(PaneBatteryStatus("Right", level)) }
            if (batteries.size > 1) panes += BatteryListPane(batteries)

            state.temperatureCenticelsius?.let { temp ->
                panes += PaneState(PaneState.Color.NEUTRAL, content = {
                    Row(Modifier.fillMaxWidth()) {
                        Icon(painterResource(Res.drawable.outline_device_thermostat_24), contentDescription = null)
                        Text("Temperature", color = MaterialTheme.colorScheme.onSurface)
                    }
                    val c = temp.toFloat() / 100
                    Text("${round(c * 100.0) / 100.0} C / ${round((c * 1.8 + 32) * 100.0) / 100.0} F")
                })
            }

            state.humidityPercentage?.let { humid ->
                panes += PaneState(PaneState.Color.NEUTRAL, content = {
                    Row(Modifier.fillMaxWidth()) {
                        Icon(painterResource(Res.drawable.outline_humidity_percentage_24), contentDescription = null)
                        Text("Humidity", color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text("${humid.toFloat() / 100.0}%")
                })
            }

            for (pane in state.widgets) {
                panes += when (pane) {
                    is Widget.BooleanWidget -> {
                        PaneState(PaneState.Color.NEUTRAL, content = {
                            Text(pane.args.title, style = MaterialTheme.typography.titleSmall)
                            Switch(pane.value,
                                onCheckedChange = {
                                    model.updateSettingPane(pane.copy(value = !pane.value))
                                }
                            )
                        })
                    }
                    is Widget.Button -> {
                        PaneState(PaneState.Color.PRIMARY, icon = Res.drawable.outline_lightbulb_2_24, text = pane.args.title, onClick = {
                            model.updateSettingPane(pane)
                        }, progress = statusMap.getOrElse(pane.args.name, { null }))
                    }
                    is Widget.GraphWidget -> {
                        PaneState(PaneState.Color.NEUTRAL, content = {
                            val coords = mutableListOf<Pair<Int, Int>>()
                            for (i in pane.points.indices) coords += Pair(i, pane.points[i])
                            Text(pane.args.title)
                            Box(Modifier.aspectRatio(1f)) {
                                IntGridGraph(coords, Modifier)
                            }
                        }, fillMaxWidth = true)
                    }
                    is Widget.ComboboxWidget -> {
                        PaneState(PaneState.Color.NEUTRAL, content = {
                            Text(pane.args.title, style = MaterialTheme.typography.titleSmall)
                            Row(Modifier
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(10.dp)
                                .fillMaxWidth()) {
                                Text(pane.options[pane.index])
                                Spacer(Modifier.weight(1f))
                                Icon(painterResource(Res.drawable.outline_arrow_forward_24), contentDescription = null)
                            }
                        }, onClick = {
                            selectedDropdown = pane
                        })
                    }
                    is Widget.IntWidget -> {
                        PaneState(PaneState.Color.NEUTRAL, content = {
                            TextField(
                                leadingIcon = {
                                    Icon(painterResource(Res.drawable.outline_numbers_24), contentDescription = null)
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal
                                ),
                                value = pane.value.toString(),
                                onValueChange = { model.updateSettingPane(pane.copy(value = it.toInt())) },
                                label = { Text(pane.args.title) }
                            )
                        })
                    }
                    is Widget.SliderWidget -> {
                        PaneState()
                    }
                    is Widget.MarkdownWidget -> {
                        PaneState(PaneState.Color.NEUTRAL, fillMaxWidth = true, content = {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Text(pane.args.title, modifier = Modifier.align(Alignment.CenterStart), style = MaterialTheme.typography.titleSmall)
                                    if (pane.showRefreshButton) {
                                        IconButton(onClick = { model.updateSettingPane(pane) }, modifier = Modifier.align(Alignment.CenterEnd).size(25.dp)) {
                                            Icon(painterResource(Res.drawable.outline_refresh_24), contentDescription = "Refresh")
                                        }
                                    }
                                }
                                pane.text?.let { text ->
                                    if (LocalInspectionMode.current) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            Text(text, modifier = Modifier.padding(5.dp))
                                        }
                                    } else {
                                        val cssColor = MaterialTheme.colorScheme.onSurface.toArgb().toHexString().substring(2)
                                        val style = """
                                            <style>
                                            body { color: #${cssColor}; background-color: transparent; }
                                            </style>
                                        """.trimIndent()
                                        WebViewHTML("${style}${text}")
                                    }
                                }
                            }
                        }, progress = statusMap.getOrElse(pane.args.name, { null }))
                    }
                }
            }
            RenderPanes(model, panes)
        }
    }
}