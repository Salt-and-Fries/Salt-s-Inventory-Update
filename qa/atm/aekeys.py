"""Original chemical/source cell and Warden Soul catalog renderers on their real AE networks."""
from . import ae2, fabric, forge, pack

CHEMICAL = 574300
ARS = 905641
SOULS = 1143614
FORGE = (
    (574300, 7244744, "Applied-Mekanistics-1.4.3.jar", 185707,
     "20db7dca0545a86351627a11b0d6fea0b687f2cd0fac621378b84926196e363d"
     "4e42c7d90d40c6d57172dc1dcf5bb98195e25a2c0b90c648008690a759e2e1b5"),
    forge.MEKANISM,
    (905641, 5504444, "arseng-1.2.0.jar", 147418,
     "38a04730a9761664d765ad7ac32f41047827da7fd7569696187bc2e2205408ad"
     "8cba1aadf6c19e376cac411e42d02a106cec641c502bd6df67a5e19cde868a80"),
    (401955, 6688854, "ars_nouveau-1.20.1-4.12.7-all.jar", 12430237,
     "f3e3abf260fb3ef4c5b6b7324c055802135f82f4c550986f4e93b1a186c9b495"
     "cd8b6396ed89ab088b95e6176c0b9e290ccc69a528c521cd1bff19935ac36836"),
)
MODERN = (
    (1143614, 10286349, "soulplied_energistics-26.1.2-1.0.3.jar", 26826,
     "be5e628862b12e72f44c1a297ab12fdb5ace244513e98e0a56aa8660ffb3e564"
     "71c24139bd492588803d611cf05bfe9fb161ddc4c79b7c8fce90e98a22f8af2a"),
    (266515, 10412926, "industrialforegoing-26.1.2-3.7.5.jar", 4833429,
     "ef411cab150c42ef2aa83d10fc7b92515a50eb84b82bd74aa2a1db996727aede"
     "b3648809b31da83248cd7593eb6534869e6395379251b353130edc9f6f047568"),
    (904394, 10285472, "industrial-foregoing-souls-26.1.2-1.10.7.jar", 136286,
     "30f0b659538c98397e9f7ba0b703630bfed4e4bb8af070a73d70e1cf3c8ea77f"
     "46ce7b04f10aaa1decb7964ca119d99b8423c396d80e3b4460457a12b3c1c686"),
)
TERMINAL = "appeng.client.gui.me.common.MEStorageScreen"
ENCODER = "appeng.client.gui.me.items.PatternEncodingTermScreen"
RECIPES = ("ae2-crystal", "ae2-pellet", "ae2-substrate")
PATTERN = {label + suffix: screen for label in RECIPES for suffix, screen in (
    ("", ENCODER), ("-jei", "mezz.jei.gui.recipes.RecipesGui"), ("-encoded", ENCODER))}


def items(mc):
    selected = {}
    if mc != "26.1.2":
        selected["ae2-chemical"] = ("appmek:portable_chemical_storage_cell_1k" if mc == "1.20.1"
                                    else "appmek:portable_chemical_cell_1k")
        selected["ae2-source"] = "arseng:portable_source_cell_1k"
    if mc != "1.20.1":
        selected["ae2-souls"] = "ae2:terminal"
    return selected


def menus(mc):
    return {"ae2-chemical": "ae2:portable_chemical_cell" if mc == "1.20.1" else "appmek:portable_chemical_cell",
            "ae2-source": "ae2:portable_fluid_cell", "ae2-souls": "ae2:item_terminal"}


def transfers(mc):
    return {label + "-" + action: label for label in items(mc)
            for action in (("reject-fill", "reject-drain") if label == "ae2-souls" else ("fill", "drain"))}


def checks(mc):
    expected = {label + "-" + check for label in items(mc) for check in ("item-menu", "key", "authority")}
    expected.update(label + "-authority" for label in transfers(mc))
    if "ae2-chemical" in items(mc):
        expected.update(label + "-" + step for label in RECIPES for step in ("target", "preview", "authority", "closed"))
    if "ae2-source" in items(mc):
        expected.update(("ae2-source-title", "ae2-source-localized"))
    return expected


def stage(mc, game):
    source, pins = ae2.PINS[mc]
    expected = {key: pins[key] for key in ("ae2", "guideme")}
    projects = [223794, 1173950]
    legacy, modern = mc == "1.20.1", mc == "26.1.2"
    if not modern:
        projects.extend((309927, 388172))
        expected.update(curios=pins["curios"], geckolib=pins["geckolib"],
                        appmek="1.4.3" if legacy else "1.6.3", mekanism="10.4.16" if legacy else "10.7.19",
                        arseng="1.2.0" if legacy else "2.1.1-beta", ars_nouveau="4.12.7" if legacy else "5.14.0")
    if not legacy:
        projects.append(287342)
        expected.update(soulplied_energistics="1.0.3", titanium="4.0.19" if modern else "4.0.57",
                        industrialforegoing="26.1.2-3.7.5" if modern else "1.21-3.6.40", industrialforegoingsouls="1.10.7")
    if legacy:
        expected.update(jei="15.20.0.127")
        runtime = "47.4.0"
        inputs = [pin for pin in ae2.FORGE_FILES if pin[0] in projects]
        files = []
    else:
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        if not modern:
            projects.extend((CHEMICAL, 268560, ARS, 401955, SOULS, 904394, 266515, 238222, 1689768, 1074338))
            expected.update({key: pins[key] for key in ("jei", "mezz_config", "ae2jeiintegration")})
        by_project = {entry["project"]: entry for entry in lock["files"]}
        files = [by_project[project] for project in projects]
        inputs = []
    inputs.extend(FORGE if legacy else MODERN if modern else ())
    files.extend(dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)
                 for project, file, name, size, digest in inputs)
    for item in files:
        pack.download(item, game)
    receipt = {"source": source, "files": files}
    if legacy:
        receipt["artifacts"] = [fabric.artifact(forge.JEI, game)]
    return runtime, expected, receipt
