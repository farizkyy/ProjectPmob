package com.example.projectpmob

import android.app.Application
import com.cloudinary.android.MediaManager
import java.util.HashMap

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            val config = HashMap<String, String>()
            config["cloud_name"] = "dbtlihqnc" // Replace with your cloud name
            config["api_key"] = "564189748577924"
            config["api_secret"] = "D6Z-z-mTa3cL4mN6iZdl9hsNPU4"
            MediaManager.init(this, config)
        } catch (e: Exception) {
            // Already initialized or failed
            e.printStackTrace()
        }
    }
}