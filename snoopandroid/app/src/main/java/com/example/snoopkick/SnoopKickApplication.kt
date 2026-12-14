package com.example.snoopkick

import android.app.Application
import com.example.snoopkick.utils.RecaptchaManager

class SnoopKickApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RecaptchaManager.initialize(this)
    }
}
