"""TrashSlot with each pack's Balm runtime or a pinned release pair."""
from . import kitchen


PACKS = {
    "1.21.1": ("atm10", "21.1.11", "21.0.68"),
    "26.1.2": ("atm11", "26.1.2.5", "26.1.2.16"),
}
PROFILES = (*PACKS, "26.3")
PINS = {
    "fabric": ("q7WqRzFd", "645c6d48e90ceb4e21373a9dba77c56544ab386d2ae2ed3e83fdadab126038e6"
                          "778ce12007cb012c71d6455c8af7c61eab8d4fe82038d5a6e64d4dad77f271ac"),
    "neoforge": ("DIHm7wk2", "835f233c07ba0c712b0b2b0e39b18078efadd216bcfd598946b6a2ad51b3f763"
                            "1bb909435170e09fb84d14db1b431267cd5dd4275f9ac043d4247451bf84f765"),
}
FRAMES = {"trashslot-native", "trashslot-inventory", "trashslot-stored", "trashslot-moved", "trashslot-toggle-hint"}
CHECKS = {"trashslot-original", "trashslot-visible", "trashslot-attachment-cursor", "trashslot-deposit-one", "trashslot-undo-one",
          "trashslot-deposit-all", "trashslot-undo-all", "trashslot-key", "trashslot-key-all",
          "trashslot-server-source-rejected", "trashslot-shift-held", "trashslot-disabled", "trashslot-reenabled",
          "trashslot-move", "trashslot-creative-hidden", "trashslot-restored", "trashslot-cold-open",
          "trashslot-position", "trashslot-saved-position", "trashslot-toggle-help", "trashslot-empty-icon"}


def pins(mc, loader):
    version_id, digest = PINS[loader]
    mod = {"filename": f"trashslot-{loader}-{mc}-26.3.0.2.jar", "release": "26.3.0.2",
           "project_id": "vRYk0bv7", "version_id": version_id, "sha512": digest}
    return [mod, kitchen.balm(mc, loader)]


def stage(version, game):
    return kitchen.stage_pair(version, game, "trashslot", PACKS, pins)
