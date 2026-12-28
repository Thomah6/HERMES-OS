# H.E.R.M.E.S. — app Android (jalon 1)

Squelette fonctionnel, zéro dépendance externe, pensé pour un téléphone
milieu de gamme (référence : Galaxy A36 5G).

## Ce qui marche déjà

- **Orbe vivant** animé (noyau or, anneaux et synapses menthe), états
  repos / écoute / apprentissage / action — `OrbView.kt`
- **Briefing du matin** : salutation selon l'heure, date, résumé des
  notifications triées — `MainActivity.kt`
- **Tri des notifications** sur l'appareil (accès à activer dans les
  réglages Android) — `HermesNotificationListener.kt`
- **Cortex LIF/STDP** en Kotlin, port du prototype Python : apprend la
  routine réveil → météo → départ et anticipe — `Cortex.kt`

## Compiler

- **Sans rien installer** : chaque push sur `android/**` déclenche le
  workflow GitHub Actions « Android APK » ; l'APK debug est téléchargeable
  dans l'onglet Actions du dépôt (artefact `hermes-debug-apk`).
- **En local** : ouvrir `android/` dans Android Studio, ou
  `gradle assembleDebug` avec JDK 17.

## Suite du jalon 1

Agenda et météo réels, mémoire locale chiffrée, événements réels du
téléphone branchés sur le cortex, onboarding des permissions.
