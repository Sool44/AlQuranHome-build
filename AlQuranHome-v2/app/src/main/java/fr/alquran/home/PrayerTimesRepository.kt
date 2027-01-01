package fr.alquran.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

data class PrayerDay(
    val fajr: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val hijriDay: String,
    val hijriMonth: String,
    val hijriYear: String,
    val gregorianDate: String
)

class PrayerTimesRepository {
    private val client = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun today(method: Int = 12, school: Int = 0): PrayerDay = withContext(Dispatchers.IO) {
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ROOT))
        val url = "https://api.aladhan.com/v1/timings/$date?latitude=47.2184&longitude=-1.5536&method=$method&school=$school&timezonestring=Europe%2FParis"
        val request = Request.Builder().url(url).header("Accept", "application/json").build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Horaires indisponibles (HTTP ${response.code})")
            val root = JSONObject(response.body?.string() ?: error("Réponse vide"))
            if (root.optInt("code") != 200) error("Le service des horaires a renvoyé une erreur.")
            val data = root.getJSONObject("data")
            val timings = data.getJSONObject("timings")
            val hijri = data.getJSONObject("date").getJSONObject("hijri")
            fun time(key: String) = timings.getString(key).substringBefore(" ").trim()
            PrayerDay(
                fajr = time("Fajr"),
                dhuhr = time("Dhuhr"),
                asr = time("Asr"),
                maghrib = time("Maghrib"),
                isha = time("Isha"),
                hijriDay = hijri.optString("day"),
                hijriMonth = hijri.getJSONObject("month").optString("en"),
                hijriYear = hijri.optString("year"),
                gregorianDate = data.getJSONObject("date").getJSONObject("gregorian").optString("date")
            )
        }
    }
}
