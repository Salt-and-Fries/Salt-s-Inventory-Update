"""Simple Magnets with the two physical tiers' filter permissions reversed."""
from . import magnets

PROFILES = magnets.PROFILES
BLOCKS = magnets.BLOCKS
ITEMS = {}
MENUS = {"magnet-basic": magnets.MENUS["magnet-advanced"],
         "magnet-advanced": magnets.MENUS["magnet-basic"]}
FRAMES = {name + suffix for name in BLOCKS for suffix in ("", "-changed", "-axis")}
FRAMES.update({"magnet-basic-filter", "magnet-basic-reopened", "magnet-basic-scale-3"})
CHECKS = {name + "-" + action for name in BLOCKS for action in
          ("captured-session", "menu-type", "title", "server-change", "server-restore", "session-closed")}
CHECKS.update({"magnet-basic-filter-copy", "magnet-basic-filter-server",
               "magnet-basic-filter-clear", "magnet-basic-persisted"})


def stage(version, game):
    runtime, expected, receipt = magnets.stage(version, game)
    path = game / "config/simplemagnets-common.toml"
    path.parent.mkdir(parents=True, exist_ok=True)
    config = ('[General."Demagnetization Coils"]\n'
              'basicCoilFilter = true\n'
              'advancedCoilFilter = false\n')
    path.write_text(config, encoding="utf-8")
    receipt["config"] = {path.name: config}
    return runtime, expected, receipt
