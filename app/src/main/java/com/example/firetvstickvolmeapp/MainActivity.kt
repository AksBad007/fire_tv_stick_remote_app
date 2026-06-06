package com.example.firetvstickvolmeapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val ipInput = findViewById<EditText>(R.id.ipInput)

        findViewById<Button>(R.id.connectBtn).setOnClickListener {
            lifecycleScope.launch {
                KadbController.connect(ipInput.text.toString())
            }
        }

        findViewById<Button>(R.id.volUp).setOnClickListener {
            lifecycleScope.launch {
                KadbController.volumeUp()
            }
        }

        findViewById<Button>(R.id.volDown).setOnClickListener {
            lifecycleScope.launch {
                KadbController.volumeDown()
            }
        }

        findViewById<Button>(R.id.mute).setOnClickListener {
            lifecycleScope.launch {
                KadbController.mute()
            }
        }
    }
}