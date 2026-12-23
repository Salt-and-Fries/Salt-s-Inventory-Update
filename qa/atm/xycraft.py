"""XyCraft machine windows opened by using the installed project blocks."""
import json
from pathlib import Path

from . import pack

MOD = "xycraft_machines"
PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FRAMES = ("xy-mode-1", "xy-mode-2", "xy-mode-0", "xy-pattern")
CHECKS = tuple(frame + "-server" for frame in FRAMES)
FORGE = (
    (653786, 4788862, "Core", 10265430,
     "1c58a268180a1aaccf64bf2f3bcb22e2747e83748abeb6e675c4de87ee55de9d"
     "fb4a195dceaddb64744b64e734c5087aad355560bd9cb79c7e8b2efb0262bce4"),
    (653789, 4788863, "World", 2803117,
     "c80b9bd9cdd737054cc2111bb1fd591a76d80e87528ab745386a95a6e9edeaa5"
     "4493605462b2a7e66eb0a40c617edfc74e5ce274adbec5e29ea1ee4fe434561f"),
    (653791, 4788865, "Machines", 8145991,
     "71d49b1450ec3536c46f8eb4b5c8b7e391bef34ab5aefeb5ded428711e81173e"
     "07e80363484ccd1a31f9caedb3949a84cb456529a792d50bf256a659ed31e671"),
)


def experimental(mc):
    labels = {"xy-engineering_table"}
    if mc != "1.20.1":
        labels.update(("xy-proto", "xy-charger"))
    return labels


def blocks(mc):
    names = ("fabricator", "soaryn_box", "collector", "engineering_table")
    if mc != "1.20.1":
        names += ("buffer", "charger", "proto")
    return {"xy-" + name: MOD + ":" + name for name in names}


def stage(version, game):
    if version == "1.20.1":
        runtime, release = "47.4.0", "0.6.22"
        files = [dict(project=project, file=number, path=f"mods/XyCraft {part}-{release}.jar",
                      size=size, sha512=digest) for project, number, part, size, digest in FORGE]
    elif version == "26.1.2":
        # This release is independent of ATM11 and adds three runtime libraries.
        runtime, release = pack.read_lock("atm11")["neoforge"], "0.9.2"
        files = json.loads(Path(__file__).with_name("xycraft-26.json").read_bytes())
    else:
        lock = pack.read_lock("atm10")
        runtime, release = lock["neoforge"], "0.7.53"
        files = [next(f for f in lock["files"] if f["project"] == project) for project, *_ in FORGE]
    for entry in files:
        pack.download(entry, game)
    mods = dict.fromkeys(("xycraft_core", "xycraft_world", MOD), release)
    if version == "26.1.2":
        mods.update(context_matters="0.9.1", pipe_graph="0.9.1", volumetrics="1.0.17")
    return runtime, mods, {"files": files}
