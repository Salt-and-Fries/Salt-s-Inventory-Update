"""Publisher machines, Cucumber and the packs' exact Agradditions builds."""

from . import pack

AGRICULTURE = "mysticalagriculture"
AUTOMATION = "mysticalautomation"
PROFILES = ("1.20.1", "1.21.1", "26.1.2")
LEGACY = "mystical-inferium_furnace"
REPROCESSOR = "mystical-seed_reprocessor"
AGRICULTURE_SLOTS = {"tinkering_table": 43, "enchanter": 40, "seed_reprocessor": 40, "soul_extractor": 40,
                     "harvester": 53, "soulium_spawner": 39, "inferium_furnace": 39, "furnace": 40, "ore_infuser": 41}
AUTOMATION_SLOTS = {"infuser": 46, "crafter": 58, "farmer": 50, "fertilizer": 46,
                    "infusion_altarnator": 58, "awakening_altarnator": 58, "enchanternator": 46}
FORGE = [
    {"project": 272335, "file": 7180783, "path": "mods/Cucumber-1.20.1-7.0.16.jar",
     "size": 271462, "sha512": "4b68f300df40e2243a76b80c6a8dff2ed6af01a33e058f1f0e79690ffebea35b"
                               "020d323fe478c4e41516330c7650cb9b1b713d132ed0de63f96e4787da43a7f5"},
    {"project": 246640, "file": 8034376, "path": "mods/MysticalAgriculture-1.20.1-7.0.24.jar",
     "size": 2372822, "sha512": "f4f24e48b0e342c7cb0c89e340d3338dbabee25ac0669b7157d8628f77e13e9e"
                                "918ceb187ade7ad0aa93ccdbf0e4a4f9e0e2a6fee9e4e00398d3250e4b3e393b"}
]
# ATM10 omits this add-on. Cover its separate published port on the same base release.
PORT = {"project": 1265613, "file": 9455010, "path": "mods/MysticalAutomation-1.21.1-1.0.9.jar",
        "size": 281665, "sha512": "dd62816e56a41841b2d6dd71ecf5b7a524a1ec868cd578d63fb9801096602311"
                                  "8c91b2daf1633f8e12ff134cc7120354678febf90272a1833ac9a7f68c2714e9"}


def blocks(version):
    routes = {name: AGRICULTURE for name in AGRICULTURE_SLOTS}
    del routes["furnace" if version == "1.20.1" else "inferium_furnace"]
    if version != "26.1.2":
        del routes["ore_infuser"]
    if version != "1.20.1":
        routes.update(dict.fromkeys(AUTOMATION_SLOTS, AUTOMATION))
    return {"mystical-" + path: mod + ":" + path for path, mod in routes.items()}


def frames(label):
    name = label.split("-")[1]
    names = []
    if name in ("infuser", "enchanternator"):
        names.extend((label + "-selected", label + "-reset"))
    if name in ("tinkering_table", "crafter", "infusion_altarnator", "awakening_altarnator", "enchanternator"):
        names.extend((label + "-loaded", label + "-cleared"))
        if name != "tinkering_table":
            names.append(label + "-output")
    if name == "infuser":
        names.append(label + "-output")
    if name == "farmer":
        names.extend((label + "-output-first", label + "-output-last"))
    if name == "tinkering_table":
        names.extend(label + "-" + state for state in ("augmented", "stored", "restored", "detached"))
    if name in ("seed_reprocessor", "crafter"):
        names.extend(label + "-" + stage for stage in ("stock", "running", "finished", "collected"))
    if name == "crafter":
        names.append(label + "-jei-preview")
    return names


def screen(block):
    mod, name = block.split(":")
    if name == "inferium_furnace":
        return "net.minecraft.client.gui.screens.inventory.FurnaceScreen"
    name = {"seed_reprocessor": "reprocessor", "furnace": "essence_furnace"}.get(name, name)
    return f"com.blakebr0.{mod}.client.screen." + name.title().replace("_", "") + "Screen"


def stage(version, game):
    if version == "1.20.1":
        source, runtime, files = "forge", "47.4.0", FORGE
        expected = {"cucumber": "7.0.16", AGRICULTURE: "7.0.24"}
    else:
        ten = version == "1.21.1"
        source = "atm10" if ten else "atm11"
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        pins = {entry["project"]: entry for entry in lock["files"]}
        files = [pins[272335], pins[246640], pins[256247], PORT if ten else pins[1265613]]
        expected = {"cucumber": "8.0.16" if ten else "9.0.8", AGRICULTURE: "8.0.30" if ten else "9.0.12",
                    "mysticalagradditions": "8.0.16" if ten else "9.0.5", AUTOMATION: "1.0.9" if ten else "2.0.8"}
    for entry in files:
        pack.download(entry, game)
    return runtime, expected, {"source": source, "files": files}
