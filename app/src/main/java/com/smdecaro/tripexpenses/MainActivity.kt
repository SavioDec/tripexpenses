package com.smdecaro.tripexpenses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.smdecaro.tripexpenses.navigation.AppNavigation
import com.smdecaro.tripexpenses.ui.theme.TripexpensesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TripexpensesTheme {
                AppNavigation()
            }
        }
    }
}