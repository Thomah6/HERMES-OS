package os.hermes.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Tri des notifications sur l'appareil.
 * Jalon 1 : compter et classer par application, sans lire le contenu sensible
 * et sans rien envoyer sur le réseau.
 */
class HermesNotificationListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val pkg = sbn?.packageName ?: return
        NotificationStore.record(pkg)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        val pkg = sbn?.packageName ?: return
        NotificationStore.dismiss(pkg)
    }
}

object NotificationStore {
    private val counts = mutableMapOf<String, Int>()

    @Synchronized fun record(pkg: String) {
        counts[pkg] = (counts[pkg] ?: 0) + 1
    }

    @Synchronized fun dismiss(pkg: String) {
        val n = (counts[pkg] ?: 0) - 1
        if (n <= 0) counts.remove(pkg) else counts[pkg] = n
    }

    @Synchronized fun summary(): List<Pair<String, Int>> =
        counts.entries.map { it.key to it.value }.sortedByDescending { it.second }

    @Synchronized fun total(): Int = counts.values.sum()
}
