# Architecture — HERMÈS OS

## Vue d'ensemble

```text
┌──────────────────────────── Téléphone (Android, Kotlin) ───────────────────────────┐
│                                                                                    │
│  Perception            Cortex de routines        Mémoire personnelle               │
│  ├─ Notifications      ├─ Encodage en spikes     ├─ Graphe (personnes, projets)    │
│  ├─ Lieu / géofences   ├─ Neurones LIF           ├─ Préférences et engagements     │
│  ├─ Santé (Health      ├─ Plasticité STDP        └─ Journal d'audit                │
│  │   Connect)          └─ Anticipations                                            │
│  ├─ Agenda / e-mail                                                                │
│  ├─ Activité / usage                                                               │
│  └─ Voix / caméra                                                                  │
│            │                    │                        │                         │
│            └──────────── Bus d'événements ───────────────┘                         │
│                                 │                                                  │
│                    Planificateur (agent)                                           │
│                    ├─ Routeur de modèles : local → gratuit → cloud                 │
│                    ├─ Outils sous permission (intents, connecteurs,               │
│                    │   AppFunctions, Pilot en édition Power)                       │
│                    └─ Confirmations avant actions risquées                         │
│                                 │                                                  │
│  Présence : orbe, voix, widgets, tuile Quick Settings, assistant par défaut         │
└────────────────────────────────────────────────────────────────────────────────────┘
         │ (optionnel, chiffré)                    │ (raisonnement lourd uniquement)
   Synchronisation multi-appareils           Modèles cloud via routeur
```

## 1. Bus d'événements

Tout signal utile devient un événement typé, horodaté, avec source et niveau de sensibilité :

```text
Event(type, timestamp, source, payload, sensitivity)
ex. NOTIFICATION_RECEIVED, GEOFENCE_EXIT, APP_OPENED, WAKE_UP,
    CALENDAR_EVENT_SOON, BATTERY_LOW, ACTIVITY_CHANGED, USER_COMMAND
```

Le bus alimente trois consommateurs : le cortex (apprentissage), la mémoire (faits durables), le planificateur (réactions immédiates). Aucun événement sensible ne quitte l'appareil sans règle explicite.

## 2. Cortex de routines (LIF + STDP)

### Encodage

Chaque type d'événement significatif a un neurone d'entrée. Un événement = un spike. Le contexte (heure, lieu, jour) module l'excitabilité plutôt que de créer des neurones combinatoires.

### Neurone LIF

```text
τ · dV/dt = −(V − V_repos) + Σ wᵢ · spikesᵢ
si V ≥ seuil : émettre un spike, V ← V_reset, période réfractaire
```

La fuite donne une mémoire temporelle naturelle : seuls les événements rapprochés dans le temps coopèrent.

### Plasticité STDP

```text
Δt = t_post − t_pre
Δt > 0 : Δw = +A⁺ · exp(−Δt/τ⁺)    (le pré a peut-être causé le post)
Δt < 0 : Δw = −A⁻ · exp(Δt/τ⁻)     (le pré arrive trop tard)
```

Fenêtres temporelles à l'échelle des routines humaines (minutes à heures, pas millisecondes) : c'est un paramètre du produit, à régler par l'observation réelle.

### Garde-fous d'apprentissage

- **Homéostasie** : normalisation des poids entrants par neurone, seuils adaptatifs, pour éviter saturation et effondrement.
- **Décroissance lente** : les routines abandonnées s'effacent.
- **Confiance** : une anticipation n'est proposée à l'utilisateur qu'au-dessus d'un seuil de confiance, et ses réactions (accepté / ignoré / corrigé) modulent l'apprentissage.
- **Explicabilité** : chaque anticipation peut montrer les événements qui l'ont déclenchée. Pas de magie noire.

### Sorties du cortex

Des anticipations typées : `EXPECT(event_type, fenêtre, confiance)`. Le planificateur décide quoi en faire (préparer un briefing, proposer un départ, pré-charger une action) ; le cortex ne déclenche jamais seul une action externe.

## 3. Mémoire personnelle

- Graphe local chiffré : nœuds (personne, projet, lieu, préférence, engagement), arêtes typées, provenance et date pour chaque fait.
- Écriture seulement depuis des sources explicites : conversation, connecteurs autorisés, corrections de l'utilisateur.
- Lecture par le planificateur avec budget de contexte ; l'utilisateur peut voir, corriger et effacer chaque fait.
- Synchronisation optionnelle chiffrée de bout en bout (palier premium).

## 4. Planificateur et outils

- Le planificateur transforme une intention (commande utilisateur ou anticipation validée) en plan d'actions outillées.
- **Niveaux de permission par outil** : lecture libre, écriture avec confirmation, interdit (banque, mots de passe, paiements sans confirmation explicite renforcée).
- Outils édition Play : intents Android, connecteurs OAuth (agenda, e-mail), actions de notification, AppFunctions quand l'accès assistant est accordé.
- Outils édition Power : Pilot via service d'accessibilité, bouton STOP permanent, refus des apps bancaires/mots de passe, vérification du résultat à l'écran avant de déclarer « fait ».
- Chaque action est journalisée (quoi, pourquoi, résultat) dans l'audit visible.

## 5. Routeur de modèles

Ordre de préférence, avec budget par requête :

1. **Local** : petit modèle quantifié sur l'appareil (classification, résumés courts, tri) — privé, hors ligne, gratuit.
2. **Cloud gratuit** : offres gratuites pour le raisonnement moyen.
3. **Cloud payant** : réservé au palier premium et aux tâches lourdes, avec quota.

Le cortex et les règles déterministes traitent la majorité des événements sans aucun modèle de langage.

## 6. Présence

- Orbe vivant (états : repos, écoute, réflexion, parole, anticipation) — design original, coins presque droits, thèmes clair/sombre soignés.
- Voix : mot de réveil local, reconnaissance et synthèse, FR/PT d'abord.
- Surfaces Android : rôle d'assistant par défaut, tuile Quick Settings, widgets, notifications vivantes avec actions.

## 7. Budgets de performance (cibles à mesurer sur Galaxy A36)

| Budget | Cible |
|---|---|
| Consommation batterie du cortex + perception | < 2 % / jour |
| RAM résidente hors modèle local | < 150 Mo |
| Latence commande vocale → première réponse | < 1,5 s (local) |
| Taille d'installation de base | < 60 Mo (modèles téléchargés à la demande) |

Ce sont des cibles de conception, à valider par mesure à chaque jalon.

## 8. Sécurité et vie privée

- Chiffrement au repos (mémoire, journal), clés dans le Keystore Android.
- Permissions progressives : chaque capteur est demandé au moment où sa valeur est démontrée, avec explication en langage simple.
- Aucune donnée sensible dans les logs ; redaction des codes, mots de passe et numéros avant tout envoi cloud.
- Export et effacement complets par l'utilisateur, en un geste.
