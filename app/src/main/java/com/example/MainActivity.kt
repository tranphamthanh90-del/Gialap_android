package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CreateVmDialog
import com.example.ui.screens.HardwareCheckScreen
import com.example.ui.screens.RomInstallerScreen
import com.example.ui.screens.VirtualOsRunnerScreen
import com.example.ui.screens.VmListScreen
import com.example.ui.theme.ChromeTopBar
import com.example.ui.theme.MultiRomTheme
import com.example.ui.theme.TextMuted
import com.example.viewmodel.MultiRomViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            MultiRomTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    MultiRomVmApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiRomVmApp(
    viewModel: MultiRomViewModel = viewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val runningVm = state.activeVm
    if (runningVm != null) {
        VirtualOsRunnerScreen(
            vm = runningVm,
            onUpdateVm = viewModel::updateVm,
            onExit = viewModel::exitVm,
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            fontSize = 11.sp,
                            color = TextMuted,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ChromeTopBar,
                    titleContentColor = Color.White,
                ),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = ChromeTopBar) {
                NavigationBarItem(
                    selected = state.selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = { Icon(Icons.Rounded.Layers, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_vms, state.vms.size)) },
                    modifier = Modifier.testTag("nav_tab_vms"),
                )
                NavigationBarItem(
                    selected = state.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = { Icon(Icons.Rounded.SystemUpdate, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_rom_installer)) },
                    modifier = Modifier.testTag("nav_tab_rom"),
                )
                NavigationBarItem(
                    selected = state.selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = { Icon(Icons.Rounded.Memory, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_hardware)) },
                    modifier = Modifier.testTag("nav_tab_hardware"),
                )
            }
        },
        floatingActionButton = {
            if (state.selectedTab == 0) {
                FloatingActionButton(
                    onClick = { viewModel.openCreateDialog(null) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("create_vm_fab"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_create_vm),
                    )
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (state.selectedTab) {
                0 -> VmListScreen(
                    vms = state.vms,
                    hostCaps = state.hostCapabilities,
                    onBootVm = viewModel::bootVm,
                    onDeleteVm = { target ->
                        viewModel.deleteVm(target)
                        Toast.makeText(
                            context,
                            context.getString(R.string.toast_deleted_vm, target.name),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                )
                1 -> RomInstallerScreen(
                    scanning = state.scanningRom,
                    progress = state.scanProgress,
                    inspection = state.romInspection,
                    onInspectUri = viewModel::inspectRom,
                    onCreateVmFromInspection = { info ->
                        val created = viewModel.createQuickVmFromInspection(info)
                        Toast.makeText(
                            context,
                            context.getString(R.string.toast_created_from_rom, created.brand.osName, info.fileName),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    onOpenCustomCreate = { info ->
                        viewModel.openCreateDialog(info)
                    },
                )
                2 -> HardwareCheckScreen(
                    hostCaps = state.hostCapabilities,
                    vms = state.vms,
                )
            }
        }
    }

    if (state.showCreateDialog) {
        CreateVmDialog(
            initialInspection = state.prefillInspection,
            onDismiss = viewModel::dismissCreateDialog,
            onConfirm = viewModel::addVm,
        )
    }
}
