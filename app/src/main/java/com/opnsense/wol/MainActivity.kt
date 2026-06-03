package com.opnsense.wol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.opnsense.wol.ui.navigation.OpnsenseWolApp
import com.opnsense.wol.ui.theme.OpnsenseWolTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpnsenseWolTheme {
                OpnsenseWolApp()
            }
        }
    }
}