package com.example.pw8.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw8.data.local.TelemetryRecordEntity
import com.example.pw8.viewmodel.SortOrder
import com.example.pw8.viewmodel.SubstationStorageViewModel


@Composable
fun StorageLevel3(vm: SubstationStorageViewModel = viewModel()) {
    val records by vm.records.collectAsState()
    val units by vm.unitsWithTelemetry.collectAsState()
    val query by vm.searchQuery.collectAsState()
    val sortOrder by vm.sortOrder.collectAsState()
    val error by vm.errorMessage.collectAsState()

    var name by remember { mutableStateOf("") }
    var power by remember { mutableStateOf("") }
    var voltage by remember { mutableStateOf("110") }

    // Агрегація сумарної та середньої потужності на основі збережених даних
    val totalPower = records.sumOf { it.activePowerMw }
    val avgPower = if (records.isNotEmpty()) totalPower / records.size else 0.0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Просунутий Room: моніторинг підстанції", style = MaterialTheme.typography.titleLarge)

            SummaryBanner(
                unitsCount = units.size,
                totalPower = totalPower,
                avgPower = avgPower
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { vm.setSearchQuery(it) },
                    label = { Text("Фільтр фідера") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { vm.toggleSortOrder() }) {
                    Text(if (sortOrder == SortOrder.BY_TIME_DESC) "За часом" else "За МВт")
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Назва") },
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = power,
                    onValueChange = { power = it },
                    label = { Text("МВт") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = voltage,
                    onValueChange = { voltage = it },
                    label = { Text("кВ") },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { vm.addRecord(name, power, voltage); name = ""; power = "" },
                    modifier = Modifier.weight(1f)
                ) { Text("Зберегти") }

                OutlinedButton(
                    onClick = { vm.fetchFromRemote() },
                    modifier = Modifier.weight(1f)
                ) { Text("Оновити SCADA") }
            }

            if (error != null) {
                Text(text = error!!, color = MaterialTheme.colorScheme.error)
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(records, key = { it.id }) { item ->
                    TelemetryRowCard(
                        record = item,
                        onBoost = { vm.boostPower(item) },
                        onDelete = { vm.deleteRecord(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryBanner(unitsCount: Int, totalPower: Double, avgPower: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Трансформаторів: $unitsCount")
            Text("Сума: ${String.format("%.1f", totalPower)} МВт")
            Text("Сер.: ${String.format("%.1f", avgPower)} МВт")
        }
    }
}

@Composable
private fun TelemetryRowCard(
    record: TelemetryRecordEntity,
    onBoost: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = record.parameterName, style = MaterialTheme.typography.titleSmall)
                Text(text = "${record.activePowerMw} МВт • ${record.voltageKv} кВ")
            }
            Row {
                TextButton(onClick = onBoost) { Text("+5") }
                TextButton(onClick = onDelete) { Text("Видалити") }
            }
        }
    }
}