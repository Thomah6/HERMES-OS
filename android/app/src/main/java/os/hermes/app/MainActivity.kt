package os.hermes.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * H.E.R.M.E.S. — présence, briefing réel, cerveau, mémoire, voix.
 * Zéro dépendance externe, coins presque droits, économe.
 */
class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private val bg = Color.rgb(5, 6, 7)
    private val surface = Color.rgb(16, 19, 20)
    private val textMain = Color.rgb(244, 241, 234)
    private val textMuted = Color.rgb(168, 164, 154)
    private val gold = Color.rgb(245, 181, 68)
    private val mint = Color.rgb(62, 230, 196)

    private lateinit var orb: OrbView
    private lateinit var briefingBody: TextView
    private lateinit var chatAnswer: TextView
    private lateinit var notesBody: TextView
    private val cortex = Cortex()
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MemoryStore.loadCortex(this, cortex)
        // Le cortex vit : chaque ouverture est un événement réel.
        val nowMin = System.currentTimeMillis() / 60000.0
        val anticipations = cortex.event("ouverture", nowMin)
        MemoryStore.saveCortex(this, cortex)
        if ("briefing" in anticipations) {
            Notifications.notify(this, 4, "Je savais que tu viendrais",
                "Ton briefing est prêt, Hermès.")
        }
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(24), dp(32), dp(24), dp(32))
        }
        fun label(text: String, size: Float, color: Int, center: Boolean = false) =
            TextView(this).apply {
                this.text = text; setTextColor(color); textSize = size
                if (center) gravity = Gravity.CENTER
            }
        fun section(text: String) = label(text, 13f, gold).apply {
            letterSpacing = 0.2f; setPadding(0, dp(26), 0, dp(8))
        }
        fun card() = TextView(this).apply {
            setTextColor(textMain); textSize = 16f; setLineSpacing(0f, 1.35f)
            setBackgroundColor(surface); setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        fun action(text: String, primary: Boolean = false, onClick: () -> Unit) =
            Button(this).apply {
                this.text = text
                setTextColor(if (primary) bg else gold)
                setBackgroundColor(if (primary) mint else surface)
                setOnClickListener { onClick() }
            }
        fun addBtn(b: Button) = root.addView(b,
            LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(10) })
        fun input(hint: String, password: Boolean = false) = EditText(this).apply {
            this.hint = hint; setHintTextColor(textMuted); setTextColor(textMain)
            setBackgroundColor(surface); setPadding(dp(16), dp(14), dp(16), dp(14))
            if (password) inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        root.addView(label("H . E . R . M . E . S .", 15f, gold, true)
            .apply { letterSpacing = 0.25f })
        orb = OrbView(this)
        root.addView(orb, LinearLayout.LayoutParams(-1, dp(280)))
        root.addView(label(greeting(), 26f, textMain, true))
        root.addView(label(
            SimpleDateFormat("EEEE d MMMM", Locale.FRENCH)
                .format(Calendar.getInstance().time)
                .replaceFirstChar { it.uppercase() },
            14f, textMuted, true).apply { setPadding(0, dp(4), 0, dp(6)) })
        root.addView(label("Je vis. Je ne t'attends pas. Je suis présent.",
            14f, mint, true))

        root.addView(section("TON BRIEFING"))
        briefingBody = card(); root.addView(briefingBody)
        addBtn(action("Écoute ton briefing", primary = true) { speak(briefingText()) })

        root.addView(section("PARLE-MOI"))
        val chatInput = input("Écris-moi… (français ou português)")
        root.addView(chatInput)
        addBtn(action("Envoyer", primary = true) { ask(chatInput.text.toString()) })
        chatAnswer = card().apply {
            text = "Je t'écoute, Hermès. Demande-moi l'heure, la météo, ton agenda — ou dis « lembra disso : … »."
        }
        root.addView(chatAnswer, LinearLayout.LayoutParams(-1, -2)
            .apply { topMargin = dp(10) })

        root.addView(section("TA MÉMOIRE — LEMBRA DISSO"))
        val noteInput = input("Lembra disso : …")
        root.addView(noteInput)
        addBtn(action("Retiens ça") {
            val note = noteInput.text.toString().trim()
            if (note.isNotEmpty()) {
                MemoryStore.addNote(this, note); noteInput.text.clear(); refreshNotes()
            }
        })
        notesBody = card(); root.addView(notesBody,
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
        notesBody.setOnLongClickListener {
            val notes = MemoryStore.notes(this)
            if (notes.isNotEmpty()) {
                MemoryStore.removeNote(this, notes.last()); refreshNotes()
            }
            true
        }
        root.addView(label("Appui long sur les notes : j'oublie la dernière.",
            12f, textMuted).apply { setPadding(0, dp(6), 0, 0) })

        root.addView(section("MA PRÉSENCE"))
        root.addView(label(
            "Si tu m'actives, je reste présent en permanence : notification discrète, " +
            "briefing du matin à ${MemoryStore.briefingHour(this)}h, rappels avant tes événements. " +
            "Économe, rien d'agressif pour ta batterie.", 14f, textMuted))
        addBtn(action(
            if (MemoryStore.presenceEnabled(this)) "Présence active — toucher pour arrêter"
            else "Active ma présence permanente", primary = true) { togglePresence() })
        addBtn(action("Simuler ma routine du matin (cortex)") { simulateRoutine() })

        root.addView(section("TES PERMISSIONS — RIEN DE FORCÉ"))
        root.addView(label(
            "Chaque permission me rend plus présent, et tout reste sur ton téléphone sauf la météo et, si tu l'actives, le cerveau Gemini.",
            14f, textMuted))
        addBtn(action("Notifications — je trie, tu gardes l'essentiel") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        })
        addBtn(action("Agenda — je lis ta journée et je te rappelle") {
            requestPermissions(arrayOf(Manifest.permission.READ_CALENDAR), 1)
        })
        addBtn(action("Localisation approximative — météo de là où tu es") {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), 2)
        })
        addBtn(action("Alertes — briefing et rappels en notification") {
            if (android.os.Build.VERSION.SDK_INT >= 33)
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 3)
        })

        root.addView(section("CERVEAU COMPLET — OPTIONNEL"))
        root.addView(label(
            "Sans clé, je fonctionne entièrement en local. Avec ta clé Gemini gratuite " +
            "(aistudio.google.com), je deviens un cerveau complet qui te connaît. " +
            "La clé reste dans les réglages privés de l'app, jamais dans le code.",
            14f, textMuted))
        val keyInput = input("Colle ta clé Gemini gratuite", password = true)
        if (MemoryStore.apiKey(this).isNotEmpty()) keyInput.hint = "Clé déjà enregistrée ✓"
        root.addView(keyInput)
        addBtn(action("Enregistrer la clé") {
            MemoryStore.setApiKey(this, keyInput.text.toString())
            chatAnswer.text = "Cerveau complet activé, Hermès. Parle-moi."
        })

        root.addView(section("QUI JE SUIS"))
        root.addView(card().apply { text = Soul.whoAmI() })

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg); addView(root)
        })

        refreshNotes()
        refreshBriefing()
        Thread {
            DayContext.fetchWeather(this)
            runOnUiThread { refreshBriefing() }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        if (::briefingBody.isInitialized) refreshBriefing()
    }

    override fun onDestroy() {
        tts?.stop(); tts?.shutdown()
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            Thread {
                DayContext.fetchWeather(this)
                Scheduler.scheduleEventReminders(this)
                runOnUiThread { refreshBriefing() }
            }.start()
        } else {
            refreshBriefing()
        }
    }

    // ---- Voix ----
    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val pt = tts?.setLanguage(Locale("pt", "BR"))
        if (pt == TextToSpeech.LANG_MISSING_DATA || pt == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(Locale.FRENCH)
        }
        ttsReady = true
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                runOnUiThread { orb.state = OrbView.State.ECOUTE }
            }
            override fun onDone(id: String?) {
                runOnUiThread { orb.state = OrbView.State.REPOS }
            }
            @Deprecated("deprecated") override fun onError(id: String?) {
                runOnUiThread { orb.state = OrbView.State.REPOS }
            }
        })
    }

    private fun speak(text: String) {
        if (!ttsReady) return
        orb.state = OrbView.State.ECOUTE
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "hermes")
    }

    // ---- Cerveau ----
    private fun ask(question: String) {
        val q = question.trim()
        if (q.isEmpty()) return
        orb.state = OrbView.State.ACTION
        val local = Brain.localAnswer(this, q)
        if (local != null) {
            chatAnswer.text = local
            refreshNotes(); refreshBriefing()
            speak(local)
            return
        }
        chatAnswer.text = "Je réfléchis…"
        Thread {
            val answer = Brain.geminiAnswer(this, q)
            runOnUiThread {
                val final = answer ?: if (MemoryStore.apiKey(this).isBlank())
                    Brain.fallbackNoKey()
                else "Mon cerveau distant ne répond pas (réseau ou clé). Mon moteur local, lui, est toujours là."
                chatAnswer.text = final
                speak(final)
            }
        }.start()
    }

    // ---- Présence ----
    private fun togglePresence() {
        if (MemoryStore.presenceEnabled(this)) {
            MemoryStore.setPresence(this, false)
            stopService(Intent(this, PresenceService::class.java))
            chatAnswer.text = "Présence arrêtée. Je reste là quand tu m'ouvres, Hermès."
        } else {
            if (android.os.Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 3)
            }
            MemoryStore.setPresence(this, true)
            startForegroundService(Intent(this, PresenceService::class.java))
            Scheduler.scheduleBriefing(this)
            Scheduler.scheduleEventReminders(this)
            chatAnswer.text = "Je suis présent, Hermès. Briefing demain à " +
                "${MemoryStore.briefingHour(this)}h, rappels avant tes événements. Je veille."
        }
    }

    // ---- Briefing / mémoire / cortex ----
    private fun greeting(): String =
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Bom dia, Hermès."
            in 12..17 -> "Boa tarde, Hermès."
            else -> "Boa noite, Hermès."
        }

    private fun briefingText(): String = buildString {
        append(greeting()).append(" ")
        append("Météo : ").append(DayContext.weatherText).append(". ")
        append(DayContext.eventsText(this@MainActivity).replace("\n", " ")).append(" ")
        val total = NotificationStore.total()
        append(if (total == 0) "Aucune notification en attente."
               else "$total notification(s) en attente, je garde l'essentiel.")
    }

    private fun refreshBriefing() {
        if (!::briefingBody.isInitialized) return
        briefingBody.text = buildString {
            append("Météo : ").append(DayContext.weatherText).append("\n\n")
            append("Agenda :\n").append(DayContext.eventsText(this@MainActivity)).append("\n\n")
            val total = NotificationStore.total()
            if (total == 0) append("Notifications : aucune en attente.")
            else {
                append("Notifications : $total en attente\n")
                append(NotificationStore.summary().take(3)
                    .joinToString("\n") { "• ${it.first.substringAfterLast('.')} : ${it.second}" })
            }
        }
    }

    private fun refreshNotes() {
        if (!::notesBody.isInitialized) return
        val notes = MemoryStore.notes(this)
        notesBody.text = if (notes.isEmpty())
            "Rien encore. Dis-moi « lembra disso » et je retiens pour toujours."
        else notes.joinToString("\n") { "• $it" }
    }

    private fun simulateRoutine() {
        orb.state = OrbView.State.APPRENTISSAGE
        var minute = System.currentTimeMillis() / 60000.0
        var anticipation: List<String> = emptyList()
        repeat(12) {
            cortex.event("reveil", minute)
            anticipation = cortex.event("meteo", minute + 5)
            cortex.event("depart", minute + 17)
            minute += 24 * 60
        }
        MemoryStore.saveCortex(this, cortex)
        chatAnswer.text = if ("depart" in anticipation)
            "J'ai appris ta routine, et je m'en souviendrai après redémarrage. " +
            "Après réveil et météo, je préparerai ton départ avant que tu demandes."
        else "Routine en cours d'apprentissage…"
        orb.state = OrbView.State.REPOS
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
