"""Exercise an actual client script on the releases predating ATM10's fission scene."""
from . import catalogfiles, create, forge, kubejs, pack, scriptmenus

PROFILES = ("1.20.1",)
FRAMES = set()  # The scene and hover frames are checked by createfly.ponder_scenes.
CHECKS = {"script-ponder-open", "script-ponder-close"}


def configure(game):
    folder = game / "kubejs/client_scripts"
    folder.mkdir(parents=True, exist_ok=True)
    (folder / "siu.js").write_text("""Ponder.registry(event => {
    event.create("minecraft:diamond").scene("siu_sample", "A scripted sample", (scene, util) => {
        scene.showBasePlate()
        scene.idle(10)
        scene.text(80, "A diamond opens this guide.")
        scene.idle(100)
    })
})
""", encoding="utf8")


def addon(mc, loader):
    pin, = catalogfiles.inputs(mc, loader, {"ponder-kjs": "ponderjs"}, {}, ("Native",))
    return pin


def fabric_pins(mc):
    return [create.AQUATIC_FABRIC, *scriptmenus.fabric_pins(mc), addon(mc, "fabric")]


def stage(mc, game):
    runtime, expected, mods = create.stage(mc, game)
    pin = addon(mc, "forge")
    sources = kubejs.runtime(mc, expected)
    sources.append(dict(file=int(pin["version_id"]), project=int(pin["project_id"]), path="mods/" + pin["filename"],
                        size=pin["size"], sha512=pin["sha512"]))
    for source in sources:
        pack.download(source, game)
    expected["ponderjs"] = "2.1.0"
    return runtime, expected, {"artifacts": forge.artifacts(game, mods["files"] + sources)}
