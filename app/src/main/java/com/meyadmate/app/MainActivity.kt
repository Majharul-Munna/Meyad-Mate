package com.meyadmate.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.mutableStateOf
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.meyadmate.app.reminder.NotificationHelper
import com.meyadmate.app.ui.AppNav
import com.meyadmate.app.ui.MeyadTheme

class MainActivity : AppCompatActivity() {
    private val openItem = mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        openItem.value = itemIdFrom(intent)
        setContent { MeyadTheme { AppNav(openItem) } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openItem.value = itemIdFrom(intent)
    }

    private fun itemIdFrom(intent: Intent?): Long? =
        intent?.getLongExtra(NotificationHelper.EXTRA_ITEM_ID, -1)?.takeIf { it > 0 }
}
