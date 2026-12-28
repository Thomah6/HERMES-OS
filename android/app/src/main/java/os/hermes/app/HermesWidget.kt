package os.hermes.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.Calendar

/** Widget écran d'accueil : l'orbe, la salutation, le prochain événement. */
class HermesWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, manager: AppWidgetManager, ids: IntArray) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 5..11 -> "Bom dia, Hermès"
            in 12..17 -> "Boa tarde, Hermès"
            else -> "Boa noite, Hermès"
        }
        for (id in ids) {
            val views = RemoteViews(ctx.packageName, R.layout.widget_hermes)
            views.setTextViewText(R.id.widget_greeting, greeting)
            views.setTextViewText(R.id.widget_next, DayContext.nextEventText(ctx))
            val pi = PendingIntent.getActivity(
                ctx, 0, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pi)
            manager.updateAppWidget(id, views)
        }
    }
}
