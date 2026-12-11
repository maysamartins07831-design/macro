package com.macromaster.mobile

import android.app.Application
import android.content.Context

class MacroMasterApp : Application() {
    override fun onCreate() {
        super.onCreate()
        context = applicationContext
    }
    companion object {
        lateinit var context: Context
            private set
    }
}
