/*
* Projet : FitCoach
* Fichier : DemoData.java
* Description : Objets Java remplis par DatabaseHelper et calcul des durées
* Responsable(s) :
* - Moussaid Sara
* - Benchagra Iyad
*/
package ma.emsi.fitcoach;

import android.content.Context;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DemoData {

    // Familles d'exercices (couleur, icône et conseil associés)
    static final int WARMUP = 0;
    static final int STRENGTH = 1;
    static final int CARDIO = 2;
    static final int CORE = 3;
    static final int MOBILITY = 4;
    static final int RUN = 5;

    private static final int[] TYPE_LABELS = {
            R.string.type_warmup, R.string.type_strength, R.string.type_cardio,
            R.string.type_core, R.string.type_mobility, R.string.type_run
    };
    private static final int[] TYPE_TIPS = {
            R.string.tip_warmup, R.string.tip_strength, R.string.tip_cardio,
            R.string.tip_core, R.string.tip_mobility, R.string.tip_run
    };

    private static final int[] LEVEL_LABELS = {
            R.string.beginner, R.string.intermediate, R.string.advanced
    };

    // Durée estimée d'une répétition (en secondes) pour calculer la durée des séances
    private static final int SECONDS_PER_REP = 3;

    // Programme : objectif (0 à 2), niveau (0 à 2), nom et liste de séances
    public static final class Program {
        final int id;
        final int goal;
        final int level;
        final String name;
        final String description;
        final List<Session> sessions = new ArrayList<>();

        Program(int id, int goal, int level, String name, String description) {
            this.id = id;
            this.goal = goal;
            this.level = level;
            this.description = description;
            this.name = name;
        }

        // Durée cumulée des séances de la semaine, en minutes
        int minutes() {
            int total = 0;
            for (Session s : sessions) {
                total += s.minutes();
            }
            return total;
        }

        int moveCount() {
            int total = 0;
            for (Session s : sessions) {
                total += s.exercises.length;
            }
            return total;
        }
    }

    // Séance : nom, description, niveau et tableau des exercices prescrits
    public static final class Session {
        final int id;
        final int position;   // numéro de la séance dans la semaine (1 à 3)
        final String name;
        final String description;
        final int difficulty; // 0 = débutant, 1 = intermédiaire, 2 = avancé
        final Move[] exercises;

        Session(int id, int position, String name, String description, int difficulty, Move... exercises) {
            this.id = id;
            this.position = position;
            this.name = name;
            this.description = description;
            this.difficulty = difficulty;
            this.exercises = exercises;
        }

        int difficultyLabel() {
            return LEVEL_LABELS[difficulty];
        }

        // Durée calculée à partir des séries, répétitions et temps de repos
        int minutes() {
            int seconds = 0;
            for (Move m : exercises) {
                seconds += m.totalSeconds();
            }
            return Math.round(seconds / 60f);
        }

        int totalSets() {
            int total = 0;
            for (Move m : exercises) {
                total += m.sets;
            }
            return total;
        }
    }

    // Exercice prescrit dans une séance : séries, répétitions ou durée, repos
    static final class Move {
        final int id;       // identifiant de la prescription (table session_exercises)
        final String name;
        final String cue;
        final int type;
        final int sets;
        final int reps;     // répétitions par série (0 si l'effort est chronométré)
        final int seconds;  // durée d'effort par série (0 si l'effort se compte en répétitions)
        final int rest;     // repos après chaque série, en secondes
        final boolean perSide;

        Move(int id, String name, String cue, int type, int sets, int reps, int seconds, int rest, boolean perSide) {
            this.id = id;
            this.name = name;
            this.cue = cue;
            this.type = type;
            this.sets = sets;
            this.reps = reps;
            this.seconds = seconds;
            this.rest = rest;
            this.perSide = perSide;
        }

        int workSeconds() {
            int work = seconds > 0 ? seconds : reps * SECONDS_PER_REP;
            return perSide ? work * 2 : work;
        }

        int totalSeconds() {
            return sets * (workSeconds() + rest);
        }

        int minutes() {
            return Math.max(1, Math.round(totalSeconds() / 60f));
        }

        int typeLabel() {
            return TYPE_LABELS[type];
        }

        int tip() {
            return TYPE_TIPS[type];
        }

        // Prescription affichée : « 3 × 12 rép. », « 4 × 40 s », « 30 min », « … / côté »
        String dose(Context c) {
            String text;
            if (seconds > 0) {
                text = sets > 1 ? c.getString(R.string.dose_sets_time, sets, time(c, seconds)) : time(c, seconds);
            } else {
                text = sets > 1 ? c.getString(R.string.dose_sets_reps, sets, reps) : c.getString(R.string.dose_reps, reps);
            }
            return perSide ? c.getString(R.string.dose_side, text) : text;
        }

        // Pastille de repos : « Repos 60 s », « Récup. 1 min 30 » (course) ou « Sans repos »
        String restLabel(Context c) {
            if (rest == 0) {
                return c.getString(R.string.rest_none);
            }
            return c.getString(type == RUN && sets > 1 ? R.string.recovery_chip : R.string.rest_chip, time(c, rest));
        }

        // Fiche complète de l'exercice (boîte « Voir les détails »)
        String prescription(Context c) {
            StringBuilder b = new StringBuilder();
            b.append(c.getString(R.string.detail_sets, sets)).append('\n');
            if (seconds > 0) {
                String work = perSide ? c.getString(R.string.dose_side, time(c, seconds)) : time(c, seconds);
                b.append(c.getString(R.string.detail_work, work));
            } else {
                String count = perSide ? c.getString(R.string.dose_side, String.valueOf(reps)) : String.valueOf(reps);
                b.append(c.getString(R.string.detail_reps, count));
            }
            if (rest > 0) {
                b.append('\n');
                if (sets > 1) {
                    b.append(c.getString(type == RUN ? R.string.detail_recovery : R.string.detail_rest_sets, time(c, rest)));
                } else {
                    b.append(c.getString(R.string.detail_rest_single, time(c, rest)));
                }
            }
            b.append('\n').append(c.getString(R.string.detail_total, minutes()));
            return b.toString();
        }
    }

    // Mise en forme d'une durée : 45 s, 2 min, 1 min 30, 1 h 20
    static String time(Context c, int seconds) {
        if (seconds < 60) {
            return c.getString(R.string.time_s, seconds);
        }
        if (seconds >= 3600) {
            return c.getString(R.string.time_h, seconds / 3600, (seconds % 3600) / 60);
        }
        if (seconds % 60 == 0) {
            return c.getString(R.string.time_min, seconds / 60);
        }
        return c.getString(R.string.time_min_s, seconds / 60, seconds % 60);
    }

    // Profil sportif enregistré : nom, objectif (0 à 2) et niveau (0 à 2)
    static final class Profile {
        final int id;
        final String name;
        final int goal;
        final int level;

        Profile(int id, String name, int goal, int level) {
            this.id = id;
            this.name = name;
            this.goal = goal;
            this.level = level;
        }
    }

    // Suivi d'une séance : identifiants des exercices réalisés, validation et ressenti
    public static final class Record {
        final Set<Integer> done = new HashSet<>();
        boolean validated = false;
        String feeling = "";
    }

    private DemoData() {}
}
