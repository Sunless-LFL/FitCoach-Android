"""Run the real Java catalogue with resource IDs and a compile-only Android stub."""
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory
from xml.etree import ElementTree

source = Path("app/src/main")
names = {item.attrib["name"] for xml in (source / "res/values").glob("*.xml")
         for item in ElementTree.parse(xml).findall("string")}
with TemporaryDirectory() as tmp:
    root = Path(tmp)
    fields = "".join(f"static final int {name}={i};" for i, name in enumerate(sorted(names), 1))
    (root / "R.java").write_text("package ma.emsi.fitcoach; class R { static class string {"
                                + fields + "}}")
    (root / "Context.java").write_text(
        "package android.content; public class Context {"
        "public String getString(int id, Object... args){throw new AssertionError();}}")
    run(["javac", "-encoding", "UTF-8", "-d", tmp, root / "R.java", root / "Context.java",
         source / "java/ma/emsi/fitcoach/DemoData.java", "scripts/CatalogCheck.java"], check=True)
    run(["java", "-cp", tmp, "ma.emsi.fitcoach.CatalogCheck"], check=True)
