package com.motokm.app

import android.app.Application
import com.motokm.app.notification.ReminderNotifier

class MotoKmApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ReminderNotifier(this)
    }
}
