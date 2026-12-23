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
STICK = "constructionstick:diamond_stick"
STICK_SCREEN = "mrbysco.constructionstick.client.StickScreen"
STICK_OPTIONS = {"ae2-stick-options", "ae2-stick-horizontal", "ae2-stick-reopen"}
STICK_PORT = {"project": 1452253, "file": 8587998, "path": "mods/appliedsticks-1.21.1-1.2.1.jar", "size": 19380,
              "sha512": "52dbb8b5eac0058654bd3efc320497ead2463a3780c74ed8fb0b73ecf986fb4c"
                        "49edb090f0299bd56542771e02ca0694b323e7f85fcca890b7e93576392ee3e5"}
EXTRA = {
    "1.20.1": (
        (961856, 5107131, "AE2NetworkAnalyzer-1.20-1.0.6-forge.jar", 827642,
         "da1bb1efebfc4f3bdc02c1c52ba1ee734bbce72e9bfc8cc496a87c9c40de3fb5"
         "7cfa67646005258502a31832000a5c96996dc34b11aac97ee8e64d2104405ded"),
        (559313, 9483350, "aeinfinitybooster-forge-2.1.2-mc1.20.1.jar", 41907,
         "52ef295ecce7f679b6e502e4abdfb7ca57465b7df2b44fbf63c1af35311dfd04"
         "bf5c201ce00bd30712fcca399b4bf7567aaa45f27dff27bf80f9a29920caddca"),
    ),
    "26.2": (
        (559313, 9483382, "aeinfinitybooster-neoforge-2.1.2-mc26.2.jar", 43395,
         "2d0fa5011a743a6bfbe3976ac8d9d3725d49c62e50e9ceb54ef99e0ecf38c6e8"
         "c7879921eb8e7b75f17b118f99fe29b83c6a9b3a687e8e650e8257b403694a1e"),
    ),
    "26.3": (
        (559313, 9483398, "aeinfinitybooster-neoforge-2.1.2-mc26.3.jar", 42787,
         "dee9d103ffa474d3ba800d1ee6a037b38bcadc48bd01948e0d059e4b49bc00b5"
         "8bf0c3104caf78139d9a1dd4c2dde2e8d8c3a6b27f4cda291d448326a6644ca9"),
    ),
}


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
        frames["ae2-stick-linked"] = frames["ae2-radio-infinity_card-install"]
        frames.update(dict.fromkeys(STICK_OPTIONS, STICK_SCREEN))
    return frames


def checks(version):
    required = ({label + "-authority" for label in STATES}
                | {label + "-native" for label in items(version)}
                | {label + "-closed" for label in items(version)})
    if version in ANALYSER_VERSIONS:
        required.update({"ae2-stick-tooltip", "ae2-stick-authority", "ae2-stick-native", "ae2-stick-persisted"})
    if version == "1.21.1":
        required.add("ae2-stick-fuzzy-search")
    return required


def stage(version, game):
    source, pins = ae2.PINS[version]
    expected = {key: pins[key] for key in ("ae2", "guideme", "glodium") if key in pins}
    expected["aeinfinitybooster"] = "2.1.2"
    if version in EXTRA:
        runtime = "47.4.0" if source == "forge" else ae2.PORTABLE_RUNTIME[version]
        if source == "forge":
            expected["ae2netanalyser"] = "1.20-1.0.6-forge"
        base = [entry for entry in ae2.EXTRA_FILES[version] if entry[0] in (223794, 1173950, 957920)]
        selection = [dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                     for project, file, name, size, digest in (*base, *EXTRA[version])]
    else:
        expected["ae2netanalyser"] = ANALYSER_VERSIONS[version]
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        files = {entry["project"]: entry for entry in lock["files"]}
        selection = [files[key] for key in (223794, 1173950, 957920, 559313, 961856)]
        selection.append(files[1156098])
        if version == "1.21.1":
            selection.extend((STICK_PORT, files[1528432]))
            expected.update(constructionstick="1.5.1", appliedsticks="1.2.1", invasiveopts="1.0.27")
        else:
            selection.append(files[1452253])
            expected.update(constructionstick="3.2.2", appliedsticks="2.0.4")
    for item in selection:
        pack.download(item, game)
    return runtime, expected, {"source": source, "files": selection}
