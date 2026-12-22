"""One targeted run of Tool Belt's built-in equipment slot without Curios."""
from . import toolbelt


PROFILES = ("1.21.1",)
FRAMES = {"beltslot-native", "beltslot-equipment", "beltslot-equipped"}
CHECKS = {"beltslot-standalone", "beltslot-real-slot", "beltslot-refused", "beltslot-owner",
          "beltslot-persisted", "beltslot-recovered"}


def stage(version, game):
    return toolbelt.stage(version, game, curios=False)
