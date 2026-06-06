package com.example.firetvstickvolumeapp

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        KadbController.initialize(this)
        
        val sharedPrefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val savedIp = sharedPrefs.getString("last_ip", "") ?: ""

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color(0xFF121212),
                    surface = Color(0xFF1E1E1E),
                    primary = Color.White,
                    onPrimary = Color.Black,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    VolumeControlScreen(
                        initialIp = savedIp,
                        onSaveIp = { ip ->
                            sharedPrefs.edit().putString("last_ip", ip).apply()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun VolumeControlScreen(initialIp: String, onSaveIp: (String) -> Unit) {
    var ip by remember { mutableStateOf(initialIp) }
    var deviceName by remember { mutableStateOf("") }
    var isConnecting by remember { mutableStateOf(false) }
    var isConnected by remember { mutableStateOf(KadbController.isConnected()) }
    var showInstructions by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (!isConnected) {
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "Connect to Fire TV",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = ip,
                onValueChange = { ip = it },
                label = { Text("IP Address", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Color.White
                )
            )

            Button(
                onClick = {
                    if (ip.isBlank()) {
                        Toast.makeText(context, "Please enter an IP", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isConnecting = true
                    onSaveIp(ip)
                    scope.launch {
                        KadbController.connect(ip)
                            .onSuccess { name ->
                                isConnected = true
                                deviceName = name
                                Toast.makeText(context, "Connected to $name", Toast.LENGTH_SHORT).show()
                            }
                            .onFailure {
                                Toast.makeText(context, "Failed: ${it.message}", Toast.LENGTH_LONG).show()
                            }
                        isConnecting = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = !isConnecting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    disabledContainerColor = Color.DarkGray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.Black, strokeWidth = 2.dp)
                } else {
                    Text("CONNECT")
                }
            }

            // Setup Instructions Accordion
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                    .clickable { showInstructions = !showInstructions }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "How to find IP & setup?",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (showInstructions) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                AnimatedVisibility(visible = showInstructions) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        InstructionStep("1. Enable ADB Debugging", "Settings > My Fire TV > About. Click Device Name 7 times. Then go to Developer Options > Enable ADB Debugging.")
                        Spacer(modifier = Modifier.height(12.dp))
                        InstructionStep("2. Find IP Address", "Settings > My Fire TV > About > Network. Note down the IP Address.")
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Connected to $deviceName",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            VolumeIconButton(
                iconResId = R.drawable.ic_volume_up,
                contentDescription = "Volume Up",
                onClick = {
                    scope.launch {
                        KadbController.volumeUp().onFailure {
                            KadbController.disconnect()
                            isConnected = false
                            Toast.makeText(context, "Connection lost", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )

            VolumeIconButton(
                iconResId = R.drawable.ic_volume_down,
                contentDescription = "Volume Down",
                onClick = {
                    scope.launch {
                        KadbController.volumeDown().onFailure {
                            KadbController.disconnect()
                            isConnected = false
                        }
                    }
                }
            )

            VolumeIconButton(
                iconResId = R.drawable.ic_mute,
                contentDescription = "Mute",
                onClick = {
                    scope.launch {
                        KadbController.mute().onFailure {
                            KadbController.disconnect()
                            isConnected = false
                        }
                    }
                }
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            TextButton(onClick = { 
                KadbController.disconnect()
                isConnected = false 
            }) {
                Text("Disconnect", color = Color.Gray)
            }
        }
    }
}

@Composable
fun InstructionStep(title: String, description: String) {
    Column {
        Text(title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        Text(description, color = Color.Gray, style = MaterialTheme.typography.bodySmall, lineHeight = 16.sp)
    }
}

@Composable
fun VolumeIconButton(iconResId: Int, contentDescription: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black,
                spotColor = Color.Black
            )
            .background(Color.Black, RoundedCornerShape(24.dp))
            .width(220.dp)
            .height(110.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconResId),
            contentDescription = contentDescription,
            modifier = Modifier.size(48.dp),
            tint = Color.White
        )
    }
}
