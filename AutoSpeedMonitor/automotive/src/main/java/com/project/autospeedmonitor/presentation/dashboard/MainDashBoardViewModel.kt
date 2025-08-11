package com.project.autospeedmonitor.presentation.dashboard

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.autospeedmonitor.domain.use_case.check_for_alert.CheckForAlertsUseCase
import com.project.autospeedmonitor.domain.use_case.vehicle_status.GetVehicleSpeedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainDashBoardViewModel @Inject constructor(
    private val getVehicleStatusUseCase: GetVehicleSpeedUseCase,
    private val checkForAlertsUseCase: CheckForAlertsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MainDashBoardState())
    val state: StateFlow<MainDashBoardState> = _state.asStateFlow()

    init {
        observeVehicleData()
    }
    private fun observeVehicleData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            getVehicleStatusUseCase.fetchData()
                .collect { vehicleData ->
                    // Update the UI state with new data
                    _state.update {
                        MainDashBoardState(
                            isLoading = false,
                            status = vehicleData,
                            error = ""
                        )
                    }
                    checkForAlertsUseCase.execute(vehicleData)
                }
        }
    }

}
