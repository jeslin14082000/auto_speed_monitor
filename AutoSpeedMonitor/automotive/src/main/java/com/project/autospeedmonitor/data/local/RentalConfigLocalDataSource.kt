
package com.project.autospeedmonitor.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.project.autospeedmonitor.data.remote.dto.Rental
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RentalConfigLocalDataSource @Inject constructor(
    private val context: Context,
    private val gson: Gson
) {
    private val PREFS_NAME = "rental_config_prefs"
    private val KEY_RENTAL_CONFIG = "current_rental_config"

    private val sharedPreferences: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveRentalConfig(rental: Rental) {
        val jsonString = gson.toJson(rental)
        sharedPreferences.edit().putString(KEY_RENTAL_CONFIG, jsonString).apply()
    }

    fun getRentalConfig(): Rental? {
        val jsonString = sharedPreferences.getString(KEY_RENTAL_CONFIG, null)
        return jsonString?.let {
            gson.fromJson(it, Rental::class.java)
        }
    }

    fun clearRentalConfig() {
        sharedPreferences.edit().remove(KEY_RENTAL_CONFIG).apply()
    }
}
