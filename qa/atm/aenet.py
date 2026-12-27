"""Isolated radio upgrades and native diagnostic instruments without WTLib."""
from . import ae2, pack, stick_links


RADIO = "ae2:wireless_access_point"
# The radio must be placed last. The remote terminal links to it after the block interactions.
BLOCKS = {"ae2-sky_stone_chest": "ae2:sky_stone_chest", "ae2-radio": RADIO}
CHEST_CHECKS = {"ae2-sky-open-server", "ae2-sky-closed-server", "ae2-cursor-conserved", "ae2-store-in-player"}
CARDS = ("infinity_card", "dimension_card")
STATES = {f"ae2-radio-{card}-{action}" for card in CARDS for action in ("install", "remove")}
DIAGNOSTICS = "com.glodblock.github.ae2netanalyser.client.gui."
ANALYSER = "ae2netanalyser:network_analyser"
PROFILER = "ae2netanalyser:tick_analyser"
SCREENS = {ANALYSER: DIAGNOSTICS + "GuiAnalyser", PROFILER: DIAGNOSTICS + "GuiProfiler"}
ANALYSER_VERSIONS = {"1.21.1": "1.21-2.1.6-neoforge", "26.1.2": "26.1-1.0.1-neoforge"}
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


RESIZE = {"ae2-radio-scale-3", "ae2-radio-scale-2"}


def remote(version):
    frames = {"ae2-wt-withdraw", "ae2-wt-deposit"}
    if version != "1.20.1":
        frames.add("ae2-radio-offline")
    return frames


def actions(version):
    frames = dict.fromkeys(STATES, "appeng.client.gui.implementations.WirelessAccessPointScreen")
    frames.update(dict.fromkeys(remote(version) | RESIZE, ae2.WIRELESS[ae2.BASIC]))
    if "ae2-analyser" in items(version):
        frames["ae2-scan-world"] = ""
    if version in ANALYSER_VERSIONS:
        frames["ae2-profile-duration"] = SCREENS[PROFILER]
        frames["ae2-color"] = DIAGNOSTICS + "sub.GuiColorConfig"
        frames["ae2-color-return"] = SCREENS[ANALYSER]
        frames["ae2-stick-linked"] = frames["ae2-radio-infinity_card-install"]
        frames.update(dict.fromkeys(stick_links.APPLIED, stick_links.SCREEN))
        frames.update(dict.fromkeys(stick_links.APPLIED_JOB, ""))
    return frames


def checks(version):
    required = (CHEST_CHECKS | {label + "-retained" for label in RESIZE}
                | {label + "-authority" for label in STATES | remote(version)}
                | {"ae2-radio-locked", "ae2-radio-released", "ae2-radio-home",
                   "ae2-radio-source-held", "ae2-radio-protected"}
                | {label + "-native" for label in items(version)}
                | {label + "-closed" for label in items(version)})
    if "ae2-analyser" in items(version):
        required.add("ae2-scan-linked")
    if version in ANALYSER_VERSIONS:
        required.update({"ae2-profile-start-authority", "ae2-profile-abort-authority",
                         "ae2-profile-result", "ae2-profile-idle"})
        required.update({"ae2-stick-place-server", "ae2-stick-undo-server", "ae2-stick-replace-server"})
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
        tools, mods = stick_links.select(version, "appliedsticks", files)
        selection.extend(tools)
        expected.update(mods)
        if version == "1.21.1":
            selection.append(files[1528432])
            expected["invasiveopts"] = "1.0.27"
    for item in selection:
        pack.download(item, game)
    return runtime, expected, {"source": source, "files": selection}
