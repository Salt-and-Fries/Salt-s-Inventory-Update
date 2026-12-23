"""Real, unpowered Refurbished Furniture machines, recipe books, switches and XP withdrawal."""

from . import categories

PROFILES = categories.PROFILES
SCREENS = {"electricity_generator": "ElectricityGenerator", "freezer": "Freezer",
           "microwave": "Microwave", "stove": "Stove", "recycle_bin": "RecyclingBin"}
BLOCKS = {"appliance-" + kind: "refurbished_furniture:" + ("" if kind == "recycle_bin" else "light_") + kind
          for kind in SCREENS}
BOOKS = {"appliance-" + kind for kind in ("freezer", "microwave", "stove")}
FRAMES = set(BLOCKS) | {name + "-switched" for name in BLOCKS} | {name + "-book" for name in BOOKS}
FRAMES.add("appliance-recycle_bin-withdrawn")
CHECKS = {name + "-" + action for name in BLOCKS for action in
          ("captured-session", "route", "layout", "switched-server", "restored-server", "released", "session-closed")}
CHECKS.update(name + "-" + action for name in BOOKS for action in ("open-book", "close-book"))
CHECKS.update(name + "-" + action for name in BLOCKS if name != "appliance-electricity_generator"
              for action in ("pickup", "return"))
CHECKS.add("appliance-recycle_bin-server-xp")


def stage(version, game):
    return categories.furniture(version, game)
