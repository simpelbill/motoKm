package com.motokm.app.ui.navigation

object NavRoutes {
    const val Home = "home"
    const val Vehicles = "vehicles"
    const val VehicleAdd = "vehicle_add"
    const val VehicleEdit = "vehicle_edit/{vehicleId}"

    fun vehicleEdit(id: Long) = "vehicle_edit/$id"
}
