package com.project.autospeedmonitor.presentation.ui

sealed class Screen (val route: String){
    object MainDashBoard: Screen("main_screen")
}