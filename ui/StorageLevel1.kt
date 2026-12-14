package com.example.pw8.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
fun StorageLevel1(vm: SubstationStorageViewModel = viewModel()) {
    val records by vm.records.collectAsState()
    var powerInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Базовий Room: збереження потужності", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = powerInput,
            onValueChange = { powerInput = it },
            label = { Text("Потужність підстанції (МВт)") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                vm.addRecord(name = "Ввід 110 кВ", powerText = powerInput)
                powerInput = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Зберегти в Room") }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(records, key = { it.id }) { item ->
                Text("${item.parameterName}: ${item.activePowerMw} МВт")
            }
        }
    }
}