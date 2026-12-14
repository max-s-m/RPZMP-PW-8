package com.example.pw8.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw8.data.local.SubstationDatabase
import com.example.pw8.data.local.TelemetryRecordEntity
import com.example.pw8.data.local.UnitWithTelemetry
import com.example.pw8.data.repository.SubstationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOrder { BY_TIME_DESC, BY_POWER_DESC }


class SubstationStorageViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: SubstationRepository
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    private val _sortOrder = MutableStateFlow(SortOrder.BY_TIME_DESC)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    val records: StateFlow<List<TelemetryRecordEntity>>
    val unitsWithTelemetry: StateFlow<List<UnitWithTelemetry>>
    init {
        val dao = SubstationDatabase.getDatabase(application).substationDao()
        repository = SubstationRepository(dao)

        viewModelScope.launch { repository.ensureDefaultUnits() }

        records = combine(repository.allRecords, _searchQuery, _sortOrder) { list, query, sort ->
            val filtered = if (query.isBlank()) list else {
                list.filter { it.parameterName.contains(query, ignoreCase = true) }
            }
            when (sort) {
                SortOrder.BY_TIME_DESC -> filtered.sortedByDescending { it.recordedAt }
                SortOrder.BY_POWER_DESC -> filtered.sortedByDescending { it.activePowerMw }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        unitsWithTelemetry = repository.unitsWithTelemetry
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }
    fun toggleSortOrder() {
        _sortOrder.value = if (_sortOrder.value == SortOrder.BY_TIME_DESC) {
            SortOrder.BY_POWER_DESC
        } else {
            SortOrder.BY_TIME_DESC
        }
    }
    fun addRecord(name: String, powerText: String, voltageText: String = "110") {
        val power = powerText.toDoubleOrNull()
        val voltage = voltageText.toDoubleOrNull()
        if (name.isBlank() || power == null || voltage == null) {
            _errorMessage.value = "Перевірте коректність назви та числових значень"
            return
        }
        _errorMessage.value = null
        viewModelScope.launch {
            repository.insertRecord(
                TelemetryRecordEntity(
                    unitOwnerId = 1,
                    parameterName = name.trim(),
                    activePowerMw = power,
                    voltageKv = voltage
                )
            )
        }
    }
    fun boostPower(record: TelemetryRecordEntity) {
        viewModelScope.launch {
            repository.updateRecord(record.copy(activePowerMw = record.activePowerMw + 5.0))
        }
    }
    fun deleteRecord(record: TelemetryRecordEntity) {
        viewModelScope.launch { repository.deleteRecord(record) }
    }
    fun fetchFromRemote() {
        viewModelScope.launch {
            try {
                _errorMessage.value = null
                repository.syncRemoteTelemetry()
            } catch (e: Exception) {
                _errorMessage.value = "Помилка синхронізації: ${e.message}"
            }
        }
    }
}