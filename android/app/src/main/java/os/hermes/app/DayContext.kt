package os.hermes.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.provider.CalendarContract
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Météo réelle (Open-Meteo, sans clé) et agenda du jour. */
object DayContext {

    @Volatile var weatherText: String = "Météo en cours de lecture…"
        private set
    @Volatile var weatherLoaded: Boolean = false
        private set

    fun hasPermission(ctx: Context, perm: String): Boolean =
        ctx.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED

    /** À appeler hors thread UI. São Paulo par défaut si pas de localisation. */
    fun fetchWeather(ctx: Context): String {
        var lat = -23.5505; var lon = -46.6333; var place = "São Paulo"
        if (hasPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION)) {
            try {
                val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                if (loc != null) { lat = loc.latitude; lon = loc.longitude; place = "ici" }
            } catch (_: Exception) { }
        }
        return try {
            val url = URL(
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,weather_code&timezone=auto"
            )
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 8000; conn.readTimeout = 8000
            val body = conn.inputStream.bufferedReader().readText()
            val current = JSONObject(body).getJSONObject("current")
            val temp = current.getDouble("temperature_2m")
            val code = current.getInt("weather_code")
            weatherText = "${temp.toInt()}°C, ${condition(code)} ($place)"
            weatherLoaded = true
            weatherText
        } catch (e: Exception) {
            weatherText = "Météo indisponible (réseau) — je réessaierai."
            weatherText
        }
    }

    private fun condition(code: Int): String = when (code) {
        0 -> "ciel dégagé"; 1, 2 -> "plutôt beau"; 3 -> "couvert"
        45, 48 -> "brouillard"; 51, 53, 55 -> "bruine"
        61, 63, 65 -> "pluie"; 80, 81, 82 -> "averses"
        95, 96, 99 -> "orage"; 71, 73, 75 -> "neige"
        else -> "temps variable"
    }

    data class Event(val title: String, val begin: Long)

    fun todayEvents(ctx: Context): List<Event>? {
        if (!hasPermission(ctx, Manifest.permission.READ_CALENDAR)) return null
        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }.timeInMillis
        val end = start + 24 * 60 * 60 * 1000L
        val events = mutableListOf<Event>()
        try {
            val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
                .appendPath(start.toString()).appendPath(end.toString()).build()
            ctx.contentResolver.query(
                uri,
                arrayOf(CalendarContract.Instances.TITLE, CalendarContract.Instances.BEGIN),
                null, null, "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { c ->
                while (c.moveToNext()) {
                    events += Event(c.getString(0) ?: "(sans titre)", c.getLong(1))
                }
            }
        } catch (_: Exception) { }
        return events
    }

    fun eventsText(ctx: Context): String {
        val events = todayEvents(ctx)
            ?: return "Agenda non autorisé — active-le ci-dessous et je lirai ta journée."
        if (events.isEmpty()) return "Aucun événement aujourd'hui. Journée libre, Hermès."
        val fmt = SimpleDateFormat("HH:mm", Locale.FRENCH)
        return events.joinToString("\n") { "• ${fmt.format(it.begin)} — ${it.title}" }
    }

    fun nextEventText(ctx: Context): String {
        val events = todayEvents(ctx) ?: return "H.E.R.M.E.S. est présent"
        val now = System.currentTimeMillis()
        val next = events.firstOrNull { it.begin >= now } ?: return "H.E.R.M.E.S. est présent"
        val fmt = SimpleDateFormat("HH:mm", Locale.FRENCH)
        return "Prochain : ${next.title} à ${fmt.format(next.begin)}"
    }

    fun summary(ctx: Context): String = buildString {
        append("Météo : ").append(weatherText).append("\n")
        append("Agenda :\n").append(eventsText(ctx)).append("\n")
        val total = NotificationStore.total()
        append("Notifications en attente : ").append(total)
    }
}
