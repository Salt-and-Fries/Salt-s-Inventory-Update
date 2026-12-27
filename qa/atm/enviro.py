"""ValkyrieLib machines, the two menu-backed tools and Environmental Tech controllers."""
from . import pack

PROFILES = {"1.20.1": ("47.4.0", "3.2.1", "3.3.1"), "1.21.1": ("atm10", "3.2.2", "3.3.2")}
FORGE = [
    {"project": 245480, "file": 9514267, "path": "mods/valkyrielib-neoforge-1.20.1-3.2.1.jar", "size": 1403855,
     "sha512": "d60d8ac5c2f79e815422f453e84dc43a81860d66968b1fdb1dc6bad3c74cef7df6eba6849c389ce66d989ac5da136b10f736b1556f5522b09d8d733350608de9"},
    {"project": 345795, "file": 9514272, "path": "mods/envirocore-neoforge-1.20.1-3.2.1.jar", "size": 1229621,
     "sha512": "f375a863f29c4608fb0553593d6dd4b89ffb5ae2eaa7d6a43576a200439e5f71425deb73acd2bca53da1609c32dd3b170f44682a4337731bb54174bdd873f995"},
    {"project": 245453, "file": 9514273, "path": "mods/envirotech-neoforge-1.20.1-3.3.1.jar", "size": 285587,
     "sha512": "8685164d6ca716f66219e9155c6ac4dd38efff645c43de831d10cd63ed5003dbc4e284bf50abd6081f7d05a8417a0094cf8c24b55530ccd4f7777127a8d29b93"},
]
MACHINES = {
    "assembler": ("assembler.ui.AssemblerGui", 46),
    # ECMachinesModule only attaches these three children. The published
    # Crusher, Crystallizer and Solar Distiller classes have no registrations.
    "lens_grinder": ("lens_grinder.ui.LensGrinderGui", 38),
    "memory_programmer": ("mem_progrm.ui.client.MemProgrmGui", 38),
}
BLOCKS = {"ecore-" + name: "envirocore:" + name for name in MACHINES}
TIERS = ("litherite", "erodium", "kyronite", "pladium", "ionite", "aethium", "nanorite", "xerothium")
MINERS = {"etech-miner-" + tier: f"envirotech:{tier}_void_miner_ccu" for tier in TIERS}
BLOCKS.update(MINERS)
ITEMS = {"ecore-rgb": "envirocore:rgb_controller", "vlib-tablet": "valkyrielib:info_tablet"}
ROUTES = {"ecore-" + name: ("envirocore:" + name, "com.valoryk.envirocore.m_machines.m_" + screen, slots)
          for name, (screen, slots) in MACHINES.items()}
ROUTES.update(dict.fromkeys(MINERS, ("envirotech:void_miner", "com.valoryk.envirotech.m_voidminer.ui.VoidMinerGUI", 37)))
ROUTES["ecore-rgb"] = (ITEMS["ecore-rgb"], "com.valoryk.envirocore.m_tools.m_rgb_controller.ui.client.RGBControllerGUI", 0)
ROUTES["vlib-tablet"] = (ITEMS["vlib-tablet"], "com.valoryk.vlib.core.infotablet.client.InfoTabletGui", 0)
DIALOGS = {miner + "-" + action: (miner, screen)
           for miner in MINERS
           for action, screen in (("auto", "com.valoryk.vlib.multiblock.ui.client.ControllerAutoGui"),
                                  ("drops", "com.valoryk.envirotech.m_voidminer.ui.VoidMinerDropGUI"))}
FRAMES = set(ROUTES) | DIALOGS.keys()
CHECKS = {label + "-" + phase for label in BLOCKS for phase in ("layout", "captured-session", "session-closed")}
CHECKS.update(label + "-" + phase for label in ITEMS for phase in ("standalone", "return"))
CHECKS.update(name + "-owner" for name in DIALOGS)
for machine in MACHINES:
    label = "ecore-" + machine
    FRAMES.add(label + "-sides")
    CHECKS.update({label + "-direction-server", label + "-slots-restored"})
    if machine != "assembler":
        FRAMES.add(label + "-category")
        CHECKS.update({label + "-row", label + "-category-row"})
    for control in (["size"] if machine == "assembler" else ["mode", "recipe"]):
        FRAMES.add(label + "-" + control)
        CHECKS.add(label + "-" + control + "-server")


def stage(version, game):
    source, common, tech = PROFILES[version]
    if source == "atm10":
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        files = [next(item for item in lock["files"] if item["project"] == row["project"]) for row in FORGE]
    else:
        # The 1.20.1 publisher jars declare Forge 47.1 or later despite their filenames.
        runtime, files = source, FORGE
    for record in files:
        pack.download(record, game)
    return runtime, {"valkyrielib": common, "envirocore": common, "envirotech": tech}, {"source": source, "files": files}
