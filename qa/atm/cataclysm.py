"""Cataclysm's paired machine and companion fixtures."""
from . import curios, pack

PROFILES = ("1.20.1", "1.21.1")
BLOCKS = {"fusion-anvil": "cataclysm:mechanical_fusion_anvil"}
STATES = {"fusion-invalid", "fusion-ready", "fusion-taken"}
PET = "ministrosity"
FRAMES = set(BLOCKS) | STATES | {PET, "fusion-anvil-player", "ignis-hud", "ignis-gear", "ignis-clear"}
CHECKS = {"ignis-summon", "ignis-gear", "ignis-remove", "fusion-anvil-captured-session", "fusion-anvil-route", "fusion-anvil-session-closed",
          "fusion-anvil-inventory", "fusion-paid-server", "ministrosity-route", "ministrosity-transferred", "ministrosity-removed"}
FORGE = [
    curios.pin(551586, "L_Enders_Cataclysm-3.31.jar", (8246047, 73916104,
        "0dccedd79e3e555f5a38075612d91aec23e1f6ca674e7637ea88c669095b4455"
        "4385abb75826dfa5a0170585c6b3c3b6d9465bed049c0186d80f75d88f45c5e8")),
    curios.pin(1001614, "lionfishapi-3.0.jar", (8095554, 101931,
        "a7cf6c9bf27a77b45efe434a166f9c99efdb6db14e5d88ce8417c6364aea9d25"
        "0a9f43627e9e0ac162e106517fccf51cebb5035852c8449fb7fb299a083770c4")),
]


def stage(version, game):
    runtime, release, receipt = curios.resolve(version)
    if version == "1.20.1":
        records = FORGE
        expected = {"cataclysm": "3.31", "lionfishapi": "3.0"}
    else:
        pins = {entry["project"]: entry for entry in pack.read_lock("atm10")["files"]}
        records = [pins[551586], pins[1001614]]
        expected = {"cataclysm": "3.33", "lionfishapi": "3.1"}
    receipt["files"].extend(records)
    for entry in receipt["files"]:
        pack.download(entry, game)
    return runtime, dict(expected, curios=release), receipt
