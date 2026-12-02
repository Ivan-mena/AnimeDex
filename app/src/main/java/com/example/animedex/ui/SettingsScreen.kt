package com.example.animedex.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.animedex.data.SettingsRepository
import com.example.animedex.data.SortOrder

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val vm: SettingsViewModel = viewModel(
        factory = viewModelFactory {
            initializer { SettingsViewModel(SettingsRepository(context.applicationContext)) }
        }
    )

    val settings by vm.settings.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("Sort Order", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            SortOrder.values().forEach { order ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = settings.sort == order,
                        onClick = { vm.setSort(order) }
                    )
                    Text(text = order.name, modifier = Modifier.padding(end = 16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Minimum Score: ${"%.1f".format(settings.minScore)}", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = settings.minScore,
            onValueChange = { vm.setMinScore(it) },
            valueRange = 0f..10f,
            steps = 99
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark Theme", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Switch(
                checked = settings.darkTheme,
                onCheckedChange = { vm.setDarkTheme(it) }
            )
        }
    }
}