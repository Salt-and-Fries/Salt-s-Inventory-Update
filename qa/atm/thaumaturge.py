"""Thaumaturge stations using the audited 1.21.1 port and the ATM11 release."""
from . import ftb, pack, scans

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


MACHINES = {
    "construct-turret": ("turret_basic", "construct.TurretBasic"),
    "construct-advanced": ("turret_advanced", "construct.TurretAdvanced"),
    "construct-block": ("arcane_bore", "construct.ArcaneBore"),
    "construct-rail": ("arcane_bore", "construct.ArcaneBore"),
    "construct-pech": ("pech", "Pech"),
}
TARGETS = {f"construct-target-{row}" for row in range(4)}


class Constructs:
    PROFILES = scans.PROFILES
    stage = staticmethod(scans.stage)
    FRAMES = set(MACHINES) | {name + "-loaded" for name in MACHINES} | TARGETS
    CHECKS = {name + "-" + suffix for name in MACHINES for suffix in
              ("menu-type", "api-definition", "tray", "owner", "authority", "returned", "retired")}
    CHECKS.update(name + "-server" for name in TARGETS)
    CHECKS.update(name + "-expired" for name in MACHINES if name != "construct-pech")
    CHECKS.update(("construct-trade", "construct-paid"))


class Bell:
    PROFILES = scans.PROFILES
    stage = staticmethod(scans.stage)
    SEAL = {"bell-seal", "bell-hover", "bell-priority", "bell-up", "bell-filter", "bell-ghost", "bell-clear"}
    STOCK = {"bell-stock", "bell-find", "bell-select"}
    FRAMES = SEAL | STOCK
    CHECKS = FRAMES | {"bell-copy", "bell-clear-server", "bell-ghost-server", "bell-queued", "bell-select"}
    CHECKS.update(name + "-" + suffix for name in ("bell-seal", "bell-stock")
                  for suffix in ("menu-type", "api-definition", "virtual", "tray", "close"))


class Codex:
    PROFILES = scans.PROFILES
    BROWSER = PREFIX + "research.ThaumonomiconBrowserScreen"
    VIEWERS = dict.fromkeys(("codex-book", "codex-search", "codex-shortcut"), BROWSER)
    VIEWERS["codex-entry"] = PREFIX + "research.EntryDetailScreen"
    VIEWERS["codex-editor"] = PREFIX + "casters.focal.FocalManipulatorScreen"
    VIEWERS.update(dict.fromkeys(("codex-inventory", "codex-return"), "net.minecraft.client.gui.screens.inventory.InventoryScreen"))
    HUD = {"codex-radial", "codex-selected", "codex-removed"}
    FRAMES = set(VIEWERS) | HUD
    CHECKS = FRAMES | {"codex-blocked", "codex-selected-server", "codex-removed-server", "codex-editor-close"}

    @staticmethod
    def stage(version, game):
        runtime, expected, receipt = scans.stage(version, game)
        releases = ftb.PROFILES[version][1]
        pins = {entry["project"]: entry for entry in pack.read_lock(scans.PROFILES[version])["files"]}
        for project, mod in ((419699, "architectury"), (404465, "ftblibrary")):
            if mod in releases:
                expected[mod] = releases[mod]
                pack.download(pins[project], game)
                receipt["files"].append(pins[project])
        return runtime, expected, receipt
