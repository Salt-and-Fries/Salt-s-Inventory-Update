"""Real, unpowered Refurbished Furniture machines, recipe books, switches and XP withdrawal."""

from . import categories

PROFILES = categories.PROFILES
SCREENS = {"electricity_generator": "ElectricityGenerator", "freezer": "Freezer",
           "microwave": "Microwave", "stove": "Stove", "recycle_bin": "RecyclingBin"}
BLOCKS = {"appliance-" + kind: "refurbished_furniture:" + ("" if kind == "recycle_bin" else "light_") + kind
          for kind in SCREENS}
BOOKS = {"appliance-" + kind for kind in ("freezer", "microwave", "stove")}
BASE_FRAMES = set(BLOCKS) | {name + "-switched" for name in BLOCKS} | {"appliance-recycle_bin-withdrawn"}
BASE_CHECKS = {name + "-" + action for name in BLOCKS for action in
               ("captured-session", "route", "layout", "switched-server", "restored-server", "released", "session-closed")}
BASE_CHECKS.update(name + "-" + action for name in BLOCKS if name != "appliance-electricity_generator"
                   for action in ("pickup", "return"))
BASE_CHECKS.add("appliance-recycle_bin-server-xp")

# The three Fabric processing screens extend the common base directly.
# Only Forge and NeoForge add a recipe book and its button.
BOOK_FRAMES = {name + "-book" for name in BOOKS}
BOOK_CHECKS = {name + "-" + action for name in BOOKS for action in ("open-book", "close-book")}
FRAMES = BASE_FRAMES | BOOK_FRAMES
CHECKS = BASE_CHECKS | BOOK_CHECKS

# Both exports enable FastWorkbench's recipe button suppression. Keep the
# open and close assertions above for the unmodified standalone appliance.
PACK_FRAMES = {frame for frame in BASE_FRAMES if frame.startswith("appliance-stove")} | {"appliance-stove-book-hidden"}
PACK_CHECKS = {check for check in BASE_CHECKS if check.startswith("appliance-stove")} | {
    "appliance-stove-pack-preference", "appliance-stove-player-controls", "appliance-stove-book-suppressed"
}


def stage(version, game):
    return categories.furniture(version, game)
