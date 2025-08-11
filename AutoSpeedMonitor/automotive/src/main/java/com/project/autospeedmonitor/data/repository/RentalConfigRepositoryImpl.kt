package com.project.autospeedmonitor.data.repository

import com.project.autospeedmonitor.data.local.RentalConfigLocalDataSource
import com.project.autospeedmonitor.data.remote.dto.Rental
import com.project.autospeedmonitor.domain.repository.RentalConfigRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RentalConfigRepositoryImpl @Inject constructor(
    private val localDataSource: RentalConfigLocalDataSource
) : RentalConfigRepository {

    override fun saveCurrentRentalConfig(rental: Rental) {
        localDataSource.saveRentalConfig(rental)
    }

    override fun getCurrentRentalConfig(): Rental? {
        return localDataSource.getRentalConfig()
    }
}
