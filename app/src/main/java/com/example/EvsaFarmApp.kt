package com.example

import android.app.Application
import com.example.data.local.EvsaFarmDatabase
import com.example.data.repository.FarmRepository

class EvsaFarmApp : Application() {
    val database: EvsaFarmDatabase by lazy { EvsaFarmDatabase.getInstance(this) }
    val repository: FarmRepository by lazy { FarmRepository(database.evsaFarmDao()) }
}
