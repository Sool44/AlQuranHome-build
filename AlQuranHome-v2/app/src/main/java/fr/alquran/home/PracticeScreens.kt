package fr.alquran.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PracticeGreen = Color(0xFF064E3B)
private val PracticeGold = Color(0xFFD6B56D)
private val PracticeCream = Color(0xFFF7F5EF)

private data class PrayerEntry(val name: String, val time: String)

@Composable
fun PrayerHomeScreen(modifier: Modifier = Modifier) {
    val repository = remember { PrayerTimesRepository() }
    val context = androidx.compose.ui.platform.LocalContext.current
    val settings = remember(context) { context.getSharedPreferences("prayer_settings", android.content.Context.MODE_PRIVATE) }
    var method by remember { mutableIntStateOf(settings.getInt("method", 12)) }
    var school by remember { mutableIntStateOf(settings.getInt("school", 0)) }
    var showSettings by remember { mutableStateOf(false) }
    var day by remember { mutableStateOf<PrayerDay?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    val scope = rememberCoroutineScope()

    suspend fun refresh() {
        loading = true
        error = null
        try {
            day = repository.today(method, school)
        } catch (e: Exception) {
            error = e.message ?: "Impossible de récupérer les horaires."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(method, school) {
        refresh()
    }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }


    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Réglages des horaires") },
            text = {
                Column {
                    Text("Méthode de calcul", fontWeight = FontWeight.Bold, color = PracticeGreen)
                    listOf(12 to "UOIF / Musulmans de France (12°)", 3 to "Muslim World League", 4 to "Umm al-Qura").forEach { (value, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { method = value }) {
                            RadioButton(selected = method == value, onClick = { method = value })
                            Text(label, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Calcul de Asr", fontWeight = FontWeight.Bold, color = PracticeGreen)
                    listOf(0 to "Standard (Chafiite / Malékite / Hanbalite)", 1 to "Hanafite").forEach { (value, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { school = value }) {
                            RadioButton(selected = school == value, onClick = { school = value })
                            Text(label, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    settings.edit().putInt("method", method).putInt("school", school).apply()
                    showSettings = false
                    scope.launch { refresh() }
                }) { Text("Appliquer") }
            },
            dismissButton = { TextButton(onClick = { showSettings = false }) { Text("Annuler") } }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(PracticeCream).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("السَّلَامُ عَلَيْكُمْ", color = PracticeGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Nantes, France", color = Color.Gray, fontSize = 13.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { showSettings = true }) { Text("Réglages", color = PracticeGreen) }
                    IconButton(onClick = { scope.launch { refresh() } }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualiser les horaires", tint = PracticeGreen)
                    }
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PracticeGreen),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("مَوَاقِيتُ الصَّلَاة", color = PracticeGold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Horaires de prière", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(day?.let { "${it.hijriDay} ${it.hijriMonth} ${it.hijriYear} H" } ?: "Calendrier hégirien", color = Color.White.copy(alpha = .85f), fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    val next = day?.let { nextPrayer(it, now) }
                    Text(next?.first ?: if (loading) "Chargement…" else "Prochaine prière", color = PracticeGold, fontSize = 14.sp)
                    Text(next?.second ?: "--:--:--", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Text("Temps restant", color = Color.White.copy(alpha = .75f), fontSize = 11.sp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Les cinq prières", color = PracticeGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Aujourd'hui", color = Color.Gray, fontSize = 12.sp)
            }
        }
        if (loading && day == null) {
            item { Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PracticeGreen) } }
        }
        error?.let { message ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE9E5))) {
                    Column(Modifier.padding(14.dp)) {
                        Text(message, color = Color(0xFF9C2F20))
                        Text("Vérifie ta connexion puis actualise.", color = Color(0xFF9C2F20), fontSize = 12.sp)
                    }
                }
            }
        }
        day?.let { prayerDay ->
            items(listOf(
                PrayerEntry("Fajr", prayerDay.fajr),
                PrayerEntry("Dohr", prayerDay.dhuhr),
                PrayerEntry("Asr", prayerDay.asr),
                PrayerEntry("Maghrib", prayerDay.maghrib),
                PrayerEntry("Isha", prayerDay.isha)
            )) { prayer ->
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).background(PracticeGold, CircleShape))
                        Text(prayer.name, Modifier.weight(1f).padding(start = 12.dp), color = PracticeGreen, fontWeight = FontWeight.SemiBold)
                        Text(prayer.time, color = PracticeGreen, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE7EEE8)), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("Calendrier hégirien", color = PracticeGreen, fontWeight = FontWeight.Bold)
                    Text(day?.let { "${it.hijriDay} ${it.hijriMonth} ${it.hijriYear} H" } ?: "Date hégirienne en attente", color = PracticeGreen, fontSize = 17.sp)
                    Text("Jours blancs : 13, 14 et 15 de chaque mois lunaire · Jeûne recommandé les lundis et jeudis.", color = Color.DarkGray, fontSize = 12.sp)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE7EEE8)), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("Méthode de calcul", color = PracticeGreen, fontWeight = FontWeight.Bold)
                    Text("UOIF / Musulmans de France · Fajr et Isha à 12° · Asr standard (Chafiite / Malékite / Hanbalite).", color = Color.DarkGray, fontSize = 12.sp)
                    Text("Horaires calculés pour Nantes. Ils peuvent différer de ceux d'une mosquée.", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

private fun nextPrayer(day: PrayerDay, nowMillis: Long): Pair<String, String> {
    val zone = ZoneId.of("Europe/Paris")
    val now = java.time.Instant.ofEpochMilli(nowMillis).atZone(zone)
    val entries = listOf(
        "Fajr" to day.fajr, "Dohr" to day.dhuhr, "Asr" to day.asr,
        "Maghrib" to day.maghrib, "Isha" to day.isha
    )
    val next = entries.firstOrNull { (_, value) ->
        runCatching { LocalTime.parse(value).atDate(now.toLocalDate()).atZone(zone).isAfter(now) }.getOrDefault(false)
    }
    val target = if (next != null) {
        LocalTime.parse(next.second).atDate(now.toLocalDate()).atZone(zone)
    } else {
        LocalTime.parse(day.fajr).atDate(now.toLocalDate().plusDays(1)).atZone(zone)
    }
    val seconds = (target.toEpochSecond() - now.toEpochSecond()).coerceAtLeast(0)
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainingSeconds = seconds % 60
    val label = next?.first ?: "Fajr (demain)"
    return label to String.format(Locale.FRANCE, "%02d:%02d:%02d", hours, minutes, remainingSeconds)
}

private data class Dhikr(
    val title: String,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val repetitions: Int,
    val source: String
)

private val authenticAdhkar = listOf(
    Dhikr(
        "Protection du matin et du soir",
        "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
        "Bismillāhi-lladhī lā yaḍurru ma‘a-smihi shay’un fi-l-arḍi wa lā fi-s-samā’i wa huwa-s-samī‘u-l-‘alīm.",
        "Au nom d'Allah, avec le nom duquel rien ne peut nuire sur terre ni dans le ciel. Il est Celui qui entend tout et sait tout.",
        3,
        "Abû Dâwûd 5088 · At-Tirmidhî 3388"
    ),
    Dhikr(
        "Agréer Allah comme Seigneur",
        "رَضِيتُ بِاللَّهِ رَبًّا وَبِالْإِسْلَامِ دِينًا وَبِمُحَمَّدٍ نَبِيًّا",
        "Raḍītu billāhi rabban, wa bi-l-islāmi dīnan, wa bi-Muḥammadin nabiyyan.",
        "J'agrée Allah comme Seigneur, l'islam comme religion et Muhammad comme prophète.",
        3,
        "Abû Dâwûd 5072"
    ),
    Dhikr(
        "Glorification",
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
        "Subḥāna-llāhi wa biḥamdih.",
        "Gloire et louange à Allah.",
        100,
        "Sahih al-Bukhari 6405 · Sahih Muslim 2691"
    )
)

@Composable
fun AdhkarScreen(modifier: Modifier = Modifier) {
    var evening by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(PracticeCream)) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text("الأذكار", color = PracticeGreen, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Invocations du matin et du soir", color = Color.Gray)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { evening = false }, colors = ButtonDefaults.buttonColors(containerColor = if (!evening) PracticeGreen else Color.White, contentColor = if (!evening) Color.White else PracticeGreen)) { Text("Matin") }
                Button(onClick = { evening = true }, colors = ButtonDefaults.buttonColors(containerColor = if (evening) PracticeGreen else Color.White, contentColor = if (evening) Color.White else PracticeGreen)) { Text("Soir") }
            }
            Text(if (evening) "À réciter après le ‘Asr jusqu'au soir." else "À réciter après la prière du Fajr jusqu'au lever du soleil.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(authenticAdhkar) { dhikr -> DhikrCard(dhikr) }
            item {
                Text("Les références sont indiquées pour chaque invocation. Les horaires de récitation peuvent faire l'objet de divergences dans les ouvrages d'adhkar.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(vertical = 10.dp))
            }
        }
    }
}

@Composable
private fun DhikrCard(dhikr: Dhikr) {
    var count by remember(dhikr.title) { mutableIntStateOf(0) }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(dhikr.title, color = PracticeGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(dhikr.arabic, color = PracticeGreen, fontSize = 24.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
            Text(dhikr.transliteration, color = Color.DarkGray, fontSize = 13.sp)
            Text(dhikr.meaning, color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Répétitions : $count / ${dhikr.repetitions}", color = PracticeGreen, fontWeight = FontWeight.SemiBold)
                    Text(dhikr.source, color = Color.Gray, fontSize = 10.sp)
                }
                Button(
                    onClick = { count = if (count >= dhikr.repetitions) 0 else count + 1 },
                    colors = ButtonDefaults.buttonColors(containerColor = PracticeGreen)
                ) { Text(if (count >= dhikr.repetitions) "Recommencer" else "Compter") }
            }
            LinearProgressIndicator(
                progress = { count.toFloat() / dhikr.repetitions.toFloat() },
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                color = PracticeGold
            )
        }
    }
}


@Composable
fun ReadingProgressCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val today = java.time.LocalDate.now().toString()
    val prefs = remember(context) { context.getSharedPreferences("quran_reading_progress", android.content.Context.MODE_PRIVATE) }
    var pages by remember(today) { mutableIntStateOf(prefs.getInt(today, 0).coerceIn(0, 20)) }
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE7EEE8)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text("Mon programme de lecture", color = PracticeGreen, fontWeight = FontWeight.Bold)
            Text("Objectif : 20 pages par jour · environ un khatm en 30 jours", color = Color.Gray, fontSize = 11.sp)
            Text("$pages / 20 pages aujourd'hui", color = PracticeGreen, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
            LinearProgressIndicator(
                progress = { pages / 20f },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                color = PracticeGold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    pages = (pages - 1).coerceAtLeast(0)
                    prefs.edit().putInt(today, pages).apply()
                }, enabled = pages > 0, colors = ButtonDefaults.buttonColors(containerColor = PracticeGreen)) { Text("−1") }
                Button(onClick = {
                    pages = (pages + 1).coerceAtMost(20)
                    prefs.edit().putInt(today, pages).apply()
                }, enabled = pages < 20, colors = ButtonDefaults.buttonColors(containerColor = PracticeGreen)) { Text("+1 page lue") }
            }
        }
    }
}
