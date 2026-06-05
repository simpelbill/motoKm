package com.motokm.app.data

import kotlinx.coroutines.flow.Flow

class VehicleRepository(private val dao: VehicleDao) {

    fun observeAll(): Flow<List<VehicleEntity>> = dao.observeAll()

    fun observeSelected(): Flow<VehicleEntity?> = dao.observeSelected()

    suspend fun getById(id: Long): VehicleEntity? = dao.getById(id)

    suspend fun addVehicle(
        name: String,
        totalMileageKm: Long,
        fullChargeRangeKm: Long,
        reminderOffsetKm: Long,
    ): Long {
        val count = dao.count()
        val entity = VehicleEntity(
            name = name.trim(),
            totalMileageKm = totalMileageKm,
            fullChargeRangeKm = fullChargeRangeKm,
            reminderOffsetKm = reminderOffsetKm,
            lastFullChargeMileageKm = totalMileageKm,
            isSelected = count == 0,
            hasRemindedThisCycle = false,
        )
        return dao.insert(entity)
    }

    suspend fun updateVehicle(vehicle: VehicleEntity) {
        dao.update(vehicle.copy(name = vehicle.name.trim()))
    }

    suspend fun deleteVehicle(vehicle: VehicleEntity) {
        val wasSelected = vehicle.isSelected
        dao.delete(vehicle)
        if (wasSelected) {
            dao.getFirst()?.let { dao.selectVehicle(it.id) }
        }
    }

    suspend fun selectVehicle(id: Long) {
        dao.selectVehicle(id)
    }

    suspend fun updateTotalMileage(vehicle: VehicleEntity, newTotalKm: Long) {
        dao.update(
            vehicle.copy(
                totalMileageKm = newTotalKm.coerceAtLeast(vehicle.lastFullChargeMileageKm),
            ),
        )
    }

    suspend fun addMileageDelta(vehicle: VehicleEntity, deltaKm: Long) {
        updateTotalMileage(vehicle, vehicle.totalMileageKm + deltaKm)
    }

    suspend fun markFullCharge(vehicle: VehicleEntity) {
        dao.update(
            vehicle.copy(
                lastFullChargeMileageKm = vehicle.totalMileageKm,
                hasRemindedThisCycle = false,
            ),
        )
    }

    suspend fun updateSettings(
        vehicle: VehicleEntity,
        fullChargeRangeKm: Long,
        reminderOffsetKm: Long,
    ) {
        dao.update(
            vehicle.copy(
                fullChargeRangeKm = fullChargeRangeKm.coerceAtLeast(0L),
                reminderOffsetKm = reminderOffsetKm.coerceAtLeast(0L),
            ),
        )
    }

    suspend fun markReminded(vehicle: VehicleEntity) {
        dao.update(vehicle.copy(hasRemindedThisCycle = true))
    }

    suspend fun resetAllData() {
        dao.deleteAll()
    }
}
