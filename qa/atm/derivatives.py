"""KubeJS-generated Theurgy materials, isolated from the actual pack and from ordinary Theurgy profiles."""
from . import forge, modonomicon, pack, theurgy

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FRAMES = {"derivative-sulfur", "derivative-niter", "derivative-swapped"}
CHECKS = {"derivative-sulfur-caption", "derivative-niter-caption", "derivative-ownership", "derivative-persisted"}
FORGE = (
    (238086, 8020595, "kubejs-forge-2001.6.5-build.26.jar", 1658792,
     "71ef9e5eb5f3bead86b635b42ad305d075c6487e631217b281d938193dcdc5fe"
     "0ff6bae8c86dd4e069726223a66e8690c0610f736c5a62910f60fd80edd575c1"),
    (416294, 6186971, "rhino-forge-2001.2.3-build.10.jar", 1798244,
     "4eb6a635f3eff3baa158539bd55344421cf69b15e28f7da8bf55f370a11c071f"
     "3525063a6f81b67fbfca550ad8aaab7e6208df87f65ca6ed2851edd46f032b58"),
    (963206, 5399967, "theurgy_kubejs-1.20.1-1.1.0.jar", 12189,
     "5101d3aeccfe0620aaf331c87088c9bfbe11abef4706a65fce5fce461217fcaf"
     "1270449f0f291689b8265cbafaecb4814a2e391da9466d8bcb3df7fa43a74a66"),
    forge.ARCHITECTURY,
)
LATER = (
    (238086, 10221309, "kubejs-neoforge-26.1.2-8.0.9.jar", 2217897,
     "0a8c750108bfc677cc28d81747468ffbc442e5ca9becb84ef459b0dc0880746f"
     "2a1af50835488a579324954cc55707137637c9f67f073a1350e7dc1657464ca5"),
    (963206, 8838096, "theurgy_kubejs-26.1.2-neoforge-1.6.0.jar", 24658,
     "f5ebaf18fa10a3a602d6fe21d27a3b28da704f52837a2908d1b2858ad6623559"
     "da06bfd3a9c88fb33467aff6a578ca9da633d030dae26c18d771ed1826398477"),
)


def configure(version, game):
    # Use the public derivative builders as in ATM10, with vanilla sources
    # so the isolated fixture does not need the pack's other content mods.
    tier = "sulfurTier" if version == "1.20.1" else "derivativeTier"
    target = game / "kubejs/startup_scripts/siu_derivatives.js"
    target.parent.mkdir(parents=True, exist_ok=True)
    with target.open("x", encoding="utf-8") as script:
        script.write(f"""StartupEvents.registry('item', event => {{
    event.create('copper_sulfur', 'theurgy:alchemical_sulfur')
        .sourceItem('minecraft:copper_ingot')
        .sourceName('Copper Ingot')
        .{tier}('common')
        .sulfurType('metals')
    event.create('wheat_niter', 'theurgy:alchemical_niter')
        .sourceItem('minecraft:wheat')
        .sourceName('Wheat')
        .{tier}('abundant')
}})
""")


def stage(version, game):
    if version == "1.20.1":
        runtime, expected, receipt = modonomicon.stage(version, game, materials=False)
        expected.update(kubejs="2001.6.5-build.26", rhino="2001.2.3-build.10", theurgy_kubejs="1.1.0", architectury="9.2.14")
        additional, extras = [], FORGE
    else:
        runtime, expected, receipt = theurgy.stage(version, game)
        expected.update(theurgy_kubejs="1.6.0", rhino="2101.2.8-build.91")
        atm10 = version == "1.21.1"
        expected["kubejs"] = "2101.7.2-build.381" if atm10 else "26.1.2-8.0.9"
        projects = (238086, 416294, 963206) if atm10 else (416294,)
        index = {pin["project"]: pin for pin in pack.read_lock("atm10")["files"]}
        additional = [index[project] for project in projects]
        if not atm10:
            # KubeJS 8.0.9 initializes TextIcons on the first registry event,
            # even though its metadata lists Better Advanced Tooltips as optional.
            additional.append(next(pin for pin in pack.read_lock("atm11")["files"] if pin["project"] == 1637623))
            expected["betteradvancedtooltips"] = "2601.1.0-build.11"
        extras = () if atm10 else LATER
    additional.extend({"project": p, "file": f, "path": "mods/" + n, "size": size, "sha512": digest}
                      for p, f, n, size, digest in extras)
    for pin in additional:
        pack.download(pin, game)
    return runtime, expected, {**receipt, "files": [*receipt["files"], *additional]}
