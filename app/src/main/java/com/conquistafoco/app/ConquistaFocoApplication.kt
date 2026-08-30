package com.conquistafoco.app

import android.app.Application
import com.conquistafoco.app.core.data.AppContainer
import com.conquistafoco.app.core.notifications.UsageAlertScheduler

class ConquistaFocoApplication : Application() {
    val container by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        UsageAlertScheduler.schedulePeriodic(this)
    }
}
