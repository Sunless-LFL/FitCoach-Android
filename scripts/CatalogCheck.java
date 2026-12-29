package ma.emsi.fitcoach;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CatalogCheck {
    private static void check(boolean ok, String detail) {
        if (!ok) throw new AssertionError(detail);
    }

    public static void main(String[] args) {
        List<DemoData.Program> programs = new CatalogueInitial(new android.content.Context()).programmes();
        Set<String> pairs = new HashSet<>();
        Set<String> exercises = new HashSet<>();
        int sessions = 0;
        int moves = 0;
        for (DemoData.Program program : programs) {
            check(pairs.add(program.goal + "/" + program.level), "Duplicate goal/level");
            check(program.sessions.size() == 3, "Sessions of " + program.name);
            for (DemoData.Session session : program.sessions) {
                String at = "session " + sessions++;
                check(session.minutes() > 0, at);
                check(session.exercises.length >= 6 && session.exercises.length <= 10, at);
                for (DemoData.Move move : session.exercises) {
                    check(move.sets > 0 && move.rest >= 0, at);
                    check((move.seconds > 0 && move.reps == 0)
                        || (move.reps > 0 && move.seconds == 0), at);
                    exercises.add(move.name);
                    moves++;
                }
            }
        }
        System.out.printf("%d programs / %d sessions / %d exercises / %d prescriptions%n",
            programs.size(), sessions, exercises.size(), moves);
        check(programs.size() == 9 && sessions == 27 && exercises.size() == 62 && moves == 216,
            "Unexpected catalogue size");
    }
}
