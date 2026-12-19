package com.meyadmate.app.data

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("meyadmate", Context.MODE_PRIVATE)

    var notificationsEnabled: Boolean
        get() = sp.getBoolean("notifications", true)
        set(v) = sp.edit().putBoolean("notifications", v).apply()

    /** True once we showed our notification-permission explanation, so we never nag. */
    var permissionAsked: Boolean
        get() = sp.getBoolean("permission_asked", false)
        set(v) = sp.edit().putBoolean("permission_asked", v).apply()

    var language: String
        get() = sp.getString("language", "bn") ?: "bn"
        set(v) = sp.edit().putString("language", v).apply()

    var defaultDays: Set<Int>
        get() = sp.getString("default_days", "30,7,3,1,0")!!
            .split(",").filter { it.isNotBlank() }.map { it.toInt() }.toSet()
        set(v) = sp.edit().putString("default_days", v.sortedDescending().joinToString(",")).apply()
}
