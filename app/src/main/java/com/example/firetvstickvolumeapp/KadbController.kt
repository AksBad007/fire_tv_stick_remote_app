package com.example.firetvstickvolumeapp

import com.flyfishxu.kadb.Kadb
import com.flyfishxu.kadb.cert.KadbCert
import com.flyfishxu.kadb.cert.OkioFilePrivateKeyStore
import okio.FileSystem
import okio.Path.Companion.toPath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log
import android.content.Context
import java.io.File

object KadbController {
    private var kadb: Kadb? = null
    private const val TAG = "KadbController"

    fun initialize(context: Context) {
        val keyFile = File(context.filesDir, "adb_private_key.pem")
        val store = OkioFilePrivateKeyStore(keyFile.absolutePath.toPath(), FileSystem.SYSTEM)
        KadbCert.configure(store)
    }

    suspend fun connect(ip: String): Result<String> = withContext(Dispatchers.IO) {
        disconnect() // Close any previous connection
        try {
            kadb = Kadb.create(ip, 5555)
            // Get device model name
            val response = kadb?.shell("settings get global device_name")
            val deviceName = response?.allOutput?.trim()
            if (!deviceName.isNullOrBlank()) {
                Result.success(deviceName)
            } else {
                Result.failure(Exception("Unauthorized or device unreachable"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Connection error", e)
            Result.failure(e)
        }
    }

    fun disconnect() {
        try {
            kadb?.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error closing connection", e)
        }
        kadb = null
    }

    suspend fun volumeUp(): Result<Unit> = executeShell("input keyevent 24")
    suspend fun volumeDown(): Result<Unit> = executeShell("input keyevent 25")
    suspend fun mute(): Result<Unit> = executeShell("input keyevent 164")

    private suspend fun executeShell(command: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val currentKadb = kadb ?: return@withContext Result.failure(Exception("Not connected"))
            currentKadb.shell(command)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Shell execution error: $command", e)
            Result.failure(e)
        }
    }

    fun isConnected(): Boolean = kadb != null
}