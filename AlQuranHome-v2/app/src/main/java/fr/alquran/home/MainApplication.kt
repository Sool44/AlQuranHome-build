package fr.alquran.home

import android.app.Application
import android.util.Log
import androidx.media3.cast.Cast
import androidx.media3.common.util.UnstableApi

@OptIn(UnstableApi::class)
class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            // Use Media3's default Cast receiver configuration to avoid
            // custom CastParams builder compatibility issues.
            Cast.getSingletonInstance(this).initialize()
        } catch (e: Exception) {
            Log.e("AlQuranHome", "Google Cast initialization failed", e)
        }
    }
}
