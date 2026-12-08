package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.di.AppContainer
import com.example.ternakku.ui.navigation.TernakNavGraph
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.TernakViewModelFactory

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKUTheme {
                val factory = TernakViewModelFactory(appContainer)
                val authViewModel: AuthViewModel = viewModel(factory = factory)
                val hewanViewModel: HewanViewModel = viewModel(factory = factory)

                TernakNavGraph(
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}
