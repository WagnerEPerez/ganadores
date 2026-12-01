package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.WinnerRepository
import com.example.ui.GanadoresApp
import com.example.ui.GanadoresViewModel
import com.example.ui.theme.GanadoresTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val repository = WinnerRepository(
            AppDatabase.getInstance(applicationContext).winnerDao()
        )

        setContent {
            GanadoresTheme {
                val viewModel: GanadoresViewModel = viewModel(
                    factory = GanadoresViewModel.factory(repository)
                )
                GanadoresApp(viewModel = viewModel)
            }
        }
    }
}
