package com.kokouliss.closetanything

import android.app.Application
import com.kokouliss.closetanything.core.data.log.AppLog
import com.kokouliss.closetanything.feature.auth.restoreNightMode
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ClosetAnythingApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // First, so that everything after it, a crash included, is in the log file.
        AppLog.init(this)
        // Before any screen exists, so the first one already has the chosen light or dark look.
        restoreNightMode(this)
    }
}
