package fr.alquran.home

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.cast.CastPlayer
import androidx.media3.cast.MediaRouteButton
import androidx.media3.cast.rememberMediaRouteButtonState
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.ExperimentalApi
import kotlinx.coroutines.launch

private val Emerald = Color(0xFF064E3B)
private val EmeraldLight = Color(0xFF0F766E)
private val Gold = Color(0xFFD6B56D)
private val Cream = Color(0xFFF7F5EF)

@OptIn(UnstableApi::class, ExperimentalApi::class)
class MainActivity : FragmentActivity() {
    private var localPlayer: ExoPlayer? = null
    private var castPlayer: CastPlayer? = null

    override fun onStart() {
        super.onStart()

        // Media3 recommande de créer les lecteurs d'une Activity dans onStart/onResume.
        val local = ExoPlayer.Builder(this).build()
        localPlayer = local
        castPlayer = if ((application as MainApplication).castAvailable) {
            try {
                CastPlayer.Builder(this).setLocalPlayer(local).build()
            } catch (e: Exception) {
                android.util.Log.e("AlQuranHome", "Cast indisponible, lecteur local conservé", e)
                null
            }
        } else {
            null
        }

        val activePlayer: Player = castPlayer ?: local
        setContent { QuranScreen(activePlayer, castPlayer != null) }
    }

    override fun onStop() {
        // Libère le lecteur local lorsque l'Activity n'est plus visible.
        localPlayer?.release()
        localPlayer = null
        castPlayer = null
        super.onStop()
    }
}

@OptIn(UnstableApi::class, ExperimentalApi::class)
@Composable
private fun QuranScreen(player: Player, castEnabled: Boolean) {
    val repo = remember { QuranRepository() }
    val context = LocalContext.current
    val readerPrefs = remember(context) { context.getSharedPreferences("quran_reader", android.content.Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(QuranSurahs.all.firstOrNull { it.number == readerPrefs.getInt("last_surah", 1) } ?: QuranSurahs.all.first()) }
    var readingSurah by remember { mutableStateOf<Surah?>(null) }
    var riwaya by remember { mutableStateOf("hafs") }
    var reciters by remember { mutableStateOf<List<Reciter>>(emptyList()) }
    var reciter by remember { mutableStateOf<Reciter?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var playing by remember { mutableStateOf(false) }
    var showReciters by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(riwaya) {
        loading = true; error = null
        try {
            reciters = repo.reciters(riwaya)
            reciter = reciters.firstOrNull()
            if (reciters.isEmpty()) error = "Aucun réciteur reçu pour cette lecture."
        } catch (e: Exception) { error = e.message ?: "Erreur réseau" }
        loading = false
    }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Emerald, secondary = Gold, background = Cream)) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                NavigationBar(containerColor = Emerald) {
                    NavigationBarItem(selectedTab == 0, { selectedTab = 0 }, icon = { Icon(Icons.Default.AccessTime, null) },
                        label = { Text("Prières", color = Color.White, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, unselectedIconColor = Color.LightGray, indicatorColor = EmeraldLight))
                    NavigationBarItem(selectedTab == 1, { selectedTab = 1 }, icon = { Icon(Icons.Default.SelfImprovement, null) },
                        label = { Text("Adhkar", color = Color.White, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, unselectedIconColor = Color.LightGray, indicatorColor = EmeraldLight))
                    NavigationBarItem(selectedTab == 2, { selectedTab = 2 }, icon = { Icon(Icons.Default.CalendarMonth, null) },
                        label = { Text("Dates", color = Color.White, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, unselectedIconColor = Color.LightGray, indicatorColor = EmeraldLight))
                    NavigationBarItem(selectedTab == 3, { selectedTab = 3 }, icon = { Icon(Icons.Default.WbSunny, null) },
                        label = { Text("Météo", color = Color.White, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, unselectedIconColor = Color.LightGray, indicatorColor = EmeraldLight))
                    NavigationBarItem(selectedTab == 4, { selectedTab = 4 }, icon = { Icon(Icons.Default.Store, null) },
                        label = { Text("Halal", color = Color.White, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, unselectedIconColor = Color.LightGray, indicatorColor = EmeraldLight))
                    NavigationBarItem(selectedTab == 5, { selectedTab = 5 }, icon = { Icon(Icons.Default.MenuBook, null) },
                        label = { Text("Coran", color = Color.White, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, unselectedIconColor = Color.LightGray, indicatorColor = EmeraldLight))
                }
            }
        ) { padding ->
            if (selectedTab == 0) {
                PrayerHomeScreen(Modifier.padding(padding))
            } else if (selectedTab == 1) {
                AdhkarScreen(Modifier.padding(padding))
            } else if (selectedTab == 2) {
                ImportantDatesScreen(Modifier.padding(padding))
            } else if (selectedTab == 3) {
                WeatherScreen(Modifier.padding(padding))
            } else if (selectedTab == 4) {
                HalalPlacesScreen(Modifier.padding(padding))
            } else if (readingSurah != null) {
                val activeSurah = readingSurah!!
                SurahReaderScreen(
                    surah = activeSurah,
                    repository = repo,
                    onBack = { readingSurah = null },
                    onPrevious = {
                        QuranSurahs.all.getOrNull(activeSurah.number - 2)?.let {
                            selected = it
                            readingSurah = it
                            readerPrefs.edit().putInt("last_surah", it.number).apply()
                        }
                    },
                    onNext = {
                        QuranSurahs.all.getOrNull(activeSurah.number)?.let {
                            selected = it
                            readingSurah = it
                            readerPrefs.edit().putInt("last_surah", it.number).apply()
                        }
                    },
                    onPlayPause = {
                        val r = reciter
                        if (r != null) {
                            val url = "${r.server}/${activeSurah.number.toString().padStart(3, '0')}.mp3"
                            if (player.mediaItemCount == 0 || player.currentMediaItem?.localConfiguration?.uri.toString() != url) {
                                player.setMediaItem(MediaItem.fromUri(url))
                                player.prepare()
                            }
                            if (player.isPlaying) player.pause() else player.play()
                        }
                    },
                    playing = playing,
                    reciterName = reciter?.name ?: "Réciteur non chargé",
                    castEnabled = castEnabled
                )
            } else {
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                ReadingProgressCard()
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("السَّلَامُ عَلَيْكُمْ", color = Emerald, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("Al-Quran Home", color = Emerald, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("114 sourates · Hafs et Warsh", color = Color.Gray, fontSize = 12.sp)
                    }
                    if (castEnabled) {
                        val castButtonState = rememberMediaRouteButtonState()
                        CompositionLocalProvider(LocalContentColor provides Emerald) {
                            MediaRouteButton(state = castButtonState)
                        }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Emerald), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("الْقُرْآنُ الْكَرِيمُ", color = Gold, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Text("Écoute du Saint Coran", color = Color.White)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = riwaya == "hafs", onClick = { riwaya = "hafs" }, label = { Text("Hafs") })
                    FilterChip(selected = riwaya == "warsh", onClick = { riwaya = "warsh" }, label = { Text("Warsh") })
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showReciters = true }) { Text("Réciteurs (${reciters.size})") }
                }
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                OutlinedTextField(
                    value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Rechercher une sourate") }, leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true, shape = RoundedCornerShape(14.dp)
                )
                Text("Les 114 sourates", color = Emerald, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(QuranSurahs.all.filter {
                        it.transliteration.contains(search, true) || it.arabic.contains(search) || it.number.toString() == search
                    }) { s ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selected = s; readingSurah = s; readerPrefs.edit().putInt("last_surah", s.number).apply() },
                            colors = CardDefaults.cardColors(containerColor = if (selected.number == s.number) Color(0xFFE6EFE9) else Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(34.dp).background(Emerald, CircleShape), contentAlignment = Alignment.Center) {
                                    Text("${s.number}", color = Gold, fontWeight = FontWeight.Bold)
                                }
                                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                    Text(s.transliteration, color = Emerald, fontWeight = FontWeight.SemiBold)
                                    Text("${s.verses} versets", color = Color.Gray, fontSize = 11.sp)
                                }
                                Text(s.arabic, color = Emerald, fontSize = 22.sp)
                            }
                        }
                    }
                }
                Card(Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = Emerald), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("LECTURE", color = Gold, fontSize = 10.sp)
                            Text("${selected.arabic} · ${selected.transliteration}", color = Color.White, fontWeight = FontWeight.Bold)
                            Text(reciter?.name ?: "Chargement des récitateurs…", color = Color.White.copy(alpha = .8f), fontSize = 11.sp)
                        }
                        IconButton(onClick = {
                            val r = reciter ?: return@IconButton
                            val url = "${r.server}/${selected.number.toString().padStart(3, '0')}.mp3"
                            if (player.mediaItemCount == 0 || player.currentMediaItem?.localConfiguration?.uri.toString() != url) {
                                player.setMediaItem(MediaItem.fromUri(url))
                                player.prepare()
                            }
                            if (player.isPlaying) player.pause() else player.play()
                        }, modifier = Modifier.background(Gold, CircleShape)) {
                            Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, "Lecture / pause", tint = Emerald)
                        }
                    }
                }
            }
            }
        }
        if (showReciters) {
            AlertDialog(
                onDismissRequest = { showReciters = false },
                title = { Text("Choisir un réciteur") },
                text = {
                    LazyColumn(Modifier.heightIn(max = 420.dp)) {
                        items(reciters) { r ->
                            Text(
                                "${r.name} · ${r.riwaya}",
                                Modifier.fillMaxWidth().clickable { reciter = r; showReciters = false }.padding(12.dp),
                                color = Emerald
                            )
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showReciters = false }) { Text("Fermer") } }
            )
        }
    }
}
