/*
* Projet : FitCoach
* Fichier : DatabaseHelper.java
* Description : Base de données SQLite fitcoach.db : création des tables, catalogue et opérations CRUD
* Responsable(s) :
* - Moussaid Sara
* - Benchagra Iyad
*/
package ma.emsi.fitcoach;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fitcoach.db";
    private static final int DATABASE_VERSION = 1;

    // Noms des tables
    static final String PROFILES = "profiles";
    static final String PROGRAMMES = "programmes";
    static final String SESSIONS = "sessions";
    static final String EXERCISES = "exercises";
    static final String SESSION_EXERCISES = "session_exercises";
    static final String TRAINING_PROGRESS = "training_progress";
    static final String COMPLETED_EXERCISES = "completed_exercises";

    // Aucune fuite mémoire : l'instance ne conserve que le contexte de l'application
    @SuppressLint("StaticFieldLeak")
    private static DatabaseHelper instance;
    private final Context context;

    // Une seule instance, donc une seule connexion, pour toute l'application
    static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    // ---------- Création et mise à jour de la base ----------

    // SQLite n'applique les clés étrangères que si on le demande à chaque ouverture
    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Appelée une seule fois, quand le fichier fitcoach.db n'existe pas encore
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE profiles ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE, "
                + "goal INTEGER NOT NULL CHECK (goal BETWEEN 0 AND 2), "
                + "level INTEGER NOT NULL CHECK (level BETWEEN 0 AND 2), "
                + "last_used INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE programmes ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "goal INTEGER NOT NULL CHECK (goal BETWEEN 0 AND 2), "
                + "level INTEGER NOT NULL CHECK (level BETWEEN 0 AND 2), "
                + "name TEXT NOT NULL UNIQUE, "
                + "description TEXT NOT NULL)");

        db.execSQL("CREATE TABLE sessions ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "programme_id INTEGER NOT NULL REFERENCES programmes(id) ON DELETE CASCADE, "
                + "position INTEGER NOT NULL, "
                + "name TEXT NOT NULL, "
                + "description TEXT NOT NULL, "
                + "difficulty INTEGER NOT NULL CHECK (difficulty BETWEEN 0 AND 2), "
                + "UNIQUE (programme_id, position))");

        db.execSQL("CREATE TABLE exercises ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE, "
                + "cue TEXT NOT NULL, "
                + "type INTEGER NOT NULL CHECK (type BETWEEN 0 AND 5))");

        // Table d'association : un exercice prescrit dans une séance (répétitions OU durée)
        db.execSQL("CREATE TABLE session_exercises ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "session_id INTEGER NOT NULL REFERENCES sessions(id) ON DELETE CASCADE, "
                + "exercise_id INTEGER NOT NULL REFERENCES exercises(id), "
                + "position INTEGER NOT NULL, "
                + "sets INTEGER NOT NULL CHECK (sets > 0), "
                + "reps INTEGER NOT NULL, "
                + "seconds INTEGER NOT NULL, "
                + "rest INTEGER NOT NULL CHECK (rest >= 0), "
                + "per_side INTEGER NOT NULL CHECK (per_side IN (0, 1)), "
                + "UNIQUE (session_id, position), "
                + "CHECK ((reps > 0 AND seconds = 0) OR (reps = 0 AND seconds > 0)))");

        // Un seul suivi par profil et par séance
        db.execSQL("CREATE TABLE training_progress ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "profile_id INTEGER NOT NULL REFERENCES profiles(id) ON DELETE CASCADE, "
                + "session_id INTEGER NOT NULL REFERENCES sessions(id) ON DELETE CASCADE, "
                + "validated INTEGER NOT NULL DEFAULT 0 CHECK (validated IN (0, 1)), "
                + "feeling TEXT NOT NULL DEFAULT '', "
                + "UNIQUE (profile_id, session_id))");

        // Une ligne par exercice coché
        db.execSQL("CREATE TABLE completed_exercises ("
                + "progress_id INTEGER NOT NULL REFERENCES training_progress(id) ON DELETE CASCADE, "
                + "session_exercise_id INTEGER NOT NULL REFERENCES session_exercises(id) ON DELETE CASCADE, "
                + "PRIMARY KEY (progress_id, session_exercise_id))");

        insertCatalogue(db);
    }

    // Appelée quand DATABASE_VERSION augmente : recrée la base (les suivis enregistrés sont effacés)
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Les tables qui contiennent des clés étrangères sont supprimées en premier
        db.execSQL("DROP TABLE IF EXISTS completed_exercises");
        db.execSQL("DROP TABLE IF EXISTS training_progress");
        db.execSQL("DROP TABLE IF EXISTS session_exercises");
        db.execSQL("DROP TABLE IF EXISTS exercises");
        db.execSQL("DROP TABLE IF EXISTS sessions");
        db.execSQL("DROP TABLE IF EXISTS programmes");
        db.execSQL("DROP TABLE IF EXISTS profiles");
        onCreate(db);
    }

    // Insère le catalogue. Android exécute onCreate() dans une transaction : tout est inséré, ou rien
    private void insertCatalogue(SQLiteDatabase db) {
        Map<String, Long> exerciseIds = new HashMap<>(); // un exercice n'est inséré qu'une fois

        for (DemoData.Program p : new CatalogueInitial(context).programmes()) {
            ContentValues programme = new ContentValues();
            programme.put("goal", p.goal);
            programme.put("level", p.level);
            programme.put("name", p.name);
            programme.put("description", p.description);
            long programmeId = db.insertOrThrow(PROGRAMMES, null, programme);

            int sessionPosition = 1;
            for (DemoData.Session s : p.sessions) {
                ContentValues session = new ContentValues();
                session.put("programme_id", programmeId);
                session.put("position", sessionPosition++);
                session.put("name", s.name);
                session.put("description", s.description);
                session.put("difficulty", s.difficulty);
                long sessionId = db.insertOrThrow(SESSIONS, null, session);

                int movePosition = 1;
                for (DemoData.Move m : s.exercises) {
                    Long exerciseId = exerciseIds.get(m.name);
                    if (exerciseId == null) {
                        ContentValues exercise = new ContentValues();
                        exercise.put("name", m.name);
                        exercise.put("cue", m.cue);
                        exercise.put("type", m.type);
                        exerciseId = db.insertOrThrow(EXERCISES, null, exercise);
                        exerciseIds.put(m.name, exerciseId);
                    }

                    ContentValues prescription = new ContentValues();
                    prescription.put("session_id", sessionId);
                    prescription.put("exercise_id", exerciseId);
                    prescription.put("position", movePosition++);
                    prescription.put("sets", m.sets);
                    prescription.put("reps", m.reps);
                    prescription.put("seconds", m.seconds);
                    prescription.put("rest", m.rest);
                    prescription.put("per_side", m.perSide ? 1 : 0);
                    db.insertOrThrow(SESSION_EXERCISES, null, prescription);
                }
            }
        }
    }

    // ---------- Catalogue : lecture (READ) ----------

    // Nombre de lignes d'une table (le nom vient toujours des constantes ci-dessus)
    int count(String table) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + table, null)) {
            c.moveToFirst();
            return c.getInt(0);
        }
    }

    // Filtrage SQL des programmes selon l'objectif et le niveau
    List<DemoData.Program> getProgrammes(int goal, int level) {
        return readProgrammes(
                "SELECT id, goal, level, name, description FROM programmes "
                        + "WHERE goal = ? AND level = ? ORDER BY id",
                goal, level);
    }

    // Programme par identifiant, ou null s'il n'existe pas
    DemoData.Program getProgramme(int id) {
        List<DemoData.Program> result = readProgrammes(
                "SELECT id, goal, level, name, description FROM programmes WHERE id = ?", id);
        return result.isEmpty() ? null : result.get(0);
    }

    private List<DemoData.Program> readProgrammes(String sql, int... values) {
        List<DemoData.Program> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, args(values))) {
            while (c.moveToNext()) {
                DemoData.Program p = new DemoData.Program(
                        c.getInt(0), c.getInt(1), c.getInt(2), c.getString(3), c.getString(4));
                p.sessions.addAll(readSessions(
                        "SELECT id, position, name, description, difficulty FROM sessions "
                                + "WHERE programme_id = ? ORDER BY position", p.id));
                result.add(p);
            }
        }
        return result;
    }

    // Séance par identifiant, ou null si elle n'existe pas
    DemoData.Session getSession(int id) {
        List<DemoData.Session> result = readSessions(
                "SELECT id, position, name, description, difficulty FROM sessions WHERE id = ?", id);
        return result.isEmpty() ? null : result.get(0);
    }

    private List<DemoData.Session> readSessions(String sql, int... values) {
        List<DemoData.Session> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(sql, args(values))) {
            while (c.moveToNext()) {
                result.add(new DemoData.Session(c.getInt(0), c.getInt(1), c.getString(2),
                        c.getString(3), c.getInt(4), getExercises(c.getInt(0))));
            }
        }
        return result;
    }

    // Exercices prescrits d'une séance : jointure entre session_exercises et exercises
    private DemoData.Move[] getExercises(int sessionId) {
        List<DemoData.Move> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT se.id, e.name, e.cue, e.type, se.sets, se.reps, se.seconds, se.rest, se.per_side "
                        + "FROM session_exercises se JOIN exercises e ON e.id = se.exercise_id "
                        + "WHERE se.session_id = ? ORDER BY se.position", args(sessionId))) {
            while (c.moveToNext()) {
                result.add(new DemoData.Move(c.getInt(0), c.getString(1), c.getString(2), c.getInt(3),
                        c.getInt(4), c.getInt(5), c.getInt(6), c.getInt(7), c.getInt(8) == 1));
            }
        }
        return result.toArray(new DemoData.Move[0]);
    }

    // ---------- Profils : CREATE, READ, UPDATE ----------

    // Met à jour le profil portant ce nom, ou le crée ; renvoie son identifiant
    int saveProfile(String name, int goal, int level) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("goal", goal);
        values.put("level", level);
        values.put("last_used", System.currentTimeMillis());
        int updated = db.update(PROFILES, values, "name = ?", new String[]{name});
        if (updated == 0) {
            values.put("name", name);
            return (int) db.insertOrThrow(PROFILES, null, values);
        }
        try (Cursor c = db.rawQuery("SELECT id FROM profiles WHERE name = ?", new String[]{name})) {
            c.moveToFirst();
            return c.getInt(0);
        }
    }

    // Dernier profil utilisé, ou null au premier lancement
    DemoData.Profile getLastProfile() {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, goal, level FROM profiles ORDER BY last_used DESC LIMIT 1", null)) {
            return c.moveToFirst()
                    ? new DemoData.Profile(c.getInt(0), c.getString(1), c.getInt(2), c.getInt(3))
                    : null;
        }
    }

    // ---------- Suivi des séances : CREATE, READ, UPDATE, DELETE ----------

    // READ : suivi d'une séance pour un profil (vide si rien n'est encore enregistré)
    DemoData.Record getProgress(int profileId, int sessionId) {
        DemoData.Record record = new DemoData.Record();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT validated, feeling FROM training_progress "
                + "WHERE profile_id = ? AND session_id = ?", args(profileId, sessionId))) {
            if (c.moveToFirst()) {
                record.validated = c.getInt(0) == 1;
                record.feeling = c.getString(1);
            }
        }
        try (Cursor c = db.rawQuery("SELECT ce.session_exercise_id FROM completed_exercises ce "
                + "JOIN training_progress tp ON tp.id = ce.progress_id "
                + "WHERE tp.profile_id = ? AND tp.session_id = ?", args(profileId, sessionId))) {
            while (c.moveToNext()) {
                record.done.add(c.getInt(0));
            }
        }
        return record;
    }

    // CREATE : crée la ligne de suivi si elle n'existe pas, puis renvoie son identifiant
    private int getOrCreateProgress(int profileId, int sessionId) {
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor c = db.rawQuery("SELECT id FROM training_progress "
                + "WHERE profile_id = ? AND session_id = ?", args(profileId, sessionId))) {
            if (c.moveToFirst()) {
                return c.getInt(0);
            }
        }
        ContentValues values = new ContentValues();
        values.put("profile_id", profileId);
        values.put("session_id", sessionId);
        return (int) db.insertOrThrow(TRAINING_PROGRESS, null, values);
    }

    // CREATE / DELETE : coche ou décoche un exercice
    void setExerciseDone(int profileId, int sessionId, int sessionExerciseId, boolean done) {
        int progressId = getOrCreateProgress(profileId, sessionId);
        SQLiteDatabase db = getWritableDatabase();
        if (done) {
            ContentValues values = new ContentValues();
            values.put("progress_id", progressId);
            values.put("session_exercise_id", sessionExerciseId);
            // IGNORE : cocher deux fois le même exercice ne crée pas de doublon
            db.insertWithOnConflict(COMPLETED_EXERCISES, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        } else {
            db.delete(COMPLETED_EXERCISES, "progress_id = ? AND session_exercise_id = ?",
                    args(progressId, sessionExerciseId));
        }
    }

    // DELETE : décoche tous les exercices d'une séance
    void resetExercises(int profileId, int sessionId) {
        int progressId = getOrCreateProgress(profileId, sessionId);
        getWritableDatabase().delete(COMPLETED_EXERCISES, "progress_id = ?", args(progressId));
    }

    // UPDATE : enregistre la validation de la séance et le ressenti
    void saveValidation(int profileId, int sessionId, String feeling) {
        updateProgress(profileId, sessionId, true, feeling);
    }

    // UPDATE : annule la validation et efface le ressenti
    void clearValidation(int profileId, int sessionId) {
        updateProgress(profileId, sessionId, false, "");
    }

    private void updateProgress(int profileId, int sessionId, boolean validated, String feeling) {
        int progressId = getOrCreateProgress(profileId, sessionId);
        ContentValues values = new ContentValues();
        values.put("validated", validated ? 1 : 0);
        values.put("feeling", feeling);
        getWritableDatabase().update(TRAINING_PROGRESS, values, "id = ?", args(progressId));
    }

    // Convertit les paramètres des requêtes (?) en texte, comme l'exige l'API Android
    private static String[] args(int... values) {
        String[] result = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = String.valueOf(values[i]);
        }
        return result;
    }
}
