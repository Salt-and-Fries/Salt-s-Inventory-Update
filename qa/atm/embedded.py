"""Find external entry points for the schematic tools and recipe providers bundled by ATM10."""
from collections import Counter
from io import BytesIO
import json
from pathlib import Path
import sys
from zipfile import ZipFile


# Record locations only. A reference is a candidate for gameplay investigation, not proof of activation.
NUGGETS = b"com/hollingsworth/nuggets/"
SAUCE = b"com/alexthw/sauce/"
REFERENCES = {"schematic": NUGGETS + b"client/area_capture/", "radial": NUGGETS + b"client/gui/radial/",
              "tooltip": NUGGETS + b"client/overlay/InWorldTooltip", "armor": b"sauce:armor_upgrade",
              "charm": b"sauce:charm_charging", "charmCode": SAUCE + b"common/recipe/CharmChargingRecipe"}
TEXT = (".js", ".json", ".zs", ".groovy")


def inspect(game):
    hits = {name: [] for name in REFERENCES}
    jars = Counter()

    def record(path, data):
        for name, token in REFERENCES.items():
            if token in data or (b"/" in token and token.replace(b"/", b".") in data):
                hits[name].append(path)

    def archive(source, path, nested=False):
        jars["nested" if nested else "mods"] += 1
        with ZipFile(source) as jar:
            for entry in jar.infolist():
                name = entry.filename
                if name.endswith(".jar"):
                    archive(BytesIO(jar.read(entry)), path + "!/" + name, True)
                elif name.endswith((".class", *TEXT)):
                    # Definitions and internal callbacks do not establish an outside caller.
                    if name.startswith(("com/hollingsworth/nuggets/", "com/alexthw/sauce/")):
                        continue
                    record(path + "!/" + name, jar.read(entry))

    for file in sorted((game / "mods").glob("*.jar")):
        archive(file, file.name)
    for folder in ("config", "kubejs", "defaultconfigs", "scripts", "global_packs", "datapacks"):
        for file in sorted((game / folder).rglob("*")):
            if not file.is_file():
                continue
            name = file.relative_to(game).as_posix()
            if file.suffix in TEXT:
                record(name, file.read_bytes())
            elif file.suffix == ".zip":
                with ZipFile(file) as pack:
                    for entry in pack.infolist():
                        if entry.filename.endswith(TEXT):
                            record(name + "!/" + entry.filename, pack.read(entry))
    return {"jars": dict(jars), "references": hits}


if __name__ == "__main__":
    folder = Path(sys.argv[1])
    stage = json.loads((folder / "staging.json").read_bytes())
    report = inspect(folder / "game")
    if stage["pack"] != "atm10" or report["jars"]["mods"] != stage["counts"]["mods"]:
        raise ValueError("Incomplete mod scan")
    report.update(sha=stage["sha"], pack=stage["pack"], version=stage["version"])
    Path("build/ci-reports/atm10-embedded.json").write_text(json.dumps(report, indent=2) + "\n", encoding="utf8")
    print("Embedded API references", {name: len(rows) for name, rows in report["references"].items()})
