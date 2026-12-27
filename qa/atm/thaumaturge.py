"""Thaumaturge stations using the audited 1.21.1 port and the ATM11 release."""
from . import scans

PROFILES = scans.PROFILES
stage = scans.stage
PREFIX = "com.leclowndu93150.thaumaturge.client.screen."
ROUTES = {
    "spa": ("Spa", 37),
    "smelter_basic": ("Smelter", 38),
    "smelter_thaumium": ("Smelter", 38),
    "smelter_void": ("Smelter", 38),
    "potion_sprayer": ("PotionSprayer", 37),
    "void_siphon": ("VoidSiphon", 37),
    "arcane_grindstone": ("ArcaneGrindstone", 39),
    "arcane_workbench": ("workbench.ArcaneWorkbench", 53),
    "deconstruction_table": ("research.DeconstructionTable", 37),
    "research_table": ("research.ResearchTable", 38),
    "focal_manipulator": ("casters.focal.FocalManipulator", 37),
    "thaumatorium": ("Thaumatorium", 37),
    "golem_builder": ("golem.GolemBuilder", 37),
}
BLOCKS = {"thaum-" + name: "thaumaturge:" + name for name in ROUTES}
EXTRA = {"thaum-spa-mix": "thaum-spa", "thaum-spa-return": "thaum-spa",
         "thaum-catalyst": "thaum-thaumatorium", "thaum-queued": "thaum-thaumatorium",
         "thaum-unqueued": "thaum-thaumatorium", "thaum-combine": "thaum-research_table",
         "thaum-aer-search": "thaum-research_table", "thaum-ignis-search": "thaum-research_table",
         "thaum-material-next": "thaum-golem_builder", "thaum-material-back": "thaum-golem_builder",
         "thaum-draft": "thaum-focal_manipulator", "thaum-draft-return": "thaum-focal_manipulator",
         "thaum-arcane_workbench-preview": "thaum-arcane_workbench"}
FRAMES = set(BLOCKS) | set(EXTRA)
CHECKS = {label + "-" + action for label in BLOCKS if label != "thaum-focal_manipulator"
          for action in ("menu-type", "api-definition", "slot-count", "captured-session", "session-closed", "tray")}
CHECKS.update(("thaum-draft-owner", "thaum-draft-server", "thaum-draft-return", "thaum-draft-close"))
CHECKS.update(("thaum-queued-server", "thaum-unqueued-server", "thaum-combine-server", "thaum-materials",
               "thaum-material-next", "thaum-material-back"))
CHECKS.update(("thaum-denied", "thaum-spa-mix-server", "thaum-spa-return-server", "thaum-arcane_workbench-server"))


def route(block):
    key = block.split(":")[1]
    screen, slots = ROUTES[key]
    menu = "thaumaturge:smelter" if key.startswith("smelter_") else block
    return menu, PREFIX + screen + "Screen", slots


HELD = {"gear-pouch": ("thaumaturge:focus_pouch", PREFIX + "casters.FocusPouchScreen", 54),
        "gear-harness": ("thaumaturge:thaumostatic_harness", PREFIX + "ThaumostaticHarnessScreen", 37),
        "gear-mirror": ("thaumaturge:hand_mirror", PREFIX + "HandMirrorScreen", 37)}
DEVICES = HELD | {name + "-left": route for name, route in HELD.items() if name != "gear-mirror"}


class Gear:
    PROFILES = scans.PROFILES
    stage = staticmethod(scans.stage)
    FRAMES = set(DEVICES) | {name + "-used" for name in DEVICES}
    CHECKS = {name + "-" + check for name in DEVICES for check in
              ("slots", "menu-type", "api-definition", "tray", "source", "authority", "released")}
    CHECKS.update(name + "-conserved" for name in HELD)
    CHECKS.update(name + "-blocked" for name in HELD)
    CHECKS.add("gear-mirror-bind")
