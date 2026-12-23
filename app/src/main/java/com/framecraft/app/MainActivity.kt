package com.framecraft.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.framecraft.app.ui.navigation.FrameCraftNavHost
import com.framecraft.app.ui.theme.FrameCraftTheme
import com.framecraft.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrameCraftTheme {
                FrameCraftNavHost(viewModel = viewModel)
            }
        }
    }
}
