package com.project.autospeedmonitor.presentation.dashboard

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.project.autospeedmonitor.presentation.dashboard.components.VehicleStatusCard

@Composable
fun MainDashboardScreen(
    navController: NavController,
    viewModel: MainDashBoardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090909))
            .padding(16.dp)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(color = Color.White)
        }else if (state.error.isNotBlank()) {
            Text(
                text = state.error,
                color = Color.Red
            )
            LaunchedEffect(key1 = state.error) {
                Toast.makeText(context, state.error, Toast.LENGTH_LONG).show()
            }
        }else {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                VehicleStatusCard(
                    state = state,
                    onClick = {}
                )
            }
        }
    }
}

