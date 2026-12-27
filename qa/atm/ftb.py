"""Native FTB sidebar providers, with the pack releases where applicable."""
import json
from pathlib import Path
from . import fts, pack


PROFILES = {
    "1.20.1": ("47.4.0", {
        "architectury": "9.2.14", "ftblibrary": "2001.2.13", "ftbteams": "2001.3.2",
        "ftbquests": "2001.4.22", "ftbchunks": "2001.3.9", "ftbessentials": "2001.2.4",
        "ftbultimine": "2001.1.8",
    }),
    "1.21.1": ("atm10", {
        "architectury": "13.0.12", "ftblibrary": "2101.1.41", "ftbteams": "2101.1.12",
        "ftbquests": "2101.1.42", "ftbchunks": "2101.1.25", "ftbessentials": "2101.1.10",
        "ftbultimine": "2101.1.16",
    }),
    "1.21.11": ("21.11.44", {
        "architectury": "19.0.1", "ftblibrary": "2111.1.1", "ftbteams": "2111.1.1",
        "ftbquests": "2111.1.5", "ftbchunks": "2111.1.1", "ftbessentials": "2111.1.1",
        "ftbultimine": "2111.1.1",
    }),
    "26.1.2": ("atm11", {
        "ftblibrary": "26.1.2.13", "ftbteams": "26.1.2.5", "ftbquests": "26.1.2.10",
        "ftbchunks": "26.1.2.11", "ftbessentials": "26.1.2.5", "ftbultimine": "26.1.2.7",
    }),
}
ROUTES = {"map", "claims", "teams", "quests", "trash"}


def evidence(version, loader):
    frames = {"ftb-native", "ftb-inventory", "ftb-moved", "ftb-return", "ftb-machine",
              "ftb-trash-filled", "ftb-trash-empty"}
    checks = {"ftb-native-controls", "ftb-single-widget", "ftb-matches-native", "ftb-preview-hover",
              "ftb-viewport-anchor", "ftb-cancelled", "ftb-no-layout-change", "ftb-stale-press",
              "ftb-restored-widget", "ftb-machine-captured-session", "ftb-machine-window-size-positive",
              "ftb-machine-only", "ftb-machine-session-closed", "ftb-trash-menu", "ftb-trash-server",
              "ftb-trash-stored", "ftb-trash-fresh", "ftb-trash-deleted", "ftb-trash-reopen",
              "ftb-trash-again-hover", "ftb-trash-again-return", "ftb-trash-again-restored"}
    checks.update({"ftb-named-title", "ftb-named-server", "ftb-trash-directed-sent", "ftb-trash-directed-server"})
    checks.update({"ftb-named-craft-sent", "ftb-named-craft-retained"})
    checks.update("ftb-named-" + phase + "-server" for phase in ("blocked", "split", "craft"))
    checks.update(owner + "-" + stage for owner in ("ftb-named", "ftb-trash") for stage in (
        "menu-type", "sort-role", "sort-client", "sort-server", "request-sent", "request-client", "request-server"))
    routes = ROUTES
    if version != "1.20.1":
        routes = routes | {"library", "ultimine"}
        frames.add("ftb-edit")
        checks.update(("ftb-edit-mode", "ftb-edit-selection", "ftb-release-outside", "ftb-release-across"))
    else:
        checks.add("ftb-legacy-right-click")
    if version == "26.1.2":
        checks.add("ftb-ultimine-caption")
    if (version, loader) in {("1.20.1", "forge"), ("26.1.2", "neoforge")}:
        checks.add("ftb-operator-baseline")
        for toggle in ("night", "day", "rain", "clear", "creative", "survival"):
            checks.update({f"ftb-{toggle}-hover", f"ftb-{toggle}-server"})
    for route in routes:
        frames.add(f"ftb-{route}")
        checks.update(f"ftb-{route}-{phase}" for phase in ("hover", "open", "return", "restored"))
    return frames, checks


def pins(version):
    # These releases share the Library and Architectury artifacts with Smart Filter.
    shared = [f for f in fts.pins(version) if f["project"] in (419699, 404465, 438495)]
    return shared + json.loads(Path(__file__).with_name("ftb.json").read_bytes())[version]


def stage(version, game):
    source, expected = PROFILES[version]
    if source.startswith("atm"):
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        by_path = {pin["path"]: pin for pin in lock["files"]}
        files = []
        for mod, release in expected.items():
            name = (f"architectury-{release}-neoforge" if mod == "architectury"
                    else f"ftb-{mod[3:]}-neoforge-{release}")
            files.append(by_path[f"mods/{name}.jar"])
    else:
        runtime, files = source, pins(version)
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"source": source, "files": files}
