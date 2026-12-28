package com.pawsafe.plants

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.pawsafe.plants.ui.PawSafeApp
import com.pawsafe.plants.ui.theme.PawSafeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PawSafeTheme {
                // Surface: yazıların varsayılan rengi temanın koyu yeşil-mürekkep rengi olsun (siyah değil)
                Surface(color = MaterialTheme.colorScheme.background) { PawSafeApp() }
            }
        }
    }
}
