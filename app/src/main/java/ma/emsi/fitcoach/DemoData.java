/*
* Projet : FitCoach
* Fichier : DemoData.java
* Description : Données fictives (tableaux et collections Java) et suivi en mémoire
* Responsable(s) :
* - Moussaid Sara
* - Benchagra Iyad
*/
package ma.emsi.fitcoach;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DemoData {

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
    }

    // Séance : nom et tableau des exercices (identifiants de chaînes)
    public static final class Session {
        final int name;
        final int description;
        final int minutes;
        final int difficulty;
        final Move[] exercises;

        Session(int name, int description, int minutes, int difficulty, Move... exercises) {
            this.name = name;
            this.description = description;
            this.minutes = minutes;
            this.difficulty = difficulty;
            this.exercises = exercises;
        }
    }

    static final class Move {
        final int name;
        final int dose;
        final int cue;

        Move(int name, int dose, int cue) {
            this.name = name;
            this.dose = dose;
            this.cue = cue;
        }
    }

    // Suivi d'une séance : exercices réalisés, validation et ressenti
    public static final class Record {
        final Set<Integer> done = new HashSet<>();
        boolean validated = false;
        String feeling = "";
    }

    private static final List<Program> programs = new ArrayList<>();
    private static final Map<String, Record> records = new HashMap<>();

    static {
        add(0, 0, R.string.p0, R.string.p0_intro,
                new Session(R.string.p0s0, R.string.p0s0_intro, 22, R.string.beginner,
                        new Move(R.string.move_walk, R.string.dose_1, R.string.cue_walk),
                        new Move(R.string.move_ankle, R.string.dose_2, R.string.cue_ankle),
                        new Move(R.string.move_step, R.string.dose_3, R.string.cue_step),
                        new Move(R.string.move_knee, R.string.dose_4, R.string.cue_knee),
                        new Move(R.string.move_brisk, R.string.dose_5, R.string.cue_brisk),
                        new Move(R.string.move_stretch, R.string.dose_6, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)),
                new Session(R.string.p0s1, R.string.p0s1_intro, 23, R.string.beginner,
                        new Move(R.string.move_walk, R.string.dose_1, R.string.cue_walk),
                        new Move(R.string.move_shoulder, R.string.dose_7, R.string.cue_shoulder),
                        new Move(R.string.move_chair, R.string.dose_8, R.string.cue_chair),
                        new Move(R.string.move_wall, R.string.dose_9, R.string.cue_wall),
                        new Move(R.string.move_bridge, R.string.dose_8, R.string.cue_bridge),
                        new Move(R.string.move_bird, R.string.dose_10, R.string.cue_bird),
                        new Move(R.string.move_stretch, R.string.dose_6, R.string.cue_stretch)),
                new Session(R.string.p0s2, R.string.p0s2_intro, 16, R.string.beginner,
                        new Move(R.string.move_walk, R.string.dose_3, R.string.cue_walk),
                        new Move(R.string.move_ankle, R.string.dose_2, R.string.cue_ankle),
                        new Move(R.string.move_hip, R.string.dose_2, R.string.cue_hip),
                        new Move(R.string.move_cat, R.string.dose_11, R.string.cue_cat),
                        new Move(R.string.move_rotate, R.string.dose_10, R.string.cue_rotate),
                        new Move(R.string.move_stretch, R.string.dose_6, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)));
        add(0, 1, R.string.p1, R.string.p1_intro,
                new Session(R.string.p1s0, R.string.p1s0_intro, 29, R.string.intermediate,
                        new Move(R.string.move_walk, R.string.dose_1, R.string.cue_walk),
                        new Move(R.string.move_jog, R.string.dose_12, R.string.cue_jog),
                        new Move(R.string.move_knee, R.string.dose_4, R.string.cue_knee),
                        new Move(R.string.move_interval, R.string.dose_13, R.string.cue_interval),
                        new Move(R.string.move_step, R.string.dose_3, R.string.cue_step),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath),
                        new Move(R.string.move_stretch, R.string.dose_6, R.string.cue_stretch)),
                new Session(R.string.p1s1, R.string.p1s1_intro, 26, R.string.intermediate,
                        new Move(R.string.move_brisk, R.string.dose_1, R.string.cue_brisk),
                        new Move(R.string.move_hip, R.string.dose_2, R.string.cue_hip),
                        new Move(R.string.move_jack, R.string.dose_14, R.string.cue_jack),
                        new Move(R.string.move_lunge, R.string.dose_15, R.string.cue_lunge),
                        new Move(R.string.move_climb, R.string.dose_16, R.string.cue_climb),
                        new Move(R.string.move_plank, R.string.dose_17, R.string.cue_plank),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)),
                new Session(R.string.p1s2, R.string.p1s2_intro, 21, R.string.beginner,
                        new Move(R.string.move_walk, R.string.dose_18, R.string.cue_walk),
                        new Move(R.string.move_step, R.string.dose_3, R.string.cue_step),
                        new Move(R.string.move_ankle, R.string.dose_19, R.string.cue_ankle),
                        new Move(R.string.move_hip, R.string.dose_2, R.string.cue_hip),
                        new Move(R.string.move_rotate, R.string.dose_2, R.string.cue_rotate),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)));
        add(0, 2, R.string.p2, R.string.p2_intro,
                new Session(R.string.p2s0, R.string.p2s0_intro, 30, R.string.advanced,
                        new Move(R.string.move_brisk, R.string.dose_21, R.string.cue_brisk),
                        new Move(R.string.move_jog, R.string.dose_12, R.string.cue_jog),
                        new Move(R.string.move_knee, R.string.dose_17, R.string.cue_knee),
                        new Move(R.string.move_interval, R.string.dose_22, R.string.cue_interval),
                        new Move(R.string.move_skate, R.string.dose_17, R.string.cue_skate),
                        new Move(R.string.move_walk, R.string.dose_21, R.string.cue_walk),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch)),
                new Session(R.string.p2s1, R.string.p2s1_intro, 31, R.string.advanced,
                        new Move(R.string.move_jog, R.string.dose_21, R.string.cue_jog),
                        new Move(R.string.move_hip, R.string.dose_19, R.string.cue_hip),
                        new Move(R.string.move_skate, R.string.dose_23, R.string.cue_skate),
                        new Move(R.string.move_squat, R.string.dose_24, R.string.cue_squat),
                        new Move(R.string.move_push, R.string.dose_25, R.string.cue_push),
                        new Move(R.string.move_climb, R.string.dose_26, R.string.cue_climb),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)),
                new Session(R.string.p2s2, R.string.p2s2_intro, 20, R.string.beginner,
                        new Move(R.string.move_walk, R.string.dose_12, R.string.cue_walk),
                        new Move(R.string.move_shoulder, R.string.dose_7, R.string.cue_shoulder),
                        new Move(R.string.move_ankle, R.string.dose_19, R.string.cue_ankle),
                        new Move(R.string.move_cat, R.string.dose_7, R.string.cue_cat),
                        new Move(R.string.move_rotate, R.string.dose_2, R.string.cue_rotate),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)));
        add(1, 0, R.string.p3, R.string.p3_intro,
                new Session(R.string.p3s0, R.string.p3s0_intro, 24, R.string.beginner,
                        new Move(R.string.move_shoulder, R.string.dose_27, R.string.cue_shoulder),
                        new Move(R.string.move_band, R.string.dose_8, R.string.cue_band),
                        new Move(R.string.move_wall, R.string.dose_8, R.string.cue_wall),
                        new Move(R.string.move_row, R.string.dose_28, R.string.cue_row),
                        new Move(R.string.move_curl, R.string.dose_8, R.string.cue_curl),
                        new Move(R.string.move_bird, R.string.dose_10, R.string.cue_bird),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)),
                new Session(R.string.p3s1, R.string.p3s1_intro, 24, R.string.beginner,
                        new Move(R.string.move_walk, R.string.dose_1, R.string.cue_walk),
                        new Move(R.string.move_ankle, R.string.dose_2, R.string.cue_ankle),
                        new Move(R.string.move_chair, R.string.dose_8, R.string.cue_chair),
                        new Move(R.string.move_hinge, R.string.dose_8, R.string.cue_hinge),
                        new Move(R.string.move_bridge, R.string.dose_29, R.string.cue_bridge),
                        new Move(R.string.move_calf, R.string.dose_29, R.string.cue_calf),
                        new Move(R.string.move_stretch, R.string.dose_6, R.string.cue_stretch)),
                new Session(R.string.p3s2, R.string.p3s2_intro, 26, R.string.beginner,
                        new Move(R.string.move_brisk, R.string.dose_1, R.string.cue_brisk),
                        new Move(R.string.move_shoulder, R.string.dose_7, R.string.cue_shoulder),
                        new Move(R.string.move_squat, R.string.dose_8, R.string.cue_squat),
                        new Move(R.string.move_push, R.string.dose_9, R.string.cue_push),
                        new Move(R.string.move_row, R.string.dose_28, R.string.cue_row),
                        new Move(R.string.move_dead, R.string.dose_10, R.string.cue_dead),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)));
        add(1, 1, R.string.p4, R.string.p4_intro,
                new Session(R.string.p4s0, R.string.p4s0_intro, 32, R.string.intermediate,
                        new Move(R.string.move_shoulder, R.string.dose_27, R.string.cue_shoulder),
                        new Move(R.string.move_band, R.string.dose_29, R.string.cue_band),
                        new Move(R.string.move_push, R.string.dose_8, R.string.cue_push),
                        new Move(R.string.move_press, R.string.dose_25, R.string.cue_press),
                        new Move(R.string.move_triceps, R.string.dose_25, R.string.cue_triceps),
                        new Move(R.string.move_plank, R.string.dose_17, R.string.cue_plank),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)),
                new Session(R.string.p4s1, R.string.p4s1_intro, 33, R.string.intermediate,
                        new Move(R.string.move_shoulder, R.string.dose_27, R.string.cue_shoulder),
                        new Move(R.string.move_hinge, R.string.dose_7, R.string.cue_hinge),
                        new Move(R.string.move_band, R.string.dose_29, R.string.cue_band),
                        new Move(R.string.move_row, R.string.dose_30, R.string.cue_row),
                        new Move(R.string.move_reverse, R.string.dose_29, R.string.cue_reverse),
                        new Move(R.string.move_curl, R.string.dose_25, R.string.cue_curl),
                        new Move(R.string.move_stretch, R.string.dose_6, R.string.cue_stretch)),
                new Session(R.string.p4s2, R.string.p4s2_intro, 35, R.string.intermediate,
                        new Move(R.string.move_brisk, R.string.dose_21, R.string.cue_brisk),
                        new Move(R.string.move_ankle, R.string.dose_19, R.string.cue_ankle),
                        new Move(R.string.move_goblet, R.string.dose_25, R.string.cue_goblet),
                        new Move(R.string.move_rdl, R.string.dose_25, R.string.cue_rdl),
                        new Move(R.string.move_split, R.string.dose_28, R.string.cue_split),
                        new Move(R.string.move_calf, R.string.dose_31, R.string.cue_calf),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch)));
        add(1, 2, R.string.p5, R.string.p5_intro,
                new Session(R.string.p5s0, R.string.p5s0_intro, 38, R.string.advanced,
                        new Move(R.string.move_shoulder, R.string.dose_27, R.string.cue_shoulder),
                        new Move(R.string.move_band, R.string.dose_29, R.string.cue_band),
                        new Move(R.string.move_press, R.string.dose_32, R.string.cue_press),
                        new Move(R.string.move_row, R.string.dose_33, R.string.cue_row),
                        new Move(R.string.move_overhead, R.string.dose_34, R.string.cue_overhead),
                        new Move(R.string.move_push, R.string.dose_8, R.string.cue_push),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)),
                new Session(R.string.p5s1, R.string.p5s1_intro, 40, R.string.advanced,
                        new Move(R.string.move_brisk, R.string.dose_21, R.string.cue_brisk),
                        new Move(R.string.move_hip, R.string.dose_19, R.string.cue_hip),
                        new Move(R.string.move_goblet, R.string.dose_35, R.string.cue_goblet),
                        new Move(R.string.move_rdl, R.string.dose_35, R.string.cue_rdl),
                        new Move(R.string.move_split, R.string.dose_33, R.string.cue_split),
                        new Move(R.string.move_bridge, R.string.dose_36, R.string.cue_bridge),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch)),
                new Session(R.string.p5s2, R.string.p5s2_intro, 32, R.string.advanced,
                        new Move(R.string.move_shoulder, R.string.dose_27, R.string.cue_shoulder),
                        new Move(R.string.move_band, R.string.dose_29, R.string.cue_band),
                        new Move(R.string.move_raise, R.string.dose_31, R.string.cue_raise),
                        new Move(R.string.move_curl, R.string.dose_25, R.string.cue_curl),
                        new Move(R.string.move_triceps, R.string.dose_25, R.string.cue_triceps),
                        new Move(R.string.move_carry, R.string.dose_37, R.string.cue_carry),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)));
        add(2, 0, R.string.p6, R.string.p6_intro,
                new Session(R.string.p6s0, R.string.p6s0_intro, 24, R.string.beginner,
                        new Move(R.string.move_walk, R.string.dose_21, R.string.cue_walk),
                        new Move(R.string.move_ankle, R.string.dose_2, R.string.cue_ankle),
                        new Move(R.string.move_heel, R.string.dose_4, R.string.cue_heel),
                        new Move(R.string.move_brisk, R.string.dose_38, R.string.cue_brisk),
                        new Move(R.string.move_calf, R.string.dose_7, R.string.cue_calf),
                        new Move(R.string.move_stretch, R.string.dose_6, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)),
                new Session(R.string.p6s1, R.string.p6s1_intro, 25, R.string.beginner,
                        new Move(R.string.move_walk, R.string.dose_21, R.string.cue_walk),
                        new Move(R.string.move_hip, R.string.dose_2, R.string.cue_hip),
                        new Move(R.string.move_knee, R.string.dose_4, R.string.cue_knee),
                        new Move(R.string.move_interval, R.string.dose_39, R.string.cue_interval),
                        new Move(R.string.move_brisk, R.string.dose_1, R.string.cue_brisk),
                        new Move(R.string.move_stretch, R.string.dose_6, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)),
                new Session(R.string.p6s2, R.string.p6s2_intro, 18, R.string.beginner,
                        new Move(R.string.move_walk, R.string.dose_1, R.string.cue_walk),
                        new Move(R.string.move_ankle, R.string.dose_2, R.string.cue_ankle),
                        new Move(R.string.move_hip, R.string.dose_2, R.string.cue_hip),
                        new Move(R.string.move_calf, R.string.dose_27, R.string.cue_calf),
                        new Move(R.string.move_cat, R.string.dose_11, R.string.cue_cat),
                        new Move(R.string.move_rotate, R.string.dose_10, R.string.cue_rotate),
                        new Move(R.string.move_stretch, R.string.dose_6, R.string.cue_stretch)));
        add(2, 1, R.string.p7, R.string.p7_intro,
                new Session(R.string.p7s0, R.string.p7s0_intro, 33, R.string.intermediate,
                        new Move(R.string.move_walk, R.string.dose_21, R.string.cue_walk),
                        new Move(R.string.move_ankle, R.string.dose_19, R.string.cue_ankle),
                        new Move(R.string.move_heel, R.string.dose_4, R.string.cue_heel),
                        new Move(R.string.move_jog, R.string.dose_40, R.string.cue_jog),
                        new Move(R.string.move_brisk, R.string.dose_1, R.string.cue_brisk),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_4, R.string.cue_breath)),
                new Session(R.string.p7s1, R.string.p7s1_intro, 35, R.string.intermediate,
                        new Move(R.string.move_brisk, R.string.dose_21, R.string.cue_brisk),
                        new Move(R.string.move_jog, R.string.dose_18, R.string.cue_jog),
                        new Move(R.string.move_knee, R.string.dose_4, R.string.cue_knee),
                        new Move(R.string.move_interval, R.string.dose_41, R.string.cue_interval),
                        new Move(R.string.move_walk, R.string.dose_21, R.string.cue_walk),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_4, R.string.cue_breath)),
                new Session(R.string.p7s2, R.string.p7s2_intro, 46, R.string.intermediate,
                        new Move(R.string.move_brisk, R.string.dose_12, R.string.cue_brisk),
                        new Move(R.string.move_ankle, R.string.dose_19, R.string.cue_ankle),
                        new Move(R.string.move_hip, R.string.dose_2, R.string.cue_hip),
                        new Move(R.string.move_jog, R.string.dose_42, R.string.cue_jog),
                        new Move(R.string.move_walk, R.string.dose_21, R.string.cue_walk),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_4, R.string.cue_breath)));
        add(2, 2, R.string.p8, R.string.p8_intro,
                new Session(R.string.p8s0, R.string.p8s0_intro, 52, R.string.advanced,
                        new Move(R.string.move_brisk, R.string.dose_12, R.string.cue_brisk),
                        new Move(R.string.move_ankle, R.string.dose_19, R.string.cue_ankle),
                        new Move(R.string.move_knee, R.string.dose_4, R.string.cue_knee),
                        new Move(R.string.move_jog, R.string.dose_43, R.string.cue_jog),
                        new Move(R.string.move_stride, R.string.dose_44, R.string.cue_stride),
                        new Move(R.string.move_walk, R.string.dose_21, R.string.cue_walk),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch)),
                new Session(R.string.p8s1, R.string.p8s1_intro, 45, R.string.advanced,
                        new Move(R.string.move_brisk, R.string.dose_21, R.string.cue_brisk),
                        new Move(R.string.move_jog, R.string.dose_45, R.string.cue_jog),
                        new Move(R.string.move_heel, R.string.dose_4, R.string.cue_heel),
                        new Move(R.string.move_tempo, R.string.dose_40, R.string.cue_tempo),
                        new Move(R.string.move_step, R.string.dose_3, R.string.cue_step),
                        new Move(R.string.move_walk, R.string.dose_12, R.string.cue_walk),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch)),
                new Session(R.string.p8s2, R.string.p8s2_intro, 70, R.string.advanced,
                        new Move(R.string.move_walk, R.string.dose_12, R.string.cue_walk),
                        new Move(R.string.move_ankle, R.string.dose_19, R.string.cue_ankle),
                        new Move(R.string.move_hip, R.string.dose_19, R.string.cue_hip),
                        new Move(R.string.move_jog, R.string.dose_46, R.string.cue_jog),
                        new Move(R.string.move_brisk, R.string.dose_21, R.string.cue_brisk),
                        new Move(R.string.move_stretch, R.string.dose_20, R.string.cue_stretch),
                        new Move(R.string.move_breath, R.string.dose_3, R.string.cue_breath)));
    }

    private DemoData() {}

    private static void add(int goal, int level, int name, int description, Session... sessions) {
        Program program = new Program(programs.size(), goal, level, name, description);
        java.util.Collections.addAll(program.sessions, sessions);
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
