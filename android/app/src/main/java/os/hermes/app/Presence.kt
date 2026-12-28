package os.hermes.app

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import java.util.Calendar

/**
 * Présence permanente, économe : foreground service discret + alarmes inexactes.
 * Type specialUse (Android 14+) : présence personnelle déclarée par l'utilisateur,
 * aucun travail lourd en arrière-plan. Documenté dans android/README.md.
 */
class PresenceService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notif = Notifications.presence(this)
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notif)
        }
        return START_STICKY
    }
}

object Notifications {
    private const val CHANNEL_PRESENCE = "presence"
    private const val CHANNEL_BRIEFING = "briefing"

    fun ensureChannels(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_PRESENCE, "Présence", NotificationManager.IMPORTANCE_LOW)
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_BRIEFING, "Briefing", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    private fun openApp(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx, 0, Intent(ctx, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun presence(ctx: Context): Notification {
        ensureChannels(ctx)
        return Notification.Builder(ctx, CHANNEL_PRESENCE)
            .setSmallIcon(R.drawable.ic_orb)
            .setContentTitle("H.E.R.M.E.S. est présent")
            .setContentText(DayContext.nextEventText(ctx))
            .setOngoing(true)
            .setContentIntent(openApp(ctx))
            .build()
    }

    fun notify(ctx: Context, id: Int, title: String, text: String) {
        ensureChannels(ctx)
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val n = Notification.Builder(ctx, CHANNEL_BRIEFING)
            .setSmallIcon(R.drawable.ic_orb)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setContentIntent(openApp(ctx))
            .build()
        try { nm.notify(id, n) } catch (_: SecurityException) { }
    }
}

object Scheduler {
    /** Briefing du matin, alarme inexacte (économe), reprogrammée chaque jour. */
    fun scheduleBriefing(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val hour = MemoryStore.briefingHour(ctx)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val pi = PendingIntent.getBroadcast(
            ctx, 10, Intent(ctx, BriefingReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
    }

    /** Rappel 15 min avant chaque événement du jour (alarmes inexactes). */
    fun scheduleEventReminders(ctx: Context) {
        val events = DayContext.todayEvents(ctx) ?: return
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        events.forEachIndexed { i, ev ->
            val at = ev.begin - 15 * 60 * 1000L
            if (at > now) {
                val intent = Intent(ctx, ReminderReceiver::class.java)
                    .putExtra("title", ev.title)
                val pi = PendingIntent.getBroadcast(
                    ctx, 100 + i, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        }
    }
}

class BriefingReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent?) {
        Thread {
            DayContext.fetchWeather(ctx)
            val text = "Météo : ${DayContext.weatherText}. " +
                DayContext.eventsText(ctx).replace("\n", " ")
            Notifications.notify(ctx, 2, "Bom dia, Hermès", text)
            Scheduler.scheduleBriefing(ctx)
            Scheduler.scheduleEventReminders(ctx)
        }.start()
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent?) {
        val title = intent?.getStringExtra("title") ?: "Événement"
        Notifications.notify(ctx, 3, "Dans 15 minutes", title)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        if (MemoryStore.presenceEnabled(ctx)) {
            try {
                ctx.startForegroundService(Intent(ctx, PresenceService::class.java))
            } catch (_: Exception) { }
            Scheduler.scheduleBriefing(ctx)
            Scheduler.scheduleEventReminders(ctx)
        }
    }
}
