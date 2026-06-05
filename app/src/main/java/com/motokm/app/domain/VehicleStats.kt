package com.motokm.app.domain

import com.motokm.app.data.VehicleEntity
import kotlin.math.max

data class VehicleStats(
    val drivenSinceChargeKm: Long,
    val remainingRangeKm: Long,
    val progress: Float,
    val shouldRemind: Boolean,
)

fun VehicleEntity.toStats(): VehicleStats {
    val driven = max(0L, totalMileageKm - lastFullChargeMileageKm)
    val remaining = fullChargeRangeKm - driven
    val progress = if (fullChargeRangeKm > 0) {
        (driven.toFloat() / fullChargeRangeKm.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val shouldRemind = fullChargeRangeKm > 0 &&
        remaining <= reminderOffsetKm &&
        !hasRemindedThisCycle
    return VehicleStats(
        drivenSinceChargeKm = driven,
        remainingRangeKm = remaining,
        progress = progress,
        shouldRemind = shouldRemind,
    )
}
