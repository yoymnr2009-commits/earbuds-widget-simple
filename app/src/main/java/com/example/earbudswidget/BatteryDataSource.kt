package com.example.earbudswidget

data class UnitBatteryState(
    val percentage: Int,
    val isCharging: Boolean
)

interface BatteryDataSource {
    fun getStates(): List<UnitBatteryState>
}

class DemoBatteryDataSource : BatteryDataSource {
    override fun getStates(): List<UnitBatteryState> =
        listOf(
            UnitBatteryState(80, false),
            UnitBatteryState(28, false),
            UnitBatteryState(12, true)
        )
}
