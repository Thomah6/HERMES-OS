# H.E.R.M.E.S. — HERMÈS OS mobile

> Ce n'est pas une app. C'est une présence. Il ne répond pas seulement : il te connaît, anticipe et agit avant que tu demandes.

**H.E.R.M.E.S.** — **H**ôte **E**xécutif des **R**outines **M**émorisées, **E**xécution par **S**pikes.
Em português: **H**abilidoso **E**xecutivo das **R**otinas **M**emorizadas, **E**xecução por **S**pikes.
In English: **H**abit-learning **E**xecutive **R**outine **M**emory, **E**xecution by **S**pikes.

HERMÈS est un assistant IA personnel **mobile-first** (Android d'abord) qui vise à dépasser les assistants de bureau type JARVIS, OpenJarvis et OpenUltron sur le terrain qui compte : la vie réelle, dans la poche.

Sa signature : un **cortex de routines** inspiré des réseaux de neurones à spikes (neurones LIF + plasticité STDP) qui apprend les habitudes de l'utilisateur directement sur l'appareil, à très faible coût, pendant qu'un modèle de langage ne sert qu'à raisonner, parler et décider.

## Principes non négociables

1. **Mobile d'abord.** Le téléphone voit la position, les notifications, la santé, les messages et les habitudes. C'est là que vit l'assistant.
2. **Local par défaut.** Les routines, la mémoire personnelle et les événements sensibles restent sur l'appareil. Le cloud est un renfort, pas le cerveau.
3. **Fonctionnel, jamais une démo vide.** Chaque jalon doit être démontrable en conditions réelles sur un téléphone milieu de gamme (référence : Galaxy A36 5G).
4. **Zéro coût tant qu'il n'y a pas de revenu.** Modèles locaux et offres gratuites d'abord ; chaque dépense doit être justifiée par un utilisateur qui paie.
5. **Confiance vérifiable.** Permissions granulaires, confirmation avant toute action risquée, journal d'audit lisible par l'utilisateur.
6. **Deux éditions.** Une édition Play Store conforme (connecteurs officiels, intents, routines enseignées) et une édition Power (APK/open source) avec pilotage complet des apps via l'accessibilité.

## Les sept couches

| Couche | Rôle |
|---|---|
| Perception | Voix, caméra, écran, notifications, lieu, santé, contexte |
| Mémoire | Graphe personnel : personnes, projets, préférences, engagements |
| Anticipation | Cortex LIF/STDP : apprentissage des routines sur l'appareil |
| Action | Agents qui exécutent dans les apps et les comptes, sous permission |
| Présence | Orbe vivant, voix naturelle, widgets, tuile rapide, assistant par défaut |
| Confiance | Local-first, audit, confirmations, révocation simple |
| Écosystème | Skills créées et partagées par la communauté |

## Premier jalon démontrable

Au réveil, l'utilisateur déverrouille son téléphone. HERMES le reconnaît et lui donne l'essentiel : nuit, journée à venir, les 3 notifications qui comptent sur des dizaines, heure de départ à prévoir. Puis il exécute, sous ses yeux, des actions réelles dans ses apps. Le soir, il a déjà appris quelque chose de sa journée.

## Structure du dépôt

```text
hermes-os/
├── README.md
├── docs/
│   ├── BLUEPRINT.md       # vision, marché, concurrence, modèle économique
│   ├── ARCHITECTURE.md    # architecture technique détaillée
│   └── ROADMAP.md         # jalons et critères de sortie
├── cortex/                # prototype du cortex de routines (LIF/STDP)
│   ├── hermes_cortex.py
│   └── test_cortex.py
└── android/               # app Android Kotlin (à venir, jalon 1)
```

## État

- [x] Vision et blueprint
- [x] Identité visuelle : orbe vivant (docs/BRAND.md)
- [x] Prototype du cortex de routines (Python, bibliothèque standard uniquement)
- [ ] App Android : briefing du matin + tri des notifications + mémoire locale
- [ ] Voix et présence (orbe, tuile rapide, assistant par défaut)
- [ ] Agents d'action et édition Power
- [ ] Skills et écosystème

## Lancer le prototype du cortex

```bash
python3 cortex/hermes_cortex.py
python3 -m unittest cortex/test_cortex.py
```

Aucune dépendance externe. Le prototype simule une routine matinale répétée et montre le réseau apprendre, par STDP, à anticiper l'événement suivant.
