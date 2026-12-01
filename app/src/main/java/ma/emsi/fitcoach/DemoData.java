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
        final List<Session> sessions = new ArrayList<>();

        Program(int id, int goal, int level, int name) {
            this.id = id;
            this.goal = goal;
            this.level = level;
            this.name = name;
        }
    }

    // Séance : nom et tableau des exercices (identifiants de chaînes)
    public static final class Session {
        final int name;
        final int[] exercises;

        Session(int name, int[] exercises) {
            this.name = name;
            this.exercises = exercises;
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

    // Neuf programmes : 3 objectifs x 3 niveaux, chacun avec 3 séances de 3 exercices
    static {
        // Objectif 0 : Perte de poids
        add(0, 0, R.string.p0,   // niveau débutant
                new int[]{R.string.p0s0, R.string.p0s1, R.string.p0s2},
                new int[][]{
                        {R.string.p0s0e0, R.string.p0s0e1, R.string.p0s0e2},
                        {R.string.p0s1e0, R.string.p0s1e1, R.string.p0s1e2},
                        {R.string.p0s2e0, R.string.p0s2e1, R.string.p0s2e2}});

        add(0, 1, R.string.p1,   // niveau intermédiaire
                new int[]{R.string.p1s0, R.string.p1s1, R.string.p1s2},
                new int[][]{
                        {R.string.p1s0e0, R.string.p1s0e1, R.string.p1s0e2},
                        {R.string.p1s1e0, R.string.p1s1e1, R.string.p1s1e2},
                        {R.string.p1s2e0, R.string.p1s2e1, R.string.p1s2e2}});

        add(0, 2, R.string.p2,   // niveau avancé
                new int[]{R.string.p2s0, R.string.p2s1, R.string.p2s2},
                new int[][]{
                        {R.string.p2s0e0, R.string.p2s0e1, R.string.p2s0e2},
                        {R.string.p2s1e0, R.string.p2s1e1, R.string.p2s1e2},
                        {R.string.p2s2e0, R.string.p2s2e1, R.string.p2s2e2}});

        // Objectif 1 : Prise de masse
        add(1, 0, R.string.p3,   // niveau débutant
                new int[]{R.string.p3s0, R.string.p3s1, R.string.p3s2},
                new int[][]{
                        {R.string.p3s0e0, R.string.p3s0e1, R.string.p3s0e2},
                        {R.string.p3s1e0, R.string.p3s1e1, R.string.p3s1e2},
                        {R.string.p3s2e0, R.string.p3s2e1, R.string.p3s2e2}});

        add(1, 1, R.string.p4,   // niveau intermédiaire
                new int[]{R.string.p4s0, R.string.p4s1, R.string.p4s2},
                new int[][]{
                        {R.string.p4s0e0, R.string.p4s0e1, R.string.p4s0e2},
                        {R.string.p4s1e0, R.string.p4s1e1, R.string.p4s1e2},
                        {R.string.p4s2e0, R.string.p4s2e1, R.string.p4s2e2}});

        add(1, 2, R.string.p5,   // niveau avancé
                new int[]{R.string.p5s0, R.string.p5s1, R.string.p5s2},
                new int[][]{
                        {R.string.p5s0e0, R.string.p5s0e1, R.string.p5s0e2},
                        {R.string.p5s1e0, R.string.p5s1e1, R.string.p5s1e2},
                        {R.string.p5s2e0, R.string.p5s2e1, R.string.p5s2e2}});

        // Objectif 2 : Endurance
        add(2, 0, R.string.p6,   // niveau débutant
                new int[]{R.string.p6s0, R.string.p6s1, R.string.p6s2},
                new int[][]{
                        {R.string.p6s0e0, R.string.p6s0e1, R.string.p6s0e2},
                        {R.string.p6s1e0, R.string.p6s1e1, R.string.p6s1e2},
                        {R.string.p6s2e0, R.string.p6s2e1, R.string.p6s2e2}});

        add(2, 1, R.string.p7,   // niveau intermédiaire
                new int[]{R.string.p7s0, R.string.p7s1, R.string.p7s2},
                new int[][]{
                        {R.string.p7s0e0, R.string.p7s0e1, R.string.p7s0e2},
                        {R.string.p7s1e0, R.string.p7s1e1, R.string.p7s1e2},
                        {R.string.p7s2e0, R.string.p7s2e1, R.string.p7s2e2}});

        add(2, 2, R.string.p8,   // niveau avancé
                new int[]{R.string.p8s0, R.string.p8s1, R.string.p8s2},
                new int[][]{
                        {R.string.p8s0e0, R.string.p8s0e1, R.string.p8s0e2},
                        {R.string.p8s1e0, R.string.p8s1e1, R.string.p8s1e2},
                        {R.string.p8s2e0, R.string.p8s2e1, R.string.p8s2e2}});
    }

    private DemoData() {
    }

    // Ajoute un programme et ses séances à la collection
    private static void add(int goal, int level, int name, int[] sessions, int[][] exercises) {
        Program p = new Program(programs.size(), goal, level, name);
        for (int k = 0; k < sessions.length; k++) {
            p.sessions.add(new Session(sessions[k], exercises[k]));
        }
        programs.add(p);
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
