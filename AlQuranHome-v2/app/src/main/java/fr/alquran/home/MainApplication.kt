package fr.alquran.home

import android.app.Application
import androidx.media3.cast.Cast

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Cast.getSingletonInstance(this).initialize()
    }
}
