package com.example.pw8.data.repository

import com.example.pw8.data.local.SubstationDao
import com.example.pw8.data.local.SubstationUnitEntity
import com.example.pw8.data.local.TelemetryRecordEntity
import com.example.pw8.data.local.UnitWithTelemetry
import com.example.pw8.data.remote.RemoteTelemetrySource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SubstationRepository(
    private val dao: SubstationDao,
    private val remoteSource: RemoteTelemetrySource = RemoteTelemetrySource()
) {
    val allRecords: Flow<List<TelemetryRecordEntity>> = dao.getAllRecords()
    val unitsWithTelemetry: Flow<List<UnitWithTelemetry>> = dao.getUnitsWithTelemetry()

    fun searchRecords(query: String): Flow<List<TelemetryRecordEntity>> = dao.searchRecords(query)


    suspend fun ensureDefaultUnits(): Int = withContext(Dispatchers.IO) {
        if (dao.getUnitsCount() == 0) {
            dao.insertUnit(SubstationUnitEntity(unitName = "Трансформатор Т1", nominalPowerMw = 40.0))
            dao.insertUnit(SubstationUnitEntity(unitName = "Трансформатор Т2", nominalPowerMw = 40.0))
        }
        1
    }

    suspend fun insertRecord(record: TelemetryRecordEntity) = withContext(Dispatchers.IO) {
        ensureDefaultUnits()
        dao.insertRecord(record)
    }

    suspend fun updateRecord(record: TelemetryRecordEntity) = withContext(Dispatchers.IO) {
        dao.updateRecord(record)
    }

    suspend fun deleteRecord(record: TelemetryRecordEntity) = withContext(Dispatchers.IO) {
        dao.deleteRecord(record)
    }

    suspend fun syncRemoteTelemetry() = withContext(Dispatchers.IO) {
        val unitId = ensureDefaultUnits()
        val remoteItem = remoteSource.fetchRemoteRecord(unitId)
        dao.insertRecord(remoteItem)
    }
}