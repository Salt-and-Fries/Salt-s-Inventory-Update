"""Separate native and SIU comparisons of both ATM11 section providers."""

from . import fishing, pack


PROFILES = tuple(fishing.PROFILES)
NATIVE_FRAMES = {"sections-selling", "sections-animated", "sections-collapsed"}
FRAMES = NATIVE_FRAMES | {"sections-index", "sections-jump", "sections-expanded"}
CHECKS = {"sections-open", "sections-selling-tab", "sections-animated-tab", "sections-locked",
          "sections-collapse", "sections-expand", "sections-all", "sections-restore",
          "sections-index-toggle", "sections-wheel", "sections-jump-target", "sections-item",
          "sections-vanilla", "sections-persistence", "sections-resource-reload"}


def stage(version, game):
    if version != "26.1.2":
        return fishing.stage(version, game)
    lock = pack.read_lock("atm11")
    expected = {mod: f"{release}-NEOFORGE-{version}" for mod, release in
                (("fancytabsections", "6.2"), ("starcatcher", "5.4"), ("selling_bin", "2.0"), ("libtooltips", "4.0"))}
    files = []
    for mod, release in expected.items():
        pin, = [f for f in lock["files"] if f["path"] == f"mods/{mod}-{release}.jar"]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": "atm11", "files": files}
