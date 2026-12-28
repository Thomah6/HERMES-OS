package os.hermes.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Cerveau de H.E.R.M.E.S.
 * (a) Moteur local d'intentions, hors ligne, immédiat.
 * (b) Cerveau LLM optionnel via la clé Gemini gratuite de l'utilisateur
 *     (stockée en privé dans l'app, jamais dans le code).
 */
object Brain {

    private fun norm(s: String): String =
        Normalizer.normalize(s.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")

    /** Réponse locale si l'intention est connue, sinon null. */
    fun localAnswer(ctx: Context, input: String): String? {
        val q = norm(input)
        val now = Calendar.getInstance()
        return when {
            q.contains("qui es") || q.contains("quem e voce") || q.contains("quem es") ||
                q.contains("ton createur") || q.contains("teu criador") || q.contains("seu criador") ->
                Soul.whoAmI()
            q.contains("heure") || q.contains("que horas") || q.contains("hora") ->
                "Il est " + SimpleDateFormat("HH:mm", Locale.FRENCH).format(now.time) + ", Hermès."
            q.contains("date") || q.contains("quel jour") || q.contains("que dia") ->
                SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH).format(now.time)
                    .replaceFirstChar { it.uppercase() } + "."
            q.contains("meteo") || q.contains("tempo") || q.contains("clima") || q.contains("chuva") ->
                "Météo : ${DayContext.weatherText}."
            q.contains("agenda") || q.contains("programme") || q.contains("compromisso") ||
                q.contains("reuniao") || q.contains("cours") ->
                DayContext.eventsText(ctx)
            q.contains("notification") || q.contains("notificacao") -> {
                val total = NotificationStore.total()
                if (total == 0) "Aucune notification en attente. Le calme, Hermès."
                else "$total notification(s) en attente. Je garde l'essentiel, je jette le bruit."
            }
            q.startsWith("lembra disso") || q.startsWith("lembre disso") ||
                q.startsWith("souviens") || q.startsWith("reti") -> {
                val note = input.substringAfter(":", input).trim()
                    .removePrefix("lembra disso").removePrefix("Lembra disso").trim()
                if (note.isBlank()) "Dis-moi quoi retenir : « lembra disso : … »"
                else { MemoryStore.addNote(ctx, note); "Retenu, Hermès. Je ne l'oublierai pas : $note" }
            }
            q.contains("que sais") || q.contains("o que voce lembra") || q.contains("memoire") ||
                q.contains("memoria") -> {
                val notes = MemoryStore.notes(ctx)
                if (notes.isEmpty()) "Je connais mon créateur, et j'apprends le reste. Dis « lembra disso : … » et je retiens."
                else "Voici ce que je retiens pour toi :\n" + notes.joinToString("\n") { "• $it" }
            }
            q.contains("briefing") || q.contains("bom dia") || q.contains("bonjour") ||
                q.contains("resume") || q.contains("resumo") ->
                DayContext.summary(ctx)
            q.contains("aide") || q.contains("ajuda") || q.contains("help") ->
                "Demande-moi l'heure, la météo, ton agenda, tes notifications, dis « lembra disso : … » pour que je retienne. " +
                "Avec ta clé Gemini gratuite dans les réglages ci-dessous, je deviens un cerveau complet."
            q.contains("merci") || q.contains("obrigado") ->
                "Toujours, Hermès. Je suis là, je veille."
            else -> null
        }
    }

    fun fallbackNoKey(): String =
        "Je t'entends, Hermès. Mon moteur local connaît l'heure, la météo, l'agenda, les notifications et ta mémoire. " +
        "Pour un cerveau complet comme JARVIS, colle ta clé Gemini gratuite (aistudio.google.com) dans les réglages ci-dessous — elle reste sur ton téléphone."

    /** Appel Gemini. À exécuter hors thread UI. Retourne null en cas d'échec. */
    fun geminiAnswer(ctx: Context, input: String): String? {
        val key = MemoryStore.apiKey(ctx)
        if (key.isBlank()) return null
        return try {
            val system = Soul.systemPrompt(MemoryStore.notes(ctx), DayContext.summary(ctx))
            val payload = JSONObject().apply {
                put("system_instruction", JSONObject().put(
                    "parts", JSONArray().put(JSONObject().put("text", system))
                ))
                put("contents", JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", input)))
                }))
            }
            val url = URL(
                "https://generativelanguage.googleapis.com/v1beta/models/" +
                    "gemini-2.0-flash:generateContent?key=$key"
            )
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.doOutput = true
            conn.connectTimeout = 15000; conn.readTimeout = 30000
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader().readText()
            JSONObject(body)
                .getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
                .getJSONObject(0).getString("text").trim()
        } catch (e: Exception) {
            null
        }
    }
}
