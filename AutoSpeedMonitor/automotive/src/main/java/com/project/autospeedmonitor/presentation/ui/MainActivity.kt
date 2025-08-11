package com.project.autospeedmonitor.presentation.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.project.autospeedmonitor.data.remote.dto.Rental
import com.project.autospeedmonitor.domain.model.NotificationChannelType
import com.project.autospeedmonitor.domain.repository.RentalConfigRepository
import com.project.autospeedmonitor.presentation.dashboard.MainDashboardScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var rentalConfigRepository: RentalConfigRepository


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        saveDummyRentalConfig()

        setContent {
            val navController = rememberNavController()

            NavHost(
                navController,
                startDestination = Screen.MainDashBoard.route
            ) {
                composable(Screen.MainDashBoard.route) {
                    MainDashboardScreen(navController)
                }
            }
        }
    }

    private fun saveDummyRentalConfig() {
        val dummyRental = Rental(
            rentalId = "rental_unique_id_1",
            car_license_plate = "ABC-123",
            company_notification_channel_type = NotificationChannelType.FIREBASE.name,
            max_speed_limit_kph = 95,
            renter_contact_info = "dummy.renter@example.com",
            created_at = System.currentTimeMillis(),
            updated_at = System.currentTimeMillis()
        )

        CoroutineScope(Dispatchers.IO).launch {
            try {
                rentalConfigRepository.saveCurrentRentalConfig(dummyRental)
                Log.i("saveCurrentRentalConfig","Dummy rental config saved successfully: $dummyRental")
            } catch (e: Exception) {
                Log.i("saveCurrentRentalConfig","Failed to save dummy rental config: ${e.message}")
            }
        }
    }



}

