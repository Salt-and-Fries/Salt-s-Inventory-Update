"""Real Draconic Evolution machines using the publisher's modular CodeChickenLib renderer."""

from . import fts, pack

MOD = "draconicevolution"
SCREEN = "com.brandon3055.draconicevolution.client.gui."
PROFILES = {
    "1.20.1": ("47.4.0", "3.1.2.621", "3.2.1.302", "4.4.0.528"),
    "1.21.1": ("atm10", "3.1.4.633", "3.2.1.309", "4.6.1.529"),
}
FORGE = (
    {"project":223565,"file":6793843,"path":"mods/Draconic-Evolution-1.20.1-3.1.2.621-universal.jar","size":5934411,"sha512":"202d3a0147f7a0614ab1fabf7c5795451f0f2fef91cf1cbd6dff3447c3d41ce8a62a43d8e8836ba80ef76752c46851f03390c32dee6a7a073803ebea8e5aec9a"},
    {"project":231382,"file":5422013,"path":"mods/BrandonsCore-1.20.1-3.2.1.302-universal.jar","size":1358270,"sha512":"5cdf22a6343dcc5c3e59d622344120e4314cce0be98ee9c865c69c333b8bd449812de380b8142065ab7bf873a51607995b5f2d83f69212f285f14f774ea16d8a"},
    {"project":242818,"file":8491810,"path":"mods/CodeChickenLib-1.20.1-4.4.0.528-universal.jar","size":1473536,"sha512":"ad518e3f169cbab5ba1aa421a12b8eed51ffffac7371722f20c6e5d8a042e5f16a466524f8cebef889ce84bf479d0a71e28e23d1a1d1a41d95dcefde18813782"},
)

# Each machine is opened by a real use on its block. Both gates and both
# detectors share menu types. A stabilizer is the native reactor access point.
MACHINES = {
    "generator": ("generator", 40),
    "grinder": ("grinder", 38),
    "disenchanter": ("disenchanter", 43),
    "crafting_core": ("fusion_crafting_core", 43),
    "energy_transfuser": ("energy_transfuser", 45),
    # Neo exposes ten positions in the crafting wrapper, Forge exposes nine.
    # Both include a dedicated result slot, 260 storage slots, five inputs and a capacitor.
    "draconium_chest": ("draconium_chest", 313),
    "celestial_manipulator": ("celestial_manipulator", 0),
    "energy_core": ("energy_core", 36),
    "flux_gate": ("flow_gate", 36),
    "fluid_gate": ("flow_gate", 36),
    "entity_detector": ("entity_detector", 36),
    "entity_detector_advanced": ("entity_detector", 36),
    "reactor_stabilizer": ("reactor", 42),
}
BLOCKS = {"de-" + name: MOD + ":" + name for name in MACHINES}
GEAR = {
    "de-toolConfig": ("modular.itemconfig.ConfigurableItem", MOD + ":wyvern_pickaxe", MOD + ":configurable_item", 41),
    "de-toolModules": ("modular.ModularItem", MOD + ":wyvern_pickaxe", MOD + ":modular_item", 41),
    "de-dislocatorGui": ("Dislocator", MOD + ":advanced_dislocator", "", 0),
}
FUSION = ("de-fusion-ready", "de-fusion-started", "de-fusion-half", "de-fusion-finished")
FRAMES = set(BLOCKS) | set(GEAR)
CHECKS = {name + "-owner" for name in BLOCKS} | {name + "-return" for name in FRAMES}


def menu(label, version):
    name, count = MACHINES[label.removeprefix("de-")]
    if name == "draconium_chest" and version == "1.20.1":
        count = 312
    return MOD + ":" + name, count


def screen(label):
    name, _ = MACHINES[label.removeprefix("de-")]
    return SCREEN + "".join(part.title() for part in name.split("_")) + "Gui$Screen"


def stage(version, game):
    source, de, brandons, ccl = PROFILES[version]
    if source == "atm10":
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        files = [next(f for f in lock["files"] if f["project"] == project) for project in (223565, 231382, 242818, 238222, 1689768)]
    else:
        runtime = source
        files = [*FORGE, *(record for record in fts.pins(version) if record["project"] in (238222, 1689768))]
    jei = {key: fts.PROFILES[version][1][key] for key in ("jei", "mezz_config")}
    for record in files:
        pack.download(record, game)
    return runtime, {MOD: de, "brandonscore": brandons, "codechickenlib": ccl, **jei}, {"source": source, "files": files}
