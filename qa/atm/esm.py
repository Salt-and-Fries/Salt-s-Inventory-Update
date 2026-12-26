"""Extreme Sound Muffler. Use pack builds on NeoForge and released SDL builds on 26.3."""
from . import pack


PACKS = {
    "1.21.1": ("atm10", "4.07", "ExtremeSoundMuffler-4.07_NeoForge-1.21.1.jar"),
    "26.1.2": ("atm11", "4.04", "ExtremeSoundMuffler-4.04_NeoForge-26.1.jar"),
}
PROFILES = (*PACKS, "26.3")
FABRIC = {"project_id": "5IIKsxiL", "version_id": "i9a3Jk7q",
          "filename": "ExtremeSoundMuffler-4.06_Fabric-26.3.jar",
          "sha512": "4c603c0534d889a7730d83c8240ae0aaebb16bda81d0697a29a7a66161e9684f"
                    "eb3e7a7b6c611f6298af2867580466709fa7d81f9f1de09446ace43531adade2"}
FRAMES = {"esm-native", "esm-character", "esm-moved", "esm-muffler", "esm-creative"}
CHECKS = {"esm-original-widget", "esm-native-hover", "esm-launcher-position", "esm-launcher-hover",
          "esm-dragging", "esm-drag-saved", "esm-reopened", "esm-persisted", "esm-open-muffler", "esm-dismiss",
          "esm-creative-offset", "esm-creative-drag", "esm-cancelled", "esm-survival-restored"}


def stage(version, game):
    if version == "26.3":
        pin = {"project": 363363, "file": 9740779, "path": "mods/ExtremeSoundMuffler-4.06_NeoForge-26.3.jar",
               "size": 223189, "sha512": "622b85d087731296192d7f51354d0e528a9db219dda660e32a82234fbd6bb2c0"
                                       "34b2e6303bb764a2f92b1f1c65b2efc6680318d4eab7905b453282408001ffb5"}
        pack.download(pin, game)
        return "26.3.0.119", {"extremesoundmuffler": "4.06"}, {"source": "curseforge", "files": [pin]}
    source, release, filename = PACKS[version]
    lock = pack.read_lock(source)
    pin, = [entry for entry in lock["files"] if entry["path"] == "mods/" + filename]
    pack.download(pin, game)
    return lock["neoforge"], {"extremesoundmuffler": release}, {"source": source, "files": [pin]}
