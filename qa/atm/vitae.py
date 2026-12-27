"""Neo Vitae block and held-item routes with the pack's two required libraries."""
from . import pack

PROFILES = ("1.21.1", "26.1.2", "26.3")
PACKAGE = "com.breakinblocks.neovitae.client.screen."
BLOCKS = {"nv-" + name: "neovitae:" + name for name in (
    "alternator", "athanor", "teleposer", "tabula_vitae", "hellfire_forge", "sanguine_crafter",
    "input_routing_node", "output_routing_node", "omni_routing_node", "master_routing_node",
    "dungeon_seal", "spirit_cache")}
ITEMS = {"nv-" + name: "neovitae:" + name for name in (
    "experience_tome", "sigil_holding", "ritual_diviner", "ritual_ledger", "training_bracelet")}
FRAMES = set(BLOCKS) | set(ITEMS)
SELECTORS = {"nv-alternator", "nv-dungeon_seal"} | (set(ITEMS) - {"nv-sigil_holding"})
CHECKS = {label + "-" + suffix for label in set(BLOCKS) - SELECTORS
          for suffix in ("menu-type", "api-definition", "captured-session", "session-closed", "inventory", "slot-count", "layout")}
CHECKS.update(label + "-" + suffix for label in SELECTORS for suffix in ("native", "closed"))
CHECKS.update("nv-" + kind + "_routing_node-authority" for kind in ("input", "output", "omni"))
CHECKS.update("nv-sigil_holding-" + suffix for suffix in ("cells", "layout", "menu-type", "captured-session", "client-lock",
                                                         "server-lock", "released", "session-closed"))
CHECKS.update({"nv-picker-layout", "nv-return-layout", "nv-any-authority", "nv-filter-copied", "nv-filter-cleared",
               "nv-template-copied", "nv-template-cleared", "nv-fluid-tab", "nv-fluid-authority", "nv-fluid-cleared"})
BROWSER = {"nv-filter-jei", "nv-template-jei", "nv-fluid-jei"}
FRAMES.update(label + suffix for label in BROWSER for suffix in ("-drag", "-applied"))
FRAMES.update({"nv-transfer", "nv-transfer-filled"})
CHECKS.update(label + suffix for label in BROWSER for suffix in ("-cancelled", "-server", "-cleared"))
CHECKS.update({"nv-filter-jei-click", "nv-template-jei-click", "nv-transfer-target", "nv-transfer-authority"})
LIBRARIES_263 = [
    {"project": 388172, "file": 8945638, "path": "mods/geckolib-neoforge-26.3-5.5.7.jar",
     "size": 1159026, "sha512": "24a607529f57841a12d90d653a7823acf9a13284cb4631c9ee4c017bcba062e8"
                            "1cb8a7db8933112d9349dd05765333d54c90c9dde8feae3d2590f417201a3220"},
    {"project": 538392, "file": 10120974, "path": "mods/modonomicon-26.3-neoforge-2.26.0.jar",
     "size": 3546696, "sha512": "d42a71ec67562e4708b71e2493efe343c51b6eeeca990fdbbb2281a656ccd9f2"
                            "c2fdb47a9f4f113ceb27f00adfaf07e0e8e794084d73ff50e1f74b13a993db80"},
]
PINS = [
    *LIBRARIES_263,
    {"project": 1404763, "file": 10431864, "path": "mods/neovitae-26.3-1.1.60.jar",
     "size": 13406966, "sha512": "906655d3a76f7e6b12dce7ba8cbb9f252fea46ef4d1929ca9d921163b7436521"
                             "74143afab69b39364ce7b998d430b8334c579a740af87c3600a37bc12efbd3ca"},
]


def route(label):
    key = label.removeprefix("nv-")
    if key in {"input_routing_node", "output_routing_node", "omni_routing_node"}:
        key = "routing_node"
    if key == "training_bracelet":
        key = "trainer"
    menu = "arc_menu" if key == "athanor" else key
    return "neovitae:" + menu, PACKAGE + "".join(part.title() for part in key.split("_")) + "Screen"


def stage(version, game):
    runtime, files = "26.3.0.119", PINS
    if version != "26.3":
        lock = pack.read_lock("atm10" if version == "1.21.1" else "atm11")
        runtime = lock["neoforge"]
        pins = {entry["project"]: entry for entry in lock["files"]}
        files = [pins[project] for project in (1404763, 538392, 388172)]
    for pin in files:
        pack.download(pin, game)
    expected = {"neovitae": "1.1.60", "modonomicon": "1.123.4" if version == "1.21.1" else "2.26.0",
                "geckolib": dict(zip(PROFILES, ("4.9.6", "5.5.3", "5.5.7")))[version]}
    return runtime, expected, {"files": files}
