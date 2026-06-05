package com.motokm.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditRoad
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.motokm.app.ui.util.formatKm

@Composable
fun MileageInputDialog(
    title: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialValue,
                selection = TextRange(0, initialValue.length),
            ),
        )
    }
    var error by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.EditRoad, contentDescription = null) },
        title = { Text(title) },
        containerColor = MaterialTheme.colorScheme.surface,
        text = {
            Column {
                OutlinedTextField(
                    value = textFieldValue,
                    onValueChange = { textFieldValue = it; error = null },
                    label = { Text("公里") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val value = textFieldValue.text.trim().toLongOrNull()
                    if (value == null || value < 0) {
                        error = "请输入有效非负整数"
                        return@TextButton
                    }
                    onConfirm(value)
                },
            ) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
fun RangeSettingsDialog(
    fullChargeRangeKm: Long,
    reminderOffsetKm: Long,
    onDismiss: () -> Unit,
    onConfirm: (fullChargeRangeKm: Long, reminderOffsetKm: Long) -> Unit,
) {
    var rangeText by remember {
        mutableStateOf(
            TextFieldValue(
                text = fullChargeRangeKm.toString(),
                selection = TextRange(0, fullChargeRangeKm.toString().length),
            ),
        )
    }
    var offsetText by remember {
        mutableStateOf(
            TextFieldValue(
                text = reminderOffsetKm.toString(),
                selection = TextRange(0, reminderOffsetKm.toString().length),
            ),
        )
    }
    var error by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
        title = { Text("满电续航与提醒") },
        containerColor = MaterialTheme.colorScheme.surface,
        text = {
            Column(Modifier.padding(top = 4.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = rangeText,
                    onValueChange = { rangeText = it; error = null },
                    label = { Text("满电续航（公里）") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
                OutlinedTextField(
                    value = offsetText,
                    onValueChange = { offsetText = it; error = null },
                    label = { Text("提前提醒：剩余 ≤（公里）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = { Text("例如设为 10，则剩余 10 公里时通知") },
                )
                error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val range = rangeText.text.trim().toLongOrNull()
                    val offset = offsetText.text.trim().toLongOrNull()
                    if (range == null || range <= 0) {
                        error = "满电续航须大于 0"
                        return@TextButton
                    }
                    if (offset == null || offset < 0) {
                        error = "提醒阈值须 ≥ 0"
                        return@TextButton
                    }
                    onConfirm(range, offset)
                },
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
fun VehicleFormDialog(
    title: String,
    initialName: String,
    initialTotalKm: String,
    initialRangeKm: String,
    initialOffsetKm: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, totalKm: Long, rangeKm: Long, offsetKm: Long) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var total by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialTotalKm,
                selection = TextRange(0, initialTotalKm.length),
            ),
        )
    }
    var range by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialRangeKm,
                selection = TextRange(0, initialRangeKm.length),
            ),
        )
    }
    var offset by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialOffsetKm,
                selection = TextRange(0, initialOffsetKm.length),
            ),
        )
    }
    var error by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.AutoMirrored.Filled.DirectionsBike, contentDescription = null) },
        title = { Text(title) },
        containerColor = MaterialTheme.colorScheme.surface,
        text = {
            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("车辆名称") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
                OutlinedTextField(
                    value = total,
                    onValueChange = { total = it; error = null },
                    label = { Text("当前累计总里程（公里）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = range,
                    onValueChange = { range = it; error = null },
                    label = { Text("满电续航（公里）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = offset,
                    onValueChange = { offset = it; error = null },
                    label = { Text("提前提醒：剩余 ≤（公里）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isBlank()) {
                        error = "请输入名称"
                        return@TextButton
                    }
                    val totalKm = total.text.trim().toLongOrNull()
                    val rangeKm = range.text.trim().toLongOrNull()
                    val offsetKm = offset.text.trim().toLongOrNull()
                    if (totalKm == null || totalKm < 0) {
                        error = "总里程无效"
                        return@TextButton
                    }
                    if (rangeKm == null || rangeKm <= 0) {
                        error = "满电续航须大于 0"
                        return@TextButton
                    }
                    if (offsetKm == null || offsetKm < 0) {
                        error = "提醒阈值须 ≥ 0"
                        return@TextButton
                    }
                    onConfirm(name.trim(), totalKm, rangeKm, offsetKm)
                },
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        title = { Text(title) },
        containerColor = MaterialTheme.colorScheme.surface,
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
fun FullChargeConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.BatteryChargingFull, contentDescription = null) },
        title = { Text("确认记录充满电") },
        containerColor = MaterialTheme.colorScheme.surface,
        text = { Text("确定要记录本次充满电吗？这将重置本周期已行驶里程。") },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
fun OcrMileageConfirmDialog(
    detectedMileageKm: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit,
) {
    val initialText = detectedMileageKm.toString()
    var textFieldValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(0, initialText.length),
            ),
        )
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.PhotoCamera, contentDescription = null) },
        title = { Text("识别到里程") },
        containerColor = MaterialTheme.colorScheme.surface,
        text = {
            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                Text("检测到累计里程约 ${formatKm(detectedMileageKm)} km，可在下方修改后更新。")
                OutlinedTextField(
                    value = textFieldValue,
                    onValueChange = { textFieldValue = it; error = null },
                    label = { Text("累计总里程（公里）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val value = textFieldValue.text.trim().toLongOrNull()
                    if (value == null || value < 0) {
                        error = "请输入有效非负整数"
                        return@TextButton
                    }
                    onConfirm(value)
                },
            ) { Text("更新里程") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}
