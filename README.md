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
- **Profil** : saisie du nom (obligatoire, contrôlé), choix de l'objectif dans un `Spinner` (Perte de poids, Prise de masse, Endurance) et du niveau avec des `RadioButton` (Débutant, Intermédiaire, Avancé).
- **Programmes** : filtrage des neuf programmes fictifs (3 objectifs × 3 niveaux) et affichage du programme adapté dans une `ListView`.
- **Séances** : trois séances par programme, marquées ✓ lorsqu'elles sont validées ; la liste est actualisée au retour du suivi.
- **Exercices** : sept exercices guidés par séance. Un clic sélectionne l'exercice et bascule son état réalisé / à faire ; un appui long ou le bouton « Actions » ouvre un `PopupMenu` (marquer réalisé, marquer à faire, voir les détails, réinitialiser avec confirmation). Compteur de progression mis à jour à chaque modification.
- **Suivi** : case « Séance réalisée », ressenti facultatif, validation avec récapitulatif dans un `AlertDialog`, annulation de la validation après confirmation.
- **ActionBar** : titre de chaque écran, flèche de retour et menu d'options « Accueil » (avec confirmation) et « À propos ».
- **Orientation** : variantes paysage pour Programmes, Séances et Exercices ; état conservé lors de la rotation.

Au total : 9 programmes, 27 séances et 189 étapes guidées. Les données de suivi restent en mémoire ; la base de données, les traitements asynchrones et les API Android feront l'objet des TP suivants.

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
- **`DemoData`** : données fictives construites avec des tableaux et des collections Java, filtrage par objectif et niveau, suivi des séances en mémoire.
- **Adaptateurs** : `ArrayAdapter` pour le `Spinner` des objectifs et les trois `ListView`, actualisés avec `notifyDataSetChanged()`.
- **Cycle de vie** : `ExercicesActivity` redéfinit `onStart`, `onResume`, `onPause`, `onStop` et `onDestroy` (tag Logcat `FitCoachLifecycle`) et sauvegarde son état dans `onSaveInstanceState`.

```
app/src/main/
├── AndroidManifest.xml
├── java/ma/emsi/fitcoach/   BaseActivity, MainActivity, ProfilActivity, ProgrammesActivity,
│                            SeancesActivity, ExercicesActivity, SuiviActivity, DemoData
└── res/
    ├── layout/              six écrans en portrait
    ├── layout-land/         Programmes, Séances, Exercices en paysage
    ├── menu/                menu d'options et PopupMenu
    ├── drawable/            icône vectorielle et forme de carte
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

En attendant la publication d'une release, l'APK de chaque compilation réussie est disponible dans l'onglet **Actions** du dépôt : ouvrir la dernière exécution réussie du workflow *Android CI* et télécharger l'artefact **FitCoach-debug-apk** (APK et fichier `.sha256`). Sur le téléphone, autoriser l'installation d'applications provenant de sources inconnues pour installer cet APK de débogage.

Après la recette sur appareil, l'APK testé sera ajouté au dossier `apk/` et publié dans une release GitHub.

## Tests et conformité

Le fichier [TESTS_ET_CONFORMITE.md](TESTS_ET_CONFORMITE.md) détaille la conformité au TP1 et les **20 scénarios de recette** (T01–T20) à exécuter sur un appareil ou un émulateur. Les résultats y sont consignés au fur et à mesure ; un scénario non exécuté reste marqué comme tel.
