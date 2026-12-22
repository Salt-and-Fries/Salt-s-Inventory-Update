"""Actual ATM Tool Belt and Curios equipment path. Also used by the standalone slot probe."""
from . import pack


PROFILES = {
    "1.21.1": ("atm10", "2.2.10", "9.6.1"),
    "26.1.2": ("atm11", "2.9.5", "15.0.1"),
}
FRAMES = {"toolbelt-native", "toolbelt-storage", "toolbelt-equipped", "toolbelt-radial", "toolbelt-reopened"}
CHECKS = {"toolbelt-curios-coexist", "toolbelt-independent-slot", "toolbelt-two-cells", "toolbelt-lock-both-sides",
          "toolbelt-stored", "toolbelt-source-released", "toolbelt-single-equipment-slot",
          "toolbelt-equipment-owner", "toolbelt-selection", "toolbelt-swap-authority",
          "toolbelt-reopen-conservation", "toolbelt-cleanup"}


def stage(version, game, *, curios=True):
    source, release, accessory = PROFILES[version]
    lock = pack.read_lock(source)
    pins = {e["path"]: e for e in lock["files"]}
    files = [pins[f"mods/ToolBelt-{version}-{release}.jar"]]
    expected = {"toolbelt": release}
    if curios:
        files.append(pins[f"mods/curios-neoforge-{accessory}-{version}.jar"])
        expected["curios"] = f"{accessory}+{version}"
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], expected, {"source": source, "files": files, "curios": curios}
