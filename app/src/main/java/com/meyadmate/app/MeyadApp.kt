package com.meyadmate.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.meyadmate.app.data.Prefs
import com.meyadmate.app.reminder.NotificationHelper
import com.meyadmate.app.reminder.ReminderRebuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MeyadApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        // Default language is Bangla (per spec); restore saved language preference if any.
        val prefs = Prefs(this)
        val targetLang = prefs.language
        if (AppCompatDelegate.getApplicationLocales().isEmpty ||
            !AppCompatDelegate.getApplicationLocales().toLanguageTags().contains(targetLang)) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(targetLang))
        }
        // Recover schedules if Android cleared pending alarms.
        CoroutineScope(Dispatchers.IO).launch { ReminderRebuilder.rebuildAll(this@MeyadApp) }
    }
}
