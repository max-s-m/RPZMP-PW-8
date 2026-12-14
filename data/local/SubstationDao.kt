package com.example.pw8.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SubstationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnit(unit: SubstationUnitEntity): Long

    @Query("SELECT * FROM substation_units")
    fun getAllUnits(): Flow<List<SubstationUnitEntity>>

    @Query("SELECT COUNT(*) FROM substation_units")
    suspend fun getUnitsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: TelemetryRecordEntity)

    @Update
    suspend fun updateRecord(record: TelemetryRecordEntity)

    @Delete
    suspend fun deleteRecord(record: TelemetryRecordEntity)

    @Query("SELECT * FROM telemetry_records ORDER BY recordedAt DESC")
    fun getAllRecords(): Flow<List<TelemetryRecordEntity>>

    @Query("SELECT * FROM telemetry_records WHERE parameterName LIKE '%' || :query || '%' ORDER BY activePowerMw DESC")
    fun searchRecords(query: String): Flow<List<TelemetryRecordEntity>>

    @Transaction
    @Query("SELECT * FROM substation_units")
    fun getUnitsWithTelemetry(): Flow<List<UnitWithTelemetry>>
}