"""Silent Gear machinery and portable books, with the matching Gems and Silent Lib releases."""
from . import pack, relics


PACKS = {"1.21.1": "atm10", "26.1.2": "atm11"}
RUNTIME = {"1.20.1": "47.4.0", "1.21.11": "21.11.42", "26.2": "26.2.0.90", "26.3": "26.3.0.115"}
PROFILES = (*PACKS, *RUNTIME)
PROJECTS = {"silentgear": 297039, "silentlib": 242998, "silentgems": 220311}
PINS = {
    "1.20.1": (
        (10126866, "silent-gear-1.20.1-3.6.8.jar", 2778770,
         "cb6b2158bbd91df7b861b028f6766eaaa0214c3cb86184a7eea8b0e13c8ed1b2"
         "9dc74eefb35a889b67067d3698ede22bdc3854933ca1975db3b2efed7f643911"),
        (4585754, "silent-lib-1.20.1-8.0.0.jar", 225949,
         "f163c5fdd42b7506f8181ef4f5f4a0a7f2b6e53754e0dbf415565094e75f53e7"
         "4463c6ffd9f87863f3e674362c316ca46342bbdc15816bc1eef457693b41bbb9"),
        (5193708, "silents-gems-1.20.1-4.7.0.jar", 999005,
         "127c8f20ed8b7303d52a028a07bb904c8cc5049a957a5c62ab815cc9dca1728e"
         "e590af03ded89e34d63a418dec14e14565a67c55c1827d1546ed81759678ed96"),
    ),
    "1.21.11": (
        (7777539, "silent-gear-1.21.11-neoforge-4.1.6.1.jar", 3048172,
         "67498b7869252743ef5d40ed9020d62ed5ef1e9e5dbfe3e91dfae52cd04391ef"
         "58b89bc5751b86f8d7d7fc4ac0d9a1c22604ed794be07ce9756f6ba99dcd09d5"),
        (7696645, "silent-lib-1.21.11-neoforge-11.1.1.jar", 157377,
         "36343ad866f0624bc5f9ae83652526eaf66fc719f32de7ec1bcbccbc00db89fa"
         "20d5879ed648c1f5104dcb1968b22cadbf5c9c0b76480fdac4db902f810d6a9b"),
        (7678799, "silentgems-1.21.11-neoforge-5.1.3.jar", 1480506,
         "793a8d42835cbcc0c0784f3c99c629ed2461cb0cf34f3d8a209ee9826d20c27b"
         "e1d693d75edb3fe73beb4268e0dede83c0c3e5b4c4f980ce1850a9a694ea6217"),
    ),
    "26.2": (
        (9754230, "silent-gear-26.2-neoforge-4.3.1.jar", 3278228,
         "9ae3fa5c2665f0d20e3711e638c818b6626313f0b557cab13cd2a4cc2a59a76f"
         "5ee04f80635d1b842a8600d153b48a14e667d46713536c9911546fd7e6aadcef"),
        (9241030, "silent-lib-26.2-neoforge-12.0.0.jar", 285026,
         "16f12b1b4c9cfa485b2939063056255a7efe03829adc10e79afa6b922489da0c"
         "f7e1ee41be8ed3b55ef1d720f0fc55125befc7be36f37cbe27bd08ec18cc8d34"),
        (9242363, "silentgems-26.2-neoforge-5.2.0.jar", 1480376,
         "8e2505f9b713e53ea8926e443e1e36ef899e47aa1f6b6603dac5aa3766e922e7"
         "340eb8a3639609991d7bb89acebde09227b007b63e5f1937a8af00976f3e9903"),
    ),
    "26.3": (
        (10096510, "silent-gear-26.3-neoforge-4.4.4.jar", 3380338,
         "5c241d355ebc7d4b8b530c1d7886ffc26b7bb6dcd3704ce2a8d6e272f0f3d38a"
         "6cc757e35e3e7bc8c4bac55dcf4ec5798931ed207d55b71122418a11094b5953"),
        (9827923, "silent-lib-26.3-neoforge-13.0.0.jar", 282582,
         "7b4ec84d882e81dfca13f6e58e11926ca099373fe45c7aab08482c655e96e172"
         "761979f5f98f277be5dec66b348f52568710a181032ed24964aed2e243682977"),
        (9871346, "silentgems-26.3-neoforge-5.3.0.jar", 1462787,
         "8d1b35001fed06a5a38242a124f18a4e2140f7f21e8348391d0aca903a46b971"
         "6ba54a2cb8368ed353e8efeb431bb31ad5a094cf08b786f0b38c790dc09c0e0f"),
    ),
}

ROOT = "net.silentchaos512.gear."
PREFIX = "silentgear:"
BOOK = "silent-held-blueprint_book"
WORK = ("silent-material_grader", "silent-metal_press", "silent-starlight_charger", "silent-salvager")
SCREENS = {"material_grader": "grader.Grader", "metal_press": "press.MetalPress",
           "salvager": "salvager.Salvager", "paint_mixer": "paintmixer.PaintMixer"}
ALLOYS = ("recrystallizer", "refabricator", "crude_mixer", "super_mixer")


def blocks(version):
    names = ["material_grader", "metal_press", "starlight_charger", "salvager"]
    if version == "1.20.1":
        names.extend(("metal_alloyer", "recrystallizer", "refabricator"))
    else:
        names.extend(("alloy_forge", *ALLOYS))
        if version != "1.21.11":
            names.append("paint_mixer")
    return {"silent-" + name: PREFIX + name for name in names}


def items(version):
    pages = {BOOK: PREFIX + "blueprint_book"}
    if version == "1.20.1":
        pages.update({"silent-held-" + name: "silentgems:" + name for name in ("flower_basket", "gem_bag")})
    return pages


def controls(version):
    return {label for label in blocks(version) if label.removeprefix("silent-") in
            ("metal_alloyer", "alloy_forge", "paint_mixer", *ALLOYS)}


def states(version):
    """Additional screenshots and the block or item route that owns each one."""
    frames = {label + "-off": label for label in controls(version)}
    frames.update({label + suffix: label for label in WORK for suffix in ("-work", "-done")})
    frames["silent-starlight_charger-unformed"] = "silent-starlight_charger"
    frames[BOOK + "-selected"] = BOOK
    frames.update({label + "-loaded": label for label in items(version).keys() - {BOOK}})
    return frames


def menu(source):
    return PREFIX + "metal_alloyer" if source == PREFIX + "alloy_forge" else source


def screen(source, version):
    if source.startswith("silentgems:"):
        return "net.silentchaos512.gems.item.container.GemContainerScreen"
    name = source.removeprefix(PREFIX)
    if name == "blueprint_book":
        return ROOT + "item.blueprint.book.BlueprintBookContainerScreen"
    if name == "starlight_charger":
        kind = "charger.Charger" if version == "1.20.1" else "charger.ChargerContainer"
    elif name in SCREENS:
        kind = SCREENS[name]
    else:
        package = "compounder." if version == "1.20.1" else "alloymaker.screen."
        kind = package + name.title().replace("_", "")
    return ROOT + "block." + kind + "Screen"


def stage(version, game):
    if version in PACKS:
        lock = pack.read_lock(PACKS[version])
        runtime = lock["neoforge"]
        entries = {pin["project"]: pin for pin in lock["files"]}
    else:
        runtime = RUNTIME[version]
        entries = {project: {"project": project, "file": file, "path": "mods/" + name,
                             "size": size, "sha512": digest}
                   for project, (file, name, size, digest) in zip(PROJECTS.values(), PINS[version], strict=True)}
    files, expected = [], {}
    if version == "1.20.1":
        # Forge scans publisher method signatures for game tests, resolving ICurio on startup.
        curios = next(pin for pin in relics.FORGE if pin["project"] == 309927)
        pack.download(curios, game)
        files.append(curios)
        expected["curios"] = "5.14.1+1.20.1"
    for mod, project in PROJECTS.items():
        pin = entries[project]
        pack.download(pin, game)
        files.append(pin)
        expected[mod] = pin["path"].removesuffix(".jar").rsplit("-", 1)[-1]
    return runtime, expected, {"source": PACKS.get(version, "silent"), "files": files}
