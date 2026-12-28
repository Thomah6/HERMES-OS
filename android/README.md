# H.E.R.M.E.S. — app Android (jalon 1 complet)

Présence personnelle mobile, zéro dépendance externe, pensée pour un
téléphone milieu de gamme (référence : Galaxy A36 5G).
« Il vit. Il m'attend pas. Il est présent. »

## Ce qui marche

- **Orbe vivant** animé (noyau or, anneaux et synapses menthe), états
  repos / écoute / apprentissage / action — `OrbView.kt`
- **Âme** : charte de fidélité au créateur Hermès, section « Qui je suis »,
  utilisée comme system prompt du cerveau — `Soul.kt`
- **Cerveau local hors ligne** : heure, date, météo, agenda, notifications,
  mémoire (« lembra disso »), qui es-tu / ton créateur, aide — `Brain.kt`
- **Cerveau LLM optionnel** : clé Gemini gratuite collée par l'utilisateur
  dans l'app (SharedPreferences privées, jamais dans le code), appel
  `generateContent` avec charte + mémoire + contexte du jour.
  Sans clé, l'app reste pleinement fonctionnelle en local.
- **Voix** : « Écoute ton briefing » et réponses parlées (TTS pt-BR, sinon fr),
  orbe en état écoute pendant la parole.
- **Météo réelle sans clé** : Open-Meteo, localisation approximative si
  autorisée, São Paulo par défaut, échec réseau géré proprement.
- **Agenda du jour** via CalendarContract (permission READ_CALENDAR),
  message clair si refusée.
- **Mémoire locale** : notes « Lembra disso » persistées, affichées,
  suppression de la dernière par appui long.
- **Cortex LIF/STDP branché sur du réel** : chaque ouverture = événement,
  bouton routine conservé, poids des synapses persistés entre redémarrages.
- **Présence permanente** (à activer dans l'app) : foreground service discret
  « H.E.R.M.E.S. est présent » + prochain événement, type `specialUse`
  (Android 14/15 ; présence personnelle déclarée par l'utilisateur, aucun
  travail lourd — choix documenté car `dataSync` est limité en durée).
- **Proactivité économe** : AlarmManager inexact, briefing du matin à 7h
  (notification « Bom dia, Hermès »), rappel 15 min avant chaque événement,
  notification douce quand une routine apprise anticipe.
- **Widget écran d'accueil** : orbe, salutation, prochain événement,
  tap = ouvrir l'app, mise à jour 30 min.
- **Redémarrage** : BootReceiver relance présence et alarmes après reboot
  (seulement si la présence était activée).
- **Icône adaptative vectorielle** : orbe or/menthe sur noir.
- **Onboarding permissions** : boutons expliqués en une phrase, rien de forcé.

## Actif par défaut vs à activer

- Par défaut : orbe, briefing (météo São Paulo), cerveau local, mémoire,
  cortex, voix.
- À activer par l'utilisateur : présence permanente, tri des notifications,
  agenda, localisation, alertes, clé Gemini, widget.

## Compiler

- JDK 17, Android SDK platform 35 / build-tools 35.0.0, Gradle 8.9 :
  `gradle assembleDebug` dans ce dossier.
- Ou ouvrir `android/` dans Android Studio.
- APK debug : `app/build/outputs/apk/debug/app-debug.apk`.

## Limites honnêtes

- Intelligence LLM complète seulement avec la clé Gemini gratuite de
  l'utilisateur ; sans clé : moteur local d'intentions + cortex.
- Le briefing programmé et les rappels utilisent des alarmes inexactes :
  l'heure peut glisser de quelques minutes (économie de batterie).
- La présence permanente affiche une notification ongoing (règle Android).
