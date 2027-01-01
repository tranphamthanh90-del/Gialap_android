package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MultiRomDateFormatter
import com.example.data.VmRepository
import com.example.model.HostCapabilities
import com.example.model.RomInspection
import com.example.model.VmInstance
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class MultiRomUiState(
    val selectedTab: Int = 0,
    val vms: List<VmInstance> = emptyList(),
    val activeVmId: String? = null,
    val hostCapabilities: HostCapabilities,
    val showCreateDialog: Boolean = false,
    val prefillInspection: RomInspection? = null,
    val scanningRom: Boolean = false,
    val scanProgress: Float = 0f,
    val romInspection: RomInspection? = null,
) {
    val activeVm: VmInstance?
        get() = vms.firstOrNull { it.id == activeVmId }
}

class MultiRomViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VmRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        MultiRomUiState(
            vms = repository.loadVms(),
            hostCapabilities = repository.detectHostCapabilities(),
        ),
    )
    val uiState: StateFlow<MultiRomUiState> = _uiState.asStateFlow()

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun openCreateDialog(inspection: RomInspection? = null) {
        _uiState.update {
            it.copy(
                prefillInspection = inspection,
                showCreateDialog = true,
            )
        }
    }

    fun dismissCreateDialog() {
        _uiState.update { it.copy(showCreateDialog = false) }
    }

    fun addVm(vm: VmInstance) {
        val updated = listOf(vm) + _uiState.value.vms
        repository.saveVms(updated)
        _uiState.update {
            it.copy(
                vms = updated,
                showCreateDialog = false,
                selectedTab = 0,
            )
        }
    }

    fun createQuickVmFromInspection(info: RomInspection): VmInstance {
        val newVm = VmInstance(
            id = UUID.randomUUID().toString(),
            name = "${info.detectedBrand.osName} • ${info.fileName.substringBeforeLast('.').take(16)}",
            brand = info.detectedBrand,
            androidVersion = info.detectedVersion,
            ramGb = 6,
            storageGb = 64,
            romFileName = info.fileName,
            romSizeText = info.sizeFormatted,
            romHashPreview = info.sha256Prefix,
            romFormat = info.detectedFormat,
            compatibilityNote = info.compatibilitySummary,
            darkMode = true,
            notes = "Gắn từ tệp ROM thật: ${info.fileName}\nSHA-256 (16MB đầu): ${info.sha256Prefix}",
            createdAt = MultiRomDateFormatter.currentDateLabel(),
        )
        addVm(newVm)
        return newVm
    }

    fun updateVm(modified: VmInstance) {
        val updated = _uiState.value.vms.map { if (it.id == modified.id) modified else it }
        repository.saveVms(updated)
        _uiState.update { it.copy(vms = updated) }
    }

    fun deleteVm(target: VmInstance) {
        val updated = _uiState.value.vms.filterNot { it.id == target.id }
        repository.saveVms(updated)
        _uiState.update { state ->
            state.copy(
                vms = updated,
                activeVmId = if (state.activeVmId == target.id) null else state.activeVmId,
            )
        }
    }

    fun bootVm(vm: VmInstance) {
        _uiState.update { it.copy(activeVmId = vm.id) }
    }

    fun exitVm() {
        _uiState.update { it.copy(activeVmId = null) }
    }

    fun inspectRom(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(scanningRom = true, scanProgress = 0.25f) }
            delay(150)
            _uiState.update { it.copy(scanProgress = 0.55f) }
            val result = repository.inspectRomUri(uri)
            _uiState.update {
                it.copy(
                    scanProgress = 1f,
                    romInspection = result,
                    scanningRom = false,
                )
            }
        }
    }
}
