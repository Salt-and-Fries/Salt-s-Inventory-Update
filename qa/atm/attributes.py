"""Apothic Attributes with the Placebo version shipped by each pack."""
from . import fabric, forge, pack


PROFILES = {"1.20.1": ("47.4.0", "1.3.7", "8.6.3"), "1.21.1": ("atm10", "2.11.0", "9.9.4"), "26.1.2": ("atm11", "3.1.0", "10.0.2")}
FRAMES = {"attributes-native", "attributes-character", "attributes-tooltip", "attributes-filtered", "attributes-moved"}
CHECKS = {"attributes-native-button", "attributes-native-data", "attributes-inherited", "attributes-alignment", "attributes-effect-level",
          "attributes-owner-hover", "attributes-wheel", "attributes-outside-wheel", "attributes-drag",
          "attributes-release", "attributes-filter", "attributes-unfilter", "attributes-move",
          "attributes-collapse", "attributes-closed-wheel", "attributes-expand", "attributes-disabled",
          "attributes-reenabled", "attributes-creative-hidden", "attributes-restored"}


def stage(version, game):
    source, release, placebo = PROFILES[version]
    if version == "1.20.1":
        # Before the 1.21 port the same panel was published under attributeslib.
        pin = {"project_id": "DGaH8Rh0", "version_id": "fwL9CWGd",
               "filename": "ApothicAttributes-1.20.1-1.3.7.jar",
               "sha512": "d0b7a9dac9e0d34cdec49afd9a3c9f5382dcfac69b18a7c7a600d4537cf26533"
                         "68a00333389c8e7c9fdacf952e0e4f921464309e257a3dd992f1ba26f4ce6836"}
        pack.download(forge.PLACEBO, game)
        jars = forge.artifacts(game, [forge.PLACEBO]) + [fabric.artifact(pin, game)]
        return source, {"attributeslib": release, "placebo": placebo}, {"artifacts": jars}
    lock = pack.read_lock(source)
    files = []
    for name in (f"Placebo-{version}-{placebo}.jar", f"ApothicAttributes-{version}-{release}.jar"):
        pin, = [entry for entry in lock["files"] if entry["path"] == "mods/" + name]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], {"apothic_attributes": release, "placebo": placebo}, {"source": source, "files": files}
