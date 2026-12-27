"""KubeJS-generated Theurgy materials, isolated from the actual pack and from ordinary Theurgy profiles."""
from . import kubejs, modonomicon, pack, theurgy

PROFILES = ("1.20.1", "1.21.1", "26.1.2")
FRAMES = {"derivative-sulfur", "derivative-niter", "derivative-swapped"}
CHECKS = {"derivative-sulfur-caption", "derivative-niter-caption", "derivative-ownership", "derivative-persisted"}
FORGE = (
    (963206, 5399967, "theurgy_kubejs-1.20.1-1.1.0.jar", 12189,
     "5101d3aeccfe0620aaf331c87088c9bfbe11abef4706a65fce5fce461217fcaf"
     "1270449f0f291689b8265cbafaecb4814a2e391da9466d8bcb3df7fa43a74a66"),
)
LATER = (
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
        expected["theurgy_kubejs"] = "1.1.0"
        extras = kubejs.pins(FORGE)
    else:
        runtime, expected, receipt = theurgy.stage(version, game)
        expected["theurgy_kubejs"] = "1.6.0"
        if version == "1.21.1":
            extras = [pin for pin in pack.read_lock("atm10")["files"] if pin["project"] == 963206]
        else:
            extras = kubejs.pins(LATER)
    additional = [*kubejs.runtime(version, expected), *extras]
    for pin in additional:
        pack.download(pin, game)
    return runtime, expected, {**receipt, "files": [*receipt["files"], *additional]}
