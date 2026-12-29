"""Contrôle de la base SQLite fitcoach.db sur l'appareil : catalogue, filtrage, persistance, doublons."""
import sqlite3
import tempfile
import time
from pathlib import Path

from android_smoke import (PKG, adb, back, bounds, fill_name, find, go_bottom, hide_keyboard, hierarchy, OUT,
                           shell, shot, tap)

EXPECTED = {"programmes": 9, "sessions": 27, "exercises": 62, "session_exercises": 216}
GOALS = ["Perte de poids", "Prise de masse", "Endurance"]
LEVELS = ["level_beginner", "level_intermediate", "level_advanced"]
PROGRAMMES = [["Brûle-graisse Découverte", "Cardio Intensif", "HIIT Performance"],
              ["Force Initiale", "Hypertrophie Split", "Power Building"],
              ["Course Départ", "Fond 10 km", "Semi-Marathon"]]
results = []


def check(name):
    results.append(name)
    (OUT / "database_checks.txt").write_text("\n".join(results) + "\n", encoding="utf8")
    print("PASS", name, flush=True)


def launch():
    shell("am", "start", "-W", "-n", PKG + "/.MainActivity")
    find("start")


def restart():
    shell("am", "force-stop", PKG)
    assert not shell("pidof", PKG + " || true").strip()
    launch()


def database(save=None):
    """Copie fitcoach.db (et son journal WAL) hors de l'appareil et renvoie une connexion en mémoire."""
    with tempfile.TemporaryDirectory() as tmp:
        for name in shell("run-as", PKG, "ls", "databases").split():
            (Path(tmp) / name).write_bytes(adb("exec-out", "run-as", PKG, "cat", "databases/" + name))
        disk = sqlite3.connect(Path(tmp) / "fitcoach.db")
        copy = sqlite3.connect(":memory:")
        disk.backup(copy)
        disk.close()
    if save:
        target = sqlite3.connect(OUT / save)
        copy.backup(target)
        target.close()
    return copy


def catalogue(db):
    for table, expected in EXPECTED.items():
        found = db.execute("SELECT COUNT(*) FROM " + table).fetchone()[0]
        assert found == expected, (table, found, expected)
    assert db.execute("PRAGMA integrity_check").fetchone()[0] == "ok"
    assert not db.execute("PRAGMA foreign_key_check").fetchall()
    return [db.execute(f"SELECT * FROM {t} ORDER BY id").fetchall() for t in EXPECTED]


def user_data(db):
    return [db.execute("SELECT * FROM " + t).fetchall()
            for t in ("profiles", "training_progress", "completed_exercises")]


def test():
    shell("pm", "clear", PKG)
    launch()
    for view, number in (("stat_programs", "9"), ("stat_sessions", "27"), ("stat_moves", "62")):
        assert find(view).get("text") == number
    db = database()
    first = catalogue(db)
    assert user_data(db) == [[], [], []]
    check("Base créée au premier lancement : 9 programmes, 27 séances, 62 exercices, 216 prescriptions.")

    tap("start")
    fill_name("Nora")
    for g, goal in enumerate(GOALS):
        for l, level in enumerate(LEVELS):
            tap("goal")
            tap(None, goal)
            tap(level)
            tap("next")
            find("count", "1 programme")
            titles = [n.get("text") for n in hierarchy().iter("node")
                      if n.get("resource-id") == PKG + ":id/row_title"]
            assert titles == [PROGRAMMES[g][l]], (goal, level, titles)
            sql = database().execute("SELECT name FROM programmes WHERE goal = ? AND level = ?", (g, l)).fetchall()
            assert sql == [(PROGRAMMES[g][l],)], sql
            if (g, l) != (2, 2):
                back()
                find("name")
    check("Filtrage SQL correct pour les neuf combinaisons objectif / niveau.")

    # Endurance / Avancé, première séance : deux exercices cochés puis séance validée
    tap("row_title", "Semi-Marathon")
    find("week_progress", "0 / 3")
    tap("row_title")
    find("progress", "0 / 7")
    rows = [n for n in hierarchy().iter("node") if n.get("resource-id") == PKG + ":id/row_title"][:2]
    for n in rows:
        x1, y1, x2, y2 = bounds(n)
        shell("input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
        time.sleep(.5)
    find("progress", "2 / 7")
    tap("follow")
    tap("completed")
    tap("feeling")
    shell("input", "text", "Tres%sbien")
    hide_keyboard()
    go_bottom()
    tap("validate")
    tap("android:id/button1")
    before = user_data(database())
    assert [r[1:4] for r in before[0]] == [("Nora", 2, 2)], before[0]
    assert [r[3:] for r in before[1]] == [(1, "Tres bien")], before[1]
    assert len(before[2]) == 2, before[2]
    check("Profil, exercices réalisés, validation et ressenti écrits dans fitcoach.db.")

    restart()
    assert user_data(database()) == before
    tap("start")
    assert find("name").get("text") == "Nora"
    assert find(None, "Endurance").get("text") == "Endurance"
    assert find("level_advanced").get("checked") == "true"
    shot("11-profil-apres-redemarrage")
    go_bottom()
    tap("next")
    tap("row_title", "Semi-Marathon")
    find("week_progress", "1 / 3")
    find("row_meta", "validée")
    shot("12-seance-apres-redemarrage")
    tap("row_title")
    find("progress", "2 / 7")
    shot("13-exercices-apres-redemarrage")
    tap("follow")
    find("feeling", "Tres bien")
    assert find("completed").get("checked") == "true"
    shot("14-bilan-apres-redemarrage")
    check("Toutes les données sont relues et affichées après un arrêt complet de l'application.")

    for _ in range(3):
        restart()
    db = database("fitcoach.db")
    assert catalogue(db) == first
    assert db.execute("SELECT COUNT(*) FROM profiles").fetchone()[0] == 1
    assert user_data(db)[1:] == before[1:]
    check("Cinq lancements : catalogue identique, aucun doublon.")
    assert "FATAL EXCEPTION" not in shell("logcat", "-d", "-s", "AndroidRuntime:E")


if __name__ == "__main__":
    try:
        test()
    except Exception:
        shot("echec-base")
        raise
