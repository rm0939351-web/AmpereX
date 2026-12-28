package com.amperex.batterymonitor

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val bg = Color(0xFF080D14)
private val panel = Color(0xFF151E2A)
private val green = Color(0xFF35E58A)
private val muted = Color(0xFF91A0B2)

data class BatteryInfo(
    val level: Int,
    val temperature: Float,
    val voltage: Float,
    val current: Int,
    val status: String
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var battery by remember {
                mutableStateOf(readBattery())
            }

            LaunchedEffect(Unit) {
                while (true) {
                    battery = readBattery()
                    delay(1000)
                }
            }

            Dashboard(battery)
        }
    }

    private fun readBattery(): BatteryInfo {
        val intent = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val manager = getSystemService(
            Context.BATTERY_SERVICE
        ) as BatteryManager

        val level = manager.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CAPACITY
        ).coerceIn(0, 100)

        val temperature =
            (intent?.getIntExtra(
                BatteryManager.EXTRA_TEMPERATURE, 0
            ) ?: 0) / 10f

        val voltage =
            (intent?.getIntExtra(
                BatteryManager.EXTRA_VOLTAGE, 0
            ) ?: 0) / 1000f

        val current =
            manager.getIntProperty(
                BatteryManager.BATTERY_PROPERTY_CURRENT_NOW
            ) / 1000

        val status = when (
            intent?.getIntExtra(
                BatteryManager.EXTRA_STATUS, -1
            )
        ) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Fully Charged"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }

        return BatteryInfo(
            level, temperature, voltage, current, status
        )
    }
}

@Composable
fun Dashboard(battery: BatteryInfo) {

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = bg,
            surface = panel,
            primary = green
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "AmpereX",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = green
                )

                Text("v1.0", color = muted)
            }

            Spacer(Modifier.height(35.dp))

            Text("BATTERY LEVEL", color = muted, fontSize = 13.sp)

            Spacer(Modifier.height(12.dp))

            Text(
                "${battery.level}%",
                fontSize = 65.sp,
                fontWeight = FontWeight.Bold,
                color = green
            )

            Text(
                battery.status,
                color = muted,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(30.dp))

            InfoCard("BATTERY TEMPERATURE", "${battery.temperature} °C")
            InfoCard("BATTERY VOLTAGE", "${battery.voltage} V")
            InfoCard("CHARGING CURRENT", "${battery.current} mA")

            Spacer(Modifier.height(20.dp))

            Text(
                "LIVE BATTERY MONITOR",
                color = green,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "Data refreshes every second",
                color = muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.weight(1f))

            Text(
                "Made with AmpereX",
                color = muted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun InfoCard(title: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = panel
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = muted, fontSize = 12.sp)
            Text(
                value,
                color = green,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
