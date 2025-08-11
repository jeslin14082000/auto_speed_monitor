package com.project.autospeedmonitor.presentation.dashboard.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.project.autospeedmonitor.data.car_api.common.Constants

@Composable
fun VehicleStatusCard(
    modifier: Modifier = Modifier,
    state: com.project.autospeedmonitor.presentation.dashboard.MainDashBoardState,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .padding(8.dp)
            .fillMaxSize(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (state.isLoading) {
                Text("Loading vehicle data...", style = MaterialTheme.typography.bodyMedium)
                return@Card
            }

            state.error.takeIf { it.isNotEmpty() }?.let { errorMsg ->
                Text("Error: $errorMsg", color = MaterialTheme.colorScheme.error)
                return@Card
            }

            val data = state.status
            if (data == null) {
                Text("No data available.")
                return@Card
            }

            data.vehicleSpeed?.let {
                Text(
                    text = "Speed: ${it.value} ${it.unit}",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            data.ignitionStatus?.let {
                Text(
                    text = "Ignition State: ${mapIgnitionState(it.value)}",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

private fun mapIgnitionState(value: Int): String {
    return when (value) {
        Constants.IgnitionState.UNDEFINED -> "UNDEFINED"
        Constants.IgnitionState.LOCK -> "LOCK"
        Constants.IgnitionState.OFF -> "OFF"
        Constants.IgnitionState.ACC -> "ACCESSORY"
        Constants.IgnitionState.ON -> "ON"
        Constants.IgnitionState.START -> "START"
        else -> "UNKNOWN ($value)"
    }
}
