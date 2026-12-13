# FitCoach

## Du profil au bilan

```mermaid
flowchart LR
  A[Profil] --> B[DemoData] --> C[Programme]
  C --> D[Séance] --> E[Exercices] --> F[Suivi en mémoire]
```

<p><img width="30%" alt="Accueil" src="docs/captures/01-accueil.png"> <img width="30%" alt="Circuit" src="docs/captures/05-circuit.png"> <img width="30%" alt="Bilan" src="docs/captures/08-bilan.png"></p>

**Vérification rapide** · Avec Python 3.10+ et le JDK 17, lancer `python scripts/check_catalog.py` depuis la racine. La vérification mesure 9 programmes, 27 séances et 216 prescriptions dans cette version. Elle utilise les identifiants de chaînes XML et un substitut de Context. La recette sur émulateur reste nécessaire pour les écrans et la navigation.

[![Android CI](https://github.com/Sunless-LFL/FitCoach-Android/actions/workflows/android-build.yml/badge.svg)](https://github.com/Sunless-LFL/FitCoach-Android/actions/workflows/android-build.yml)

**FitCoach** est une application Android de coaching sportif écrite en **Java** avec des interfaces **XML**. L'utilisateur saisit son profil (nom, objectif, niveau), reçoit un programme d'entraînement adapté, parcourt ses séances, coche les exercices réalisés et valide chaque séance avec son ressenti.

> Projet académique collaboratif réalisé à l'EMSI (2026–2027) dans le cadre du module Développement mobile — TP1 : conception et développement des interfaces graphiques. Les données sont fictives ; l'application ne fournit pas de conseils sportifs personnalisés.

| | |
|---|---|
| **Sujet attribué** | FitTrack – Coaching sportif |
| **Nom de l'application** | FitCoach |
| **Établissement** | EMSI — 4IIR, groupe 6, année universitaire 2026–2027 |
| **Module** | Développement mobile — Mme Salma Oussahi |

## Équipe

| Étudiant | Responsabilités confirmées |
|---|---|
| **Iyad Benchagra** — [@Sunless-LFL](https://github.com/Sunless-LFL) | Activités Java, navigation et validation ; ArrayAdapter, listes et filtrage |
| **Aya Hajmi** | Interfaces XML et ressources graphiques ; activités Java, navigation et validation |
| **Moussaid Sara** | Interfaces XML et ressources graphiques ; ArrayAdapter, listes et filtrage |

L'initialisation du projet, l'écran d'accueil, les tests finaux et la livraison sont communs aux trois membres. Chaque fichier Java et XML indique ses responsables dans son en-tête ; le détail fichier par fichier figure dans [docs/RESPONSABILITES.md](docs/RESPONSABILITES.md).

## Fonctionnalités

| Écran | Contenu |
|---|---|
| **Accueil** | Carte de présentation animée, chiffres clés du catalogue (9 programmes, 27 séances, 62 exercices) et les trois objectifs. |
| **Profil** | Prénom obligatoire (message d'erreur si vide), objectif dans un `Spinner` (Perte de poids, Prise de masse, Endurance), niveau avec trois `RadioButton` présentés en cartes (Débutant, Intermédiaire, Avancé). |
| **Programmes** | Filtrage objectif × niveau et affichage du programme adapté dans une `ListView` : description, durée hebdomadaire, nombre de séances et semaine type conseillée. Bouton « Modifier le profil ». |
| **Séances** | Trois séances par programme avec durée, nombre d'exercices et niveau ; progression de la semaine ; une séance validée passe en vert au retour du bilan (`onResume`). |
| **Exercices** | 7 à 10 exercices par séance. Chaque carte affiche la famille (échauffement, renforcement, cardio, gainage, mobilité, course), la prescription (`3 × 12 rép.`, `8 × 20 s`, `… / côté`), le repos, la durée estimée et la consigne technique. Un clic coche l'exercice ; un appui long ou le bouton « Actions » ouvre un `PopupMenu` (marquer réalisé / à faire, fiche complète avec conseil du coach, réinitialisation confirmée). Barre de progression animée. État conservé lors de la rotation. |
| **Bilan** | Exercices cochés et durée de la séance, case « Séance réalisée », ressenti facultatif, récapitulatif dans un `AlertDialog`, annulation de la validation après confirmation. |
| **Tous les écrans** | ActionBar avec titre et flèche de retour, menu d'options « Accueil » (avec confirmation) et « À propos », bouton « Retour », variantes paysage pour Programmes, Séances et Exercices. |

### Contenu d'entraînement

9 programmes (3 objectifs × 3 niveaux), 27 séances et 216 exercices prescrits, tirés d'une bibliothèque de 62 exercices. Chaque exercice porte une consigne technique, un nombre de séries, des répétitions ou une durée d'effort, un temps de repos et un conseil propre à sa famille. La durée d'une séance est calculée à partir de ces valeurs (3 s par répétition) : de 16 min (mobilité) à 98 min (sortie longue semi-marathon).

| Objectif | Débutant | Intermédiaire | Avancé |
|---|---|---|---|
| Perte de poids | Brûle-graisse Découverte | Cardio Intensif | HIIT Performance |
| Prise de masse | Force Initiale | Hypertrophie Split | Power Building |
| Endurance | Course Départ | Fond 10 km | Semi-Marathon |

Les données sont fictives et conservées en mémoire ; la base de données, les traitements asynchrones et les API Android feront l'objet des TP suivants.

## Captures d'écran

Captures réalisées sur l'émulateur Android 11 de GitHub Actions avec l'APK publié.

| Accueil | Profil | Programme | Séances |
|---|---|---|---|
| ![Accueil](docs/captures/01-accueil.png) | ![Profil](docs/captures/02-profil.png) | ![Programme](docs/captures/03-programme.png) | ![Séances](docs/captures/04-seances.png) |

| Exercices | Fiche technique | Bilan | Prise de masse |
|---|---|---|---|
| ![Exercices](docs/captures/05-circuit.png) | ![Fiche technique](docs/captures/07-technique.png) | ![Bilan](docs/captures/08-bilan.png) | ![Prise de masse](docs/captures/09-masse-circuit.png) |

| Exercices en paysage | Séances Endurance en paysage |
|---|---|
| ![Exercices en paysage](docs/captures/06-circuit-paysage.png) | ![Séances en paysage](docs/captures/10-endurance-seances-paysage.png) |

## Design

Thème sombre AppCompat avec des accents vifs : jaune « volt » pour les actions principales ; dégradés orange-rose (Perte de poids), violet-bleu (Prise de masse) et cyan-vert (Endurance) pour les en-têtes ; une couleur et une icône vectorielle par famille d'exercice. Cartes arrondies, pastilles d'information, boîtes de dialogue et menus assortis. Toutes les couleurs sont centralisées dans `colors.xml`.

Animations : transitions entre écrans, apparition en cascade des listes, en-têtes animés, rebond de la coche, progression animée et effet d'enfoncement des boutons.

## Installer l'application

### Depuis la release (recommandé)

1. Télécharger [`FitCoach-debug.apk`](https://github.com/Sunless-LFL/FitCoach-Android/releases/download/tp1-v1.1/FitCoach-debug.apk) depuis la [release TP1 v1.1](https://github.com/Sunless-LFL/FitCoach-Android/releases/tag/tp1-v1.1) (le dépôt étant privé, une session GitHub autorisée est nécessaire).
2. Sur le téléphone (Android 6.0 ou plus), autoriser l'installation d'applications de sources inconnues, puis ouvrir l'APK.
3. Ou, avec un appareil relié en débogage USB : `adb install -r FitCoach-debug.apk`.

La somme SHA-256 de l'APK est publiée à côté (`FitCoach-debug.apk.sha256`). La release contient aussi `FitCoach-EMSI-Submission.zip` : projet Android complet, APK, et dossier `recette/` (journal de tests et captures).

L'APK est signé avec une clé de débogage générée par GitHub Actions : désinstaller une version antérieure obtenue d'une autre compilation avant de l'installer.

### Compiler depuis les sources

Android Studio (JDK 17 ou plus récent) : ouvrir le dossier racine, laisser Gradle synchroniser, puis **Build → Generate APK(s)** ou lancer sur un appareil API 23+.

En ligne de commande :

```bash
./gradlew :app:assembleDebug        # macOS / Linux
.\gradlew.bat :app:assembleDebug    # Windows
```

L'APK est produit dans `app/build/outputs/apk/debug/app-debug.apk`.

## Architecture technique

```
MainActivity ──► ProfilActivity ──► ProgrammesActivity ──► SeancesActivity ──► ExercicesActivity ──► SuiviActivity
  (accueil)      (nom, objectif,     (filtrage +            (liste des          (PopupMenu,           (validation,
                  niveau)             ArrayAdapter)          séances)            cycle de vie)          ressenti)
```

- **`BaseActivity`** (dérivée d'`AppCompatActivity`) : classe mère des six écrans. Elle configure l'ActionBar, gère le menu d'options et ses `AlertDialog`, le bouton Retour, la couleur animée de l'en-tête selon l'objectif et la transmission des données : chaque `Intent` explicite recopie les extras reçus (`NOM`, `OBJECTIF`, `NIVEAU`, `PROGRAMME`, `SEANCE` et les indices).
- **`DemoData`** : bibliothèque d'exercices et programmes construits avec des tableaux et des collections Java ; chaque exercice prescrit porte ses séries, répétitions ou durée, son repos et sa famille. Filtrage par objectif et niveau, calcul des durées, suivi des séances en mémoire.
- **`WorkoutAdapter`** (dérivé d'`ArrayAdapter`) : alimente les trois `ListView` avec deux dispositions de carte (`row_workout` pour programmes et séances, `row_exercise` pour les exercices) ; actualisé avec `notifyDataSetChanged()`. Le `Spinner` des objectifs utilise un `ArrayAdapter` créé depuis `R.array.goals`.
- **Cycle de vie** : `ExercicesActivity` redéfinit `onStart`, `onResume`, `onPause`, `onStop` et `onDestroy` (tag Logcat `FitCoachLifecycle`) et sauvegarde son état dans `onSaveInstanceState`.

```
app/src/main/
├── AndroidManifest.xml
├── java/ma/emsi/fitcoach/   BaseActivity, MainActivity, ProfilActivity, ProgrammesActivity,
│                            SeancesActivity, ExercicesActivity, SuiviActivity, DemoData, WorkoutAdapter
└── res/
    ├── layout/              six écrans en portrait, cartes de liste, éléments du Spinner
    ├── layout-land/         Programmes, Séances, Exercices en paysage
    ├── menu/                menu d'options et PopupMenu
    ├── drawable/            icônes vectorielles, dégradés, formes (cartes, pastilles, champs)
    ├── anim/, animator/     transitions d'écran, cascade des listes, effet des boutons
    └── values/              textes (français), couleurs, thème
```

## Stack technique

| Élément | Version |
|---|---|
| Langage | Java 17 |
| Interfaces | XML (vues Android classiques) |
| Bibliothèque | AndroidX AppCompat 1.7.0 |
| Android Gradle Plugin | 8.7.3 |
| Gradle (wrapper) | 8.9 |
| compileSdk / targetSdk / minSdk | 35 / 34 / 23 (Android 6.0 et plus) |
| Intégration continue | GitHub Actions |

## Intégration continue et tests

Le workflow [Android CI](.github/workflows/android-build.yml) valide le wrapper Gradle, compile l'APK debug (JDK 17, SDK Platform 35), exécute Android Lint, puis installe l'APK sur un émulateur Android 11 et lance la recette automatisée [`docs/android_smoke.py`](docs/android_smoke.py) :

- parcours complet Perte de poids / Débutant : profil vide refusé, programme, séances, exercices, rotation, fiche technique, remise à zéro (annulée puis confirmée), bilan avec ressenti, retour à la liste, annulation de la validation ;
- profils Prise de masse / Avancé et Endurance / Intermédiaire : chaque séance ouverte compte entre 6 et 10 exercices, listes vérifiées en paysage ;
- absence de crash `AndroidRuntime` et présence des cinq rappels du cycle de vie.

Le workflow assemble ensuite le dossier de remise (sources de la version compilée, APK, somme SHA-256, journal et captures). Sur `main`, il publie la release `tp1-v1.1`.

Le fichier [TESTS_ET_CONFORMITE.md](TESTS_ET_CONFORMITE.md) détaille la conformité au TP1 et les résultats.
