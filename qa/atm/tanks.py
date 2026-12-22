"""Hosted Sophisticated Storage tank profiles pinned to the two audited client exports."""
from . import pack


PROFILES = {
    "1.21.1": ("atm10", {"sophisticatedcore": "1.5.51.2541", "sophisticatedstorage": "1.6.30.2280"}),
    "26.1.2": ("atm11", {"sophisticatedcore": "1.5.53.2545", "sophisticatedstorage": "1.5.146.2286"}),
}
FRAMES = {"tank-filled", "tank-fluid-tooltip", "tank-drained"}
CHECKS = {"tank-survival", "tank-hosted-layout", "tank-client-empty", "tank-four-slot-targets",
          "tank-picked-water", "tank-release-outside", "tank-fill-authority", "tank-drain-authority",
          "tank-inventory-conserved"}


def stage(version, game):
    source, releases = PROFILES[version]
    lock = pack.read_lock(source)
    pins = {item["path"]: item for item in lock["files"]}
    selection = [pins[f"mods/{mod}-{version}-{release}.jar"] for mod, release in releases.items()]
    for item in selection:
        pack.download(item, game)
    # These two mods omit the final build number in their NeoForge metadata.
    expected = {mod: release.rsplit(".", 1)[0] for mod, release in releases.items()}
    return lock["neoforge"], expected, {"source": source, "files": selection}
