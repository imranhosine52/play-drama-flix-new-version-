package com.example

import android.app.Application
import android.util.Log
import com.example.data.repository.PlayDramaFlixRepository
import com.google.firebase.FirebaseApp

class DramaFlixApplication : Application() {

    val repository: PlayDramaFlixRepository by lazy {
        PlayDramaFlixRepository(this)
    }

    override fun onCreate() {
        super.onCreate()
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
                Log.d("DramaFlixApp", "FirebaseApp initialized successfully.")
            }
        } catch (e: Exception) {
            Log.w("DramaFlixApp", "Firebase initialization skipped or failed: ${e.message}")
        }
    }
}
