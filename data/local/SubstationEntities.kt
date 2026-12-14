package com.example.pw8.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation


@Entity(tableName = "substation_units")
data class SubstationUnitEntity(
    @PrimaryKey(autoGenerate = true) val unitId: Int = 0,
    val unitName: String,
    val nominalPowerMw: Double
)


@Entity(
    tableName = "telemetry_records",
    foreignKeys = [
        ForeignKey(
            entity = SubstationUnitEntity::class,
            parentColumns = ["unitId"],
            childColumns = ["unitOwnerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["unitOwnerId"])]
)
data class TelemetryRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val unitOwnerId: Int,
    val parameterName: String,
    val activePowerMw: Double,
    val voltageKv: Double,
    val recordedAt: Long = System.currentTimeMillis()
)


data class UnitWithTelemetry(
    @Embedded val unit: SubstationUnitEntity,
    @Relation(
        parentColumn = "unitId",
        entityColumn = "unitOwnerId"
    )
    val records: List<TelemetryRecordEntity>
)