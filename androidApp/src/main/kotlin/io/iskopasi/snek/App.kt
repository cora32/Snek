package io.iskopasi.snek

import android.app.Application
import io.iskopasi.snek.platform.initVibrator

class SnekApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        initVibrator(this)
    }
}