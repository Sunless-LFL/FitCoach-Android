package ma.emsi.fitcoach;

public final class CatalogCheck {
    private static void check(boolean ok, String detail) {
        if (!ok) throw new AssertionError(detail);
    }

    public static void main(String[] args) {
        check(DemoData.program(-1) == null, "Negative program index");
        check(DemoData.program(DemoData.programCount()) == null, "Past last program");
        check(DemoData.programCount() > 0, "No programs");
        int sessions = 0;
        int moves = 0;
        for (int p = 0; p < DemoData.programCount(); p++) {
            DemoData.Program program = DemoData.program(p);
            check(!program.sessions.isEmpty(), "Empty program " + p);
            check(DemoData.session(p, program.sessions.size()) == null, "Past last session");
            for (DemoData.Session session : program.sessions) {
                String at = "program " + p + ", session " + sessions++;
                check(session.minutes() > 0, at);
                check(session.exercises.length >= 6 && session.exercises.length <= 10, at);
                for (DemoData.Move move : session.exercises) {
                    check(move.sets > 0 && move.rest >= 0, at);
                    check((move.seconds > 0 && move.reps == 0)
                        || (move.reps > 0 && move.seconds == 0), at);
                    moves++;
                }
            }
        }
        check(sessions == DemoData.sessionCount(), "Inconsistent session count");
        System.out.printf("%d programs / %d sessions / %d prescriptions%n",
            DemoData.programCount(), sessions, moves);
    }
}
