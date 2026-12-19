package com.meyadmate.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.meyadmate.app.reminder.NotificationHelper
import com.meyadmate.app.reminder.ReminderRebuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MeyadApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        // Default language is Bangla (per spec); the user can switch to English in Settings.
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("bn"))
        }
        // Recover schedules if Android cleared pending alarms.
        CoroutineScope(Dispatchers.IO).launch { ReminderRebuilder.rebuildAll(this@MeyadApp) }
    }
}
