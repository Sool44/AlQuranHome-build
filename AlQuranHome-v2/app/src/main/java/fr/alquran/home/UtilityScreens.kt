package fr.alquran.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.location.LocationListener
import android.os.Looper
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.util.Locale

private val FeatureGreen = Color(0xFF064E3B)
private val FeatureGold = Color(0xFFD6B56D)
private val FeatureCream = Color(0xFFF7F5EF)
private val featureHttp = OkHttpClient()

private data class IslamicEvent(val name: String, val date: LocalDate, val note: String)

private fun nextHijriDate(month: Int, day: Int, from: LocalDate = LocalDate.now()): LocalDate {
    for (offset in 0..370) {
        val candidate = from.plusDays(offset.toLong())
        val hijri = HijrahDate.from(candidate)
        if (hijri.get(ChronoField.MONTH_OF_YEAR) == month && hijri.get(ChronoField.DAY_OF_MONTH) == day) return candidate
    }
    return from.plusDays(365)
}

private fun upcomingIslamicEvents(): List<IslamicEvent> {
    val definitions = listOf(
        Triple("Nouvel an hégirien", 1, 1),
        Triple("Achoura", 1, 10),
        Triple("Mawlid (date traditionnelle)", 3, 12),
        Triple("Début du Ramadan", 9, 1),
        Triple("Laylat al-Qadr (27 Ramadan)", 9, 27),
        Triple("Aïd al-Fitr", 10, 1),
        Triple("Jour de Arafat", 12, 9),
        Triple("Aïd al-Adha", 12, 10)
    )
    val today = LocalDate.now()
    return definitions.map { (name, month, day) ->
        val date = nextHijriDate(month, day, today)
        IslamicEvent(name, date, "Date hégirienne estimée")
    }.sortedBy { it.date }
}

@Composable
fun ImportantDatesScreen(modifier: Modifier = Modifier) {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            today = LocalDate.now()
            delay(60_000)
        }
    }
    val events = remember(today) { upcomingIslamicEvents() }
    val reminders = events.flatMap { event ->
        val days = java.time.temporal.ChronoUnit.DAYS.between(today, event.date).toInt()
        when (days) {
            7 -> listOf("Dans une semaine : ${event.name}. Prépare-toi à cette date importante.")
            1 -> listOf("Demain : ${event.name}.")
            0 -> listOf("Aujourd'hui : ${event.name}. Qu'Allah accepte tes œuvres.")
            else -> emptyList()
        }
    }
    Column(modifier.fillMaxSize().background(FeatureCream).padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = FeatureGreen)
            Text("Dates importantes", color = FeatureGreen, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 10.dp))
        }
        Card(colors = CardDefaults.cardColors(containerColor = FeatureGreen), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text("RAPPELS", color = FeatureGold, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text(
                    reminders.firstOrNull() ?: "Les rappels apparaîtront ici 7 jours avant, la veille et le jour même.",
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.fillMaxWidth().basicMarquee(iterations = Int.MAX_VALUE).padding(top = 5.dp)
                )
                Text("Dates calculées selon le calendrier hégirien Umm al-Qura ; elles peuvent varier selon l'observation lunaire.", color = Color.White.copy(alpha = .75f), fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp))
            }
        }
        Text("Prochaines célébrations", color = FeatureGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(events) { event ->
                val days = java.time.temporal.ChronoUnit.DAYS.between(today, event.date).toInt()
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(event.name, color = FeatureGreen, fontWeight = FontWeight.Bold)
                            Text(event.date.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRANCE)), color = Color.Gray, fontSize = 12.sp)
                            Text(event.note, color = Color.Gray, fontSize = 10.sp)
                        }
                        Text(if (days == 0) "Aujourd'hui" else "J-$days", color = FeatureGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class WeatherInfo(val temperature: Double, val feelsLike: Double, val wind: Double, val code: Int)

private suspend fun loadWeather(lat: Double, lon: Double): WeatherInfo = withContext(Dispatchers.IO) {
    val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m&timezone=auto"
    val request = Request.Builder().url(url).build()
    featureHttp.newCall(request).execute().use { response ->
        if (!response.isSuccessful) error("Service météo indisponible")
        val current = JSONObject(response.body?.string().orEmpty()).getJSONObject("current")
        WeatherInfo(current.getDouble("temperature_2m"), current.getDouble("apparent_temperature"), current.getDouble("wind_speed_10m"), current.getInt("weather_code"))
    }
}

private fun weatherDescription(code: Int): String = when (code) {
    0 -> "Ciel dégagé"
    1, 2 -> "Peu nuageux"
    3 -> "Couvert"
    45, 48 -> "Brouillard"
    51, 53, 55, 56, 57 -> "Bruine"
    61, 63, 65, 66, 67 -> "Pluie"
    71, 73, 75, 77 -> "Neige"
    80, 81, 82 -> "Averses"
    85, 86 -> "Averses de neige"
    95, 96, 99 -> "Orage"
    else -> "Conditions météo"
}

@Composable
fun WeatherScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var location by remember { mutableStateOf(getLastLocation(context)) }
    var weather by remember { mutableStateOf<WeatherInfo?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        location = getLastLocation(context)
        requestCurrentLocation(context) { location = it }
    }
    LaunchedEffect(location?.latitude, location?.longitude) {
        loading = true
        try {
            val loc = location
            weather = loadWeather(loc?.latitude ?: 47.2184, loc?.longitude ?: -1.5536)
            error = null
        } catch (e: Exception) {
            error = e.message ?: "Erreur météo"
        } finally { loading = false }
    }
    LaunchedEffect(Unit) {
        while (true) { now = System.currentTimeMillis(); delay(1000) }
    }
    val zoned = java.time.Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault())
    Column(modifier.fillMaxSize().background(FeatureCream).padding(16.dp)) {
        Text("Météo, date et heure", color = FeatureGreen, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
        Card(Modifier.fillMaxWidth().padding(top = 14.dp), colors = CardDefaults.cardColors(containerColor = FeatureGreen), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(zoned.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRANCE)), color = Color.White, fontSize = 16.sp)
                Text(zoned.format(DateTimeFormatter.ofPattern("HH:mm:ss")), color = FeatureGold, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                Text("Heure locale du téléphone", color = Color.White.copy(alpha = .75f), fontSize = 11.sp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Conditions actuelles", color = FeatureGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = { location = getLastLocation(context); requestCurrentLocation(context) { location = it } }) { Icon(Icons.Default.Refresh, contentDescription = "Actualiser", tint = FeatureGreen) }
        }
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.WbSunny, contentDescription = null, tint = FeatureGold, modifier = Modifier.size(44.dp))
                if (loading) CircularProgressIndicator(color = FeatureGreen, modifier = Modifier.padding(12.dp))
                weather?.let {
                    Text("${it.temperature.toInt()}°C", color = FeatureGreen, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                    Text(weatherDescription(it.code), color = FeatureGreen, fontSize = 17.sp)
                    Text("Ressenti ${it.feelsLike.toInt()}° · Vent ${it.wind.toInt()} km/h", color = Color.Gray, fontSize = 13.sp)
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text(if (location == null) "Position par défaut : Nantes" else "Position GPS du téléphone", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
        Button(onClick = {
            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (!fine && !coarse) permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            else location = getLastLocation(context)
        }, modifier = Modifier.fillMaxWidth().padding(top = 14.dp), colors = ButtonDefaults.buttonColors(containerColor = FeatureGreen)) {
            Icon(Icons.Default.LocationOn, contentDescription = null)
            Text("Utiliser ma géolocalisation")
        }
        Text("Données météo fournies par Open-Meteo.", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

private fun requestCurrentLocation(context: Context, onLocation: (Location) -> Unit) {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!fine && !coarse) return
    try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val provider = if (fine && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            LocationManager.GPS_PROVIDER
        } else {
            LocationManager.NETWORK_PROVIDER
        }
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                onLocation(location)
                manager.removeUpdates(this)
            }
        }
        manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
    } catch (_: Exception) {
        // La dernière position connue reste utilisée si le fournisseur n'est pas disponible.
    }
}

private fun getLastLocation(context: Context): Location? {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!fine && !coarse) return null
    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        manager.getProviders(true).mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    } catch (_: SecurityException) { null }
}

private data class HalalPlace(val name: String, val kind: String, val lat: Double, val lon: Double, val distance: Double?)

private suspend fun loadHalalPlaces(lat: Double, lon: Double): List<HalalPlace> = withContext(Dispatchers.IO) {
    val query = """[out:json][timeout:20];(node["amenity"~"restaurant|fast_food|cafe"]["cuisine"~"halal",i](around:7000,$lat,$lon);way["amenity"~"restaurant|fast_food|cafe"]["cuisine"~"halal",i](around:7000,$lat,$lon);node["shop"~"butcher|supermarket|convenience"]["diet:halal"="yes"](around:7000,$lat,$lon);way["shop"~"butcher|supermarket|convenience"]["diet:halal"="yes"](around:7000,$lat,$lon););out center tags;"""
    val request = Request.Builder().url("https://overpass-api.de/api/interpreter?data=" + Uri.encode(query)).header("User-Agent", "AlQuranHome/1.0").build()
    featureHttp.newCall(request).execute().use { response ->
        if (!response.isSuccessful) error("Recherche de commerces indisponible")
        val elements = JSONObject(response.body?.string().orEmpty()).optJSONArray("elements") ?: return@withContext emptyList()
        buildList {
            for (i in 0 until elements.length()) {
                val element = elements.optJSONObject(i) ?: continue
                val tags = element.optJSONObject("tags") ?: continue
                val name = tags.optString("name").takeIf { it.isNotBlank() } ?: continue
                val eLat = if (element.has("lat")) element.optDouble("lat") else element.optJSONObject("center")?.optDouble("lat") ?: continue
                val eLon = if (element.has("lon")) element.optDouble("lon") else element.optJSONObject("center")?.optDouble("lon") ?: continue
                val kind = when {
                    tags.has("shop") -> when(tags.optString("shop")) { "butcher" -> "Boucherie"; "supermarket" -> "Supermarché"; else -> "Commerce" }
                    tags.optString("amenity") == "fast_food" -> "Restauration rapide"
                    else -> "Restaurant"
                }
                val resultsLat = lat
                val resultsLon = lon
                val output = FloatArray(1)
                Location.distanceBetween(resultsLat, resultsLon, eLat, eLon, output)
                add(HalalPlace(name, kind, eLat, eLon, output[0].toDouble()))
            }
        }.distinctBy { it.name.lowercase(Locale.ROOT) }.sortedBy { it.distance }.take(50)
    }
}

@Composable
fun HalalPlacesScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var location by remember { mutableStateOf(getLastLocation(context)) }
    var places by remember { mutableStateOf<List<HalalPlace>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        location = getLastLocation(context)
        requestCurrentLocation(context) { location = it }
    }
    LaunchedEffect(location?.latitude, location?.longitude) {
        loading = true
        try {
            val lat = location?.latitude ?: 47.2184
            val lon = location?.longitude ?: -1.5536
            places = loadHalalPlaces(lat, lon)
            error = null
        } catch (e: Exception) { error = e.message ?: "Erreur de recherche" }
        finally { loading = false }
    }
    Column(modifier.fillMaxSize().background(FeatureCream).padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Store, contentDescription = null, tint = FeatureGreen)
            Text("Halal à proximité", color = FeatureGreen, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp).weight(1f))
            IconButton(onClick = { location = getLastLocation(context); requestCurrentLocation(context) { location = it } }) { Icon(Icons.Default.Refresh, contentDescription = "Actualiser") }
        }
        Text("Restaurants, boucheries et magasins signalés halal autour de toi.", color = Color.Gray, fontSize = 12.sp)
        Button(onClick = {
            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (!fine && !coarse) permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            else location = getLastLocation(context)
        }, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), colors = ButtonDefaults.buttonColors(containerColor = FeatureGreen)) {
            Icon(Icons.Default.LocationOn, contentDescription = null)
            Text("Me géolocaliser")
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = FeatureGold)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp)) }
        if (!loading && places.isEmpty() && error == null) Text("Aucun résultat trouvé dans un rayon de 7 km. Essaie d'actualiser ou d'autoriser la localisation.", color = Color.Gray, modifier = Modifier.padding(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(places) { place ->
                Card(Modifier.fillMaxWidth().clickable {
                    val uri = Uri.parse("geo:${place.lat},${place.lon}?q=${place.lat},${place.lon}(${Uri.encode(place.name)})")
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                }, colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(place.name, color = FeatureGreen, fontWeight = FontWeight.Bold)
                            Text(place.kind, color = Color.Gray, fontSize = 12.sp)
                            Text("Source : OpenStreetMap · information halal déclarée dans les tags", color = Color.Gray, fontSize = 9.sp)
                        }
                        Text(place.distance?.let { "${(it / 1000).formatDistance()} km" } ?: "", color = FeatureGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

private fun Double.formatDistance(): String = String.format(Locale.FRANCE, "%.1f", this)
