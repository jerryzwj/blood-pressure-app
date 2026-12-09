package com.bloodpressure.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationInstance
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.bloodpressure.app.app.BpBottomBar
import com.bloodpressure.app.ui.HistoryScreen
import com.bloodpressure.app.ui.HomeScreen
import com.bloodpressure.app.ui.SettingsScreen
import com.bloodpressure.app.ui.StatsScreen
import com.bloodpressure.app.ui.components.FluidBackdrop
import com.bloodpressure.app.ui.theme.BpTheme

class MainActivity : ComponentActivity() {
    companion object {
        const val ACTION_QUICK_RECORD = "com.bloodpressure.app.action.QUICK_RECORD"
        const val EXTRA_QUICK_RECORD = "open_quick_record"
    }

    private var quickRecord by mutableStateOf(false)

    private fun Intent.isQuickRecord(): Boolean =
        action == ACTION_QUICK_RECORD || getBooleanExtra(EXTRA_QUICK_RECORD, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        quickRecord = intent?.isQuickRecord() ?: false
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        actionBar?.hide()
        setContent {
            val darkTheme = isSystemInDarkTheme()
            SideEffect {
                WindowInsetsControllerCompat(window, window.decorView)
                    .isAppearanceLightStatusBars = !darkTheme
            }
            BpTheme {
                CompositionLocalProvider(LocalIndication provides NoIndication) {
                    AppRoot(quickRecord = quickRecord, onConsumed = { quickRecord = false })
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        quickRecord = intent.isQuickRecord()
    }
}

@Composable
fun AppRoot(quickRecord: Boolean = false, onConsumed: () -> Unit = {}) {
    var currentTab by remember { mutableIntStateOf(0) }
    var openRecord by remember { mutableStateOf(false) }

    LaunchedEffect(quickRecord) {
        if (quickRecord) {
            currentTab = 0
            openRecord = true
            onConsumed()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FluidBackdrop()
        Scaffold(
            modifier = Modifier.statusBarsPadding(),
            containerColor = Color.Transparent,
            bottomBar = {
                BpBottomBar(currentTab = currentTab, onTabChange = { currentTab = it })
            }
        ) { innerPadding ->
            when (currentTab) {
                0 -> HomeScreen(Modifier.padding(innerPadding), openRecord, onRecordClose = { openRecord = false })
                1 -> HistoryScreen(Modifier.padding(innerPadding))
                2 -> StatsScreen(Modifier.padding(innerPadding))
                3 -> SettingsScreen(Modifier.padding(innerPadding))
            }
        }
    }
}

private object NoIndication : Indication {
    @Composable
    override fun rememberUpdatedInstance(interactionSource: InteractionSource): IndicationInstance =
        object : IndicationInstance {
            override fun ContentDrawScope.drawIndication() {
                drawContent()
            }
        }
}
