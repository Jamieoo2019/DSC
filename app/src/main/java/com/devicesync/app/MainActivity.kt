package com.devicesync.app

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class BatteryInfo(
    val level: Int,
    val charging: Boolean
)

@Suppress("DEPRECATION")
fun readBattery(context: Context): BatteryInfo {
    val intent = context.registerReceiver(
        null,
        IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    )

    val level = intent?.getIntExtra(
        BatteryManager.EXTRA_LEVEL, -1
    ) ?: -1

    val scale = intent?.getIntExtra(
        BatteryManager.EXTRA_SCALE, 100
    ) ?: 100

    val status = intent?.getIntExtra(
        BatteryManager.EXTRA_STATUS, -1
    ) ?: -1

    val percent = if (level >= 0 && scale > 0) {
        (level * 100) / scale
    } else {
        0
    }

    val charging =
        status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL

    return BatteryInfo(percent, charging)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var battery by remember {
                mutableStateOf(readBattery(this))
            }

            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "⚡ DeviceSync",
                            fontSize = 30.sp
                        )

                        Spacer(Modifier.height(35.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {
                                Text("Redmi Note 14")

                                Spacer(Modifier.height(18.dp))

                                Text(
                                    "${battery.level}%",
                                    fontSize = 48.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    if (battery.charging)
                                        "⚡ Wird geladen"
                                    else
                                        "Nicht am Laden"
                                )

                                Spacer(Modifier.height(18.dp))

                                Button(
                                    onClick = {
                                        battery = readBattery(this@MainActivity)
                                    }
                                ) {
                                    Text("Akku aktualisieren")
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        Text("Account: Noch nicht angemeldet")

                        Text(
                            "Cloud-Synchronisierung folgt",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}
