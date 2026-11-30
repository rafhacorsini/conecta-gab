package com.fiapchallenge.conectagab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fiapchallenge.conectagab.navigation.AppNavigation
import com.fiapchallenge.conectagab.ui.theme.ConectaGABTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConectaGABTheme {
                AppNavigation()
            }
        }
    }
}
