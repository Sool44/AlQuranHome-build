package fr.alquran.home

import android.app.Application
import android.util.Log
import androidx.media3.cast.Cast
import androidx.media3.cast.CastParams
import androidx.media3.common.util.UnstableApi

@OptIn(UnstableApi::class)
class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            val params = CastParams.Builder()
                .setReceiverApplicationId("CC1AD845")
                .setSystemOutputSwitcherEnabled(false)
                .build()
            Cast.getSingletonInstance(this).initialize(params)
        } catch (e: Exception) {
            Log.e("AlQuranHome", "Initialisation Google Cast impossible", e)
        }
    }
}
