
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs

private val bg = Color(0xFF080D14)
private val panel = Color(0xFF151E2A)
private val green = Color(0xFF35E58A)
private val muted = Color(0xFF929DAD)
private val white = Color(0xFFF3F6FA)

data class BatteryData(
    val level: Int = 0,
    val temperature: Float? = null,
    val voltage: Float? = null,
    val current: Int? = null,
    val status: String = "Unknown",
    val health: String = "Unknown",
    val technology: String = "Unknown"
) {
    val currentMa: Int?
        get() = current?.let {
            (abs(it.toLong()) / 1000L).toInt()
        }

    val power: Float?
        get() {
            val c = current ?: return null
            val v = voltage ?: return null
            return abs(c.toLong()).toFloat() / 1000000f * v
        }
}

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
                            BatteryManager.EXTRA_LEVEL, -1
                        )
                        val scale = intent.getIntExtra(
                            BatteryManager.EXTRA_SCALE, -1
                        )

                        val percent =
                            if (level >= 0 && scale > 0) {
                                (level * 100f / scale)
                                    .toInt().coerceIn(0, 100)
                            } else 0

                        val temp = intent.getIntExtra(
                            BatteryManager.EXTRA_TEMPERATURE, -1
                        )

                        val voltage = intent.getIntExtra(
                            BatteryManager.EXTRA_VOLTAGE, -1
                        )

                        val manager = getSystemService(
                            BATTERY_SERVICE
                        ) as BatteryManager

                        val current = manager.getIntProperty(
                            BatteryManager.BATTERY_PROPERTY_CURRENT_NOW
                        )

                        val status = when (
                            intent.getIntExtra(
                                BatteryManager.EXTRA_STATUS, -1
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

                        val health = when (
                            intent.getIntExtra(
                                BatteryManager.EXTRA_HEALTH, -1
                            )
                        ) {
                            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
                            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheated"
                            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
                            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
                            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE ->
                                "Over Voltage"
                            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE ->
                                "Failure Reported"
                            else -> "Unknown"
                        }

                        battery = BatteryData(
                            level = percent,
                            temperature = temp.takeIf {
                                it > 0
                            }?.div(10f),
                            voltage = voltage.takeIf {
                                it > 0
                            }?.div(1000f),
                            current = current.takeIf {
                                it != Int.MIN_VALUE && it != 0
                            },
                            status = status,
                            health = health,
                            technology = intent.getStringExtra(
                                BatteryManager.EXTRA_TECHNOLOGY
                            )?.takeIf { it.isNotBlank() } ?: "Unknown"
                        )
                    }

                    delay(2000)
                }
            }

            AmpereXApp(battery)
        }
    }
}

@Composable
fun AmpereXApp(b: BatteryData) {

    var page by remember { mutableStateOf("Dashboard") }

    val pages = listOf(
        "Dashboard", "Charging", "Health",
        "Diagnosis", "Guide", "Settings"
    )

    MaterialTheme {
        Column(
            Modifier
                .fillMaxSize()
                .background(bg)
        ) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Text(
                    "AmpereX",
                    color = green,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "SMART BATTERY INTELLIGENCE",
                    color = muted,
                    fontSize = 10.sp
                )

                Spacer(Modifier.height(22.dp))

                when (page) {
                    "Dashboard" -> Dashboard(b)
                    "Charging" -> ChargingPage(b)
                    "Health" -> HealthPage(b)
                    "Diagnosis" -> DiagnosisPage(b)
                    "Guide" -> GuidePage()
                    "Settings" -> SettingsPage()
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .background(panel)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                pages.forEach { item ->
                    TextButton(onClick = { page = item }) {
                        Text(
                            item,
                            color = if (page == item) green else muted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Dashboard(b: BatteryData) {
    SectionTitle("LIVE BATTERY")

    CardBox {
        Text(
            "${b.level}%",
            color = green,
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold
        )

        LinearProgressIndicator(
            progress = { b.level / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp),
            color = green,
            trackColor = Color.DarkGray
        )

        Spacer(Modifier.height(12.dp))
        Text(b.status, color = white, fontSize = 18.sp)
    }

    Spacer(Modifier.height(18.dp))
    SectionTitle("BATTERY DETAILS")

    InfoCard("Temperature", b.temperature?.let {
        String.format(Locale.US, "%.1f °C", it)
    } ?: "Unavailable")

    InfoCard("Voltage", b.voltage?.let {
        String.format(Locale.US, "%.2f V", it)
    } ?: "Unavailable")

    InfoCard("Current", b.currentMa?.let {
        "$it mA"
    } ?: "Unavailable")

    InfoCard("Power", b.power?.let {
        String.format(Locale.US, "%.2f W", it)
    } ?: "Unavailable")

    InfoCard("Charging Status", b.status)
    InfoCard("Battery Health Status", b.health)
    InfoCard("Battery Technology", b.technology)
}

@Composable
fun ChargingPage(b: BatteryData) {
    SectionTitle("CHARGING ANALYSIS")

    val speed = when {
        b.status != "Charging" -> "Not Charging"
        b.power == null -> "Unknown"
        b.power >= 15f -> "Fast Charging (Estimated)"
        b.power >= 5f -> "Normal Charging (Estimated)"
        else -> "Slow Charging (Estimated)"
    }

    CardBox {
        Text(
            speed,
            color = green,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Based on reported battery current and voltage.",
            color = muted,
            fontSize = 12.sp
        )
    }

    InfoCard("Current", b.currentMa?.let {
        "$it mA"
    } ?: "Unavailable")

    InfoCard("Voltage", b.voltage?.let {
        String.format(Locale.US, "%.2f V", it)
    } ?: "Unavailable")

    InfoCard("Charging Power", b.power?.let {
        String.format(Locale.US, "%.2f W", it)
    } ?: "Unavailable")

    InfoCard(
        "Full Charge Estimate",
        "Unavailable - requires reliable charging history"
    )

    InfoCard(
        "Charging Analysis",
        "Actual charging speed also depends on charger, cable and device limits."
    )
}

@Composable
fun HealthPage(b: BatteryData) {
    SectionTitle("BATTERY HEALTH")

    CardBox {
        Text(
            b.health,
            color = green,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Android reported battery condition",
            color = muted
        )
    }

    InfoCard("Health Percentage", "Unavailable")
    InfoCard("Original Capacity", "Unavailable")
    InfoCard("Battery Degradation", "Unavailable")
    InfoCard("Battery Technology", b.technology)

    InfoCard(
        "Health Report",
        "Android does not expose a reliable battery health percentage on every device. No artificial percentage is displayed."
    )
}

@Composable
fun DiagnosisPage(b: BatteryData) {
    SectionTitle("BATTERY DIAGNOSIS")

    val temperature = b.temperature
    val tempResult = when {
        temperature == null -> "Temperature unavailable"
        temperature >= 45f -> "High temperature warning"
        temperature >= 40f -> "Temperature elevated"
        else -> "Temperature within normal screening range"
    }

    val voltageResult = when {
        b.voltage == null -> "Voltage unavailable"
        b.voltage < 3f -> "Low voltage reading - verify"
        b.voltage > 5f -> "Unusual voltage reading - verify"
        else -> "Voltage reading available"
    }

    val currentResult = when {
        b.status != "Charging" -> "Not currently charging"
        b.currentMa == null -> "Charging current unavailable"
        else -> "Current reading available"
    }

    InfoCard("Temperature Test", tempResult)
    InfoCard("Voltage Test", voltageResult)
    InfoCard("Charging Test", currentResult)
    InfoCard("Battery Status", b.health)

    CardBox {
        Text(
            "GUIDED FIX",
            color = green,
            fontWeight = FontWeight.Bold
        )
        Text(
            "If the phone becomes hot, disconnect the charger if safe, close demanding apps and let the phone cool naturally. Avoid direct sunlight.",
            color = white
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "If charging is slow, check the cable, charger compatibility and charging port. Do not use damaged accessories.",
            color = muted
        )
    }
}

@Composable
fun GuidePage() {
    SectionTitle("FAST CHARGING GUIDE")

    InfoCard(
        "1. Compatible Charger",
        "Use a genuine charger compatible with your OPPO phone's supported charging standard."
    )

    InfoCard(
        "2. Good Cable",
        "Use a suitable, undamaged charging cable."
    )

    InfoCard(
        "3. Temperature",
        "High temperature can reduce charging speed. Keep the phone cool."
    )

    InfoCard(
        "4. Slow Charging",
        "Check charger, cable, port cleanliness and background activity."
    )

    InfoCard(
        "5. Battery Safety",
        "Avoid charging with damaged accessories or covering the phone while charging."
    )

    InfoCard(
        "Important",
        "AmpereX cannot control hardware charging cutoff or unlock unsupported fast charging."
    )
}

@Composable
fun SettingsPage() {
    SectionTitle("SETTINGS")

    InfoCard("Monitoring Frequency", "2 seconds (foreground screen)")
    InfoCard("Theme", "Premium Dark")
    InfoCard("Accent Color", "Neon Green")

    InfoCard(
        "Notifications",
        "Background alerts are not enabled in this version."
    )

    InfoCard(
        "App Version",
        "AmpereX Development 2.0"
    )
}

@Composable
fun SectionTitle(title: String) {
    Text(
        title,
        color = green,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(12.dp))
}

@Composable
fun CardBox(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = panel
        )
    ) {
        Column(
            Modifier.padding(20.dp),
            content = content
        )
    }
}

@Composable
fun InfoCard(title: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = panel
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                color = muted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(5.dp))
            Text(
                value,
                color = white,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
