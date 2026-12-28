"""Steve's Carts, PolyLib and Architectury on both supported loader lines."""

from . import forge, pack


PROFILES = ("1.20.1", "1.21.1")
MOD = "stevescarts"
SCREEN = "vswe.stevescarts.client.guis."
FORGE = (
    (551524, 8221630, "stevescarts-1.20.1-1.1.21.jar", 2116610,
     "67c8271ac2d8d04c24f9fee37348d6bfa8b06275e1de758d091cb609d43cf23f"
     "121a171ee3981b2a0d66539428954043d46fa3a5da329daf5efa6744f3d049f5"),
    (576589, 5350440, "polylib-forge-2000.0.3-build.143.jar", 1343694,
     "1ffce7fff08e63002effa2b8fe4aa63e1efe2717ed062644693c084194610cd2"
     "4e3001e2b81824c218380c5bd5c7bd78de99882bac35c325879c1fa1f09c5c00"),
    forge.ARCHITECTURY,
)
STATIONS = {
    "assembler": ("blockcartassembler", "cart_assembler"),
    "cargo": ("blockcargomanager", "cargo_manager"),
    "liquid": ("blockliquidmanager", "cargo_liquid"),
    "modules": ("upgrade_module_input", "upgrade"),
    "engine": ("upgrade_generic_engine", "upgrade"),
    "thermal": ("upgrade_thermal_engine", "upgrade"),
    "activator": ("blockactivator", "activator"),
    "distributor": ("blockdistributor", "distributor"),
}
ROUTES = {"sc-" + key: (MOD + ":" + block, MOD + ":" + menu) for key, (block, menu) in STATIONS.items()}
DASHBOARDS = {"sc-activator", "sc-distributor"}
CART = "sc-minecart"
FREIGHT = "sc-freight"
TRIP = {"sc-wheel", "sc-bottom", "sc-freight-move", "sc-top"}


def stage(mc, game):
    if mc == "1.20.1":
        source, loader = "forge", "47.4.0"
        pins = [{"project": project, "file": file, "path": "mods/" + name, "size": size, "sha512": digest}
                for project, file, name, size, digest in FORGE]
        required = {MOD: "1.20.1-1.1.21", "polylib": "2000.0.3-build.143", "architectury": "9.2.14"}
    else:
        source = "atm10"
        lock = pack.read_lock(source)
        loader = lock["neoforge"]
        index = {entry["project"]: entry for entry in lock["files"]}
        pins = [index[project] for project, *_ in FORGE]
        required = {MOD: "1.2.18", "polylib": "2100.1.0-build.183", "architectury": "13.0.12"}
    for pin in pins:
        pack.download(pin, game)
    return loader, required, {"source": source, "files": pins}
