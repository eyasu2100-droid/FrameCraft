package com.framecraft.app

import android.app.Application
import com.framecraft.app.data.FrameCraftDatabase
import com.framecraft.app.data.FrameCraftRepository
import com.framecraft.app.data.SeedData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FrameCraftApp : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: FrameCraftDatabase by lazy {
        FrameCraftDatabase.getInstance(this)
    }

    val repository: FrameCraftRepository by lazy {
        FrameCraftRepository(database)
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            SeedData.populateIfEmpty(repository)
        }
    }
}
