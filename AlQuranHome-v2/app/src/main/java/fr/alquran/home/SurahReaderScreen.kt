package fr.alquran.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.cast.MediaRouteButton
import androidx.media3.cast.rememberMediaRouteButtonState

private val ReaderGreen = Color(0xFF064E3B)
private val ReaderGold = Color(0xFFD6B56D)
private val ReaderCream = Color(0xFFF7F5EF)

@Composable
fun SurahReaderScreen(
    surah: Surah,
    repository: QuranRepository,
    onBack: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPlayPause: () -> Unit,
    playing: Boolean,
    reciterName: String,
    castEnabled: Boolean
) {
    var ayahs by remember(surah.number) { mutableStateOf<List<QuranAyah>>(emptyList()) }
    var loading by remember(surah.number) { mutableStateOf(true) }
    var error by remember(surah.number) { mutableStateOf<String?>(null) }
    var fontSize by remember { mutableIntStateOf(30) }

    LaunchedEffect(surah.number) {
        loading = true
        error = null
        ayahs = emptyList()
        try {
            ayahs = repository.verses(surah.number)
        } catch (e: Exception) {
            error = e.message ?: "Impossible de charger le texte arabe."
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(ReaderCream)) {
        Row(
            Modifier.fillMaxWidth().background(ReaderGreen).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Retour aux sourates", tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text(surah.transliteration, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("${surah.arabic} · ${surah.verses} versets", color = ReaderGold, fontSize = 13.sp)
            }
            if (castEnabled) {
                val castButtonState = rememberMediaRouteButtonState()
                MediaRouteButton(state = castButtonState)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Taille du texte", color = ReaderGreen, fontSize = 12.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = { fontSize = (fontSize - 2).coerceAtLeast(22) }) { Text("A−") }
            Text(fontSize.toString(), color = ReaderGreen, fontWeight = FontWeight.Bold)
            TextButton(onClick = { fontSize = (fontSize + 2).coerceAtMost(42) }) { Text("A+") }
        }

        if (loading) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = ReaderGreen)
                    Text("Chargement du texte coranique…", color = Color.Gray, modifier = Modifier.padding(top = 12.dp))
                }
            }
        } else if (error != null) {
            Box(Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(error ?: "Erreur", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = ReaderGreen),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(surah.arabic, color = ReaderGold, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                            Text("${surah.transliteration} · ${surah.verses} versets", color = Color.White, fontSize = 13.sp)
                            if (surah.number != 1 && surah.number != 9) {
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    color = Color.White,
                                    fontSize = 25.sp,
                                    fontFamily = FontFamily.Serif,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                items(ayahs, key = { it.numberInSurah }) { ayah ->
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Text(
                                ayah.text,
                                modifier = Modifier.fillMaxWidth(),
                                color = ReaderGreen,
                                fontSize = fontSize.sp,
                                lineHeight = (fontSize + 20).sp,
                                fontFamily = FontFamily.Serif,
                                textAlign = TextAlign.Right
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                                Text(
                                    "۞  ${ayah.numberInSurah}  ۞",
                                    color = ReaderGold,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }

        Card(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = ReaderGreen),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevious, enabled = surah.number > 1) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Sourate précédente", tint = Color.White)
                }
                Column(Modifier.weight(1f)) {
                    Text(reciterName, color = Color.White, fontSize = 11.sp, maxLines = 1)
                    Button(
                        onClick = onPlayPause,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ReaderGold, contentColor = ReaderGreen)
                    ) {
                        Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                        Text(if (playing) "Pause audio" else "Écouter la sourate")
                    }
                }
                IconButton(onClick = onNext, enabled = surah.number < 114) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Sourate suivante", tint = Color.White)
                }
            }
        }
    }
}
