package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.RomInspection
import com.example.ui.components.InfoRow
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextBody
import com.example.ui.theme.TextMuted

@Composable
fun RomInstallerScreen(
    scanning: Boolean,
    progress: Float,
    inspection: RomInspection?,
    onInspectUri: (Uri) -> Unit,
    onCreateVmFromInspection: (RomInspection) -> Unit,
    onOpenCustomCreate: (RomInspection) -> Unit,
) {
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onInspectUri(uri)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
                border = BorderStroke(1.dp, SlateOutline),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = CopperPrimary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.rom_installer_title),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.rom_installer_desc),
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 17.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { picker.launch(arrayOf("*/*")) },
                        enabled = !scanning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pick_rom_button"),
                    ) {
                        Icon(Icons.Rounded.Folder, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (scanning) R.string.btn_scanning_rom else R.string.btn_pick_rom,
                            ),
                        )
                    }

                    if (scanning) {
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            inspection?.let { info ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
                    border = BorderStroke(1.dp, info.detectedBrand.primaryColor.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("rom_inspection_card"),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (info.isStockVendorRom) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (info.isStockVendorRom) AmberTertiary else SuccessGreen,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.rom_inspection_result_title),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        InfoRow("Tên tệp", info.fileName)
                        InfoRow("Dung lượng", info.sizeFormatted)
                        InfoRow("Định dạng", info.detectedFormat)
                        InfoRow("Hệ máy nhận diện", info.detectedBrand.displayName)
                        InfoRow("Phiên bản", info.detectedVersion)
                        InfoRow("SHA-256 (16MB đầu)", info.sha256Prefix)
                        InfoRow("Số mục ZIP đã quét", "${info.entryCountScanned}")

                        if (info.keyMarkers.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Thành phần phát hiện:",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = TextBody,
                            )
                            info.keyMarkers.forEach { marker ->
                                Text(
                                    text = "• $marker",
                                    fontSize = 11.5.sp,
                                    color = SkySecondary,
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = SlateSurfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = info.compatibilitySummary,
                                modifier = Modifier.padding(10.dp),
                                fontSize = 11.5.sp,
                                color = TextBody,
                                lineHeight = 16.sp,
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onCreateVmFromInspection(info) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_create_vm_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = info.detectedBrand.primaryColor,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(stringResource(R.string.btn_quick_create_vm, info.detectedBrand.osName))
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { onOpenCustomCreate(info) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_create_vm_button"),
                        ) {
                            Text(stringResource(R.string.btn_custom_create_vm))
                        }
                    }
                }
            }
        }
    }
}
