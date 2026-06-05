package com.motokm.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** 累计总里程（公里） */
    val totalMileageKm: Long,
    /** 满电预计续航（公里） */
    val fullChargeRangeKm: Long,
    /** 剩余多少公里时提前提醒 */
    val reminderOffsetKm: Long,
    /** 上次充满电时的总里程 */
    val lastFullChargeMileageKm: Long,
    val isSelected: Boolean = false,
    /** 本充电周期是否已发过提醒，避免重复通知 */
    val hasRemindedThisCycle: Boolean = false,
)
