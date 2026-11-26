package com.fourbasis.eventto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fourbasis.eventto.navigation.AppNavigation
import com.fourbasis.eventto.ui.theme.EventtoTheme

/**
 * Ponto de entrada do aplicativo.
 * Aplica o tema da marca e delega toda a navegação para [AppNavigation].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EventtoTheme {
                AppNavigation()
            }
        }
    }
}
