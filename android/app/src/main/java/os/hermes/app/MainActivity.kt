package os.hermes.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Écran principal jalon 1 : l'orbe vivant + le briefing du matin.
 * Interface construite en code, zéro dépendance, coins presque droits.
 */
class MainActivity : Activity() {

    private val bg = Color.rgb(5, 6, 7)
    private val surface = Color.rgb(16, 19, 20)
    private val textMain = Color.rgb(244, 241, 234)
    private val textMuted = Color.rgb(168, 164, 154)
    private val gold = Color.rgb(245, 181, 68)
    private val mint = Color.rgb(62, 230, 196)

    private lateinit var orb: OrbView
    private lateinit var briefingBody: TextView
    private val cortex = Cortex()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Routine de démonstration du cortex (remplacée par les vrais
        // événements du téléphone au fil du jalon 1).
        cortex.connect("reveil", "meteo", 0.45)
        cortex.connect("meteo", "depart", 0.45)
        cortex.connect("reveil", "depart", 0.35)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(24), dp(32), dp(24), dp(24))
        }

        root.addView(TextView(this).apply {
            text = "H . E . R . M . E . S ."
            setTextColor(gold)
            textSize = 15f
            letterSpacing = 0.25f
            gravity = Gravity.CENTER
        })

        orb = OrbView(this)
        root.addView(orb, LinearLayout.LayoutParams(-1, dp(300)))

        root.addView(TextView(this).apply {
            text = greeting()
            setTextColor(textMain)
            textSize = 26f
            gravity = Gravity.CENTER
        })

        root.addView(TextView(this).apply {
            text = SimpleDateFormat("EEEE d MMMM", Locale.FRENCH)
                .format(Calendar.getInstance().time)
                .replaceFirstChar { it.uppercase() }
            setTextColor(textMuted)
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(20))
        })

        briefingBody = TextView(this).apply {
            setTextColor(textMain)
            textSize = 16f
            setLineSpacing(0f, 1.35f)
            setBackgroundColor(surface)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        root.addView(briefingBody)

        root.addView(Button(this).apply {
            text = "Activer le tri des notifications"
            setTextColor(bg)
            setBackgroundColor(mint)
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(16) })

        root.addView(Button(this).apply {
            text = "Simuler ma routine du matin"
            setTextColor(gold)
            setBackgroundColor(surface)
            setOnClickListener { simulateRoutine() }
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(10) })

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(root)
        })

        refreshBriefing()
    }

    override fun onResume() {
        super.onResume()
        refreshBriefing()
    }

    private fun greeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Bom dia, Hermès."
            in 12..17 -> "Boa tarde, Hermès."
            else -> "Boa noite, Hermès."
        }
    }

    private fun refreshBriefing() {
        val total = NotificationStore.total()
        val top = NotificationStore.summary().take(3)
            .joinToString("\n") { "• ${it.first.substringAfterLast('.')} : ${it.second}" }
        briefingBody.text = buildString {
            append("Ton briefing\n\n")
            if (total == 0) {
                append("Aucune notification triée pour l'instant. Active le tri ci-dessous et je commence à apprendre ce qui compte pour toi — tout reste sur ton téléphone.")
            } else {
                append("$total notification(s) en attente.\n$top\n\nJe te montrerai l'essentiel, pas le bruit.")
            }
        }
    }

    private fun simulateRoutine() {
        orb.state = OrbView.State.APPRENTISSAGE
        var minute = 7 * 60.0
        var anticipation: List<String> = emptyList()
        repeat(12) {
            cortex.event("reveil", minute)
            anticipation = cortex.event("meteo", minute + 5)
            cortex.event("depart", minute + 17)
            minute += 24 * 60
        }
        briefingBody.text = if ("depart" in anticipation) {
            "J'ai appris ta routine.\n\nAprès le réveil et la météo, je sais que tu pars — je préparerai ton départ avant que tu demandes."
        } else {
            "Routine en cours d'apprentissage… répète-la et je commencerai à anticiper."
        }
        orb.state = OrbView.State.REPOS
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
