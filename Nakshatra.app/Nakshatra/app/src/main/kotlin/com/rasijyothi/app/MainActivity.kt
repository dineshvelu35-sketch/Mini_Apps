package com.rasijyothi.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.rasijyothi.app.ui.navigation.NakshatraAppRoot
import com.rasijyothi.app.ui.theme.NakshatraTheme
import com.rasijyothi.app.ui.theme.currentAppLanguage

/**
 * Single activity. It extends AppCompatActivity (not plain ComponentActivity) because
 * AppCompat provides per-app language switching and app-controlled dark mode on API 26–32.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NakshatraTheme(language = currentAppLanguage()) {
                NakshatraAppRoot()
            }
        }
    }
}
