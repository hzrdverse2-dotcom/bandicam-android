package com.bandicam.android

import android.app.Application
import android.content.Context

class BandiApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: BandiApp
            private set
    }
}
