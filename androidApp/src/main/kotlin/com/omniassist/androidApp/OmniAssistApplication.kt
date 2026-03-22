package com.omniassist.androidApp

import android.app.Application
import com.omniassist.shared.di.SharedDi

class OmniAssistApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SharedDi.init(applicationContext)
    }
}
