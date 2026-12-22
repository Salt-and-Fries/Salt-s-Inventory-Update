"""Apothic Attributes with the Placebo version shipped by each pack."""
from . import pack


PROFILES = {"1.21.1": ("atm10", "2.11.0", "9.9.4"), "26.1.2": ("atm11", "3.1.0", "10.0.2")}
FRAMES = {"attributes-native", "attributes-character", "attributes-tooltip", "attributes-filtered", "attributes-moved"}
CHECKS = {"attributes-native-button", "attributes-native-data", "attributes-inherited", "attributes-alignment",
          "attributes-owner-hover", "attributes-wheel", "attributes-outside-wheel", "attributes-drag",
          "attributes-release", "attributes-filter", "attributes-unfilter", "attributes-move",
          "attributes-collapse", "attributes-closed-wheel", "attributes-expand", "attributes-disabled",
          "attributes-reenabled", "attributes-creative-hidden", "attributes-restored"}


def stage(version, game):
    source, release, placebo = PROFILES[version]
    lock = pack.read_lock(source)
    files = []
    for name in (f"Placebo-{version}-{placebo}.jar", f"ApothicAttributes-{version}-{release}.jar"):
        pin, = [entry for entry in lock["files"] if entry["path"] == "mods/" + name]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], {"apothic_attributes": release, "placebo": placebo}, {"source": source, "files": files}
