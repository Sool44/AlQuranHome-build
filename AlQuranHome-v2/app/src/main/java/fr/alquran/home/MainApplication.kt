package fr.alquran.home

import android.app.Application
import android.util.Log
import androidx.media3.cast.Cast
import androidx.media3.common.util.ExperimentalApi
import androidx.media3.common.util.UnstableApi

@OptIn(UnstableApi::class, ExperimentalApi::class)
class MainApplication : Application() {
    var castAvailable: Boolean = false
        private set

    override fun onCreate() {
        super.onCreate()
        try {
            Cast.getSingletonInstance(this).initialize()
            castAvailable = true
        } catch (e: Exception) {
            castAvailable = false
            Log.e("AlQuranHome", "Initialisation Cast impossible, démarrage en lecteur local", e)
        }
    }
}
