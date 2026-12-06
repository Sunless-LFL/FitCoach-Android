# FitCoach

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

- **Accueil** : présentation de l'application et accès au parcours.
- **Profil** : saisie du nom (obligatoire, contrôlé), choix de l'objectif dans un `Spinner` (Perte de poids, Prise de masse, Endurance) et du niveau avec des `RadioButton` présentés en cartes (Débutant, Intermédiaire, Avancé).
- **Programmes** : filtrage des neuf programmes (3 objectifs × 3 niveaux) et affichage du programme adapté dans une `ListView`, avec sa durée hebdomadaire et une semaine type conseillée.
- **Séances** : trois séances par programme (durée, nombre d'exercices, niveau), marquées validées en vert ; la progression de la semaine est actualisée au retour du suivi.
- **Exercices** : 7 à 10 exercices par séance. Chaque carte affiche la famille (échauffement, renforcement, cardio, gainage, mobilité, course), la prescription (`3 × 12 rép.`, `4 × 40 s`, `… / côté`), le repos, la durée estimée et la consigne technique. Un clic coche ou décoche l'exercice ; un appui long ou le bouton « Actions » ouvre un `PopupMenu` (marquer réalisé, marquer à faire, voir la fiche complète avec conseil du coach, réinitialiser avec confirmation). Barre de progression animée.
- **Suivi** : bilan chiffré (exercices cochés, durée), case « Séance réalisée », ressenti facultatif, validation avec récapitulatif dans un `AlertDialog`, annulation de la validation après confirmation.
- **ActionBar** : titre de chaque écran, flèche de retour et menu d'options « Accueil » (avec confirmation) et « À propos ».
- **Orientation** : variantes paysage pour Programmes, Séances et Exercices ; état conservé lors de la rotation.

Au total : 9 programmes, 27 séances et 216 exercices prescrits, tirés d'une bibliothèque de 62 exercices. La durée de chaque séance est calculée à partir des séries, répétitions (3 s par répétition), durées d'effort et temps de repos : de 16 min (mobilité) à 98 min (sortie longue semi-marathon). Les données de suivi restent en mémoire ; la base de données, les traitements asynchrones et les API Android feront l'objet des TP suivants.

## Design

Thème sombre AppCompat avec des accents vifs : jaune « volt » pour les actions principales, dégradés orange-rose (Perte de poids), violet-bleu (Prise de masse) et cyan-vert (Endurance) pour les en-têtes, une couleur et une icône vectorielle par famille d'exercice. Cartes arrondies, pastilles d'information, boîtes de dialogue et menus assortis. Animations : transitions entre écrans, apparition en cascade des listes, en-têtes animés, rebond de la coche et progression animée, effet d'enfoncement des boutons.

## Captures d'écran

Le dossier de recette généré dans le cloud contient les captures des écrans vérifiés.

## Stack technique

| Élément | Version |
|---|---|
| Langage | Java 17 |
| Interfaces | XML (vues Android classiques) |
| Bibliothèque | AndroidX AppCompat 1.7.0 |
| Android Gradle Plugin | 8.7.3 |
| Gradle (wrapper) | 8.9 |
| compileSdk / targetSdk / minSdk | 35 / 34 / 23 (Android 6.0 et plus) |
| Intégration continue | GitHub Actions (APK debug) |

## Architecture

```
MainActivity ──► ProfilActivity ──► ProgrammesActivity ──► SeancesActivity ──► ExercicesActivity ──► SuiviActivity
  (accueil)      (nom, objectif,     (filtrage +            (liste des          (PopupMenu,           (validation,
                  niveau)             ArrayAdapter)          séances)            cycle de vie)          ressenti)
```

- **`BaseActivity`** (dérivée d'`AppCompatActivity`) : classe mère des six écrans. Elle configure l'ActionBar, gère le menu d'options et ses `AlertDialog`, le bouton Retour et la transmission des données : chaque `Intent` explicite recopie les extras reçus (`NOM`, `OBJECTIF`, `NIVEAU`, `PROGRAMME`, `SEANCE` et les indices).
- **`DemoData`** : bibliothèque d'exercices et programmes construits avec des tableaux et des collections Java ; chaque exercice prescrit porte ses séries, répétitions ou durée, son repos et sa famille. Filtrage par objectif et niveau, calcul des durées, suivi des séances en mémoire.
- **Adaptateurs** : `ArrayAdapter` pour le `Spinner` des objectifs ; `WorkoutAdapter` (dérivé d'`ArrayAdapter`) pour les trois `ListView`, avec deux dispositions de carte (`row_workout`, `row_exercise`), actualisé avec `notifyDataSetChanged()`.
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
    └── values/              textes, couleurs, thème
```

## Compiler et installer

### Android Studio

1. Cloner le dépôt et ouvrir le dossier racine dans Android Studio (JDK 17 ou plus récent).
2. Laisser la synchronisation Gradle télécharger Gradle 8.9, AGP 8.7.3, le SDK Platform 35 et AppCompat.
3. **Build → Generate Bundle(s) / APK(s) → Generate APK(s)**, ou lancer l'application sur un appareil ou un émulateur API 23+.

### Ligne de commande

```bash
./gradlew :app:assembleDebug        # macOS / Linux
.\gradlew.bat :app:assembleDebug    # Windows
```

L'APK est produit dans `app/build/outputs/apk/debug/app-debug.apk`. Installation sur un appareil relié en débogage USB :

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Intégration continue

Le workflow [Android CI](.github/workflows/android-build.yml) valide le wrapper Gradle, compile l'APK debug avec JDK 17 et le SDK Platform 35, exécute Android Lint à titre informatif et publie l'APK avec sa somme SHA-256 comme artefact du workflow.

## Télécharger l'APK

La [remise TP1 v1.1](https://github.com/Sunless-LFL/FitCoach-Android/releases/tag/tp1-v1.1) regroupe l’APK installable, sa somme SHA-256 et le dossier complet. Le ZIP inclut le projet Android importable, le binaire testé, les captures en portrait et paysage et le journal de recette. La version étiquetée du dépôt contient également le binaire dans le dossier apk.

## Tests et conformité

Le fichier [TESTS_ET_CONFORMITE.md](TESTS_ET_CONFORMITE.md) détaille la conformité au TP1 et les **20 scénarios de recette** (T01–T20) à exécuter sur un appareil ou un émulateur. Les résultats y sont consignés au fur et à mesure ; un scénario non exécuté reste marqué comme tel.
