"""Actual ATM Tool Belt and Curios equipment path. Also used by the standalone slot probe."""
from . import curios as accessories, pack


PROFILES = {
    "1.20.1": "1.20.03",
    "1.21.1": "2.2.10",
    "1.21.11": "2.8.2",
    "26.1.2": "2.9.5",
    "26.2": "2.10.0",
    "26.3": "2.11.0",
}
BELTS = {
    "1.20.1": (7906260, 253933, "a295339bf029b8155cb60077b1e0a2e2bd665df0c8f70b37195d5459c50d6441"
                              "7089d2d1a70ce4be56c50b8f228f9b868c31b72245ed0ca43a4fc9045835099f"),
    "1.21.11": (8100660, 227581, "757563dd4b846c79c9680b6953405048e0aead0f7f618d86890bb922fccf44e3"
                              "5794b96458180ea01491b4bde39636d37d0206c365494d66c1ae04eaa3d74f11"),
    "26.2": (8326256, 229063, "8441568cf2b3204e3ff08d64e851d22f980510efa41372505dc61d6258c61975"
                              "5bbcc0f129e6f13554deb107c0bfaf7ae1b48d635fd64df0bbd5c02419616d38"),
    "26.3": (10253456, 237168, "52fd0c88269e9e70ecd18c2f31cbe1b94869116d5b0d72069d1569d9ecdcfe47"
                              "c26d4cb914bd3de8af0e9d4901f6358e051b42a74a68f14656c929e9e32758b9"),
}
FRAMES = {"toolbelt-native", "toolbelt-storage", "toolbelt-empty", "toolbelt-slot", "toolbelt-equipped", "toolbelt-radial", "toolbelt-reopened"}
CHECKS = {"toolbelt-curios-coexist", "toolbelt-independent-slot", "toolbelt-two-cells", "toolbelt-lock-both-sides",
          "toolbelt-removed", "toolbelt-empty-reopen", "toolbelt-replaced",
          "toolbelt-stored", "toolbelt-source-released", "toolbelt-single-equipment-slot",
          "toolbelt-equipment-owner", "toolbelt-selection", "toolbelt-swap-authority",
          "toolbelt-reopen-conservation", "toolbelt-cleanup"}


def stage(version, game, *, curios=True):
    release = PROFILES[version]
    runtime, accessory, receipt = accessories.resolve(
        version, 260262, f"ToolBelt-{version}-{release}.jar", BELTS, with_curios=curios)
    expected = {"toolbelt": release}
    if curios:
        expected["curios"] = accessory
    for entry in receipt["files"]:
        pack.download(entry, game)
    return runtime, expected, {**receipt, "curios": curios}
