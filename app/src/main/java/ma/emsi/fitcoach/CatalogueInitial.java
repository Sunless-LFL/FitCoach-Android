/*
* Projet : FitCoach
* Fichier : CatalogueInitial.java
* Description : Catalogue inséré une seule fois dans SQLite, à la création de la base
* Responsable(s) :
* - Moussaid Sara
* - Benchagra Iyad
*/
package ma.emsi.fitcoach;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Utilisé uniquement par DatabaseHelper.onCreate() : les écrans lisent ensuite la base de données
final class CatalogueInitial {

    private static final int DEBUTANT = 0;
    private static final int INTERMEDIAIRE = 1;
    private static final int AVANCE = 2;

    // Exercice de la bibliothèque : nom, consigne technique (strings.xml) et famille
    private static final class Exercise {
        final int name;
        final int cue;
        final int type;

        Exercise(int name, int cue, int type) {
            this.name = name;
            this.cue = cue;
            this.type = type;
        }
    }

    // ---------- Bibliothèque d'exercices ----------
    private static final Exercise MARCH = new Exercise(R.string.move_march, R.string.cue_march, DemoData.WARMUP);
    private static final Exercise WALK = new Exercise(R.string.move_walk, R.string.cue_walk, DemoData.WARMUP);
    private static final Exercise BRISK = new Exercise(R.string.move_brisk, R.string.cue_brisk, DemoData.WARMUP);
    private static final Exercise SHOULDER = new Exercise(R.string.move_shoulder, R.string.cue_shoulder, DemoData.WARMUP);
    private static final Exercise HEEL = new Exercise(R.string.move_heel, R.string.cue_heel, DemoData.WARMUP);
    private static final Exercise KNEE = new Exercise(R.string.move_knee, R.string.cue_knee, DemoData.CARDIO);
    private static final Exercise ANKLE = new Exercise(R.string.move_ankle, R.string.cue_ankle, DemoData.MOBILITY);
    private static final Exercise HIP = new Exercise(R.string.move_hip, R.string.cue_hip, DemoData.MOBILITY);
    private static final Exercise CAT = new Exercise(R.string.move_cat, R.string.cue_cat, DemoData.MOBILITY);
    private static final Exercise ROTATE = new Exercise(R.string.move_rotate, R.string.cue_rotate, DemoData.MOBILITY);
    private static final Exercise BREATH = new Exercise(R.string.move_breath, R.string.cue_breath, DemoData.MOBILITY);
    private static final Exercise STRETCH = new Exercise(R.string.move_stretch, R.string.cue_stretch, DemoData.MOBILITY);
    private static final Exercise QUAD = new Exercise(R.string.move_quad, R.string.cue_quad, DemoData.MOBILITY);
    private static final Exercise HAMS = new Exercise(R.string.move_hams, R.string.cue_hams, DemoData.MOBILITY);
    private static final Exercise HIPFLEX = new Exercise(R.string.move_hipflex, R.string.cue_hipflex, DemoData.MOBILITY);
    private static final Exercise STEP = new Exercise(R.string.move_step, R.string.cue_step, DemoData.CARDIO);
    private static final Exercise PUNCH = new Exercise(R.string.move_punch, R.string.cue_punch, DemoData.CARDIO);
    private static final Exercise JACK = new Exercise(R.string.move_jack, R.string.cue_jack, DemoData.CARDIO);
    private static final Exercise CLIMB = new Exercise(R.string.move_climb, R.string.cue_climb, DemoData.CARDIO);
    private static final Exercise SKATE = new Exercise(R.string.move_skate, R.string.cue_skate, DemoData.CARDIO);
    private static final Exercise BURPEE = new Exercise(R.string.move_burpee, R.string.cue_burpee, DemoData.CARDIO);
    private static final Exercise JUMPSQUAT = new Exercise(R.string.move_jumpsquat, R.string.cue_jumpsquat, DemoData.CARDIO);
    private static final Exercise JUMPLUNGE = new Exercise(R.string.move_jumplunge, R.string.cue_jumplunge, DemoData.CARDIO);
    private static final Exercise COMMANDO = new Exercise(R.string.move_commando, R.string.cue_commando, DemoData.CORE);
    private static final Exercise PLANK = new Exercise(R.string.move_plank, R.string.cue_plank, DemoData.CORE);
    private static final Exercise SIDE = new Exercise(R.string.move_side, R.string.cue_side, DemoData.CORE);
    private static final Exercise DEAD = new Exercise(R.string.move_dead, R.string.cue_dead, DemoData.CORE);
    private static final Exercise BIRD = new Exercise(R.string.move_bird, R.string.cue_bird, DemoData.CORE);
    private static final Exercise HOLLOW = new Exercise(R.string.move_hollow, R.string.cue_hollow, DemoData.CORE);
    private static final Exercise SUPERMAN = new Exercise(R.string.move_superman, R.string.cue_superman, DemoData.CORE);
    private static final Exercise CARRY = new Exercise(R.string.move_carry, R.string.cue_carry, DemoData.CORE);
    private static final Exercise CHAIR = new Exercise(R.string.move_chair, R.string.cue_chair, DemoData.STRENGTH);
    private static final Exercise SQUAT = new Exercise(R.string.move_squat, R.string.cue_squat, DemoData.STRENGTH);
    private static final Exercise BRIDGE = new Exercise(R.string.move_bridge, R.string.cue_bridge, DemoData.STRENGTH);
    private static final Exercise WALL = new Exercise(R.string.move_wall, R.string.cue_wall, DemoData.STRENGTH);
    private static final Exercise PUSH = new Exercise(R.string.move_push, R.string.cue_push, DemoData.STRENGTH);
    private static final Exercise PUSHUP = new Exercise(R.string.move_pushup, R.string.cue_pushup, DemoData.STRENGTH);
    private static final Exercise DECLINE = new Exercise(R.string.move_decline, R.string.cue_decline, DemoData.STRENGTH);
    private static final Exercise LUNGE = new Exercise(R.string.move_lunge, R.string.cue_lunge, DemoData.STRENGTH);
    private static final Exercise DIPS = new Exercise(R.string.move_dips, R.string.cue_dips, DemoData.STRENGTH);
    private static final Exercise WALLSIT = new Exercise(R.string.move_wallsit, R.string.cue_wallsit, DemoData.STRENGTH);
    private static final Exercise CALF = new Exercise(R.string.move_calf, R.string.cue_calf, DemoData.STRENGTH);
    private static final Exercise ROW = new Exercise(R.string.move_row, R.string.cue_row, DemoData.STRENGTH);
    private static final Exercise BENTROW = new Exercise(R.string.move_bentrow, R.string.cue_bentrow, DemoData.STRENGTH);
    private static final Exercise BAND = new Exercise(R.string.move_band, R.string.cue_band, DemoData.STRENGTH);
    private static final Exercise PRESS = new Exercise(R.string.move_press, R.string.cue_press, DemoData.STRENGTH);
    private static final Exercise FLY = new Exercise(R.string.move_fly, R.string.cue_fly, DemoData.STRENGTH);
    private static final Exercise OVERHEAD = new Exercise(R.string.move_overhead, R.string.cue_overhead, DemoData.STRENGTH);
    private static final Exercise RAISE = new Exercise(R.string.move_raise, R.string.cue_raise, DemoData.STRENGTH);
    private static final Exercise CURL = new Exercise(R.string.move_curl, R.string.cue_curl, DemoData.STRENGTH);
    private static final Exercise HAMMER = new Exercise(R.string.move_hammer, R.string.cue_hammer, DemoData.STRENGTH);
    private static final Exercise TRICEPS = new Exercise(R.string.move_triceps, R.string.cue_triceps, DemoData.STRENGTH);
    private static final Exercise GOBLET = new Exercise(R.string.move_goblet, R.string.cue_goblet, DemoData.STRENGTH);
    private static final Exercise HINGE = new Exercise(R.string.move_hinge, R.string.cue_hinge, DemoData.STRENGTH);
    private static final Exercise RDL = new Exercise(R.string.move_rdl, R.string.cue_rdl, DemoData.STRENGTH);
    private static final Exercise SPLIT = new Exercise(R.string.move_split, R.string.cue_split, DemoData.STRENGTH);
    private static final Exercise REVERSE = new Exercise(R.string.move_reverse, R.string.cue_reverse, DemoData.STRENGTH);
    private static final Exercise JOG = new Exercise(R.string.move_jog, R.string.cue_jog, DemoData.RUN);
    private static final Exercise TEMPO = new Exercise(R.string.move_tempo, R.string.cue_tempo, DemoData.RUN);
    private static final Exercise STRIDE = new Exercise(R.string.move_stride, R.string.cue_stride, DemoData.RUN);
    private static final Exercise INTERVAL = new Exercise(R.string.move_interval, R.string.cue_interval, DemoData.RUN);
    private static final Exercise WALKRUN = new Exercise(R.string.move_walkrun, R.string.cue_walkrun, DemoData.RUN);

    private final Context context;
    private final List<DemoData.Program> programs = new ArrayList<>();

    CatalogueInitial(Context context) {
        this.context = context;
    }

    // Construit les 9 programmes à insérer dans la base
    List<DemoData.Program> programmes() {
        programs.clear();

        // ---------- Perte de poids ----------
        add(0, 0, R.string.p0, R.string.p0_intro,
                seance(R.string.p0s0, R.string.p0s0_intro, DEBUTANT,
                        t(MARCH, 1, 180, 30), r(SHOULDER, 1, 12, 15), t(KNEE, 3, 30, 30),
                        r(CHAIR, 3, 10, 45), t(STEP, 3, 45, 30), r(WALL, 3, 10, 45),
                        t(PUNCH, 3, 30, 30), ts(STRETCH, 1, 30, 15), t(BREATH, 1, 120, 0)),
                seance(R.string.p0s1, R.string.p0s1_intro, DEBUTANT,
                        t(BRISK, 1, 180, 30), r(SHOULDER, 1, 12, 15), r(CHAIR, 3, 12, 60),
                        r(BRIDGE, 3, 12, 45), r(WALL, 3, 10, 60), rs(BIRD, 2, 8, 30),
                        t(PLANK, 3, 20, 30), ts(QUAD, 1, 30, 0)),
                seance(R.string.p0s2, R.string.p0s2_intro, DEBUTANT,
                        t(WALK, 1, 300, 30), rs(ANKLE, 1, 10, 15), rs(HIP, 1, 8, 15),
                        r(CAT, 2, 8, 20), rs(ROTATE, 2, 6, 20), ts(HAMS, 1, 40, 15),
                        t(BREATH, 1, 180, 0)));
        add(0, 1, R.string.p1, R.string.p1_intro,
                seance(R.string.p1s0, R.string.p1s0_intro, INTERMEDIAIRE,
                        t(BRISK, 1, 180, 30), t(KNEE, 2, 30, 15), t(JACK, 4, 40, 20),
                        r(JUMPSQUAT, 4, 10, 40), t(CLIMB, 4, 30, 30), t(SKATE, 3, 40, 20),
                        r(BURPEE, 3, 8, 45), ts(QUAD, 1, 30, 15), t(BREATH, 1, 120, 0)),
                seance(R.string.p1s1, R.string.p1s1_intro, INTERMEDIAIRE,
                        t(HEEL, 2, 40, 15), r(SQUAT, 3, 15, 45), rs(LUNGE, 3, 10, 45),
                        r(PUSHUP, 3, 10, 60), t(CLIMB, 3, 30, 30), r(SUPERMAN, 3, 12, 30),
                        t(PLANK, 3, 40, 30), ts(STRETCH, 1, 30, 0)),
                seance(R.string.p1s2, R.string.p1s2_intro, DEBUTANT,
                        t(WALK, 1, 360, 30), rs(ANKLE, 1, 10, 15), rs(HIP, 1, 10, 15),
                        r(CAT, 2, 8, 20), rs(ROTATE, 2, 8, 20), ts(HIPFLEX, 1, 40, 15),
                        ts(HAMS, 1, 40, 15), t(BREATH, 1, 120, 0)));
        add(0, 2, R.string.p2, R.string.p2_intro,
                seance(R.string.p2s0, R.string.p2s0_intro, AVANCE,
                        t(JACK, 2, 45, 15), t(KNEE, 2, 30, 15), t(BURPEE, 8, 20, 10),
                        t(JUMPSQUAT, 8, 20, 10), t(CLIMB, 8, 20, 10), t(SKATE, 4, 40, 20),
                        t(COMMANDO, 3, 30, 30), t(WALK, 1, 180, 15), ts(QUAD, 1, 30, 0)),
                seance(R.string.p2s1, R.string.p2s1_intro, AVANCE,
                        t(JACK, 2, 45, 15), r(JUMPSQUAT, 4, 12, 45), r(PUSHUP, 4, 15, 60),
                        rs(JUMPLUNGE, 4, 8, 60), r(SUPERMAN, 3, 15, 30), r(BURPEE, 4, 10, 60),
                        t(CLIMB, 4, 40, 30), ts(SIDE, 3, 30, 20), t(HOLLOW, 3, 25, 30),
                        ts(STRETCH, 1, 30, 0)),
                seance(R.string.p2s2, R.string.p2s2_intro, DEBUTANT,
                        t(WALK, 1, 300, 30), rs(ANKLE, 1, 10, 15), rs(ROTATE, 2, 8, 20),
                        r(CAT, 2, 10, 20), ts(HIPFLEX, 1, 45, 15), ts(HAMS, 1, 45, 15),
                        t(BREATH, 1, 180, 0)));

        // ---------- Prise de masse ----------
        add(1, 0, R.string.p3, R.string.p3_intro,
                seance(R.string.p3s0, R.string.p3s0_intro, DEBUTANT,
                        r(SHOULDER, 1, 12, 15), r(BAND, 2, 15, 30), r(PUSH, 3, 10, 60),
                        rs(ROW, 3, 10, 60), r(OVERHEAD, 3, 10, 60), r(CURL, 2, 12, 45),
                        r(TRICEPS, 2, 12, 45), t(BREATH, 1, 90, 0)),
                seance(R.string.p3s1, R.string.p3s1_intro, DEBUTANT,
                        t(BRISK, 1, 180, 30), rs(ANKLE, 1, 10, 15), r(GOBLET, 3, 10, 75),
                        r(HINGE, 2, 10, 45), r(BRIDGE, 3, 12, 45), rs(LUNGE, 2, 8, 60),
                        r(CALF, 3, 15, 30), ts(QUAD, 1, 30, 0)),
                seance(R.string.p3s2, R.string.p3s2_intro, DEBUTANT,
                        t(BRISK, 1, 180, 30), r(SHOULDER, 1, 12, 15), r(GOBLET, 3, 10, 75),
                        r(PUSH, 3, 10, 60), r(RDL, 3, 10, 75), rs(ROW, 3, 10, 60),
                        rs(DEAD, 2, 8, 30), t(PLANK, 2, 30, 30)));
        add(1, 1, R.string.p4, R.string.p4_intro,
                seance(R.string.p4s0, R.string.p4s0_intro, INTERMEDIAIRE,
                        r(SHOULDER, 1, 12, 15), r(BAND, 2, 15, 30), r(PRESS, 4, 10, 90),
                        r(PUSHUP, 3, 12, 60), r(OVERHEAD, 3, 10, 75), r(FLY, 3, 12, 60),
                        r(TRICEPS, 3, 12, 60), r(DIPS, 3, 10, 60)),
                seance(R.string.p4s1, R.string.p4s1_intro, INTERMEDIAIRE,
                        r(BAND, 2, 15, 30), r(HINGE, 1, 10, 30), r(BENTROW, 4, 10, 90),
                        rs(ROW, 3, 10, 60), r(REVERSE, 3, 12, 45), r(SUPERMAN, 3, 12, 45),
                        r(CURL, 3, 12, 60), r(HAMMER, 3, 10, 45)),
                seance(R.string.p4s2, R.string.p4s2_intro, INTERMEDIAIRE,
                        t(BRISK, 1, 240, 30), rs(ANKLE, 1, 10, 15), r(GOBLET, 4, 10, 90),
                        r(RDL, 4, 10, 90), rs(SPLIT, 3, 10, 60), r(BRIDGE, 3, 12, 60),
                        r(CALF, 4, 15, 30), t(WALLSIT, 3, 40, 45), ts(QUAD, 1, 30, 0)));
        add(1, 2, R.string.p5, R.string.p5_intro,
                seance(R.string.p5s0, R.string.p5s0_intro, AVANCE,
                        r(SHOULDER, 1, 12, 15), r(BAND, 2, 15, 30), r(PRESS, 5, 5, 150),
                        r(BENTROW, 5, 5, 150), r(OVERHEAD, 4, 6, 120), r(DECLINE, 3, 12, 75),
                        r(REVERSE, 3, 15, 45), r(TRICEPS, 3, 12, 60), r(CURL, 3, 10, 60)),
                seance(R.string.p5s1, R.string.p5s1_intro, AVANCE,
                        t(BRISK, 1, 240, 30), rs(HIP, 1, 10, 15), r(GOBLET, 5, 6, 150),
                        r(RDL, 4, 8, 120), rs(SPLIT, 4, 8, 90), r(BRIDGE, 4, 10, 75),
                        rs(CALF, 3, 12, 45), t(WALLSIT, 2, 60, 60), ts(HIPFLEX, 1, 40, 0)),
                seance(R.string.p5s2, R.string.p5s2_intro, AVANCE,
                        r(SHOULDER, 1, 12, 15), r(RAISE, 4, 12, 45), r(HAMMER, 3, 12, 45),
                        r(TRICEPS, 3, 12, 45), r(REVERSE, 3, 15, 45), t(CARRY, 4, 40, 60),
                        ts(SIDE, 3, 40, 30), rs(DEAD, 3, 10, 30)));

        // ---------- Endurance ----------
        add(2, 0, R.string.p6, R.string.p6_intro,
                seance(R.string.p6s0, R.string.p6s0_intro, DEBUTANT,
                        t(WALK, 1, 300, 30), rs(ANKLE, 1, 10, 15), t(HEEL, 2, 30, 15),
                        t(BRISK, 1, 900, 60), r(CALF, 2, 15, 30), ts(STRETCH, 1, 30, 15),
                        t(BREATH, 1, 120, 0)),
                seance(R.string.p6s1, R.string.p6s1_intro, DEBUTANT,
                        t(BRISK, 1, 300, 30), rs(HIP, 1, 8, 15), t(KNEE, 2, 30, 30),
                        t(WALKRUN, 8, 60, 60), t(WALK, 1, 300, 30), ts(QUAD, 1, 30, 15),
                        ts(STRETCH, 1, 30, 0)),
                seance(R.string.p6s2, R.string.p6s2_intro, DEBUTANT,
                        t(WALK, 1, 180, 30), rs(ANKLE, 1, 10, 15), r(BRIDGE, 2, 12, 45),
                        r(SQUAT, 2, 12, 45), r(CALF, 2, 15, 30), t(PLANK, 2, 20, 30),
                        r(CAT, 1, 8, 15), ts(HAMS, 1, 30, 0)));
        add(2, 1, R.string.p7, R.string.p7_intro,
                seance(R.string.p7s0, R.string.p7s0_intro, INTERMEDIAIRE,
                        t(BRISK, 1, 180, 30), rs(ANKLE, 1, 10, 15), t(HEEL, 2, 30, 15),
                        t(KNEE, 2, 30, 15), t(JOG, 1, 1800, 60), t(STRIDE, 4, 20, 40),
                        ts(STRETCH, 1, 40, 0)),
                seance(R.string.p7s1, R.string.p7s1_intro, INTERMEDIAIRE,
                        t(JOG, 1, 600, 30), t(KNEE, 2, 30, 15), t(HEEL, 2, 30, 15),
                        t(STRIDE, 3, 20, 40), t(INTERVAL, 8, 90, 90), t(JOG, 1, 480, 30),
                        ts(QUAD, 1, 30, 15), ts(STRETCH, 1, 30, 0)),
                seance(R.string.p7s2, R.string.p7s2_intro, INTERMEDIAIRE,
                        t(BRISK, 1, 180, 30), rs(HIP, 1, 10, 15), t(JOG, 1, 3000, 60),
                        t(WALK, 1, 300, 30), ts(HAMS, 1, 40, 15), ts(STRETCH, 1, 40, 15),
                        t(BREATH, 1, 120, 0)));
        add(2, 2, R.string.p8, R.string.p8_intro,
                seance(R.string.p8s0, R.string.p8s0_intro, AVANCE,
                        rs(ANKLE, 1, 10, 15), t(KNEE, 2, 30, 15), t(JOG, 1, 2700, 60),
                        t(STRIDE, 6, 20, 40), t(WALK, 1, 180, 30), ts(STRETCH, 1, 40, 15),
                        ts(HAMS, 1, 40, 0)),
                seance(R.string.p8s1, R.string.p8s1_intro, AVANCE,
                        t(JOG, 1, 900, 30), t(HEEL, 2, 30, 15), t(KNEE, 2, 30, 15),
                        t(STRIDE, 4, 20, 40), t(TEMPO, 3, 600, 120), t(JOG, 1, 600, 30),
                        ts(QUAD, 1, 40, 15), ts(STRETCH, 1, 40, 0)),
                seance(R.string.p8s2, R.string.p8s2_intro, AVANCE,
                        t(BRISK, 1, 180, 30), rs(HIP, 1, 10, 15), t(JOG, 1, 4800, 60),
                        t(WALK, 1, 300, 30), ts(HIPFLEX, 1, 45, 15), ts(HAMS, 1, 45, 15),
                        t(BREATH, 1, 180, 0)));
        return programs;
    }

    private void add(int goal, int level, int name, int description, DemoData.Session... sessions) {
        DemoData.Program program = new DemoData.Program(0, goal, level,
                context.getString(name), context.getString(description));
        Collections.addAll(program.sessions, sessions);
        programs.add(program);
    }

    private DemoData.Session seance(int name, int description, int difficulty, DemoData.Move... exercises) {
        return new DemoData.Session(0, 0, context.getString(name), context.getString(description),
                difficulty, exercises);
    }

    private DemoData.Move move(Exercise e, int sets, int reps, int seconds, int rest, boolean perSide) {
        return new DemoData.Move(0, context.getString(e.name), context.getString(e.cue), e.type,
                sets, reps, seconds, rest, perSide);
    }

    // Raccourcis : séries × répétitions (r), séries × durée (t), et leurs variantes « par côté »
    private DemoData.Move r(Exercise e, int sets, int reps, int rest) {
        return move(e, sets, reps, 0, rest, false);
    }

    private DemoData.Move rs(Exercise e, int sets, int reps, int rest) {
        return move(e, sets, reps, 0, rest, true);
    }

    private DemoData.Move t(Exercise e, int sets, int seconds, int rest) {
        return move(e, sets, 0, seconds, rest, false);
    }

    private DemoData.Move ts(Exercise e, int sets, int seconds, int rest) {
        return move(e, sets, 0, seconds, rest, true);
    }
}
