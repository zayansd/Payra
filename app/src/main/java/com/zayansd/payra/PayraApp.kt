package com.zayansd.payra

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PayraApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        initFirebase()
    }

    private fun initFirebase() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
                Log.d("PayraApp", "Firebase initialized successfully")
            }
        } catch (e: Exception) {
            // Firebase will fail with placeholder google-services.json
            // Replace app/google-services.json with your real Firebase config
            Log.w("PayraApp", "Firebase init failed — using placeholder config. " +
                "Replace app/google-services.json with your real Firebase project config.", e)
        }
    }
}
