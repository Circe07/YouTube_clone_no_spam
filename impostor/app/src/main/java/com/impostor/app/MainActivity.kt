package com.impostor.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.impostor.app.game.GameViewModel
import com.impostor.app.ui.AppRoot
import com.impostor.app.ui.ImpostorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ImpostorTheme {
                val vm: GameViewModel = viewModel()
                AppRoot(vm)
            }
        }
    }
}
