package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MultiRomDateFormatter
import com.example.model.RomBrand
import com.example.model.RomInspection
import com.example.model.VmInstance
import com.example.ui.theme.TextMuted
import java.util.Locale
import java.util.UUID

@Composable
fun CreateVmDialog(
    initialInspection: RomInspection?,
    onDismiss: () -> Unit,
    onConfirm: (VmInstance) -> Unit,
) {
    var selectedBrand by remember(initialInspection) {
        mutableStateOf(initialInspection?.detectedBrand ?: RomBrand.XIAOMI)
    }
    var vmName by remember(initialInspection) {
        mutableStateOf(
            initialInspection?.fileName?.substringBeforeLast('.')?.take(22)
                ?: "${selectedBrand.osName} VM",
        )
    }
    var androidVer by remember(initialInspection) {
        mutableStateOf(initialInspection?.detectedVersion ?: selectedBrand.defaultVersion)
    }
    var ramGb by remember { mutableFloatStateOf(6f) }
    var storageGb by remember { mutableFloatStateOf(64f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_create_vm_title),
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.label_select_brand),
                    fontSize = 12.sp,
                    color = TextMuted,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(RomBrand.entries) { brand ->
                        FilterChip(
                            selected = selectedBrand == brand,
                            onClick = {
                                selectedBrand = brand
                                if (initialInspection == null) {
                                    vmName = "${brand.osName} VM"
                                    androidVer = brand.defaultVersion
                                }
                            },
                            label = { Text(brand.osName, fontSize = 12.sp) },
                            modifier = Modifier.testTag("brand_chip_${brand.name.lowercase(Locale.US)}"),
                        )
                    }
                }
                OutlinedTextField(
                    value = vmName,
                    onValueChange = { vmName = it },
                    label = { Text(stringResource(R.string.label_vm_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vm_name_input"),
                )
                OutlinedTextField(
                    value = androidVer,
                    onValueChange = { androidVer = it },
                    label = { Text(stringResource(R.string.label_rom_version)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vm_version_input"),
                )
                Text("RAM cấu hình hồ sơ: ${ramGb.toInt()} GB", fontSize = 12.sp)
                Slider(
                    value = ramGb,
                    onValueChange = { ramGb = it },
                    valueRange = 2f..12f,
                    steps = 9,
                )
                Text("Bộ nhớ cấu hình hồ sơ: ${storageGb.toInt()} GB", fontSize = 12.sp)
                Slider(
                    value = storageGb,
                    onValueChange = { storageGb = it },
                    valueRange = 16f..256f,
                    steps = 7,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        VmInstance(
                            id = UUID.randomUUID().toString(),
                            name = vmName.trim().ifEmpty { "${selectedBrand.osName} VM" },
                            brand = selectedBrand,
                            androidVersion = androidVer.trim().ifEmpty { selectedBrand.defaultVersion },
                            ramGb = ramGb.toInt(),
                            storageGb = storageGb.toInt(),
                            romFileName = initialInspection?.fileName
                                ?: "profile_${selectedBrand.name.lowercase(Locale.US)}.vm",
                            romSizeText = initialInspection?.sizeFormatted ?: "Hồ sơ mẫu",
                            romHashPreview = initialInspection?.sha256Prefix
                                ?: "PROFILE-${selectedBrand.name.take(4)}",
                            romFormat = initialInspection?.detectedFormat ?: "Profile UI Simulator",
                            compatibilityNote = initialInspection?.compatibilitySummary
                                ?: "Chạy môi trường mô phỏng cô lập riêng biệt.",
                            darkMode = true,
                            notes = "",
                            createdAt = MultiRomDateFormatter.currentDateLabel(),
                        ),
                    )
                },
                modifier = Modifier.testTag("confirm_create_vm_button"),
            ) {
                Text(stringResource(R.string.dialog_create_vm_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_create_vm_button"),
            ) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}
