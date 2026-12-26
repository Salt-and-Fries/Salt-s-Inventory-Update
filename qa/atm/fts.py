"""Native FTB Smart Filter editor with JEI item selection and exact hand sync."""
import json
from pathlib import Path
from . import pack

PROFILES = {
    "1.20.1": ("47.4.0", {"ftbfiltersystem": "20.0.1", "architectury": "9.2.14", "jei": "15.75.0.244",
                        "mezz_config": "0.7.6"}),
    "1.21.1": ("atm10", {"ftbfiltersystem": "21.1.5", "architectury": "13.0.12", "ftblibrary": "2101.1.41",
                         "jei": "19.76.1.484", "mezz_config": "0.7.5"}),
    "1.21.11": ("21.11.44", {"ftbfiltersystem": "21.11.0", "architectury": "19.0.1", "ftblibrary": "2111.1.1",
                             "jei": "27.55.0.122", "mezz_config": "0.7.6"}),
    "26.1.2": ("atm11", {"ftbfiltersystem": "26.1.2.3", "ftblibrary": "26.1.2.13", "jei": "29.54.0.123",
                        "mezz_config": "0.7.6"}),
}
ITEM = "ftbfiltersystem:smart_filter"
ROOT = "dev.ftb.mods.ftbfiltersystem.client.gui."
SCREENS = {name: ROOT + ("ItemConfigScreen" if name in ("fts-item", "fts-ghost", "fts-search") else "FilterScreen")
           for name in ("fts-main", "fts-options", "fts-item", "fts-ghost", "fts-preview", "fts-reopen",
                        "fts-name", "fts-search", "fts-primary-reopened")}
FRAMES = set(SCREENS)
CHECKS = {"fts-native", "fts-jei-handler", "fts-committed", "fts-restored", "fts-cancelled", "fts-return", "fts-both-hands"}


def pins(version):
    return json.loads(Path(__file__).with_name("fts.json").read_bytes())[version]


def stage(version, game):
    source, expected = PROFILES[version]
    if source.startswith("atm"):
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        projects = [943925, 238222, 404465, 1689768]
        if source == "atm10":
            projects.append(419699)
        records = [next(f for f in lock["files"] if f["project"] == p) for p in projects]
    else:
        runtime = source
        records = pins(version)
    for record in records:
        pack.download(record, game)
    return runtime, expected, {"source": source, "files": records}
