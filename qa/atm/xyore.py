"""XyCraft's Build Tool is only available with the experimental feature enabled."""
from .xyexperimental import stage

PROFILES = ("26.1.2",)
SELECT = "xycraft_machines:ore_tap_recipe_selection_menu", "OreTapRecipeSelectionUI", 0
TAP = "xycraft_machines:ore_tap_menu", "OreTapUI", 36
PAGES = {"xy-select": SELECT, "xy-tap": TAP, "xy-change": SELECT, "xy-changed": TAP, "xy-reopen": TAP}
FRAMES = set(PAGES)
CHECKS = {name + suffix for name in FRAMES for suffix in ("-route", "-server", "-title")}
CHECKS.update(("xy-locked-stays", "xy-locked-server", "xy-build", "xy-clear-tool", "xy-changed-closed", "xy-reopen-closed"))
