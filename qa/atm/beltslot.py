"""Tool Belt's built-in equipment slot with Curios absent."""
from . import toolbelt


PROFILES = toolbelt.PROFILES
FRAMES = {"beltslot-native", "beltslot-equipment", "beltslot-equipped"}
CHECKS = {"beltslot-standalone", "beltslot-real-slot", "beltslot-refused", "beltslot-owner",
          "beltslot-persisted", "beltslot-recovered"}


def stage(version, game):
    return toolbelt.stage(version, game, curios=False)
