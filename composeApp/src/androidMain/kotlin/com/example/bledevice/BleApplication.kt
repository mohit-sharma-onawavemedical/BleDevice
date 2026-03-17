package com.example.bledevice

import android.app.Application
import com.example.bledevice.di.initKoin
import org.koin.android.ext.koin.androidContext

class BleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@BleApplication) }
    }
}