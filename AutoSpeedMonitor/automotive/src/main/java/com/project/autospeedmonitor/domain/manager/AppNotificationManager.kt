package com.project.autospeedmonitor.domain.manager

interface AppNotificationManager {
    fun showSpeedAlert(title: String, message: String)
    fun showIgnitionAlert(title: String, message: String)
}