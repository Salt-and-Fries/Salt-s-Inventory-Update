"""Industrial Foregoing machines and Souls extension on the same Titanium host."""
from . import drawers, pack


MOD = "industrialforegoing"
SOULS = "industrialforegoingsouls"
CHAMBER = "industrial-dissolution_chamber"
INFINITY = {"infinity-" + tool: MOD + ":infinity_" + tool
            for tool in ("drill", "hammer", "saw", "launcher", "trident", "nuke", "backpack")}
CHARGING = {label + suffix: INFINITY[label] for label in ("infinity-drill", "infinity-backpack")
            for suffix in ("-paused", "-restored")}
PORTABLE_FRAMES = CHARGING | {"infinity-backpack-filled": INFINITY["infinity-backpack"]}
PLACED = dict.fromkeys(("infinity-placed", "infinity-placed-paused", "infinity-placed-restored"),
                       MOD + ":infinity_backpack_block")
TRANSPORT = {f"{family}-{part}": MOD + ":" + family for family, parts in (
    ("conveyor", ("splitting", "extraction", "insertion", "detector", "bouncing", "dropping", "blinking")),
    ("transporter", ("item", "fluid", "world")),
) for part in parts}
TRANSPORT_CONTROLS = {label + "-" + control: TRANSPORT[label] for label, controls in (
    ("conveyor-splitting", ("increase", "decrease")),
    ("conveyor-extraction", ("ghost", "cleared")),
    ("transporter-item", ("whitelist", "regulate", "ghost", "cleared")),
) for control in controls}
DISPLAY_CONTROLS = {label + "-" + state: label
                    for label in ("industrial-simple_black_hole_unit", "industrial-simple_black_hole_tank")
                    for state in ("hide", "show")}


def transport_help(version):
    return {label + "-help": block for label, block in TRANSPORT.items()
            if version == "1.20.1" and label.startswith("transporter-")}


def reference_transport(version):
    frames = TRANSPORT | TRANSPORT_CONTROLS | transport_help(version)
    if version == "26.1.2":
        # IF 3.7.5 shows the old filter until the chunk is re-tracked.
        for label in ("transporter-item-ghost", "transporter-item-cleared"):
            block = frames.pop(label)
            frames[label + "-stale"] = frames[label + "-reloaded"] = block
    return frames


def transport_screen(block):
    family = block.split(":")[1]
    return "com.buuz135.industrial.gui." + family + ".Gui" + family.title()


# Lead with distinct panel geometries, including machines without an ordinary
# inventory. Keep the IF Souls tile in the same run as its parent.
MACHINES = (
    "dissolution_chamber", "fluid_extractor", "latex_processing_unit", "pitiful_generator",
    "plant_sower", "ore_laser_base", "fluid_laser_base", "material_stonework_factory",
    "enchantment_applicator", "potion_brewer", "dye_mixer", "hydroponic_bed", "infinity_charger",
    "bioreactor", "biofuel_generator", "mycelial_furnace", "mycelial_disenchantment",
    "mycelial_reactor", "animal_baby_separator", "animal_feeder", "animal_rancher",
    "block_breaker", "block_placer", "enchantment_extractor", "enchantment_factory",
    "enchantment_sorter", "fermentation_station", "fluid_collector", "fluid_placer",
    "fluid_sieving_machine", "laser_drill", "marine_fisher", "mechanical_dirt",
    "mob_crusher", "mob_detector", "mob_duplicator", "mob_slaughter_factory", "plant_fertilizer",
    "plant_gatherer", "resourceful_furnace", "sewage_composter", "sewer", "simulated_hydroponic_bed",
    "sludge_refiner", "spores_recreator", "stasis_chamber", "washing_factory", "water_condensator",
    "wither_builder",
)
# The other generators use MycelialGeneratorTile with different resource slots.
MYCELIAL = ("crimed", "culinary", "death", "ender", "explosive", "frosty", "halitosis", "magma",
            "meatallurgic", "netherstar", "pink", "potion", "rocket", "slimey")


def production(version):
    latex = "industrial-latex_processing_unit"
    soul = "industrial-soul_laser_base"
    controls = {latex + "-" + state: latex for state in ("filled", "running", "processed", "collected")}
    if version != "26.1.2":
        controls[latex + "-processing"] = latex
    controls.update({soul + "-" + state: soul for state in ("installed", "drilling", "stored", "returned")})
    return controls


def reference_frames(version):
    controls = frames(version)
    if version == "26.1.2":
        unit = "industrial-latex_processing_unit"
        controls.update({f"{unit}-tank-{i}-rejected": unit for i in range(5)})
    return controls


def frames(version):
    controls = {CHAMBER + suffix: CHAMBER for suffix in ("-redstone", "-sides", "-top", "-upgraded")}
    if version != "26.1.2":
        controls.update({CHAMBER + "-mifa-" + suffix: CHAMBER for suffix in ("upgraded", "tooltip")})
    if version != "1.20.1":
        for label in ("industrial-enchantment_factory", "industrial-enchantment_applicator"):
            controls[label + "-help"] = label
    else:
        controls.update(DISPLAY_CONTROLS)
    return controls | production(version)


def blocks(version):
    result = {"industrial-soul_laser_base": SOULS + ":soul_laser_base"}
    names = (*MACHINES, *("mycelial_" + kind for kind in MYCELIAL))
    if version == "1.20.1":
        names += ("black_hole_controller", "simple_black_hole_unit", "simple_black_hole_tank")
    result.update({"industrial-" + name: MOD + ":" + name for name in names})
    return result


DYSON = {"dyson-ejector": "dysoncubeproject:em_railejector_controller",
         "dyson-receiver": "dysoncubeproject:ray_receiver_controller"}
DYSON_STATES = {"dyson-working": "dyson-ejector", "dyson-launched": "dyson-ejector", "dyson-charged": "dyson-receiver"}
DYSON_WORLD = {"dyson-ejector-preview", "dyson-receiver-preview", "dyson-sky"}


def stage_dyson(game):
    # Both controllers use Titanium directly. Keep other Titanium consumers
    # out of this fixture so their initialization cannot mask a dependency.
    lock = pack.read_lock("atm10")
    files = [row for row in lock["files"] if row["project"] in (1345066, 287342)]
    if len(files) != 2:
        raise RuntimeError("Expected Dyson Cube Project and Titanium")
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], {"dysoncubeproject": "1.0.5", "titanium": "4.0.57"}, {"files": files}


def stage_machines(version, game):
    runtime, mods, receipt = stage(version, game)
    if version == "1.20.1":
        pin = {"project": 1086142, "file": 5849860, "path": "mods/mifa-forge-1.20.x-1.1.1.jar",
               "size": 76767,
               "sha512": "d8244361165908e0b2dece902b8aa8dbc562f745ba877e3c00a9cff4dde742ed"
                         "6c98190d4bfea1d5ea78b8b43678d29682d9e5b7c1cac9d34bb053a3c10877ba"}
        mods["mifa"] = "1.1.1"
    elif version == "1.21.1":
        pin, = [entry for entry in pack.read_lock("atm10")["files"] if entry["project"] == 1086142]
        mods["mifa"] = "2.1.0"
    else:
        return runtime, mods, receipt
    pack.download(pin, game)
    receipt["files"].append(pin)
    return runtime, mods, receipt


def stage(version, game):
    if version == "1.20.1":
        runtime = "47.4.0"
        mods = {MOD: "3.5.22", SOULS: "1.20.1-1.0.7", "titanium": "3.8.37"}
        files = [
            drawers.FORGE_TITANIUM,
            {"project": 266515, "file": 7949862, "path": "mods/industrial-foregoing-1.20.1-3.5.22.jar",
             "size": 4621983,
             "sha512": "e6942565c776f55e93f5d466886a66ef5744e3ddc4c0810c7daf396c6143f219"
                       "66679e06c947a9536af08886f4d44d00a8b36b1e58742241f732821595495447"},
            {"project": 904394, "file": 5240383, "path": "mods/industrial-foregoing-souls-1.20.1-1.0.7.jar",
             "size": 129510,
             "sha512": "29acdf567429b3aa4af19fe4f31547d31cef8b84592e60ecfe658130037e6f7a"
                       "4e7134a6be227a9a759e25393a655994b71011a13336f3132140ab64d31a746f"},
        ]
    elif version == "1.21.1":
        lock = pack.read_lock("atm10")
        runtime = lock["neoforge"]
        mods = {MOD: "1.21-3.6.40", SOULS: "1.10.7", "titanium": "4.0.57"}
        files = [entry for entry in lock["files"] if entry["project"] in (266515, 904394, 287342)]
    elif version == "26.1.2":
        # ATM11 supplies Titanium. Both optional beta releases are separate
        # upstream ports and are deliberately absent from the full pack test.
        lock = pack.read_lock("atm11")
        runtime = lock["neoforge"]
        mods = {MOD: "26.1.2-3.7.5", SOULS: "1.10.7", "titanium": "4.0.19"}
        titanium, = [entry for entry in lock["files"] if entry["project"] == 287342]
        files = [
            titanium,
            {"project": 266515, "file": 10412926, "path": "mods/industrialforegoing-26.1.2-3.7.5.jar",
             "size": 4833429,
             "sha512": "ef411cab150c42ef2aa83d10fc7b92515a50eb84b82bd74aa2a1db996727aede"
                       "b3648809b31da83248cd7593eb6534869e6395379251b353130edc9f6f047568"},
            {"project": 904394, "file": 10285472, "path": "mods/industrial-foregoing-souls-26.1.2-1.10.7.jar",
             "size": 136286,
             "sha512": "30f0b659538c98397e9f7ba0b703630bfed4e4bb8af070a73d70e1cf3c8ea77f"
                       "46ce7b04f10aaa1decb7964ca119d99b8423c396d80e3b4460457a12b3c1c686"},
        ]
    else:
        raise ValueError("Unknown Industrial Foregoing target " + version)
    if len(files) != 3:
        raise RuntimeError("Expected Industrial Foregoing, Souls and Titanium")
    for pin in files:
        pack.download(pin, game)
    return runtime, mods, {"files": files}
