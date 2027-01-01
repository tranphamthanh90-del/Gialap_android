package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HostCapabilities
import com.example.model.VmInstance
import com.example.ui.components.MiniTag
import com.example.ui.theme.CopperPrimary
import com.example.ui.theme.SlateCardSurface
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextSubtle
import java.util.Locale

@Composable
fun VmListScreen(
    vms: List<VmInstance>,
    hostCaps: HostCapabilities,
    onBootVm: (VmInstance) -> Unit,
    onDeleteVm: (VmInstance) -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("vm_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurfaceElevated),
                    border = BorderStroke(1.dp, SlateOutline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = CopperPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${hostCaps.manufacturer} ${hostCaps.model} • Android ${hostCaps.androidRelease}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = Color.White,
                            )
                            Text(
                                text = "KVM: ${if (hostCaps.kvmExists) "Có" else "Không"} • AVF: ${if (hostCaps.avfSupported) "Hỗ trợ" else "Chưa bật"} • RAM trống ${String.format(Locale.US, "%.1f", hostCaps.freeRamGb)} GB",
                                fontSize = 11.sp,
                                color = TextMuted,
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.technical_disclaimer),
                    fontSize = 11.5.sp,
                    color = TextMuted,
                    lineHeight = 16.sp,
                )
            }

            if (vms.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.empty_vm_hint),
                            color = TextMuted,
                        )
                    }
                }
            } else {
                items(vms, key = { it.id }) { vm ->
                    VmCard(
                        vm = vm,
                        onBoot = { onBootVm(vm) },
                        onDelete = { onDeleteVm(vm) },
                    )
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun VmCard(
    vm: VmInstance,
    onBoot: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCardSurface),
        border = BorderStroke(1.dp, vm.brand.primaryColor.copy(alpha = 0.45f)),
        modifier = Modifier.testTag("vm_card_${vm.id}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(vm.brand.primaryColor, vm.brand.secondaryColor),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = vm.brand.osName.take(2).uppercase(Locale.US),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vm.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${vm.brand.displayName} • ${vm.androidVersion}",
                        fontSize = 12.sp,
                        color = vm.brand.primaryColor,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_vm_button_${vm.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.cd_delete_vm),
                        tint = TextMuted,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniTag("RAM ${vm.ramGb} GB")
                MiniTag("ROM ${vm.storageGb} GB")
                MiniTag(vm.romFormat.take(20))
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Gói: ${vm.romFileName} (${vm.romSizeText})",
                fontSize = 11.5.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Mã kiểm tra: ${vm.romHashPreview} • Tạo: ${vm.createdAt}",
                fontSize = 10.5.sp,
                color = TextSubtle,
            )

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onBoot,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("boot_vm_button_${vm.id}"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = vm.brand.primaryColor,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_boot_vm, vm.brand.osName),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
