
package com.amperex.batterymonitor

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import kotlin.math.abs

private val bg = Color(0xFF080D14)
private val panel = Color(0xFF151E2A)
private val green = Color(0xFF35E58A)
private val muted = Color(0xFF929DAD)

data class BatteryData(
    val level: Int = 0,
    val temperature: Float = 0f,
    val voltage: Float = 0f,
    val current: Int = 0,
    val charging: Boolean = false,
    val health: String = "Unknown",
    val technology: String = "Unknown",
    val status: String = "Unknown"
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var battery by remember {
                mutableStateOf(BatteryData())
            }

            LaunchedEffect(Unit) {
                while (true) {
                    val intent = registerReceiver(
                        null,
                        IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                    )

                    if (intent != null) {
                        val level = intent.getIntExtra(
                            BatteryManager.EXTRA_LEVEL, 0
                        )

                        val scale = intent.getIntExtra(
                            BatteryManager.EXTRA_SCALE, 100
                        )

                        val percentage =
                            if (scale > 0) level * 100 / scale else 0

                        val temperature =
                            intent.getIntExtra(
                                BatteryManager.EXTRA_TEMPERATURE, 0
                            ) / 10f

                        val voltage =
                            intent.getIntExtra(
                                BatteryManager.EXTRA_VOLTAGE, 0
                            ) / 1000f

                        val health = when (
                            intent.getIntExtra(
                                BatteryManager.EXTRA_HEALTH, 0
                            )
                        ) {
                            BatteryManager.BATTERY_HEALTH_GOOD ->
                                "Good"
                            BatteryManager.BATTERY_HEALTH_OVERHEAT ->
                                "Overheated"
                            BatteryManager.BATTERY_HEALTH_DEAD ->
                                "Dead"
                            BatteryManager.BATTERY_HEALTH_COLD ->
                                "Cold"
                            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE ->
                                "Over Voltage"
                            else -> "Unknown"
                        }

                        val status = when (
                            intent.getIntExtra(
                                BatteryManager.EXTRA_STATUS, 0
                            )
                        ) {
                            BatteryManager.BATTERY_STATUS_CHARGING ->
                                "Charging"
                            BatteryManager.BATTERY_STATUS_DISCHARGING ->
                                "Discharging"
                            BatteryManager.BATTERY_STATUS_FULL ->
                                "Full"
                            BatteryManager.BATTERY_STATUS_NOT_CHARGING ->
                                "Not Charging"
                            else -> "Unknown"
                        }

                        val manager =
                            getSystemService(BATTERY_SERVICE)
                                as BatteryManager

                        val current = manager.getIntProperty(
                            BatteryManager.BATTERY_PROPERTY_CURRENT_NOW
                        )

                        val technology =
                            intent.getStringExtra(
                                BatteryManager.EXTRA_TECHNOLOGY
                            ) ?: "Unknown"

                        battery = BatteryData(
                            level = percentage,
                            temperature = temperature,
                            voltage = voltage,
                            current = current,
                            charging = status == "Charging",
                            health = health,
                            technology = technology,
                            status = status
                        )
                    }

                    delay(1000)
                }
            }

            BatteryScreen(battery)
        }
    }
}

@Composable
fun BatteryScreen(b: BatteryData) {

    val currentMa =
        if (b.current != Int.MIN_VALUE)
            abs(b.current) / 1000
        else 0

    val power =
        currentMa * b.voltage / 1000f

    val chargingSpeed = when {
        !b.charging -> "Not Charging"
        b.current == Int.MIN_VALUE -> "Unavailable"
        power >= 15f -> "Fast Charging"
        power >= 5f -> "Normal Charging"
        else -> "Slow Charging"
    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "AmpereX",
                    color = green,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )

                Text("v2.0", color = muted)
            }

            Spacer(Modifier.height(35.dp))

            Text(
                "LIVE BATTERY LEVEL",
                color = muted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Text(
                "${b.level}%",
                color = green,
                fontSize = 76.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Text(
                b.status,
                color = muted,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(25.dp))

            BatteryCard("CHARGING MODE", chargingSpeed)
            BatteryCard("BATTERY TEMPERATURE", "${b.temperature} °C")
            BatteryCard("BATTERY VOLTAGE", "${b.voltage} V")
            BatteryCard(
                "CHARGING CURRENT",
                if (b.current == Int.MIN_VALUE)
                    "Unavailable"
                else "$currentMa mA"
            )
            BatteryCard(
                "CHARGING POWER",
                if (b.current == Int.MIN_VALUE)
                    "Unavailable"
                else "${"%.2f".format(power)} W"
            )
            BatteryCard("BATTERY HEALTH", b.health)
            BatteryCard("BATTERY TECHNOLOGY", b.technology)

            Spacer(Modifier.height(20.dp))

            Text(
                "LIVE BATTERY MONITOR",
                color = green,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Data refreshes every second",
                color = muted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(45.dp))

            Text(
                "Charging speed is an estimate based on reported power.",
                color = muted,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(25.dp))

            Text(
                "Made with AmpereX",
                color = muted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun BatteryCard(title: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(17.dp),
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
            Text(
                title,
                color = muted,
                fontSize = 12.sp
            )

            Text(
                value,
                color = green,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
