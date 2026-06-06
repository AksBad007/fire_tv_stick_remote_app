package com.example.firetvstickvolmeapp

import com.flyfishxu.kadb.Kadb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object KadbController {
    private var kadb: Kadb? = null

    suspend fun connect(ip: String) {
        withContext(Dispatchers.IO) {
            kadb = Kadb.create(ip, 5555)
        }
    }

    suspend fun volumeUp() {
        withContext(Dispatchers.IO) {
            kadb?.shell("input keyevent 24")
        }
    }

    suspend fun volumeDown() {
        withContext(Dispatchers.IO) {
            kadb?.shell("input keyevent 25")
        }
    }

    suspend fun mute() {
        withContext(Dispatchers.IO) {
            kadb?.shell("input keyevent 164")
        }
    }
}