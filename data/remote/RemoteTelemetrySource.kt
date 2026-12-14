package com.example.pw8.data.remote

import com.example.pw8.data.local.TelemetryRecordEntity
import kotlinx.coroutines.delay
import kotlin.random.Random

class RemoteTelemetrySource {
    suspend fun fetchRemoteRecord(unitId: Int): TelemetryRecordEntity {
        delay(400)
        val power = (15 + Random.nextInt(30)).toDouble()
        return TelemetryRecordEntity(
            unitOwnerId = unitId,
            parameterName = "SCADA Фідер-${Random.nextInt(1, 5)}",
            activePowerMw = power,
            voltageKv = 110.0
        )
    }
}