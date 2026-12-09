package com.sgu.fleetline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import coil.Coil
import com.sgu.fleetline.ui.components.FleetlineImageLoader
import com.sgu.fleetline.ui.navigation.AppNavHost
import com.sgu.fleetline.ui.theme.FleetlineTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Coil.setImageLoader(FleetlineImageLoader.create(this))
        enableEdgeToEdge()
        setContent {
            FleetlineTheme {
                AppNavHost()
            }
        }
    }
}
