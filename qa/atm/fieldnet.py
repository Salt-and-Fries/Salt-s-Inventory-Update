"""MFFS consoles and the three published BBL Routers menu generations."""
from . import pack

PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2")
MACHINES = ("coercion_deriver", "fortron_capacitor", "projector", "biometric_identifier", "interdiction_matrix")
CONSOLES = {label: "mffs:coercion_deriver" for label in ("mffs-integrate", "mffs-charging", "mffs-return")}
CONSOLES["mffs-sample"] = "mffs:interdiction_matrix"
ROUTERS = {
    "1.20.1": (),
    "1.21.1": ("exporter_block", "importer_block", "router_block"),
    "1.21.11": ("exporter", "importer"),
    "26.1.2": ("exporter", "importer", "importer_exporter", "distributor", "router_manager"),
}
RELEASES = {
    "1.20.1": ("47.4.0", "5.1.29", None),
    "1.21.1": ("atm10", "5.4.44", "1.2.0"),
    "1.21.11": ("21.11.44", "5.7.1", "1.3.0"),
    "26.1.2": ("atm11", "5.8.39", "2.14.4"),
}
PINS = {
    "1.20.1": [(238546, 8649940, "mffs-5.1.29-all.jar", 3075059,
                "27ecf4725bdd9cbd1e9dd3a2748fd5c4aa29f97db5245d2b93c13f8ee8eaac98"
                "3b728dfc13a74835f4e3e517fc36ca1b0a89f6df62db7e5ece123e960e72e700")],
    # The 1.21.1 BBL port is not part of ATM10.
    "1.21.1": [(1334500, 9253965, "routers-1.21.1-1.2.0.jar", 318400,
                "05c131479353c1c2739e4f077a022c60ca68fb7612fd5ccb0bfda9c661427fb4"
                "5a459bd984a032523fa2059810eaeb8c25de6af1063f0a376aab03bfdc781e1a")],
    "1.21.11": [(238546, 7682348, "mffs-5.7.1.jar", 3118591,
                 "6231cc7de61eb09112f4e0c468c2c6fbfb7ea33761b29e1e79dfecce07fda791"
                 "78b5950ded2c66e2f028a7c6bd5d4a7e05ad01872f5bf585ac0320932011f79d"),
                (1334500, 7710960, "routers-1.21.11-1.3.0.jar", 242047,
                 "ae1792bdb8d194342aa67cc52de45276e80c6600fe3758748606b424279b55fe"
                 "aa6a2b7ffb6191d78bb2213483e3196865c8abdfbf9ea4b52c770ca9f9ecf59f"),
                (1135181, 7541641, "bblcore-1.21.11-1.11.19.jar", 221356,
                 "954fce5833f31db04a690d2a8bd55298ee58289510c1d867b92e3861c91b088e"
                 "b57a0379289d5dc4b47ade083fcd8d58eb8da93504e5e1424906384eeda227d5")],
}


def blocks(mc):
    return {**{"mffs-" + name: "mffs:" + name for name in MACHINES},
            **{"bbl-" + name: "routers:" + name for name in ROUTERS[mc]}}


def items(mc):
    return {"bbl-mod": "routers:mod_filter", "bbl-tag": "routers:tag_filter"} if mc in ("1.21.1", "1.21.11") else {}


def selectors(mc):
    if mc != "26.1.2":
        return {}
    return {"bbl-" + kind + suffix: "routers:" + kind + "_filter"
            for kind in ("mod", "tag", "stock") for suffix in ("", "-query", "-reopen")}


def menu(source):
    if source.startswith("mffs:"):
        return source
    if source in ("routers:mod_filter", "routers:tag_filter"):
        return "routers:config_menu"
    # The original combined router starts on its exporter page.
    return ("routers:exporter" if source == "routers:router_block" else source.removesuffix("_block")) + "_menu"


def pages(mc):
    if mc == "1.21.1":
        return {"bbl-import-page": "routers:importer_menu", "bbl-export-page": "routers:exporter_menu"}
    if mc in ("1.21.11", "26.1.2"):
        return {"bbl-item-filter": "routers:item_filter_menu", "bbl-back": "routers:exporter_menu"}
    return {}


def frames(mc):
    expected = pages(mc)
    expected.update({name + "-preview": menu(source) for name, source in items(mc).items()})
    if mc == "1.21.11":
        expected.update({name + "-invalid": menu(source) for name, source in items(mc).items()})
    if mc in ("1.21.11", "26.1.2"):
        expected["bbl-upgrade"] = "routers:exporter_menu"
    if mc == "26.1.2":
        expected.update({"bbl-switched": "routers:importer_exporter_menu", "bbl-chart": "routers:router_manager_menu"})
    return expected


def stage(mc, game):
    target, mffs, routers = RELEASES[mc]
    expected = {"mffs": mffs}
    if routers:
        expected["routers"] = routers
    # Both ports inherit BBL Core filter slots but omit the dependency from neoforge.mods.toml.
    if mc in ("1.21.11", "26.1.2"):
        expected["bblcore"] = "1.11.19" if mc == "1.21.11" else "12.6.12"
    files = [dict(project=project, file=file, path="mods/" + filename, size=size, sha512=digest)
             for project, file, filename, size, digest in PINS.get(mc, ())]
    if target in pack.LOCKS:
        lock = pack.read_lock(target)
        files.extend(pin for pin in lock["files"] if pin["project"] in (238546, 1334500, 1135181))
        runtime = lock["neoforge"]
    else:
        runtime = target
    for pin in files:
        pack.download(pin, game)
    return runtime, expected, {"source": target, "files": files}
