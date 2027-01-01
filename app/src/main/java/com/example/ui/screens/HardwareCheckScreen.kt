package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HostCapabilities
import com.example.model.VmInstance
import com.example.ui.components.InfoRow
import com.example.ui.components.StatusRow
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SlateDivider
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.TerminalCanvas
import com.example.ui.theme.TextMuted
import java.util.Locale

@Composable
fun HardwareCheckScreen(
    hostCaps: HostCapabilities,
    vms: List<VmInstance>,
) {
    val context = LocalContext.current
    val sampleVm = vms.firstOrNull()
    val qemuCommand = buildString {
        append("pkg install qemu-system-aarch64-headless\n")
        append("qemu-system-aarch64 \\\n")
        append("  -M virt -cpu cortex-a76 -smp 4 \\\n")
        append("  -m ${(sampleVm?.ramGb ?: 4) * 1024}M \\\n")
        append("  -drive file=${sampleVm?.romFileName ?: "gsi_arm64.img"},if=virtio,format=raw \\\n")
        append("  -nographic")
    }
    val copiedToast = stringResource(R.string.toast_copied_qemu)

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
                border = BorderStroke(1.dp, SlateOutline),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.hardware_check_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                    )
                    Spacer(Modifier.height(10.dp))
                    InfoRow("Thiết bị", "${hostCaps.manufacturer} ${hostCaps.model}")
                    InfoRow("Hệ điều hành", "Android ${hostCaps.androidRelease} (SDK ${hostCaps.sdkInt})")
                    InfoRow("Kiến trúc CPU", hostCaps.abis)
                    InfoRow(
                        "RAM thật",
                        String.format(Locale.US, "%.1f GB trống / %.1f GB", hostCaps.freeRamGb, hostCaps.totalRamGb),
                    )
                    InfoRow(
                        "Bộ nhớ trong",
                        String.format(Locale.US, "%.1f GB trống / %.1f GB", hostCaps.freeStorageGb, hostCaps.totalStorageGb),
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = SlateDivider,
                    )
                    StatusRow(
                        label = "/dev/kvm (tăng tốc phần cứng)",
                        ok = hostCaps.kvmExists,
                        detail = if (hostCaps.kvmReadable) "Đọc được" else "Cần quyền hệ thống",
                    )
                    StatusRow(
                        label = "Android Virtualization Framework",
                        ok = hostCaps.avfSupported,
                        detail = if (hostCaps.avfSupported) "Có hỗ trợ" else "Không có cờ AVF",
                    )
                    StatusRow(
                        label = "Binary Root (su)",
                        ok = hostCaps.rootBinaryFound,
                        detail = if (hostCaps.rootBinaryFound) "Phát hiện" else "Máy chưa root",
                    )
                    StatusRow(
                        label = "Termux",
                        ok = hostCaps.termuxInstalled,
                        detail = if (hostCaps.termuxInstalled) "Đã cài" else "Chưa cài",
                    )
                    StatusRow(
                        label = "Shizuku",
                        ok = hostCaps.shizukuInstalled,
                        detail = if (hostCaps.shizukuInstalled) "Đã cài" else "Chưa cài",
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
                border = BorderStroke(1.dp, SlateOutline),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.qemu_section_title),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                val clipboard =
                                    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("QEMU", qemuCommand))
                                Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("copy_qemu_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_qemu),
                            )
                        }
                    }
                    Surface(
                        color = TerminalCanvas,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = qemuCommand,
                            modifier = Modifier.padding(12.dp),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            color = SkySecondary,
                            lineHeight = 16.sp,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.qemu_note),
                        fontSize = 11.5.sp,
                        color = TextMuted,
                        lineHeight = 16.sp,
                    )
                }
            }
        }
    }
}
