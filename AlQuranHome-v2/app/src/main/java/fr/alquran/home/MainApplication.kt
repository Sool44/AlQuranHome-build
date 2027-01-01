package fr.alquran.home

import android.app.Application
import androidx.media3.cast.Cast
import androidx.media3.common.util.ExperimentalApi
import androidx.media3.common.util.UnstableApi

@OptIn(UnstableApi::class, ExperimentalApi::class)
class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Cast.getSingletonInstance(this).initialize()
    }
}
