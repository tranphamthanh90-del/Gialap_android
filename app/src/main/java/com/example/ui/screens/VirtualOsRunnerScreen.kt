package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MultiRomDateFormatter
import com.example.model.RomBrand
import com.example.model.VirtualSubScreen
import com.example.model.VmInstance
import com.example.ui.components.InfoRow
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SlateDivider
import com.example.ui.theme.StatusOkText
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextBody
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun VirtualOsRunnerScreen(
    vm: VmInstance,
    onUpdateVm: (VmInstance) -> Unit,
    onExit: () -> Unit,
) {
    var booting by remember { mutableStateOf(true) }
    var bootProgress by remember { mutableFloatStateOf(0f) }
    var bootLog by remember { mutableStateOf("Đang khởi tạo sandbox hồ sơ...") }
    var showControlCenter by remember { mutableStateOf(false) }
    var subScreen by remember { mutableStateOf(VirtualSubScreen.HOME) }
    var wifiOn by remember { mutableStateOf(true) }
    var btOn by remember { mutableStateOf(true) }
    var airplaneOn by remember { mutableStateOf(false) }
    var flashOn by remember { mutableStateOf(false) }
    var locOn by remember { mutableStateOf(true) }
    var brightness by remember { mutableFloatStateOf(0.8f) }
    var volume by remember { mutableFloatStateOf(0.65f) }

    BackHandler {
        when {
            showControlCenter -> showControlCenter = false
            subScreen != VirtualSubScreen.HOME -> subScreen = VirtualSubScreen.HOME
            else -> onExit()
        }
    }

    LaunchedEffect(vm.id) {
        val steps = listOf(
            0.2f to "Nạp cấu hình phần ảo: RAM ${vm.ramGb} GB / ROM ${vm.storageGb} GB...",
            0.45f to "Áp dụng giao diện hệ máy: ${vm.brand.osName}...",
            0.72f to "Gắn siêu dữ liệu gói: ${vm.romFileName}...",
            0.9f to "Khởi động Launcher & kho ghi chú cô lập...",
            1.0f to "Sẵn sàng!",
        )
        for ((p, msg) in steps) {
            bootProgress = p
            bootLog = msg
            delay(320)
        }
        delay(200)
        booting = false
    }

    if (booting) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF07090E),
                            vm.brand.primaryColor.copy(alpha = 0.25f),
                            Color(0xFF07090E),
                        ),
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp),
            ) {
                Text(
                    text = vm.brand.osName,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = vm.brand.bootTagline,
                    fontSize = 12.sp,
                    color = vm.brand.primaryColor,
                )
                Spacer(Modifier.height(28.dp))
                LinearProgressIndicator(
                    progress = { bootProgress },
                    modifier = Modifier.fillMaxWidth(0.75f),
                    color = vm.brand.primaryColor,
                    trackColor = Color(0xFF1F2937),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = bootLog,
                    fontSize = 11.5.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    val bgBrush = if (vm.darkMode) {
        Brush.verticalGradient(
            listOf(
                vm.brand.primaryColor.copy(alpha = 0.28f),
                Color(0xFF0F172A),
                vm.brand.secondaryColor.copy(alpha = 0.22f),
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                vm.brand.primaryColor.copy(alpha = 0.18f),
                Color(0xFFF1F5F9),
                vm.brand.secondaryColor.copy(alpha = 0.20f),
            ),
        )
    }
    val textColor = if (vm.darkMode) Color.White else Color(0xFF0F172A)
    val mutedColor = if (vm.darkMode) TextSecondary else Color(0xFF475569)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Virtual OS status bar respecting physical system status bar inset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .statusBarsPadding()
                    .minimumInteractiveComponentSize()
                    .clickable { showControlCenter = !showControlCenter }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("vm_status_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${MultiRomDateFormatter.currentTimeLabel()}  •  ${vm.brand.osName} VM",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (wifiOn) {
                        Icon(
                            Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Icon(
                        Icons.Rounded.SignalCellularAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                    Icon(
                        Icons.Rounded.BatteryChargingFull,
                        contentDescription = null,
                        tint = StatusOkText,
                        modifier = Modifier.size(16.dp),
                    )
                    Text("96%", color = Color.White, fontSize = 11.sp)
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (subScreen) {
                    VirtualSubScreen.HOME -> VirtualHomeView(
                        vm = vm,
                        textColor = textColor,
                        mutedColor = mutedColor,
                        onOpenControlCenter = { showControlCenter = true },
                        onToggleDarkMode = { onUpdateVm(vm.copy(darkMode = !vm.darkMode)) },
                        onOpenSubScreen = { subScreen = it },
                        onExit = onExit,
                    )
                    VirtualSubScreen.SETTINGS -> VirtualSettingsView(
                        vm = vm,
                        textColor = textColor,
                        onBack = { subScreen = VirtualSubScreen.HOME },
                        onToggleDarkMode = { onUpdateVm(vm.copy(darkMode = it)) },
                    )
                    VirtualSubScreen.NOTES -> VirtualNotesView(
                        vm = vm,
                        textColor = textColor,
                        onBack = { subScreen = VirtualSubScreen.HOME },
                        onSaveNotes = { onUpdateVm(vm.copy(notes = it)) },
                    )
                    VirtualSubScreen.ROM_INFO -> VirtualRomInfoView(
                        vm = vm,
                        textColor = textColor,
                        onBack = { subScreen = VirtualSubScreen.HOME },
                    )
                }
            }

            // Virtual navigation bar respecting physical gesture/nav bar inset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .navigationBarsPadding()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                IconButton(
                    onClick = {
                        when {
                            showControlCenter -> showControlCenter = false
                            subScreen != VirtualSubScreen.HOME -> subScreen = VirtualSubScreen.HOME
                            else -> onExit()
                        }
                    },
                    modifier = Modifier.testTag("vm_nav_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White,
                    )
                }
                IconButton(
                    onClick = {
                        showControlCenter = false
                        subScreen = VirtualSubScreen.HOME
                    },
                    modifier = Modifier.testTag("vm_nav_home"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = stringResource(R.string.cd_vm_home),
                        tint = Color.White,
                    )
                }
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("vm_nav_power"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = stringResource(R.string.cd_vm_power_off),
                        tint = DangerSoft,
                    )
                }
            }
        }

        AnimatedVisibility(visible = showControlCenter) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .clickable { showControlCenter = false }
                    .statusBarsPadding()
                    .padding(20.dp),
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp)
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF192130)),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${vm.brand.osName} Control Center",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )
                            IconButton(
                                onClick = { showControlCenter = false },
                                modifier = Modifier.testTag("close_control_center_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_close_control_center),
                                    tint = Color.White,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            QuickTile("Wi-Fi", Icons.Rounded.Wifi, wifiOn, vm.brand.primaryColor) {
                                wifiOn = !wifiOn
                            }
                            QuickTile("BT", Icons.Rounded.Bluetooth, btOn, vm.brand.secondaryColor) {
                                btOn = !btOn
                            }
                            QuickTile("Máy bay", Icons.Rounded.AirplanemodeActive, airplaneOn, AmberTertiary) {
                                airplaneOn = !airplaneOn
                            }
                            QuickTile("Đèn", Icons.Rounded.FlashlightOn, flashOn, SuccessGreen) {
                                flashOn = !flashOn
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.BrightnessHigh, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Slider(
                                value = brightness,
                                onValueChange = { brightness = it },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Slider(
                                value = volume,
                                onValueChange = { volume = it },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            QuickTile("Vị trí", Icons.Rounded.LocationOn, locOn, vm.brand.primaryColor) {
                                locOn = !locOn
                            }
                            OutlinedButton(
                                onClick = {
                                    showControlCenter = false
                                    onExit()
                                },
                                modifier = Modifier.testTag("control_center_exit_button"),
                            ) {
                                Icon(
                                    Icons.Rounded.PowerSettingsNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_exit_vm))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualHomeView(
    vm: VmInstance,
    textColor: Color,
    mutedColor: Color,
    onOpenControlCenter: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenSubScreen: (VirtualSubScreen) -> Unit,
    onExit: () -> Unit,
) {
    val launcherApps = listOf(
        Triple("Cài đặt", Icons.Rounded.Settings, VirtualSubScreen.SETTINGS),
        Triple("Ghi chú VM", Icons.Rounded.Description, VirtualSubScreen.NOTES),
        Triple("Gói ROM", Icons.Rounded.Info, VirtualSubScreen.ROM_INFO),
        Triple("Control", Icons.Rounded.Speed, null),
        Triple("Giao diện", Icons.Rounded.DarkMode, null),
        Triple("Thoát VM", Icons.Rounded.PowerSettingsNew, null),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Black.copy(alpha = if (vm.darkMode) 0.30f else 0.08f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = MultiRomDateFormatter.currentTimeLabel(),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                )
                Text(
                    text = "${vm.name} • ${vm.androidVersion}",
                    fontSize = 13.sp,
                    color = vm.brand.primaryColor,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Nhấn thanh trạng thái ở trên để mở ${vm.brand.osName} Control Center",
                    fontSize = 11.sp,
                    color = mutedColor,
                )
            }
        }

        Spacer(Modifier.height(28.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(launcherApps) { (label, icon, target) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            when (label) {
                                "Control" -> onOpenControlCenter()
                                "Giao diện" -> onToggleDarkMode()
                                "Thoát VM" -> onExit()
                                else -> if (target != null) onOpenSubScreen(target)
                            }
                        }
                        .testTag("vm_app_$label"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(
                                RoundedCornerShape(
                                    when (vm.brand) {
                                        RomBrand.SAMSUNG -> 20.dp
                                        RomBrand.PIXEL -> 29.dp
                                        else -> 16.dp
                                    },
                                ),
                            )
                            .background(
                                Brush.linearGradient(
                                    listOf(vm.brand.primaryColor, vm.brand.secondaryColor),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        color = textColor,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        // Visual sandbox dock matching OS launcher aesthetic
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Black.copy(alpha = 0.28f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                listOf(
                    Icons.Rounded.Call,
                    Icons.Rounded.Message,
                    Icons.Rounded.Language,
                    Icons.Rounded.CameraAlt,
                ).forEach { dockIcon ->
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(dockIcon, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualSettingsView(
    vm: VmInstance,
    textColor: Color,
    onBack: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = textColor,
                )
            }
            Text(
                text = "Giới thiệu thiết bị (${vm.brand.osName})",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textColor,
            )
        }
        Card(colors = CardDefaults.cardColors(containerColor = SlateCardSurface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoRow("Tên máy ảo", vm.name)
                InfoRow("Hệ giao diện", vm.brand.displayName)
                InfoRow("Phiên bản", vm.androidVersion)
                InfoRow("RAM hồ sơ", "${vm.ramGb} GB")
                InfoRow("Bộ nhớ hồ sơ", "${vm.storageGb} GB")
                InfoRow("Tệp ROM gắn", vm.romFileName)
                InfoRow("Tác giả nền tảng", "Trần Phạm Thành")
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = SlateDivider,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Chế độ tối (riêng máy ảo này)",
                        color = Color.White,
                        fontSize = 13.sp,
                    )
                    Switch(
                        checked = vm.darkMode,
                        onCheckedChange = onToggleDarkMode,
                    )
                }
            }
        }
    }
}

@Composable
private fun VirtualNotesView(
    vm: VmInstance,
    textColor: Color,
    onBack: () -> Unit,
    onSaveNotes: (String) -> Unit,
) {
    val context = LocalContext.current
    var draftNote by remember(vm.id) { mutableStateOf(vm.notes) }
    val savedToast = stringResource(R.string.toast_saved_notes, vm.name)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = textColor,
                )
            }
            Text(
                text = "Ghi chú cô lập • ${vm.name}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = textColor,
            )
        }
        OutlinedTextField(
            value = draftNote,
            onValueChange = { draftNote = it },
            label = { Text("Dữ liệu lưu riêng trong máy ảo này") },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("vm_notes_input"),
        )
        Button(
            onClick = {
                onSaveNotes(draftNote)
                Toast.makeText(context, savedToast, Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_vm_notes_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = vm.brand.primaryColor,
                contentColor = Color.White,
            ),
        ) {
            Text(stringResource(R.string.btn_save_vm_notes))
        }
    }
}

@Composable
private fun VirtualRomInfoView(
    vm: VmInstance,
    textColor: Color,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = textColor,
                )
            }
            Text(
                text = "Thông tin gói ROM",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = textColor,
            )
        }
        Card(colors = CardDefaults.cardColors(containerColor = SlateCardSurface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoRow("Tên tệp", vm.romFileName)
                InfoRow("Dung lượng", vm.romSizeText)
                InfoRow("Định dạng", vm.romFormat)
                InfoRow("Mã SHA-256 (16MB)", vm.romHashPreview)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = vm.compatibilityNote.ifEmpty { "Hồ sơ mô phỏng giao diện cục bộ." },
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 17.sp,
                )
            }
        }
    }
}

@Composable
private fun QuickTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable { onClick() },
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (active) accent else Color(0xFF2D3748)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = Color.White)
        }
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = TextBody)
    }
}
