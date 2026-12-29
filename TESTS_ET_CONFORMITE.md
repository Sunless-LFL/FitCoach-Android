# Vérification TP1 — parties 2 et 3

Références : TP1-Android.pdf (3 pages) et fiche de conception Android `FitCoach_Livrable_1_EMSI_Final.pdf` (9 pages). Les points « implémenté » se rapportent au code source, pas à un résultat de test sur appareil.

| Exigence | Emplacement | État |
|---|---|---|
| Projet Android Java/XML | Gradle, Manifest, 6 activités, layouts XML | Implémenté. Projet non généré par l'assistant « Empty Views Activity » ; structure alignée sur les exemples du cours (`AppCompatActivity`, dépendance AppCompat) |
| En-têtes d'identification | Les 9 Java et 59 XML | Format du modèle du TP ; responsables selon la répartition de la fiche de conception (§ 6.1) |
| Composants graphiques | TextView, EditText, Button, ImageView, RadioButton, CheckBox, Spinner, ListView | Implémenté |
| Conteneurs | LinearLayout (portrait et paysage), ScrollView | Implémenté |
| Base de données SQLite | DatabaseHelper (`SQLiteOpenHelper`), `fitcoach.db`, 7 tables, CRUD | Implémenté (version 1.2) |
| Données fictives, ArrayAdapter | CatalogueInitial inséré dans SQLite, Profil (Spinner), Programmes, Séances, Exercices (ListView) | Implémenté |
| Sélection, affichage et actualisation | Exercices (`notifyDataSetChanged`), Séances (`onResume`), Suivi | Implémenté |
| Intent, extras et retour | BaseActivity (`next`, `extra`), six activités, bouton Retour, flèche de l'ActionBar | Implémenté |
| Textes, couleurs, drawable, shape, thème | strings.xml (interface en français), colors.xml (toutes les couleurs centralisées), formes et dégradés (`bg_card.xml`, `bg_goal_*.xml`…), icônes vectorielles, animations, themes.xml (`Theme.AppCompat`, sombre) | Implémenté |
| ActionBar et menu d'options (2 actions) | BaseActivity, `menu_options.xml` (Accueil, À propos) | Implémenté |
| PopupMenu et AlertDialog | ExercicesActivity, SuiviActivity, BaseActivity | Implémenté |
| DatePickerDialog / TimePickerDialog | Rendez-vous et planification : fonctionnalités futures de la conception | Non applicable au prototype |
| Cycle de vie et rotation | ExercicesActivity (Logcat, Bundle) | Implémenté, rotation à tester sur appareil |
| APK et dépôt GitHub | APK debug compilé et testé sur émulateur par GitHub Actions ; dépôt GitHub privé ; release `tp1-v1.1` | Implémenté ; recette automatisée réussie, version validée manuellement sur Appetize.io (Pixel 7, Android 13) |

## Version 1.2 : base de données SQLite (29 décembre 2026)

Tests exécutés sur le poste de développement avec l'APK debug 1.2 et un émulateur Android 11 (API 30, x86_64, 1080 × 1920).

| Vérification | Résultat observé |
|---|---|
| Création de la base | Au premier lancement : 9 programmes, 27 séances, 62 exercices, 216 prescriptions ; `integrity_check` et `foreign_key_check` sans erreur |
| Fidélité du catalogue | Contenu de `fitcoach.db` identique au catalogue de la version 1.1 (252 lignes comparées : textes, ordre, séries, répétitions, durées, repos) |
| Filtrage | Les neuf combinaisons objectif / niveau affichent le programme attendu, identique au résultat de la requête SQL |
| Persistance | Après arrêt complet : profil prérempli, 2 / 7 exercices cochés, séance validée et ressenti retrouvés |
| Doublons | Cinq lancements : catalogue identique, un seul profil |
| Contraintes | Clé étrangère inexistante, suivi en double, nom de profil en double, objectif hors limites et coche en double refusés |
| `onUpgrade()` | APK d'essai avec `DATABASE_VERSION = 2` installé par-dessus : tables recréées, catalogue complet, suivis effacés comme prévu, aucun crash |
| Recette de l'interface | `docs/android_smoke.py` : parcours complet réussi, rotation comprise, aucun crash. Seule adaptation : le champ du nom, désormais prérempli, est vidé avant la saisie |
| Android Lint | 0 erreur |

Preuves : dossier `recette/` du ZIP de remise (`database_checks.txt`, `checks.txt`, copie de `fitcoach.db`, captures 11 à 14 après redémarrage).

## Recette de la version 1.1

Le workflow exécute le parcours sur un émulateur Android 11. Les résultats effectivement observés sont enregistrés dans recette/checks.txt avec les captures et les traces de cycle de vie. La grille ci-dessous est le relevé historique de la version 1.0.

## Refonte graphique et programmes réalistes (6 décembre 2026)

| Vérification | Observation |
|---|---|
| Exigences du TP conservées | Java et XML uniquement ; six `Activity` dérivées d'`AppCompatActivity` ; `Intent` explicites avec extras ; `ListView` alimentées par `WorkoutAdapter` (dérivé d'`ArrayAdapter`) et `Spinner` alimenté par `ArrayAdapter` ; ActionBar, menu d'options, `PopupMenu`, `AlertDialog`, cycle de vie et rotation inchangés |
| Interface en français | Tous les textes dans `strings.xml` |
| En-têtes | Les en-têtes existants sont identiques octet pour octet à la version précédente ; chaque nouveau fichier porte un en-tête au même format, attribué selon `docs/RESPONSABILITES.md` |
| Contenu | 27 séances de 7 à 10 exercices (216 au total, 62 exercices différents), chacun avec consigne, séries, répétitions ou durée, repos, durée estimée et conseil |
| Recette automatisée (émulateur Android 11, GitHub Actions) | Parcours complet Perte de poids / Débutant (profil vide refusé, programme, séances, 9 exercices, rotation, fiche technique, remise à zéro, bilan, annulation de la validation), puis Prise de masse / Avancé et Endurance / Intermédiaire : chaque séance ouverte compte entre 6 et 10 exercices, listes en paysage vérifiées, aucun crash `AndroidRuntime`, cinq rappels du cycle de vie observés |
| Preuves | Dossier `recette/` du ZIP de remise : `checks.txt`, `lifecycle.txt` et 14 captures portrait et paysage |
| Android Lint | 0 erreur |

## Grille de référence initiale

En tête du relevé, indiquer : date, testeur, modèle de l'appareil ou de l'émulateur, version Android / API et SHA-256 de l'APK testé.

| ID | Manipulation | Critère d'acceptation | Résultat observé sur Android |
|---|---|---|---|
| T01 | Profil : Continuer avec un nom vide ou composé d'espaces | Erreur sur le champ ; aucune navigation | Non exécuté |
| T02 | Nom Sara, Endurance, Débutant | Un seul programme : Course Départ | Non exécuté |
| T03 | Cliquer sur Course Départ | Trois séances, dont Marche rapide | Non exécuté |
| T04 | Ouvrir Marche rapide | Sept exercices avec prescription (séries, répétitions ou durée), repos, durée estimée et consigne de technique | Non exécuté |
| T05 | Suivi : Valider sans cocher | Toast d'avertissement, pas de récapitulatif | Non exécuté |
| T06 | Cocher, saisir un ressenti (ou le laisser vide) et Valider | Toast puis AlertDialog récapitulatif | Non exécuté |
| T07 | Retour depuis chaque écran (bouton Retour, flèche de l'ActionBar, retour système) | Retour sans plantage ; profil conservé | Non exécuté |
| T08 | Tester les neuf combinaisons objectif/niveau | Un programme correspondant à chaque choix | Non exécuté |
| T09 | Cocher/décocher un exercice puis ouvrir Actions | Compteur et lignes rafraîchis ; actions et détails fonctionnels | Non exécuté |
| T10 | Tourner l'écran dans Exercices après sélection et modification | État et compteur conservés ; messages FitCoachLifecycle dans Logcat | Non exécuté |
| T11 | Tourner l'écran du profil et du suivi avant validation | Saisies conservées | Non exécuté |
| T12 | Valider une séance puis revenir à la liste | Séance avec coche ; rouvrir affiche le ressenti enregistré | Non exécuté |
| T13 | Modifier le ressenti puis valider / annuler la validation | Nouvelle valeur enregistrée / état retiré après confirmation | Non exécuté |
| T14 | Menu À propos, Accueil confirmé, retour système | Boîte À propos affichée ; retour à l'accueil après confirmation | Non exécuté |
| T15 | Mode avion (et Wi-Fi désactivé) après installation | Le prototype fonctionne hors ligne | Non exécuté |
| T16 | Tourner l'écran dans Programmes puis dans Séances | Disposition paysage en deux colonnes ; liste, boutons et sélection fonctionnels ; aucun plantage | Non exécuté |
| T17 | Tourner l'écran avec une boîte ouverte (À propos, Voir les détails, confirmation) puis avec le PopupMenu ouvert | Aucun plantage ; noter si la boîte se ferme (comportement attendu des dialogues non gérés) et l'éventuel message « WindowLeaked » dans Logcat | Non exécuté |
| T18 | Menu Accueil depuis Séances ou Exercices, puis Annuler | La boîte se ferme ; l'écran courant et son état sont inchangés | Non exécuté |
| T19 | Programmes : bouton « Modifier mon profil », changer d'objectif ou de niveau, Continuer | Retour au profil avec les saisies conservées ; nouveau programme correspondant au nouveau choix | Non exécuté |
| T20 | Exercices, sans sélectionner de ligne : Actions → Marquer comme réalisé, puis Voir les détails | Toast « Sélectionnez un exercice dans la liste. » ; aucune modification ni boîte de détails | Non exécuté |

Cette grille est le relevé historique de la version 1.0, conservé pour référence : sa dernière colonne n'a pas été complétée scénario par scénario. Les résultats de la version 1.1 sont ceux de la recette automatisée (section « Refonte graphique et programmes réalistes ») et de la validation manuelle de l'application sur Appetize.io (Pixel 7, Android 13) par le groupe le 6 décembre 2026.

**Points à observer après la migration vers AppCompat :** ActionBar sombre avec le titre de chaque écran, flèche de retour (absente sur l'accueil), menu à trois points avec Accueil et À propos, couleurs des boutons, cases et boutons radio, présentation des AlertDialog. Le code et le thème ont été adaptés sans pouvoir être affichés sur un appareil.

## Vérifications hors appareil (1er décembre 2026)

| Vérification | Observation |
|---|---|
| Sauvegarde | Version du projet antérieure aux corrections conservée hors du dépôt, avec ses sommes SHA-256 |
| Compilation Java | Les 8 fichiers Java compilés avec `javac --release 17 -Xlint:all -Werror` contre des substituts minimaux de l'API Android et d'AppCompat (signatures AppCompat contrôlées avec `javap` sur l'AAR officiel 1.7.0) et une classe `R` générée depuis les ressources, à identifiants non `final`. 0 erreur, 0 avertissement. Il ne s'agit pas d'une compilation Android (AAPT2, D8 et l'édition de liens des ressources n'ont pas été exécutés) |
| Logique inchangée | Comparaison lexicale de l'ancien et du nouveau code : seules subsistent les différences voulues (AppCompat, accolades, variables locales, deux opérateurs ternaires réécrits en `if/else`, constante `TAG`, méthode `clearValidation` extraite) |
| Modèle de données | 9 couples objectif/niveau, 9 programmes, 27 séances, 81 exercices ; sortie du contrôle identique avant et après modification |
| Ressources | 17 XML bien formés ; toutes les références `R.string`, `R.id`, `R.layout`, `R.menu`, `R.array` résolues ; identifiants présents dans les layouts portrait et paysage ; aucune chaîne inutilisée |
| En-têtes | 25 en-têtes conformes au modèle du TP (Projet, Fichier, Description, Responsable(s) avec une ligne par étudiant) |
| AppCompat 1.7.0 | Métadonnées AAR : `minCompileSdk=34`, `minSdk=21`. Dépendances transitives compatibles avec compileSdk 35 et minSdk 23 |
| Wrapper Gradle | JAR et distribution 8.9 conformes aux sommes publiées par Gradle ; `gradlew` et `gradlew.bat` identiques à la version officielle v8.9.0 (`gradlew.bat` en CRLF) |
| Git | Dans un dépôt d'essai local : `gradlew` enregistré en mode 100755 avec fins de ligne LF, `gradlew.bat` extrait en CRLF |
| Construction Android | Non réalisée sur le poste de développement (pas de SDK Android, installation exclue) |

## Compilation sur GitHub Actions (1er décembre 2026)

| Exécution | Résultat |
|---|---|
| Run 46764697211 | Échec de `:app:checkDebugDuplicateClasses` : classe `kotlin.collections.jdk8.CollectionsJDK8Kt` présente dans `kotlin-stdlib` 1.8.22 et `kotlin-stdlib-jdk8` 1.6.21 (dépendances transitives d'AndroidX). Corrigé en important `kotlin-bom:1.8.22` |
| Run 46765264394 | APK compilé. Android Lint : 2 erreurs `AppCompatResource` (`android:showAsAction` au lieu de `app:showAsAction` dans `menu_options.xml`), corrigées |
| Run 46765939551 | **Succès.** Wrapper Gradle validé ; Gradle 8.9, JDK 17 (Temurin 17.0.21), SDK Platform 35, Build Tools 34.0.0 ; `:app:assembleDebug` réussi ; Android Lint : 0 erreur, 11 avertissements |

APK debug issu du run 46765939551 : `FitCoach-debug.apk`, 3 310 447 octets, SHA-256 `b7f7301579870a1de6332fe5a8a41d9c35f0a44bc272f68a3844652b020b0bda`. Il est signé avec une clé de débogage générée par l'exécution GitHub Actions : un APK produit par une autre exécution aura une signature différente et nécessitera de désinstaller l'application avant de l'installer.

Avertissements Lint conservés volontairement : `OldTargetApi` (targetSdk 34 maintenu), `GradleDependency` (AppCompat 1.7.0 retenu), `Typos` (« correspondant » est correct en français), `PluralsCandidate` (2), `DataExtractionRules`, `DisableBaselineAlignment` (3), `Autofill` (2). Aucun n'affecte le fonctionnement du prototype.
