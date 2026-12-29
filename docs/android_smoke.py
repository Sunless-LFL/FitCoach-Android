"""Device acceptance checks for the packaged FitCoach APK, using Android's UI hierarchy."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

OUT = Path("recette")
OUT.mkdir(exist_ok=True)
PKG = "ma.emsi.fitcoach"
events = []

def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=35)

def shell(*args):
    return adb("shell", *args).decode("utf-8", "replace")

def hierarchy():
    shell("uiautomator", "dump", "/sdcard/fitcoach-test.xml")
    return ET.fromstring(adb("exec-out", "cat", "/sdcard/fitcoach-test.xml"))

def find(key, text=None, exact=False):
    for attempt in range(6):
        tree = hierarchy()
        for n in tree.iter("node"):
            if key and n.get("resource-id") != (key if ":" in key else PKG + ":id/" + key):
                continue
            if text is not None:
                value = n.get("text", "").casefold()
                wanted = text.casefold()
                if not (value == wanted if exact else wanted in value):
                    continue
            return n
        if attempt in (1, 2, 3, 4):
            area = scroll_area(tree)
            if area is not None:
                x1,y1,x2,y2=bounds(area)
                hi=y1+(y2-y1)//5
                lo=y2-(y2-y1)//5
                start,end=(lo,hi) if attempt<4 else (hi,lo)
                shell("input","swipe",str((x1+x2)//2),str(start),str((x1+x2)//2),str(end),"350")
        time.sleep(.35)
    raise AssertionError(f"Missing visible node {key} {text!r}")

def scroll_area(tree):
    nodes = [n for n in tree.iter("node") if n.get("scrollable") == "true"]
    lists = [n for n in nodes if n.get("class") == "android.widget.ListView"]
    views = [n for n in nodes if n.get("class") == "android.widget.ScrollView"]
    return (lists or views or [None])[0]

def bounds(node):
    return list(map(int, re.findall(r"\d+", node.attrib["bounds"])))

def tap(key=None, text=None):
    x1,y1,x2,y2 = bounds(find(key,text))
    assert x2>x1 and y2>y1
    shell("input","tap",str((x1+x2)//2),str((y1+y2)//2))

def check(name):
    events.append(name)
    (OUT/"checks.txt").write_text("\n".join(events)+"\n",encoding="utf8")
    print("PASS",name,flush=True)

def shot(name):
    (OUT/(name+".png")).write_bytes(adb("exec-out","screencap","-p"))

def back():
    shell("input","keyevent","4")

def rotate(value):
    shell("settings","put","system","accelerometer_rotation","0")
    shell("settings","put","system","user_rotation",str(value))
    time.sleep(1)

def go_bottom():
    area = next((n for n in hierarchy().iter("node") if n.get("class")=="android.widget.ScrollView" and n.get("scrollable")=="true"),None)
    if area is None: return
    x1,y1,x2,y2=bounds(area)
    shell("input","swipe",str((x1+x2)//2),str(y2-20),str((x1+x2)//2),str(y1+20),"400")

def hide_keyboard():
    ime = shell("dumpsys","input_method")
    if "mInputShown=true" in ime or "mIsInputViewShown=true" in ime:
        back()

def fill_name(name):
    # Le dernier profil enregistré est repris : le champ est vidé avant la saisie
    old = find("name").get("text", "")
    tap("name")
    shell("input","keyevent","KEYCODE_MOVE_END")
    if old: shell("input","keyevent",*["KEYCODE_DEL"]*(len(old)+1))
    shell("input","text",name);hide_keyboard()

def explore(name, goal, level, program, sessions, prefix):
    find("start");tap("start")
    fill_name(name)
    tap("goal");tap(text=goal)
    tap(level);go_bottom();tap("next")
    find("row_title",program);shot(prefix+"-programme");tap("row_title",program)
    rotate(1);find("row_title",sessions[0]);shot(prefix+"-seances-paysage");rotate(0)
    for i, title in enumerate(sessions):
        tap("row_title",title)
        text = find("progress"," exercices").get("text")
        total = int(re.search(r"/ (\d+)", text).group(1))
        assert 6 <= total <= 10, (title, total)
        tap("row_title")
        find("progress","1 / %d" % total)
        if i == 0: shot(prefix+"-circuit")
        back();find("row_title",title)

def test():
    print(shell("wm","size"),shell("wm","density"),flush=True)
    shell("settings","put","secure","show_ime_with_hard_keyboard","0")
    shell("input","keyevent","KEYCODE_WAKEUP")
    shell("wm","dismiss-keyguard")
    shell("settings","put","global","device_provisioned","1")
    shell("settings","put","secure","user_setup_complete","1")
    shell("input","keyevent","KEYCODE_HOME")
    rotate(0)
    adb("install","-r","FitCoach-debug.apk")
    shell("pm","clear",PKG)
    shell("logcat","-c")
    print(shell("am","start","-W","-n",PKG+"/.MainActivity"),flush=True)
    # Android may present a first-boot system notice above an otherwise ready app.
    for n in hierarchy().iter("node"):
        if n.get("package")=="android" and n.get("resource-id")=="android:id/button1":
            tap("android:id/button1")
            break
    find("start");shot("01-accueil");tap("start")
    find("name");shot("02-profil");go_bottom();tap("next")
    find("name");check("Le profil vide reste sur le formulaire.")
    tap("name");shell("input","text","Sara")
    if "mInputShown=true" in shell("dumpsys","input_method") or "mIsInputViewShown=true" in shell("dumpsys","input_method"):
        back()
    go_bottom();tap("next")
    find("row_title","Découverte");shot("03-programme")
    check("Le profil débutant ouvre le programme correspondant.")
    tap("row_title")
    find("row_title","Cardio sans impact");shot("04-seances");tap("row_title","Cardio sans impact")
    find("progress","0 / 9");shot("05-circuit");tap("row_title")
    find("progress","1 / 9");rotate(1)
    find("progress","1 / 9")
    lx,ly,rx,ry=bounds(find("list"))
    assert lx>0 and rx>lx and ry>ly
    shot("06-circuit-paysage");rotate(0)
    find("progress","1 / 9");tap("actions");tap(text="Voir les détails")
    find("android:id/message","Marchez");find("android:id/message","Séries : 1");find("android:id/message","Conseil du coach");shot("07-technique");tap("android:id/button1")
    check("Sélection, progression, rotation et fiche technique vérifiées.")
    tap("actions");tap(text="Réinitialiser");tap("android:id/button2")
    find("progress","1 / 9");tap("actions");tap(text="Réinitialiser");tap("android:id/button1")
    find("progress","0 / 9");check("Le compteur respecte l’annulation et la confirmation de remise à zéro.")
    tap("follow");find("completed");tap("validate");find("completed")
    tap("completed");tap("feeling");shell("input","text","Bon%stravail")
    if "mInputShown=true" in shell("dumpsys","input_method") or "mIsInputViewShown=true" in shell("dumpsys","input_method"):
        back()
    go_bottom();tap("validate");find("android:id/message","Bon travail");tap("android:id/button1")
    find("validation_status","validée");shot("08-bilan");back();find("progress");back()
    find("row_meta","validée");check("Le ressenti et la validation reviennent dans la liste des séances.")
    tap("row_title","Cardio sans impact");tap("follow");find("feeling","Bon travail");go_bottom()
    tap("clear");tap("android:id/button1");assert find("completed").get("checked")=="false"
    check("La séance peut être rouverte et sa validation retirée.")
    for _ in range(5): back()
    explore("Iyad","Prise de masse","level_advanced","Power Building",
            ["Force haut du corps","Force bas du corps","Accessoires et gainage"],"09-masse")
    for _ in range(3): back()
    explore("Aya","Endurance","level_intermediate","Fond 10 km",
            ["Footing facile","Fractionné","Sortie longue"],"10-endurance")
    check("Les programmes Prise de masse et Endurance proposent 6 à 10 exercices par séance.")
    logs=shell("logcat","-d","-s","FitCoachLifecycle:D","AndroidRuntime:E")
    (OUT/"lifecycle.txt").write_text(logs,encoding="utf8")
    assert "FATAL EXCEPTION" not in logs
    for callback in ("onStart","onResume","onPause","onStop","onDestroy"):
        assert "Exercices "+callback in logs,callback
    check("Les cinq rappels du cycle de vie sont observés et aucun crash AndroidRuntime n’est journalisé.")

if __name__=="__main__":
    try:
        test()
    except Exception:
        print(shell("logcat","-b","crash","-d")[-9000:],flush=True)
        print([(n.get("package"),n.get("resource-id"),n.get("text"),n.get("bounds")) for n in hierarchy().iter("node")][:65],flush=True)
        shot("echec")
        (OUT/"hierarchie.xml").write_bytes(ET.tostring(hierarchy(),encoding="utf-8"))
        raise

