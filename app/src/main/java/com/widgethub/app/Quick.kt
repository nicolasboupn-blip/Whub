package com.widgethub.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings

/** Which system screen a launcher tile opens. */
object Quick {
    private val settings = arrayOf(
        Settings.ACTION_WIFI_SETTINGS, Settings.ACTION_BLUETOOTH_SETTINGS, Settings.ACTION_DISPLAY_SETTINGS,
        Settings.ACTION_SOUND_SETTINGS, Intent.ACTION_POWER_USAGE_SUMMARY, Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
        Settings.ACTION_APPLICATION_SETTINGS, Settings.ACTION_SETTINGS
    )

    private fun comm(i: Int): Intent = when (i) {
        0 -> Intent(Intent.ACTION_DIAL)
        1 -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
        2 -> Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        else -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
    }

    private fun time(i: Int): Intent = when (i) {
        0 -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
        1 -> Intent(AlarmClock.ACTION_SHOW_TIMERS)
        2 -> Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.calendar/time/"))
        else -> Intent(Settings.ACTION_DATE_SETTINGS)
    }

    private fun panel(i: Int): Intent {
        if (Build.VERSION.SDK_INT >= 29) {
            return Intent(
                when (i) {
                    0 -> Settings.Panel.ACTION_INTERNET_CONNECTIVITY
                    1 -> Settings.Panel.ACTION_VOLUME
                    2 -> Settings.Panel.ACTION_NFC
                    else -> Settings.Panel.ACTION_WIFI
                }
            )
        }
        return Intent(if (i == 3) Settings.ACTION_WIFI_SETTINGS else Settings.ACTION_WIRELESS_SETTINGS)
    }

    fun intent(key: String, idx: Int): Intent? {
        val i = when (key) {
            "ql_settings" -> Intent(settings[idx.coerceIn(0, 7)])
            "ql_comm" -> comm(idx.coerceIn(0, 3))
            "ql_time" -> time(idx.coerceIn(0, 3))
            "ql_panels" -> panel(idx.coerceIn(0, 3))
            "ql_search" -> Intent(Intent.ACTION_WEB_SEARCH)
            "t_cam" -> Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            "t_wifi" -> Intent(Settings.ACTION_WIFI_SETTINGS)
            "t_alarm" -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
            "t_dial" -> Intent(Intent.ACTION_DIAL)
            else -> return null
        }
        return i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
