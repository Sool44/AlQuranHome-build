package fr.alquran.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

data class Reciter(val id: String, val name: String, val riwaya: String, val server: String)
data class Surah(val number: Int, val arabic: String, val transliteration: String, val verses: Int)
data class QuranAyah(val numberInSurah: Int, val text: String)

class QuranRepository {
    private val http = OkHttpClient.Builder()
        .callTimeout(30, TimeUnit.SECONDS)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun verses(surahNumber: Int): List<QuranAyah> = withContext(Dispatchers.IO) {
        require(surahNumber in 1..114) { "Numéro de sourate invalide" }
        val url = "https://api.alquran.cloud/v1/surah/$surahNumber/quran-uthmani"
        val json = JSONObject(get(url))
        if (json.optString("code") != "200") {
            error(json.optString("status").ifBlank { "Texte coranique indisponible" })
        }
        val data = json.optJSONObject("data") ?: error("Réponse coranique invalide")
        val ayahs = data.optJSONArray("ayahs") ?: error("Versets introuvables")
        buildList {
            for (i in 0 until ayahs.length()) {
                val ayah = ayahs.optJSONObject(i) ?: continue
                val text = ayah.optString("text").trim()
                if (text.isNotBlank()) add(QuranAyah(ayah.optInt("numberInSurah", i + 1), text))
            }
        }.also { if (it.isEmpty()) error("Aucun verset reçu pour cette sourate") }
    }

    suspend fun reciters(riwaya: String): List<Reciter> = withContext(Dispatchers.IO) {
        // Ne pas envoyer "hafs"/"warsh" au paramètre rewaya de v3 :
        // ce paramètre attend un identifiant numérique. On récupère toutes
        // les éditions puis on filtre leur nom localement.
        val url = "https://mp3quran.net/api/v3/reciters?language=ar"
        val json = JSONObject(get(url))
        val apiErrors = json.optJSONArray("Errors")
        if (apiErrors != null && apiErrors.length() > 0) {
            error(apiErrors.opt(0)?.toString() ?: "Erreur renvoyée par MP3Quran")
        }

        val arr = json.optJSONArray("reciters") ?: return@withContext emptyList()
        val wanted = riwaya.lowercase(Locale.ROOT)
        buildList {
            for (i in 0 until arr.length()) {
                val reciterObject = arr.optJSONObject(i) ?: continue
                val reciterName = reciterObject.optString("name").trim()
                val editions = reciterObject.optJSONArray("moshaf") ?: continue

                for (j in 0 until editions.length()) {
                    val edition = editions.optJSONObject(j) ?: continue
                    val editionName = edition.optString("name").trim()
                    val server = edition.optString("server").trim().trimEnd('/')
                    if (server.isBlank() || editionName.isBlank()) continue

                    val normalized = editionName.lowercase(Locale.ROOT)
                    val matches = if (wanted == "warsh") {
                        normalized.contains("warsh") || editionName.contains("ورش")
                    } else {
                        normalized.contains("hafs") || editionName.contains("حفص")
                    }
                    if (!matches) continue

                    val editionId = edition.optString("id").ifBlank {
                        "${reciterObject.optString("id")}-$j"
                    }
                    add(
                        Reciter(
                            id = editionId,
                            name = reciterName,
                            riwaya = editionName,
                            server = server
                        )
                    )
                }
            }
        }.distinctBy { it.id }.sortedBy { it.name.lowercase(Locale.ROOT) }
    }

    private fun get(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "AlQuranHome/0.3 Android")
            .header("Accept", "application/json")
            .build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("MP3Quran indisponible (HTTP ${response.code})")
            return response.body?.string() ?: error("Réponse vide de MP3Quran")
        }
    }
}

/** Noms des 114 sourates. Numéro et nom arabe sont fixes ; compte de versets fourni pour l'affichage. */
object QuranSurahs {
    val all = listOf(
        "الفاتحة|Al-Fatiha|7","البقرة|Al-Baqara|286","آل عمران|Al-Imran|200","النساء|An-Nisa|176",
        "المائدة|Al-Maida|120","الأنعام|Al-Anam|165","الأعراف|Al-Araf|206","الأنفال|Al-Anfal|75",
        "التوبة|At-Tawba|129","يونس|Yunus|109","هود|Hud|123","يوسف|Yusuf|111","الرعد|Ar-Rad|43",
        "إبراهيم|Ibrahim|52","الحجر|Al-Hijr|99","النحل|An-Nahl|128","الإسراء|Al-Isra|111",
        "الكهف|Al-Kahf|110","مريم|Maryam|98","طه|Ta-Ha|135","الأنبياء|Al-Anbiya|112",
        "الحج|Al-Hajj|78","المؤمنون|Al-Muminun|118","النور|An-Nur|64","الفرقان|Al-Furqan|77",
        "الشعراء|Ash-Shuara|227","النمل|An-Naml|93","القصص|Al-Qasas|88","العنكبوت|Al-Ankabut|69",
        "الروم|Ar-Rum|60","لقمان|Luqman|34","السجدة|As-Sajda|30","الأحزاب|Al-Ahzab|73",
        "سبأ|Saba|54","فاطر|Fatir|45","يس|Ya-Sin|83","الصافات|As-Saffat|182","ص|Sad|88",
        "الزمر|Az-Zumar|75","غافر|Ghafir|85","فصلت|Fussilat|54","الشورى|Ash-Shura|53",
        "الزخرف|Az-Zukhruf|89","الدخان|Ad-Dukhan|59","الجاثية|Al-Jathiya|37","الأحقاف|Al-Ahqaf|35",
        "محمد|Muhammad|38","الفتح|Al-Fath|29","الحجرات|Al-Hujurat|18","ق|Qaf|45",
        "الذاريات|Adh-Dhariyat|60","الطور|At-Tur|49","النجم|An-Najm|62","القمر|Al-Qamar|55",
        "الرحمن|Ar-Rahman|78","الواقعة|Al-Waqia|96","الحديد|Al-Hadid|29","المجادلة|Al-Mujadila|22",
        "الحشر|Al-Hashr|24","الممتحنة|Al-Mumtahana|13","الصف|As-Saff|14","الجمعة|Al-Jumua|11",
        "المنافقون|Al-Munafiqun|11","التغابن|At-Taghabun|18","الطلاق|At-Talaq|12","التحريم|At-Tahrim|12",
        "الملك|Al-Mulk|30","القلم|Al-Qalam|52","الحاقة|Al-Haqqa|52","المعارج|Al-Maarij|44",
        "نوح|Nuh|28","الجن|Al-Jinn|28","المزمل|Al-Muzzammil|20","المدثر|Al-Muddaththir|56",
        "القيامة|Al-Qiyama|40","الإنسان|Al-Insan|31","المرسلات|Al-Mursalat|50","النبأ|An-Naba|40",
        "النازعات|An-Naziat|46","عبس|Abasa|42","التكوير|At-Takwir|29","الانفطار|Al-Infitar|19",
        "المطففين|Al-Mutaffifin|36","الانشقاق|Al-Inshiqaq|25","البروج|Al-Buruj|22","الطارق|At-Tariq|17",
        "الأعلى|Al-Ala|19","الغاشية|Al-Ghashiya|26","الفجر|Al-Fajr|30","البلد|Al-Balad|20",
        "الشمس|Ash-Shams|15","الليل|Al-Layl|21","الضحى|Ad-Duha|11","الشرح|Ash-Sharh|8",
        "التين|At-Tin|8","العلق|Al-Alaq|19","القدر|Al-Qadr|5","البينة|Al-Bayyina|8",
        "الزلزلة|Az-Zalzala|8","العاديات|Al-Adiyat|11","القارعة|Al-Qaria|11","التكاثر|At-Takathur|8",
        "العصر|Al-Asr|3","الهمزة|Al-Humaza|9","الفيل|Al-Fil|5","قريش|Quraysh|4",
        "الماعون|Al-Maun|7","الكوثر|Al-Kawthar|3","الكافرون|Al-Kafirun|6","النصر|An-Nasr|3",
        "المسد|Al-Masad|5","الإخلاص|Al-Ikhlas|4","الفلق|Al-Falaq|5","الناس|An-Nas|6"
    ).mapIndexed { index, row ->
        val p = row.split("|")
        Surah(index + 1, p[0], p[1], p[2].toInt())
    }
}
