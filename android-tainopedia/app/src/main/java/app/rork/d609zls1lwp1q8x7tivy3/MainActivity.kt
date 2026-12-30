package app.rork.d609zls1lwp1q8x7tivy3

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.rork.d609zls1lwp1q8x7tivy3.data.LanguagePreference
import app.rork.d609zls1lwp1q8x7tivy3.ui.navigation.AppNavigation
import app.rork.d609zls1lwp1q8x7tivy3.ui.theme.AppTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        LanguagePreference.get(newBase)?.let { applyOverrideConfiguration(Configuration().apply { setLocale(Locale.forLanguageTag(it)); fontScale = 0f }) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        setContent { AppTheme { AppNavigation() } }
    }
}
