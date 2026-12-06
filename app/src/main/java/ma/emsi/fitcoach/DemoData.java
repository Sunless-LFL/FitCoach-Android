/*
* Projet : FitCoach
* Fichier : DemoData.java
* Description : Données fictives (tableaux et collections Java) et suivi en mémoire
* Responsable(s) :
* - Moussaid Sara
* - Benchagra Iyad
*/
package ma.emsi.fitcoach;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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

    // Durée estimée d'une répétition (en secondes) pour calculer la durée des séances
    private static final int SECONDS_PER_REP = 3;

    // Programme : objectif (0 à 2), niveau (0 à 2), nom et liste de séances
    public static final class Program {
        final int id;
        final int goal;
        final int level;
        final int name;
        final int description;
        final List<Session> sessions = new ArrayList<>();

        Program(int id, int goal, int level, int name, int description) {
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
        final int name;
        final int description;
        final int difficulty;
        final Move[] exercises;

        Session(int name, int description, int difficulty, Move... exercises) {
            this.name = name;
            this.description = description;
            this.difficulty = difficulty;
            this.exercises = exercises;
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

    // Exercice de la bibliothèque : nom, consigne technique et famille
    static final class Exercise {
        final int name;
        final int cue;
        final int type;

        Exercise(int name, int cue, int type) {
            this.name = name;
            this.cue = cue;
            this.type = type;
        }
    }

    // Exercice prescrit dans une séance : séries, répétitions ou durée, repos
    static final class Move {
        final int name;
        final int cue;
        final int type;
        final int sets;
        final int reps;     // répétitions par série (0 si l'effort est chronométré)
        final int seconds;  // durée d'effort par série (0 si l'effort se compte en répétitions)
        final int rest;     // repos après chaque série, en secondes
        final boolean perSide;

        Move(Exercise e, int sets, int reps, int seconds, int rest, boolean perSide) {
            this.name = e.name;
            this.cue = e.cue;
            this.type = e.type;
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

    // Suivi d'une séance : exercices réalisés, validation et ressenti
    public static final class Record {
        final Set<Integer> done = new HashSet<>();
        boolean validated = false;
        String feeling = "";
    }

    // ---------- Bibliothèque d'exercices ----------
    private static final Exercise MARCH = new Exercise(R.string.move_march, R.string.cue_march, WARMUP);
    private static final Exercise WALK = new Exercise(R.string.move_walk, R.string.cue_walk, WARMUP);
    private static final Exercise BRISK = new Exercise(R.string.move_brisk, R.string.cue_brisk, WARMUP);
    private static final Exercise SHOULDER = new Exercise(R.string.move_shoulder, R.string.cue_shoulder, WARMUP);
    private static final Exercise HEEL = new Exercise(R.string.move_heel, R.string.cue_heel, WARMUP);
    private static final Exercise KNEE = new Exercise(R.string.move_knee, R.string.cue_knee, CARDIO);
    private static final Exercise ANKLE = new Exercise(R.string.move_ankle, R.string.cue_ankle, MOBILITY);
    private static final Exercise HIP = new Exercise(R.string.move_hip, R.string.cue_hip, MOBILITY);
    private static final Exercise CAT = new Exercise(R.string.move_cat, R.string.cue_cat, MOBILITY);
    private static final Exercise ROTATE = new Exercise(R.string.move_rotate, R.string.cue_rotate, MOBILITY);
    private static final Exercise BREATH = new Exercise(R.string.move_breath, R.string.cue_breath, MOBILITY);
    private static final Exercise STRETCH = new Exercise(R.string.move_stretch, R.string.cue_stretch, MOBILITY);
    private static final Exercise QUAD = new Exercise(R.string.move_quad, R.string.cue_quad, MOBILITY);
    private static final Exercise HAMS = new Exercise(R.string.move_hams, R.string.cue_hams, MOBILITY);
    private static final Exercise HIPFLEX = new Exercise(R.string.move_hipflex, R.string.cue_hipflex, MOBILITY);
    private static final Exercise STEP = new Exercise(R.string.move_step, R.string.cue_step, CARDIO);
    private static final Exercise PUNCH = new Exercise(R.string.move_punch, R.string.cue_punch, CARDIO);
    private static final Exercise JACK = new Exercise(R.string.move_jack, R.string.cue_jack, CARDIO);
    private static final Exercise CLIMB = new Exercise(R.string.move_climb, R.string.cue_climb, CARDIO);
    private static final Exercise SKATE = new Exercise(R.string.move_skate, R.string.cue_skate, CARDIO);
    private static final Exercise BURPEE = new Exercise(R.string.move_burpee, R.string.cue_burpee, CARDIO);
    private static final Exercise JUMPSQUAT = new Exercise(R.string.move_jumpsquat, R.string.cue_jumpsquat, CARDIO);
    private static final Exercise JUMPLUNGE = new Exercise(R.string.move_jumplunge, R.string.cue_jumplunge, CARDIO);
    private static final Exercise COMMANDO = new Exercise(R.string.move_commando, R.string.cue_commando, CORE);
    private static final Exercise PLANK = new Exercise(R.string.move_plank, R.string.cue_plank, CORE);
    private static final Exercise SIDE = new Exercise(R.string.move_side, R.string.cue_side, CORE);
    private static final Exercise DEAD = new Exercise(R.string.move_dead, R.string.cue_dead, CORE);
    private static final Exercise BIRD = new Exercise(R.string.move_bird, R.string.cue_bird, CORE);
    private static final Exercise HOLLOW = new Exercise(R.string.move_hollow, R.string.cue_hollow, CORE);
    private static final Exercise SUPERMAN = new Exercise(R.string.move_superman, R.string.cue_superman, CORE);
    private static final Exercise CARRY = new Exercise(R.string.move_carry, R.string.cue_carry, CORE);
    private static final Exercise CHAIR = new Exercise(R.string.move_chair, R.string.cue_chair, STRENGTH);
    private static final Exercise SQUAT = new Exercise(R.string.move_squat, R.string.cue_squat, STRENGTH);
    private static final Exercise BRIDGE = new Exercise(R.string.move_bridge, R.string.cue_bridge, STRENGTH);
    private static final Exercise WALL = new Exercise(R.string.move_wall, R.string.cue_wall, STRENGTH);
    private static final Exercise PUSH = new Exercise(R.string.move_push, R.string.cue_push, STRENGTH);
    private static final Exercise PUSHUP = new Exercise(R.string.move_pushup, R.string.cue_pushup, STRENGTH);
    private static final Exercise DECLINE = new Exercise(R.string.move_decline, R.string.cue_decline, STRENGTH);
    private static final Exercise LUNGE = new Exercise(R.string.move_lunge, R.string.cue_lunge, STRENGTH);
    private static final Exercise DIPS = new Exercise(R.string.move_dips, R.string.cue_dips, STRENGTH);
    private static final Exercise WALLSIT = new Exercise(R.string.move_wallsit, R.string.cue_wallsit, STRENGTH);
    private static final Exercise CALF = new Exercise(R.string.move_calf, R.string.cue_calf, STRENGTH);
    private static final Exercise ROW = new Exercise(R.string.move_row, R.string.cue_row, STRENGTH);
    private static final Exercise BENTROW = new Exercise(R.string.move_bentrow, R.string.cue_bentrow, STRENGTH);
    private static final Exercise BAND = new Exercise(R.string.move_band, R.string.cue_band, STRENGTH);
    private static final Exercise PRESS = new Exercise(R.string.move_press, R.string.cue_press, STRENGTH);
    private static final Exercise FLY = new Exercise(R.string.move_fly, R.string.cue_fly, STRENGTH);
    private static final Exercise OVERHEAD = new Exercise(R.string.move_overhead, R.string.cue_overhead, STRENGTH);
    private static final Exercise RAISE = new Exercise(R.string.move_raise, R.string.cue_raise, STRENGTH);
    private static final Exercise CURL = new Exercise(R.string.move_curl, R.string.cue_curl, STRENGTH);
    private static final Exercise HAMMER = new Exercise(R.string.move_hammer, R.string.cue_hammer, STRENGTH);
    private static final Exercise TRICEPS = new Exercise(R.string.move_triceps, R.string.cue_triceps, STRENGTH);
    private static final Exercise GOBLET = new Exercise(R.string.move_goblet, R.string.cue_goblet, STRENGTH);
    private static final Exercise HINGE = new Exercise(R.string.move_hinge, R.string.cue_hinge, STRENGTH);
    private static final Exercise RDL = new Exercise(R.string.move_rdl, R.string.cue_rdl, STRENGTH);
    private static final Exercise SPLIT = new Exercise(R.string.move_split, R.string.cue_split, STRENGTH);
    private static final Exercise REVERSE = new Exercise(R.string.move_reverse, R.string.cue_reverse, STRENGTH);
    private static final Exercise JOG = new Exercise(R.string.move_jog, R.string.cue_jog, RUN);
    private static final Exercise TEMPO = new Exercise(R.string.move_tempo, R.string.cue_tempo, RUN);
    private static final Exercise STRIDE = new Exercise(R.string.move_stride, R.string.cue_stride, RUN);
    private static final Exercise INTERVAL = new Exercise(R.string.move_interval, R.string.cue_interval, RUN);
    private static final Exercise WALKRUN = new Exercise(R.string.move_walkrun, R.string.cue_walkrun, RUN);

    // Raccourcis : séries × répétitions (r), séries × durée (t), et leurs variantes « par côté »
    private static Move r(Exercise e, int sets, int reps, int rest) {
        return new Move(e, sets, reps, 0, rest, false);
    }

    private static Move rs(Exercise e, int sets, int reps, int rest) {
        return new Move(e, sets, reps, 0, rest, true);
    }

    private static Move t(Exercise e, int sets, int seconds, int rest) {
        return new Move(e, sets, 0, seconds, rest, false);
    }

    private static Move ts(Exercise e, int sets, int seconds, int rest) {
        return new Move(e, sets, 0, seconds, rest, true);
    }

    private static final List<Program> programs = new ArrayList<>();
    private static final Map<String, Record> records = new HashMap<>();

    static {
        // ---------- Perte de poids ----------
        add(0, 0, R.string.p0, R.string.p0_intro,
                new Session(R.string.p0s0, R.string.p0s0_intro, R.string.beginner,
                        t(MARCH, 1, 180, 30), r(SHOULDER, 1, 12, 15), t(KNEE, 3, 30, 30),
                        r(CHAIR, 3, 10, 45), t(STEP, 3, 45, 30), r(WALL, 3, 10, 45),
                        t(PUNCH, 3, 30, 30), ts(STRETCH, 1, 30, 15), t(BREATH, 1, 120, 0)),
                new Session(R.string.p0s1, R.string.p0s1_intro, R.string.beginner,
                        t(BRISK, 1, 180, 30), r(SHOULDER, 1, 12, 15), r(CHAIR, 3, 12, 60),
                        r(BRIDGE, 3, 12, 45), r(WALL, 3, 10, 60), rs(BIRD, 2, 8, 30),
                        t(PLANK, 3, 20, 30), ts(QUAD, 1, 30, 0)),
                new Session(R.string.p0s2, R.string.p0s2_intro, R.string.beginner,
                        t(WALK, 1, 300, 30), rs(ANKLE, 1, 10, 15), rs(HIP, 1, 8, 15),
                        r(CAT, 2, 8, 20), rs(ROTATE, 2, 6, 20), ts(HAMS, 1, 40, 15),
                        t(BREATH, 1, 180, 0)));
        add(0, 1, R.string.p1, R.string.p1_intro,
                new Session(R.string.p1s0, R.string.p1s0_intro, R.string.intermediate,
                        t(BRISK, 1, 180, 30), t(KNEE, 2, 30, 15), t(JACK, 4, 40, 20),
                        r(JUMPSQUAT, 4, 10, 40), t(CLIMB, 4, 30, 30), t(SKATE, 3, 40, 20),
                        r(BURPEE, 3, 8, 45), ts(QUAD, 1, 30, 15), t(BREATH, 1, 120, 0)),
                new Session(R.string.p1s1, R.string.p1s1_intro, R.string.intermediate,
                        t(HEEL, 2, 40, 15), r(SQUAT, 3, 15, 45), rs(LUNGE, 3, 10, 45),
                        r(PUSHUP, 3, 10, 60), t(CLIMB, 3, 30, 30), r(SUPERMAN, 3, 12, 30),
                        t(PLANK, 3, 40, 30), ts(STRETCH, 1, 30, 0)),
                new Session(R.string.p1s2, R.string.p1s2_intro, R.string.beginner,
                        t(WALK, 1, 360, 30), rs(ANKLE, 1, 10, 15), rs(HIP, 1, 10, 15),
                        r(CAT, 2, 8, 20), rs(ROTATE, 2, 8, 20), ts(HIPFLEX, 1, 40, 15),
                        ts(HAMS, 1, 40, 15), t(BREATH, 1, 120, 0)));
        add(0, 2, R.string.p2, R.string.p2_intro,
                new Session(R.string.p2s0, R.string.p2s0_intro, R.string.advanced,
                        t(JACK, 2, 45, 15), t(KNEE, 2, 30, 15), t(BURPEE, 8, 20, 10),
                        t(JUMPSQUAT, 8, 20, 10), t(CLIMB, 8, 20, 10), t(SKATE, 4, 40, 20),
                        t(COMMANDO, 3, 30, 30), t(WALK, 1, 180, 15), ts(QUAD, 1, 30, 0)),
                new Session(R.string.p2s1, R.string.p2s1_intro, R.string.advanced,
                        t(JACK, 2, 45, 15), r(JUMPSQUAT, 4, 12, 45), r(PUSHUP, 4, 15, 60),
                        rs(JUMPLUNGE, 4, 8, 60), r(SUPERMAN, 3, 15, 30), r(BURPEE, 4, 10, 60),
                        t(CLIMB, 4, 40, 30), ts(SIDE, 3, 30, 20), t(HOLLOW, 3, 25, 30),
                        ts(STRETCH, 1, 30, 0)),
                new Session(R.string.p2s2, R.string.p2s2_intro, R.string.beginner,
                        t(WALK, 1, 300, 30), rs(ANKLE, 1, 10, 15), rs(ROTATE, 2, 8, 20),
                        r(CAT, 2, 10, 20), ts(HIPFLEX, 1, 45, 15), ts(HAMS, 1, 45, 15),
                        t(BREATH, 1, 180, 0)));

        // ---------- Prise de masse ----------
        add(1, 0, R.string.p3, R.string.p3_intro,
                new Session(R.string.p3s0, R.string.p3s0_intro, R.string.beginner,
                        r(SHOULDER, 1, 12, 15), r(BAND, 2, 15, 30), r(PUSH, 3, 10, 60),
                        rs(ROW, 3, 10, 60), r(OVERHEAD, 3, 10, 60), r(CURL, 2, 12, 45),
                        r(TRICEPS, 2, 12, 45), t(BREATH, 1, 90, 0)),
                new Session(R.string.p3s1, R.string.p3s1_intro, R.string.beginner,
                        t(BRISK, 1, 180, 30), rs(ANKLE, 1, 10, 15), r(GOBLET, 3, 10, 75),
                        r(HINGE, 2, 10, 45), r(BRIDGE, 3, 12, 45), rs(LUNGE, 2, 8, 60),
                        r(CALF, 3, 15, 30), ts(QUAD, 1, 30, 0)),
                new Session(R.string.p3s2, R.string.p3s2_intro, R.string.beginner,
                        t(BRISK, 1, 180, 30), r(SHOULDER, 1, 12, 15), r(GOBLET, 3, 10, 75),
                        r(PUSH, 3, 10, 60), r(RDL, 3, 10, 75), rs(ROW, 3, 10, 60),
                        rs(DEAD, 2, 8, 30), t(PLANK, 2, 30, 30)));
        add(1, 1, R.string.p4, R.string.p4_intro,
                new Session(R.string.p4s0, R.string.p4s0_intro, R.string.intermediate,
                        r(SHOULDER, 1, 12, 15), r(BAND, 2, 15, 30), r(PRESS, 4, 10, 90),
                        r(PUSHUP, 3, 12, 60), r(OVERHEAD, 3, 10, 75), r(FLY, 3, 12, 60),
                        r(TRICEPS, 3, 12, 60), r(DIPS, 3, 10, 60)),
                new Session(R.string.p4s1, R.string.p4s1_intro, R.string.intermediate,
                        r(BAND, 2, 15, 30), r(HINGE, 1, 10, 30), r(BENTROW, 4, 10, 90),
                        rs(ROW, 3, 10, 60), r(REVERSE, 3, 12, 45), r(SUPERMAN, 3, 12, 45),
                        r(CURL, 3, 12, 60), r(HAMMER, 3, 10, 45)),
                new Session(R.string.p4s2, R.string.p4s2_intro, R.string.intermediate,
                        t(BRISK, 1, 240, 30), rs(ANKLE, 1, 10, 15), r(GOBLET, 4, 10, 90),
                        r(RDL, 4, 10, 90), rs(SPLIT, 3, 10, 60), r(BRIDGE, 3, 12, 60),
                        r(CALF, 4, 15, 30), t(WALLSIT, 3, 40, 45), ts(QUAD, 1, 30, 0)));
        add(1, 2, R.string.p5, R.string.p5_intro,
                new Session(R.string.p5s0, R.string.p5s0_intro, R.string.advanced,
                        r(SHOULDER, 1, 12, 15), r(BAND, 2, 15, 30), r(PRESS, 5, 5, 150),
                        r(BENTROW, 5, 5, 150), r(OVERHEAD, 4, 6, 120), r(DECLINE, 3, 12, 75),
                        r(REVERSE, 3, 15, 45), r(TRICEPS, 3, 12, 60), r(CURL, 3, 10, 60)),
                new Session(R.string.p5s1, R.string.p5s1_intro, R.string.advanced,
                        t(BRISK, 1, 240, 30), rs(HIP, 1, 10, 15), r(GOBLET, 5, 6, 150),
                        r(RDL, 4, 8, 120), rs(SPLIT, 4, 8, 90), r(BRIDGE, 4, 10, 75),
                        rs(CALF, 3, 12, 45), t(WALLSIT, 2, 60, 60), ts(HIPFLEX, 1, 40, 0)),
                new Session(R.string.p5s2, R.string.p5s2_intro, R.string.advanced,
                        r(SHOULDER, 1, 12, 15), r(RAISE, 4, 12, 45), r(HAMMER, 3, 12, 45),
                        r(TRICEPS, 3, 12, 45), r(REVERSE, 3, 15, 45), t(CARRY, 4, 40, 60),
                        ts(SIDE, 3, 40, 30), rs(DEAD, 3, 10, 30)));

        // ---------- Endurance ----------
        add(2, 0, R.string.p6, R.string.p6_intro,
                new Session(R.string.p6s0, R.string.p6s0_intro, R.string.beginner,
                        t(WALK, 1, 300, 30), rs(ANKLE, 1, 10, 15), t(HEEL, 2, 30, 15),
                        t(BRISK, 1, 900, 60), r(CALF, 2, 15, 30), ts(STRETCH, 1, 30, 15),
                        t(BREATH, 1, 120, 0)),
                new Session(R.string.p6s1, R.string.p6s1_intro, R.string.beginner,
                        t(BRISK, 1, 300, 30), rs(HIP, 1, 8, 15), t(KNEE, 2, 30, 30),
                        t(WALKRUN, 8, 60, 60), t(WALK, 1, 300, 30), ts(QUAD, 1, 30, 15),
                        ts(STRETCH, 1, 30, 0)),
                new Session(R.string.p6s2, R.string.p6s2_intro, R.string.beginner,
                        t(WALK, 1, 180, 30), rs(ANKLE, 1, 10, 15), r(BRIDGE, 2, 12, 45),
                        r(SQUAT, 2, 12, 45), r(CALF, 2, 15, 30), t(PLANK, 2, 20, 30),
                        r(CAT, 1, 8, 15), ts(HAMS, 1, 30, 0)));
        add(2, 1, R.string.p7, R.string.p7_intro,
                new Session(R.string.p7s0, R.string.p7s0_intro, R.string.intermediate,
                        t(BRISK, 1, 180, 30), rs(ANKLE, 1, 10, 15), t(HEEL, 2, 30, 15),
                        t(KNEE, 2, 30, 15), t(JOG, 1, 1800, 60), t(STRIDE, 4, 20, 40),
                        ts(STRETCH, 1, 40, 0)),
                new Session(R.string.p7s1, R.string.p7s1_intro, R.string.intermediate,
                        t(JOG, 1, 600, 30), t(KNEE, 2, 30, 15), t(HEEL, 2, 30, 15),
                        t(STRIDE, 3, 20, 40), t(INTERVAL, 8, 90, 90), t(JOG, 1, 480, 30),
                        ts(QUAD, 1, 30, 15), ts(STRETCH, 1, 30, 0)),
                new Session(R.string.p7s2, R.string.p7s2_intro, R.string.intermediate,
                        t(BRISK, 1, 180, 30), rs(HIP, 1, 10, 15), t(JOG, 1, 3000, 60),
                        t(WALK, 1, 300, 30), ts(HAMS, 1, 40, 15), ts(STRETCH, 1, 40, 15),
                        t(BREATH, 1, 120, 0)));
        add(2, 2, R.string.p8, R.string.p8_intro,
                new Session(R.string.p8s0, R.string.p8s0_intro, R.string.advanced,
                        rs(ANKLE, 1, 10, 15), t(KNEE, 2, 30, 15), t(JOG, 1, 2700, 60),
                        t(STRIDE, 6, 20, 40), t(WALK, 1, 180, 30), ts(STRETCH, 1, 40, 15),
                        ts(HAMS, 1, 40, 0)),
                new Session(R.string.p8s1, R.string.p8s1_intro, R.string.advanced,
                        t(JOG, 1, 900, 30), t(HEEL, 2, 30, 15), t(KNEE, 2, 30, 15),
                        t(STRIDE, 4, 20, 40), t(TEMPO, 3, 600, 120), t(JOG, 1, 600, 30),
                        ts(QUAD, 1, 40, 15), ts(STRETCH, 1, 40, 0)),
                new Session(R.string.p8s2, R.string.p8s2_intro, R.string.advanced,
                        t(BRISK, 1, 180, 30), rs(HIP, 1, 10, 15), t(JOG, 1, 4800, 60),
                        t(WALK, 1, 300, 30), ts(HIPFLEX, 1, 45, 15), ts(HAMS, 1, 45, 15),
                        t(BREATH, 1, 180, 0)));
    }

    private DemoData() {}

    private static void add(int goal, int level, int name, int description, Session... sessions) {
        Program program = new Program(programs.size(), goal, level, name, description);
        Collections.addAll(program.sessions, sessions);
        programs.add(program);
    }

    // Renvoie les programmes correspondant à l'objectif et au niveau choisis
    public static List<Program> filter(int goal, int level) {
        List<Program> result = new ArrayList<>();
        for (Program p : programs) {
            if (p.goal == goal && p.level == level) {
                result.add(p);
            }
        }
        return result;
    }

    // Programme par indice, ou null si l'indice est invalide
    public static Program program(int id) {
        return id >= 0 && id < programs.size() ? programs.get(id) : null;
    }

    // Séance par indices, ou null si l'un des indices est invalide
    public static Session session(int pid, int sid) {
        Program p = program(pid);
        return p != null && sid >= 0 && sid < p.sessions.size() ? p.sessions.get(sid) : null;
    }

    // Statistiques du catalogue affichées sur l'accueil
    public static int programCount() {
        return programs.size();
    }

    public static int sessionCount() {
        int total = 0;
        for (Program p : programs) {
            total += p.sessions.size();
        }
        return total;
    }

    // Nombre d'exercices différents de la bibliothèque utilisés dans les séances
    public static int exerciseCount() {
        Set<Integer> names = new HashSet<>();
        for (Program p : programs) {
            for (Session s : p.sessions) {
                for (Move m : s.exercises) {
                    names.add(m.name);
                }
            }
        }
        return names.size();
    }

    // Suivi d'une séance pour un nom donné (créé au premier accès)
    public static Record record(String name, int pid, int sid) {
        String key = name.trim() + "|" + pid + "|" + sid;
        Record r = records.get(key);
        if (r == null) {
            r = new Record();
            records.put(key, r);
        }
        return r;
    }
}
