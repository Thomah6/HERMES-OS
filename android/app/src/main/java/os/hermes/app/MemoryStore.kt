package os.hermes.app

import android.content.Context
import org.json.JSONArray

/** Mémoire locale privée : notes, clé API de l'utilisateur, poids du cortex, réglages. */
object MemoryStore {
    private const val PREFS = "hermes_memory"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun notes(ctx: Context): MutableList<String> {
        val raw = prefs(ctx).getString("notes", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return MutableList(arr.length()) { arr.getString(it) }
    }

    fun addNote(ctx: Context, note: String) {
        val list = notes(ctx); list.add(note); saveNotes(ctx, list)
    }

    fun removeNote(ctx: Context, note: String) {
        val list = notes(ctx); list.remove(note); saveNotes(ctx, list)
    }

    private fun saveNotes(ctx: Context, list: List<String>) {
        prefs(ctx).edit().putString("notes", JSONArray(list).toString()).apply()
    }

    fun apiKey(ctx: Context): String = prefs(ctx).getString("gemini_key", "") ?: ""
    fun setApiKey(ctx: Context, key: String) =
        prefs(ctx).edit().putString("gemini_key", key.trim()).apply()

    fun saveCortex(ctx: Context, cortex: Cortex) {
        val arr = JSONArray()
        cortex.weights().forEach { s ->
            arr.put("${s.pre}|${s.post}|${s.weight}")
        }
        prefs(ctx).edit().putString("cortex_weights", arr.toString()).apply()
    }

    fun loadCortex(ctx: Context, cortex: Cortex) {
        val raw = prefs(ctx).getString("cortex_weights", null)
        if (raw == null) {
            cortex.connect("reveil", "meteo", 0.45)
            cortex.connect("meteo", "depart", 0.45)
            cortex.connect("reveil", "depart", 0.35)
            cortex.connect("ouverture", "briefing", 0.4)
            return
        }
        val arr = JSONArray(raw)
        for (i in 0 until arr.length()) {
            val parts = arr.getString(i).split("|")
            if (parts.size == 3) cortex.connect(parts[0], parts[1], parts[2].toDoubleOrNull() ?: 0.3)
        }
    }

    fun presenceEnabled(ctx: Context): Boolean = prefs(ctx).getBoolean("presence", false)
    fun setPresence(ctx: Context, on: Boolean) =
        prefs(ctx).edit().putBoolean("presence", on).apply()

    fun briefingHour(ctx: Context): Int = prefs(ctx).getInt("briefing_hour", 7)
}
