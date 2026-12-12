package com.faustino.ritmocontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.faustino.ritmocontrol.ui.RitmoControlNavHost
import com.faustino.ritmocontrol.ui.theme.RitmoControlTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RitmoControlTheme {
                RitmoControlNavHost()
            }
        }
    }
}
