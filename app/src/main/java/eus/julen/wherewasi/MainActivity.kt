package eus.julen.wherewasi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import eus.julen.wherewasi.navigation.AppNavigation
import eus.julen.wherewasi.ui.theme.WhereWasITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhereWasITheme {
                    AppNavigation()
            }
        }
    }
}

