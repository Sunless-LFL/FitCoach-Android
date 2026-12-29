# FitCoach · Base de données SQLite

FitCoach enregistre ses données dans **`fitcoach.db`**, une base SQLite locale au téléphone. Elle est gérée par la classe `DatabaseHelper`, qui hérite de `SQLiteOpenHelper` et utilise `SQLiteDatabase`. Aucune bibliothèque supplémentaire, aucun serveur et aucune connexion Internet ne sont nécessaires.

## Schéma relationnel

![Schéma relationnel](schema_base_de_donnees.png)

```mermaid
erDiagram
  programmes ||--o{ sessions : contient
  sessions ||--o{ session_exercises : prescrit
  exercises ||--o{ session_exercises : "est utilisé dans"
  profiles ||--o{ training_progress : possede
  sessions ||--o{ training_progress : "est suivie par"
  training_progress ||--o{ completed_exercises : regroupe
  session_exercises ||--o{ completed_exercises : "est coché dans"
```

| Table | Rôle | Clés et contraintes | Lignes au premier lancement |
|---|---|---|---|
| `profiles` | Nom, objectif, niveau, date de dernière utilisation | PK `id` ; `name` unique | 0 |
| `programmes` | Programme pour un objectif et un niveau | PK `id` ; `name` unique | 9 |
| `sessions` | Séances d'un programme | PK `id` ; FK `programme_id` ; (`programme_id`, `position`) unique | 27 |
| `exercises` | Bibliothèque : nom, consigne, famille | PK `id` ; `name` unique | 62 |
| `session_exercises` | Prescription : séries, répétitions ou durée, repos | PK `id` ; FK `session_id`, `exercise_id` ; (`session_id`, `position`) unique | 216 |
| `training_progress` | Suivi d'une séance par un profil : validation, ressenti | PK `id` ; FK `profile_id`, `session_id` ; (`profile_id`, `session_id`) unique | 0 |
| `completed_exercises` | Exercices cochés | PK (`progress_id`, `session_exercise_id`), qui sont aussi deux FK | 0 |

Codes utilisés :

- `goal` : 0 perte de poids, 1 prise de masse, 2 endurance ;
- `level` et `difficulty` : 0 débutant, 1 intermédiaire, 2 avancé ;
- `type` : 0 échauffement, 1 renforcement, 2 cardio, 3 gainage, 4 mobilité, 5 course ;
- `per_side` et `validated` : 0 non, 1 oui (SQLite n'a pas de type booléen).

**Pourquoi `session_exercises` ?** Un exercice sert dans plusieurs séances et une séance contient plusieurs exercices : c'est une relation plusieurs-à-plusieurs. La table d'association évite de recopier le nom et la consigne 216 fois. Un même exercice peut apparaître deux fois dans une séance (footing au début et à la fin du fractionné) : l'unicité porte donc sur la position, pas sur l'exercice.

## Classes Java

| Classe | Rôle |
|---|---|
| `DatabaseHelper` | Création de la base, insertion du catalogue, toutes les requêtes |
| `CatalogueInitial` | Contenu du catalogue, utilisé seulement par `onCreate()` |
| `DemoData` | Objets Java (`Program`, `Session`, `Move`, `Profile`, `Record`) remplis avec les lignes lues. Ne stocke plus de données |
| Activités | Appellent `database()` (défini dans `BaseActivity`) ; elles ne contiennent pas de SQL |

## Cycle de vie de la base

- **`onConfigure()`** active les clés étrangères : SQLite ne les vérifie pas par défaut.
- **`onCreate()`** est appelée par Android seulement si `fitcoach.db` n'existe pas. Elle crée les 7 tables et insère le catalogue. Aux lancements suivants elle n'est pas appelée, donc rien n'est dupliqué. Android l'exécute dans une transaction : si une insertion échoue, tout est annulé.
- **`onUpgrade()`** est appelée si `DATABASE_VERSION` augmente. Elle supprime les tables, en commençant par celles qui portent les clés étrangères, puis rappelle `onCreate()`. **Limite :** les profils et les suivis sont alors effacés. Pour les conserver dans une future version, il faudrait modifier les tables avec `ALTER TABLE`.

## Opérations CRUD

| Opération | Méthode de `DatabaseHelper` | API Android | Appelée par |
|---|---|---|---|
| **Create** | `saveProfile()` (nouveau nom), `setExerciseDone(…, true)` | `insertOrThrow`, `insertWithOnConflict` | Profil, Exercices |
| **Read** | `count()`, `getProgrammes()`, `getProgramme()`, `getSession()`, `getLastProfile()`, `getProgress()` | `rawQuery` + `Cursor` | Tous les écrans |
| **Update** | `saveProfile()` (nom existant), `saveValidation()`, `clearValidation()` | `update` | Profil, Bilan |
| **Delete** | `setExerciseDone(…, false)`, `resetExercises()` | `delete` | Exercices |

La ligne de `training_progress` est créée à la première action de l'utilisateur sur la séance (`getOrCreateProgress()`), pas à sa simple consultation.

### Filtrage des programmes

```java
rawQuery("SELECT id, goal, level, name, description FROM programmes "
       + "WHERE goal = ? AND level = ? ORDER BY id", …);
```

Les `?` sont des **paramètres** : la valeur est transmise séparément du texte SQL. Un nom comme `L'Hôte` ne casse donc pas la requête, et l'injection SQL est impossible.

## Montrer la base pendant la soutenance

1. Lancer l'application depuis Android Studio, puis ouvrir **View → Tool Windows → App Inspection → Database Inspector**.
2. Choisir `fitcoach.db` et ouvrir une table. Avec **Live updates**, cocher un exercice ajoute une ligne dans `completed_exercises`.
3. Requête utile, le suivi de chaque profil :

```sql
SELECT p.name, s.name AS seance, t.validated, t.feeling, COUNT(c.session_exercise_id) AS exercices_faits
FROM training_progress t
JOIN profiles p ON p.id = t.profile_id
JOIN sessions s ON s.id = t.session_id
LEFT JOIN completed_exercises c ON c.progress_id = t.id
GROUP BY t.id;
```

4. Fermer complètement l'application puis la rouvrir : le profil est prérempli, les coches, la validation et le ressenti sont toujours là.

## Vérifications

- `python scripts/check_catalog.py` contrôle le catalogue avant compilation.
- `python docs/android_database_check.py`, avec un émulateur démarré et l'APK installé, contrôle les effectifs, les neuf filtrages, la persistance après arrêt complet et l'absence de doublons.
