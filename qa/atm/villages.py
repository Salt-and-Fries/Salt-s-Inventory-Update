"""Publisher loot, journals and editable village signs, using the pack files where present."""
import json
from pathlib import Path

from . import fabric, pack

PINS = json.loads(Path(__file__).with_suffix(".json").read_bytes())
PROFILES = ("1.21.1", "26.1.2")
SITES = {"beach-cache": "chest", "witch-house": "barrel", "desert-oasis": "chest",
         "basalt-cache": "barrel", "trial-trap": "dispenser", "crawl-treasure": "chest"}
BOOKS = {"beach-diary", "mushroom-diary", "trial-diary"}
FRAMES = set(SITES) | BOOKS | {"witch-sign", "trial-diary-next"}
CHECKS = {name + "-" + step for name in SITES for step in ("place", "open", "pick", "close", "server")}
CHECKS.update(name + "-return" for name in SITES.keys() - {"beach-cache"})
CHECKS.update(name + "-saved" for name in BOOKS)
CHECKS.update({"witch-sign-native", "witch-sign-saved", "beach-cache-store", "trial-diary-next"})


def stage(version, game):
    classic = version == "1.21.1"
    source = "atm10" if classic else "atm11"
    lock = pack.read_lock(source)
    files = {entry["project"]: entry for entry in lock["files"]}
    selected = [files[project] for project in (324973, 419699, 626761, 856996, 915531, 1414295)]
    if classic:
        selected.extend(files[project] for project in (915115, 915324, 918840, 1015100, 1015146))
    else:
        # The same two Formations data files publish support for both releases.
        selected.extend(pin for pin in pack.read_lock("atm10")["files"] if pin["project"] in (915324, 918840))
    for pin in selected:
        pack.download(pin, game)
    extra = [] if classic else [fabric.artifact(pin, game) for pin in PINS.values()]
    expected = {"dungeoncrawl": "2.3.17", "architectury": "13.0.12" if classic else "20.2.19",
                "t_and_t": "1.13.11", "cristellib": "3.1.7" if classic else "3.1.13",
                "villagesandpillages": "2.0.0" if classic else "2.0.1", "hellish_trials": "1.0.5" if classic else "1.0.7",
                "formations": "1.0.4", "formationsoverworld": "1.0.5+c", "formationsnether": "1.0.5+b",
                "yungsapi": "1.21.1-NeoForge-5.1.9" if classic else "26.1.2-NeoForge-6.1.3",
                "yungsextras": "1.21.1-NeoForge-5.1.1" if classic else "26.1.2-NeoForge-6.1.0"}
    return lock["neoforge"], expected, {"source": source, "files": selected, "extra": extra}
