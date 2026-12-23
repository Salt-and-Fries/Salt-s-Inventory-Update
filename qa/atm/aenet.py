"""Isolated radio upgrades and native diagnostic instruments without WTLib."""
from . import ae2, pack


RADIO = "ae2:wireless_access_point"
BLOCKS = {"ae2-radio": RADIO}
CARDS = ("infinity_card", "dimension_card")
STATES = {f"ae2-radio-{card}-{action}" for card in CARDS for action in ("install", "remove")}
DIAGNOSTICS = "com.glodblock.github.ae2netanalyser.client.gui."
ANALYSER = "ae2netanalyser:network_analyser"
PROFILER = "ae2netanalyser:tick_analyser"
SCREENS = {ANALYSER: DIAGNOSTICS + "GuiAnalyser", PROFILER: DIAGNOSTICS + "GuiProfiler"}
ANALYSER_VERSIONS = {"1.21.1": "1.21-2.1.6-neoforge", "26.1.2": "26.1-1.0.1-neoforge"}


def items(version):
    if version in ae2.PORTABLE_RUNTIME:
        return {}
    selected = {"ae2-analyser": ANALYSER}
    if version != "1.20.1":
        selected["ae2-profiler"] = PROFILER
    return selected


def actions(version):
    frames = dict.fromkeys(STATES, "appeng.client.gui.implementations.WirelessAccessPointScreen")
    if version in ANALYSER_VERSIONS:
        frames["ae2-color"] = DIAGNOSTICS + "sub.GuiColorConfig"
        frames["ae2-color-return"] = SCREENS[ANALYSER]
    return frames


def checks(version):
    return ({label + "-authority" for label in STATES}
            | {label + "-native" for label in items(version)}
            | {label + "-closed" for label in items(version)})


def stage(version, game):
    source, pins = ae2.PINS[version]
    expected = {key: pins[key] for key in ("ae2", "guideme", "glodium")}
    expected.update(aeinfinitybooster="2.1.2", ae2netanalyser=ANALYSER_VERSIONS[version])
    lock = pack.read_lock(source)
    files = {entry["project"]: entry for entry in lock["files"]}
    selection = [files[key] for key in (223794, 1173950, 957920, 559313, 961856)]
    for item in selection:
        pack.download(item, game)
    return lock["neoforge"], expected, {"source": source, "files": selection}
