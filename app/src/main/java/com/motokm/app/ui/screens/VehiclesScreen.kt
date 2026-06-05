package com.motokm.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.motokm.app.data.VehicleEntity
import com.motokm.app.domain.toStats
import com.motokm.app.ui.components.ConfirmDialog
import com.motokm.app.ui.components.VehicleFormDialog
import com.motokm.app.ui.util.formatKm

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehiclesScreen(
    vehicles: List<VehicleEntity>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onAdd: (String, Long, Long, Long) -> Unit,
    onAddedNavigateHome: () -> Unit,
    onUpdate: (VehicleEntity) -> Unit,
    onDelete: (VehicleEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var deletingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    val selectedVehicle = vehicles.firstOrNull { it.id == selectedId }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "添加车辆")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
                        ),
                    ),
                ),
        ) {
            if (vehicles.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.DirectionsBike, contentDescription = null)
                                Text("还没有车辆", style = MaterialTheme.typography.titleMedium)
                            }
                            Text("点击右下角 + 添加第一台电动车", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                                            ),
                                        ),
                                    )
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("车辆总览", style = MaterialTheme.typography.titleMedium)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AssistChip(
                                        onClick = {},
                                        label = { Text("共 ${vehicles.size} 台") },
                                    )
                                    selectedVehicle?.let {
                                        AssistChip(
                                            onClick = {},
                                            label = { Text("当前：${it.name}") },
                                        )
                                    }
                                }
                                Text(
                                    "点击下方卡片可切换首页展示车辆",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    items(vehicles, key = { it.id }) { vehicle ->
                        VehicleItem(
                            vehicle = vehicle,
                            isSelected = vehicle.id == selectedId,
                            onSelect = { onSelect(vehicle.id) },
                            onEdit = { editingVehicle = vehicle },
                            onDelete = { deletingVehicle = vehicle },
                        )
                    }
                    item { SpacerBottom() }
                }
            }
        }
    }

    if (showAddDialog) {
        VehicleFormDialog(
            title = "添加电动车",
            initialName = "",
            initialTotalKm = "0",
            initialRangeKm = "80",
            initialOffsetKm = "10",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, total, range, offset ->
                onAdd(name, total, range, offset)
                showAddDialog = false
                onAddedNavigateHome()
            },
        )
    }

    editingVehicle?.let { vehicle ->
        VehicleFormDialog(
            title = "编辑「${vehicle.name}」",
            initialName = vehicle.name,
            initialTotalKm = vehicle.totalMileageKm.toString(),
            initialRangeKm = vehicle.fullChargeRangeKm.toString(),
            initialOffsetKm = vehicle.reminderOffsetKm.toString(),
            onDismiss = { editingVehicle = null },
            onConfirm = { name, total, range, offset ->
                onUpdate(
                    vehicle.copy(
                        name = name,
                        totalMileageKm = total,
                        fullChargeRangeKm = range,
                        reminderOffsetKm = offset,
                        lastFullChargeMileageKm = minOf(vehicle.lastFullChargeMileageKm, total),
                    ),
                )
                editingVehicle = null
            },
        )
    }

    deletingVehicle?.let { vehicle ->
        ConfirmDialog(
            title = "删除车辆",
            message = "确定删除「${vehicle.name}」及其里程数据吗？此操作不可撤销。",
            confirmLabel = "删除",
            onDismiss = { deletingVehicle = null },
            onConfirm = {
                onDelete(vehicle)
                deletingVehicle = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VehicleItem(
    vehicle: VehicleEntity,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val stats = vehicle.toStats()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(vehicle.name, style = MaterialTheme.typography.titleMedium)
                    if (isSelected) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("当前", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AssistChip(onClick = {}, label = { Text("总里程 ${formatKm(vehicle.totalMileageKm)} km") })
                    AssistChip(onClick = {}, label = { Text("满电 ${formatKm(vehicle.fullChargeRangeKm)} km") })
                    AssistChip(onClick = {}, label = { Text("剩余 ${formatKm(stats.remainingRangeKm)} km") })
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "编辑")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "删除")
            }
        }
    }
}

@Composable
private fun SpacerBottom() {
    Box(modifier = Modifier
        .fillMaxWidth()
        .height(72.dp))
}
