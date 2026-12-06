package com.mochitap.app

import android.app.Application
import com.mochitap.app.data.Prefs

class MochiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Prefs.bind(this)
    }
}
