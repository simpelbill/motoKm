package com.motokm.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.motokm.app.data.AppDatabase
import com.motokm.app.data.VehicleEntity
import com.motokm.app.data.VehicleRepository
import com.motokm.app.domain.VehicleStats
import com.motokm.app.domain.toStats
import com.motokm.app.notification.ReminderNotifier
import com.motokm.app.ocr.OcrMileageResult
import com.motokm.app.ocr.OdometerOcr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiMessage(val text: String)

class MotoKmViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VehicleRepository(
        AppDatabase.getInstance(application).vehicleDao(),
    )
    private val notifier = ReminderNotifier(application)

    private val _message = MutableStateFlow<UiMessage?>(null)
    val message: StateFlow<UiMessage?> = _message.asStateFlow()

    private val _ocrResult = MutableStateFlow<OcrMileageResult?>(null)
    val ocrResult: StateFlow<OcrMileageResult?> = _ocrResult.asStateFlow()

    val vehicles = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val selectedVehicle = repository.observeSelected()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val uiState = combine(vehicles, selectedVehicle) { list, selected ->
        HomeUiState(
            vehicles = list,
            selected = selected,
            stats = selected?.toStats(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch {
            repository.observeSelected().collect { vehicle ->
                vehicle?.let { checkAndNotify(it) }
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun clearOcrResult() {
        _ocrResult.value = null
    }

    fun showMessage(text: String) {
        _message.value = UiMessage(text)
    }

    fun selectVehicle(id: Long) {
        viewModelScope.launch {
            repository.selectVehicle(id)
        }
    }

    fun addVehicle(
        name: String,
        totalMileageKm: Long,
        fullChargeRangeKm: Long,
        reminderOffsetKm: Long,
    ) {
        if (name.isBlank()) {
            showMessage("请输入车辆名称")
            return
        }
        viewModelScope.launch {
            repository.addVehicle(name, totalMileageKm, fullChargeRangeKm, reminderOffsetKm)
            showMessage("已添加车辆")
        }
    }

    fun updateVehicle(vehicle: VehicleEntity) {
        if (vehicle.name.isBlank()) {
            showMessage("名称不能为空")
            return
        }
        viewModelScope.launch {
            repository.updateVehicle(vehicle)
            showMessage("已保存")
        }
    }

    fun deleteVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            repository.deleteVehicle(vehicle)
            showMessage("已删除「${vehicle.name}」")
        }
    }

    fun setTotalMileage(vehicle: VehicleEntity, newTotalKm: Long) {
        viewModelScope.launch {
            repository.updateTotalMileage(vehicle, newTotalKm)
            repository.getById(vehicle.id)?.let { checkAndNotify(it) }
        }
    }

    fun addMileageDelta(vehicle: VehicleEntity, deltaKm: Long) {
        viewModelScope.launch {
            repository.addMileageDelta(vehicle, deltaKm)
            repository.getById(vehicle.id)?.let { checkAndNotify(it) }
        }
    }

    fun markFullCharge(vehicle: VehicleEntity) {
        viewModelScope.launch {
            repository.markFullCharge(vehicle)
            showMessage("已记录充满电，续航倒计时已重置")
        }
    }

    fun updateSettings(
        vehicle: VehicleEntity,
        fullChargeRangeKm: Long,
        reminderOffsetKm: Long,
    ) {
        viewModelScope.launch {
            repository.updateSettings(vehicle, fullChargeRangeKm, reminderOffsetKm)
            repository.getById(vehicle.id)?.let { checkAndNotify(it) }
            showMessage("设置已保存")
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            showMessage("数据已恢复初始化")
        }
    }

    fun recognizeMileageFromImage(uri: Uri) {
        viewModelScope.launch {
            try {
                showMessage("正在识别图片…")
                val result = OdometerOcr.recognizeMileageFromImage(getApplication(), uri)
                if (result == null) {
                    showMessage("未识别到“xx km/公里”的里程信息，可换一张更清晰的照片")
                } else {
                    _ocrResult.value = result
                }
            } catch (t: Throwable) {
                showMessage("识别失败：${t.message ?: "未知错误"}")
            }
        }
    }

    fun canPostNotifications(): Boolean = notifier.canPostNotifications()

    private suspend fun checkAndNotify(vehicle: VehicleEntity) {
        val stats = vehicle.toStats()
        if (stats.shouldRemind) {
            notifier.maybeNotify(vehicle)
            repository.markReminded(vehicle)
        }
    }
}

data class HomeUiState(
    val vehicles: List<VehicleEntity> = emptyList(),
    val selected: VehicleEntity? = null,
    val stats: VehicleStats? = null,
)
