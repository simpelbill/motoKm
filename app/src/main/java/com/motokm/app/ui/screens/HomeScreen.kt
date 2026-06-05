package com.motokm.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motokm.app.data.VehicleEntity
import com.motokm.app.domain.VehicleStats
import com.motokm.app.ui.HomeUiState
import com.motokm.app.ui.components.FullChargeConfirmDialog
import com.motokm.app.ui.components.MileageInputDialog
import com.motokm.app.ui.components.OcrMileageConfirmDialog
import com.motokm.app.ui.components.RangeSettingsDialog
import com.motokm.app.ui.util.formatKm

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onMarkFullCharge: (VehicleEntity) -> Unit,
    onSetTotalMileage: (VehicleEntity, Long) -> Unit,
    onUpdateSettings: (VehicleEntity, Long, Long) -> Unit,
    onSelectVehicle: (Long) -> Unit,
    onRecognizeMileageFromImage: (android.net.Uri) -> Unit,
    ocrMileageKm: Long?,
    onClearOcrResult: () -> Unit,
    onGoVehicles: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vehicle = uiState.selected
    val stats = uiState.stats

    var showTotalDialog by remember { mutableStateOf(false) }
    var showFullChargeDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showVehicleMenu by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onRecognizeMileageFromImage(uri)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.28f),
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (vehicle == null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("还没有电动车", style = MaterialTheme.typography.titleMedium)
                        Text("请先在「车辆」页添加一台，并设为当前使用车辆。")
                        Button(onClick = onGoVehicles, modifier = Modifier.fillMaxWidth()) {
                            Text("去添加车辆")
                        }
                    }
                }
                return@Column
            }

            VehicleSwitcher(
                vehicle = vehicle,
                vehicles = uiState.vehicles,
                expanded = showVehicleMenu,
                onExpand = { showVehicleMenu = true },
                onDismiss = { showVehicleMenu = false },
                onSelect = onSelectVehicle,
            )

            Spacer(Modifier.height(4.dp))

            if (stats != null) {
                HeroRangeCard(stats)
                CompactStatsCard(
                    vehicle = vehicle,
                    stats = stats,
                    onSettingsClick = { showSettingsDialog = true },
                )
            }

            Spacer(Modifier.weight(1f))

            QuickActionsGrid(
                onUpdateTotal = { showTotalDialog = true },
                onPhoto = {
                    imagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                onFullCharge = { showFullChargeDialog = true },
            )

            Spacer(Modifier.weight(1f))
        }
    }

    if (vehicle != null && showTotalDialog) {
        MileageInputDialog(
            title = "更新累计总里程（公里）",
            initialValue = vehicle.totalMileageKm.toString(),
            onDismiss = { showTotalDialog = false },
            onConfirm = { value ->
                onSetTotalMileage(vehicle, value)
                showTotalDialog = false
            },
        )
    }

    if (vehicle != null && showFullChargeDialog) {
        FullChargeConfirmDialog(
            onDismiss = { showFullChargeDialog = false },
            onConfirm = {
                onMarkFullCharge(vehicle)
                showFullChargeDialog = false
            },
        )
    }

    if (vehicle != null && showSettingsDialog) {
        RangeSettingsDialog(
            fullChargeRangeKm = vehicle.fullChargeRangeKm,
            reminderOffsetKm = vehicle.reminderOffsetKm,
            onDismiss = { showSettingsDialog = false },
            onConfirm = { range, offset ->
                onUpdateSettings(vehicle, range, offset)
                showSettingsDialog = false
            },
        )
    }

    if (vehicle != null && ocrMileageKm != null) {
        OcrMileageConfirmDialog(
            detectedMileageKm = ocrMileageKm,
            onDismiss = onClearOcrResult,
            onConfirm = { value ->
                onSetTotalMileage(vehicle, value)
                onClearOcrResult()
            },
        )
    }
}

@Composable
private fun VehicleSwitcher(
    vehicle: VehicleEntity,
    vehicles: List<VehicleEntity>,
    expanded: Boolean,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit,
) {
    Box {
        OutlinedButton(
            onClick = onExpand,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(vehicle.name, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Default.ExpandMore,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
        ) {
            vehicles.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.name) },
                    leadingIcon = if (item.id == vehicle.id) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else {
                        null
                    },
                    onClick = {
                        onSelect(item.id)
                        onDismiss()
                    },
                )
            }
        }
    }
}

@Composable
private fun HeroRangeCard(stats: VehicleStats) {
    val remaining = stats.remainingRangeKm
    val remainingText = if (remaining >= 0) {
        "${formatKm(remaining)} km"
    } else {
        "超出 ${formatKm(-remaining)} km"
    }
    val progressColor = when {
        stats.progress >= 1f -> MaterialTheme.colorScheme.error
        stats.progress >= 0.85f -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        ),
                    ),
                )
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("续航倒计时", style = MaterialTheme.typography.labelLarge)
                    Text(
                        remainingText,
                        style = MaterialTheme.typography.headlineLarge,
                        color = if (remaining < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "本周期已行驶 ${formatKm(stats.drivenSinceChargeKm)} km",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        progress = { stats.progress },
                        strokeWidth = 8.dp,
                        color = progressColor,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                    )
                    Text("${(stats.progress * 100).toInt()}%")
                }
            }
        }
    }
}

@Composable
private fun CompactStatsCard(
    vehicle: VehicleEntity,
    stats: VehicleStats,
    onSettingsClick: () -> Unit,
) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            StatsRow(label = "累计总里程", value = "${formatKm(vehicle.totalMileageKm)} km")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatsRow(
                    label = "满电续航设定",
                    value = "${formatKm(vehicle.fullChargeRangeKm)} km",
                    modifier = Modifier.weight(1f),
                )
                StatsRow(
                    label = "提醒阈值",
                    value = "≤ ${formatKm(vehicle.reminderOffsetKm)} km",
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "续航与提醒设置")
                }
            }
            LinearProgressIndicator(
                progress = { stats.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = when {
                    stats.progress >= 1f -> MaterialTheme.colorScheme.error
                    stats.progress >= 0.85f -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun StatsRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun QuickActionsGrid(
    onUpdateTotal: () -> Unit,
    onPhoto: () -> Unit,
    onFullCharge: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
            onClick = onUpdateTotal,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(
                "里程更新",
                modifier = Modifier.width(100.dp),
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
        OutlinedButton(
            onClick = onPhoto,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Icon(Icons.Default.PhotoCamera, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(
                "图片识别",
                modifier = Modifier.width(100.dp),
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
        FilledTonalButton(
            onClick = onFullCharge,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Icon(Icons.Default.BatteryChargingFull, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(
                "充满电啦",
                modifier = Modifier.width(100.dp),
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
    }
}
