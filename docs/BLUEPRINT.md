# Blueprint — H.E.R.M.E.S. / HERMÈS OS mobile

Date de fondation : 2026-12-27. Fondateur : Hermès (Thomah6).
Priorité déclarée : HERMES mobile passe avant Tunde, Rolou et REPACTIA.

**H.E.R.M.E.S.** — **H**ôte **E**xécutif des **R**outines **M**émorisées, **E**xécution par **S**pikes.
Em português: **H**abilidoso **E**xecutivo das **R**otinas **M**emorizadas, **E**xecução por **S**pikes.
In English: **H**abit-learning **E**xecutive **R**outine **M**emory, **E**xecution by **S**pikes.

## 1. Le problème

Les assistants actuels répondent quand on leur parle. Ils ne connaissent pas la journée de l'utilisateur, n'anticipent rien, et vivent soit dans un navigateur, soit sur un bureau. Les démonstrations type JARVIS font rêver (des dizaines de milliers de commentaires « envoie-moi le lien »), mais elles sont liées à un setup de bureau, souvent fermées, et sans apprentissage réel des habitudes.

Le téléphone, lui, sait déjà tout : où l'utilisateur est, ce qui le dérange (notifications), comment il dort, qui lui écrit, quand il part. Aucun assistant mobile ne transforme encore ce contexte en anticipation fiable, privée et économe.

## 2. La promesse

« Tu te réveilles, tu déverrouilles, HERMES sait déjà ce qui compte aujourd'hui — et il s'en occupe. »

Ce n'est pas une app, c'est une **présence** : un deuxième système nerveux dans la poche. Les assistants actuels attendent qu'on tape ; HERMES vit avec l'utilisateur, connaît ses routines et agit avant qu'il demande. Quatre couches : **percevoir** (voix, notifications, lieu, agenda, santé, caméra), **apprendre comme un cerveau** (cortex LIF/STDP), **agir** (agents sous permission, journal d'audit), **être présent** (voix, orbe, caractère). Et le différenciateur que les géants rateront : la **confiance** — mémoire locale qui appartient à l'utilisateur, effaçable et exportable, cloud seulement pour le raisonnement lourd. Le futuriste qui marche sur le téléphone du peuple (référence Galaxy A36), pas sur un mur d'écrans.

Trois verbes : **connaître** (mémoire personnelle), **anticiper** (cortex de routines), **agir** (agents sous permission).

## 3. Concurrence vérifiée (décembre 2026)

| Projet | Force | Faiblesse exploitable |
|---|---|---|
| JARVIS de Lucas Victor | Mise en scène produit, briefing complet (sommeil, météo, agenda, e-mails, santé), multi-écrans, demande massive en commentaires | Bureau uniquement, fermé, pas d'apprentissage des routines, accès par DM |
| OpenJarvis (Stanford) | Infrastructure local-first sérieuse, primitives d'agents, boucle d'apprentissage sur traces locales, Apache 2.0 | Framework de recherche, pas un produit mobile grand public, pas de présence quotidienne |
| OpenUltron | Voix Windows + Android, Pilot qui pilote les apps, hors ligne Gemma, gratuit, open source | APK de test hors Play Store, Pilot imprécis, pas d'anticipation des routines, distribution fragile |
| Gemini / assistants système | Intégration Android profonde, AppFunctions | Génériques, cloud, aucune mémoire personnelle profonde ni routines apprises localement |

**Angle différenciant de HERMÈS** : le cortex de routines LIF/STDP sur l'appareil. Ni Lucas, ni OpenJarvis, ni OpenUltron n'apprennent les habitudes avec un réseau à spikes événementiel, privé et quasi gratuit en énergie. C'est la signature technique et le récit produit.

## 4. Utilisateur de départ et coin d'entrée (wedge)

- **Persona 1 (le fondateur)** : étudiant ingénieur-entrepreneur au Brésil, Android milieu de gamme, journées pleines, besoin d'un chef d'état-major personnel. Si ça marche pour lui, tous les jours, c'est réel.
- **Persona 2** : créateurs et indépendants brésiliens/francophones qui ont vu les Reels JARVIS et veulent « ça, dans leur poche ».
- Langues de départ : français et portugais (le fondateur ne parle pas anglais ; le produit doit être excellent en FR/PT avant l'EN).

Coin d'entrée : **le briefing du matin + tri des notifications**. Valeur quotidienne immédiate, démontrable en vidéo de 30 secondes, sans permissions effrayantes.

## 5. Les deux éditions

La politique Google Play interdit d'utiliser l'API d'accessibilité pour un agent qui planifie et exécute de façon autonome dans d'autres apps ; l'automatisation déterministe définie par l'utilisateur reste permise.

- **Édition Play Store** : connecteurs officiels (agenda, e-mail, santé), intents Android, actions sur notifications, routines enseignées par l'utilisateur, préparation aux AppFunctions (Android 16+). Distribuable, monétisable, conforme.
- **Édition Power** : APK / open source, Pilot complet via accessibilité, pour utilisateurs avancés. C'est le terrain de démonstration « futuriste » et le moteur de communauté.

## 6. Modèle économique (hypothèses à valider)

Contrainte fondateur : zéro dépense avant revenu, revenu récurrent compatible avec des études à temps plein.

1. **Gratuit** : briefing, tri des notifications, mémoire locale, routines de base, modèle local.
2. **Premium** : synchronisation chiffrée multi-appareils, modèles cloud puissants, agents d'action avancés, skills premium.
3. **Écosystème** : skills tierces avec partage de revenu, quand la base d'utilisateurs existe.

Le coût marginal doit rester proche de zéro : le cortex et la mémoire tournent sur le téléphone ; le cloud n'est appelé que pour le raisonnement lourd, avec quotas par palier.

## 7. Distribution (le vrai risque)

Le fondateur a déjà construit des SaaS sans clients, faute de canal. Ce projet doit naître avec sa distribution :

- **Build in public en vidéo courte** (PT d'abord, FR ensuite) : chaque jalon = une démo réelle de 30 secondes sur le Galaxy A36, format « meu bom dia com HERMES ».
- **Liste d'attente dès le jalon 1**, avant la sortie Play Store.
- **Édition Power open source** pour la communauté dev (le canal qui a fait OpenUltron : GitHub + démos).
- Objectif : un produit « uau » qui se montre, pas qui s'explique.

## 8. Risques et parades

| Risque | Parade |
|---|---|
| Politique Play Store (accessibilité) | Deux éditions dès la conception |
| Batterie / RAM sur milieu de gamme | Cortex événementiel, modèle local petit et quantifié, budgets mesurés sur A36 |
| Vie privée (notifications, lieu, santé) | Local-first, permissions progressives, audit visible, effacement simple |
| Coût des modèles cloud | Routeur local → gratuit → payant, quotas, cache |
| Dispersion (autres projets du fondateur) | Priorité unique déclarée : HERMES mobile |
| Copie par un gros acteur | Vitesse, communauté, mémoire personnelle non transférable, FR/PT d'abord |

## 9. Décisions déjà prises

- Mobile-first, Android d'abord, Kotlin natif.
- Dépôt public dès la fondation (décision du fondateur, 2026-12-27) : construire en public comme canal de distribution. Sans licence pour le moment, donc droits réservés par défaut ; le choix d'une licence open source se fera quand l'édition Power et la communauté le justifieront.
- Nom du système : HERMÈS OS ; persona de l'assistant : H.E.R.M.E.S. (Hôte Exécutif des Routines Mémorisées, Exécution par Spikes), validé par le fondateur le 2026-12-27. Vision validée le même jour : une présence qui anticipe et agit, confiance locale d'abord — « je veux choquer ».
- Référence matérielle : Galaxy A36 5G (Snapdragon 6 Gen 3).
- Zéro dépense avant revenu.
