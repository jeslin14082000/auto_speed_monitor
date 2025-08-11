package com.project.autospeedmonitor.domain.repository

import com.project.autospeedmonitor.data.remote.dto.Rental

interface RentalConfigRepository {
    fun saveCurrentRentalConfig(rental: Rental)
    fun getCurrentRentalConfig(): Rental?
}
