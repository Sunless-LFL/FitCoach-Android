# FitCoach · Responsabilités par fichier

FitCoach est un projet académique collaboratif (EMSI, 4IIR G6, 2026–2027). La répartition ci-dessous provient de la fiche de conception Android et a été confirmée par le groupe le 1er décembre 2026. Elle est reportée dans l'en-tête de chaque fichier Java et XML, selon le modèle du TP (« Nom Prénom »).

| Domaine | Responsables |
|---|---|
| Initialisation du projet et écran d'accueil | Benchagra Iyad, Hajmi Aya, Moussaid Sara |
| Interfaces XML et ressources graphiques | Hajmi Aya, Moussaid Sara |
| Activités Java, navigation et validation | Benchagra Iyad, Hajmi Aya |
| ArrayAdapter, listes et filtrage des données | Moussaid Sara, Benchagra Iyad |
| Tests finaux et livraison | Benchagra Iyad, Hajmi Aya, Moussaid Sara |

| Fichier | Responsables |
|---|---|
| `MainActivity.java`, `activity_main.xml`, `AndroidManifest.xml` | Benchagra Iyad, Hajmi Aya, Moussaid Sara |
| `BaseActivity.java`, `ProfilActivity.java`, `SuiviActivity.java` | Benchagra Iyad, Hajmi Aya |
| `ProgrammesActivity.java`, `SeancesActivity.java`, `ExercicesActivity.java`, `DemoData.java`, `CatalogueInitial.java`, `DatabaseHelper.java` | Moussaid Sara, Benchagra Iyad |
| Layouts `activity_profil`, `activity_programmes`, `activity_seances`, `activity_exercices`, `activity_suivi` (portrait) | Hajmi Aya, Moussaid Sara |
| Layouts `activity_programmes`, `activity_seances`, `activity_exercices` (paysage) | Hajmi Aya, Moussaid Sara |
| `bg_card.xml`, `ic_fitcoach.xml` | Hajmi Aya, Moussaid Sara |
| `menu_options.xml`, `menu_exercise.xml` | Hajmi Aya, Moussaid Sara |
| `colors.xml`, `strings.xml`, `themes.xml` | Hajmi Aya, Moussaid Sara |

| `WorkoutAdapter.java` | Moussaid Sara, Benchagra Iyad |
| Layouts `row_workout`, `row_exercise`, `spinner_item`, `spinner_dropdown` | Hajmi Aya, Moussaid Sara |
| Formes, dégradés et icônes du dossier `drawable/` | Hajmi Aya, Moussaid Sara |
| Animations des dossiers `anim/` et `animator/` | Hajmi Aya, Moussaid Sara |

Les cartes de liste utilisent `WorkoutAdapter.java` (listes et filtrage). Les dispositions de cartes, les boutons, les formes, les icônes et les animations suivent la répartition des ressources graphiques ci-dessus.
