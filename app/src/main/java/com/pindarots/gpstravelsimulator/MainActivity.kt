package com.pindarots.gpstravelsimulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { SimulatorScreen() } }
    }
}

private enum class TravelMode(val label: String, val kmh: Double) {
    WALK("Walking", 5.0), CYCLE("Cycling", 18.0), DRIVE("Driving", 50.0)
}

@Composable
private fun SimulatorScreen() {
    var startLat by remember { mutableStateOf("48.8566") }
    var startLon by remember { mutableStateOf("2.3522") }
    var endLat by remember { mutableStateOf("48.8606") }
    var endLon by remember { mutableStateOf("2.3376") }
    var mode by remember { mutableStateOf(TravelMode.WALK) }
    var speedFactor by remember { mutableFloatStateOf(1f) }
    var progress by remember { mutableFloatStateOf(0f) }
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }

    val aLat = startLat.toDoubleOrNull()
    val aLon = startLon.toDoubleOrNull()
    val bLat = endLat.toDoubleOrNull()
    val bLon = endLon.toDoubleOrNull()
    val valid = listOf(aLat, aLon, bLat, bLon).all { it != null } &&
        listOf(aLat, bLat).all { it!! in -90.0..90.0 } &&
        listOf(aLon, bLon).all { it!! in -180.0..180.0 }
    val distance = if (valid) haversine(aLat!!, aLon!!, bLat!!, bLon!!) else 0.0
    val currentLat = if (valid) aLat!! + (bLat!! - aLat!!) * progress else 0.0
    val currentLon = if (valid) aLon!! + (bLon!! - aLon!!) * progress else 0.0
    val totalSeconds = if (distance > 0) (distance / (mode.kmh * speedFactor) * 3600).toLong().coerceAtLeast(1) else 1

    LaunchedEffect(running, mode, speedFactor, valid) {
        while (running && valid) {
            delay(1000)
            elapsed += 1
            progress = (elapsed.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
            if (progress >= 1f) running = false
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("GPS Travel Simulator", style = MaterialTheme.typography.headlineMedium)
        Text("Plan and replay a route inside this app. Playback is a visual simulation and does not change your phone's GPS or submit visits to other apps.",
            style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider()
        Text("Start point", style = MaterialTheme.typography.titleMedium)
        CoordinateFields(startLat, { startLat = it }, startLon, { startLon = it })
        Text("Destination", style = MaterialTheme.typography.titleMedium)
        CoordinateFields(endLat, { endLat = it }, endLon, { endLon = it })

        Text("Travel mode", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TravelMode.entries.forEach { item ->
                FilterChip(selected = mode == item, onClick = { mode = item }, label = { Text(item.label) })
            }
        }
        Text("Speed multiplier: %.1fx".format(speedFactor))
        Slider(value = speedFactor, onValueChange = { speedFactor = it }, valueRange = 0.5f..4f)

        HorizontalDivider()
        Text("Route playback", style = MaterialTheme.typography.titleMedium)
        if (!valid) Text("Enter valid latitude and longitude values.", color = MaterialTheme.colorScheme.error)
        Text(if (valid) "Straight-line distance: %.2f km".format(distance) else "Distance unavailable")
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Text("Progress: ${(progress * 100).toInt()}%")
        Text("Simulated position: %.5f, %.5f".format(currentLat, currentLon))
        Text("Elapsed: %02d:%02d".format(elapsed / 60, elapsed % 60))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = valid && !running && progress < 1f, onClick = { running = true }) {
                Text(if (elapsed == 0L) "Start" else "Resume")
            }
            OutlinedButton(enabled = running, onClick = { running = false }) { Text("Pause") }
            OutlinedButton(onClick = { running = false; progress = 0f; elapsed = 0L }) { Text("Reset") }
        }
        Text("Tip: coordinates can be copied from an OpenStreetMap or other map pin.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CoordinateFields(lat: String, onLat: (String) -> Unit, lon: String, onLon: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(lat, onLat, Modifier.weight(1f), label = { Text("Latitude") }, singleLine = true)
        OutlinedTextField(lon, onLon, Modifier.weight(1f), label = { Text("Longitude") }, singleLine = true)
    }
}

private fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2.0) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
    return 2 * r * asin(sqrt(a.coerceIn(0.0, 1.0)))
}
