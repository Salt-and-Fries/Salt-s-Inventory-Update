"""Original creative category controls from the two pack locks, including optional section pages."""

from . import pack

PROFILES = {"1.21.1": "atm10", "26.1.2": "atm11"}
NATIVE_FRAMES = {"categories-all", "categories-first"}
FRAMES = NATIVE_FRAMES | {"categories-multi", "categories-scrolled", "categories-empty", "categories-search"}
STAR_FRAMES = {"categories-starlight", "categories-section"}
STAR_CHECKS = {"categories-starlight-default", "categories-starlight-selected", "categories-starlight-shift"}
CHECKS = {"categories-initial", "categories-wheel-grid", "categories-single", "categories-picked",
          "categories-combined", "categories-wheel-panel", "categories-prev", "categories-next",
          "categories-none", "categories-search-clear", "categories-search-result", "categories-tab-return",
          "categories-reload", "categories-closed"}


def stage(version, game):
    return furniture(version, game, starlight=version == "1.21.1")


def furniture(version, game, *, starlight=False):
    lock = pack.read_lock(PROFILES[version])
    legacy = version == "1.21.1"
    expected = {"framework": "0.13.11" if legacy else "0.13.23",
                "refurbished_furniture": "1.0.22" if legacy else "1.0.23"}
    if starlight:
        expected["eternal_starlight"] = "0.9.2-hotfix+1.21.1-neoforge"
    files = []
    for project in ((549225, 897116, 1080592) if starlight else (549225, 897116)):
        pin, = [f for f in lock["files"] if f["project"] == project]
        pack.download(pin, game)
        files.append(pin)
    return lock["neoforge"], expected, {"source": PROFILES[version], "files": files}
