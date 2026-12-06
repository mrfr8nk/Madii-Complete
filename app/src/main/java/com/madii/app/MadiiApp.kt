package com.madii.app

import android.app.Application
import com.madii.app.data.notifications.SystemNotifier
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MadiiApp : Application() {
    @Inject lateinit var notifier: SystemNotifier

    override fun onCreate() {
        super.onCreate()
        notifier.start()
    }
}
