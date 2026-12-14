package com.example.pw8.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw8.viewmodel.SubstationStorageViewModel

@Composable
fun StorageLevel2(vm: SubstationStorageViewModel = viewModel()) {
    val records by vm.records.collectAsState()
    val query by vm.searchQuery.collectAsState()
    var name by remember { mutableStateOf("") }
    var power by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Середній Room: CRUD, пошук і SCADA", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = query,
            onValueChange = { vm.setSearchQuery(it) },
            label = { Text("Пошук за назвою фідера") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Фідер") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = power,
                onValueChange = { power = it },
                label = { Text("МВт") },
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { vm.addRecord(name, power); name = ""; power = "" },
                modifier = Modifier.weight(1f)
            ) { Text("Додати") }

            OutlinedButton(
                onClick = { vm.fetchFromRemote() },
                modifier = Modifier.weight(1f)
            ) { Text("Імпорт SCADA") }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(records, key = { it.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(item.parameterName, style = MaterialTheme.typography.titleSmall)
                            Text("${item.activePowerMw} МВт / ${item.voltageKv} кВ")
                        }
                        Row {
                            TextButton(onClick = { vm.boostPower(item) }) { Text("+5 МВт") }
                            TextButton(onClick = { vm.deleteRecord(item) }) { Text("Видалити") }
                        }
                    }
                }
            }
        }
    }
}