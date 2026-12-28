package os.hermes.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** L'orbe vivant : noyau or qui respire, anneaux et synapses menthe. */
class OrbView(context: Context) : View(context) {

    enum class State { REPOS, ECOUTE, APPRENTISSAGE, ACTION }

    var state: State = State.REPOS
        set(value) { field = value; invalidate() }

    private val gold = Color.rgb(245, 181, 68)
    private val mint = Color.rgb(62, 230, 196)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var t = 0f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val base = minOf(width, height) / 2f
        val speed = when (state) {
            State.REPOS -> 0.012f
            State.ECOUTE -> 0.03f
            State.APPRENTISSAGE -> 0.05f
            State.ACTION -> 0.08f
        }
        t += speed
        val breath = 1f + 0.05f * sin(t * 2f)

        // Synapses rayonnantes
        paint.style = Paint.Style.STROKE
        paint.color = mint
        for (i in 0 until 12) {
            val angle = (i * 30f + t * 6f) * Math.PI / 180.0
            val r1 = base * 0.62f * breath
            val r2 = base * (0.86f + 0.08f * sin(t * 3f + i)) * breath
            paint.alpha = 150
            paint.strokeWidth = 3f
            canvas.drawLine(
                cx + (r1 * cos(angle)).toFloat(), cy + (r1 * sin(angle)).toFloat(),
                cx + (r2 * cos(angle)).toFloat(), cy + (r2 * sin(angle)).toFloat(), paint
            )
            paint.style = Paint.Style.FILL
            canvas.drawCircle(
                cx + (r2 * cos(angle)).toFloat(), cy + (r2 * sin(angle)).toFloat(), 6f, paint
            )
            paint.style = Paint.Style.STROKE
        }

        // Anneaux
        paint.alpha = 220
        paint.strokeWidth = 5f
        canvas.drawCircle(cx, cy, base * 0.60f * breath, paint)
        paint.alpha = 130
        paint.strokeWidth = 3f
        canvas.drawCircle(cx, cy, base * 0.48f * breath, paint)

        // Noyau or
        val coreR = base * 0.30f * breath
        paint.style = Paint.Style.FILL
        paint.alpha = 255
        paint.shader = RadialGradient(
            cx, cy, coreR,
            intArrayOf(Color.rgb(255, 230, 170), gold, Color.rgb(217, 138, 31)),
            floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, coreR, paint)
        paint.shader = null

        postInvalidateDelayed(33) // ~30 fps, économe en batterie
    }
}
