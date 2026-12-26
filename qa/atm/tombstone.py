"""Exercise Corail's shortcuts, GUI scale restoration and key-based grave recovery."""
from . import pack

PINS = {
    "1.20.1": ("47.4.0", 9070062, "tombstone-1.20.1-9.1.5.jar", 2560746,
              "57283c5dce944a4eaec4240a0d2bb33d5c6f009a5b6a7a7334f48c286aa17ecd"
              "794e7025ff87e61b5555ce29667eb2ad336d92e4235d1384e0172b485e23338a"),
    "1.21.1": ("21.1.268", 8842741, "tombstone-neoforge-1.21.1-9.5.6.jar", 2520705,
              "c987d0321bf9c38107c33882c23761963c2a76bd6b24baf24b83ae846efd56d8"
              "f29ecb9bec8a80092f1624910ed10d2b7e3d07cf2dde3984524fb65d894a539c"),
    "1.21.11": ("21.11.42", 8227734, "tombstone-neoforge-1.21.11-9.7.1.jar", 2343477,
              "eecb0ecf59f4d19d5b157e76bc871922288ea5f713f7bb237ed3dab62fb71039"
              "c1cc1c6e2e6a2e20f007ab176bc0d9432b5edae6247d97ed82bb91bdb6c6e8e4"),
    "26.1.2": ("26.1.2.130", 9068458, "tombstone-neoforge-26.1.2-9.8.5.jar", 2521426,
              "8ce734a285525439deb72a77de6fc17b737d97ad16669b966f5605039f09a7d9"
              "70545fb9bcb4bef16d4de838e273bef1d21431b05819b516a6100278eb719641"),
    "26.2": ("26.2.0.95", 9069909, "tombstone-neoforge-26.2-9.9.4.jar", 2524140,
              "73313706b659aafeb79d70b1cc91dbec4b14f77caa32d04effaff32518bde823"
              "a74534580e8db1835b647c6c2fc45c32ea99e935e75d042c6de970f60fe73ea9"),
}
PROFILES = tuple(PINS)
BLOCKS = {}
PAGES = {name: "ovh.corail.tombstone.gui.Screen" + name.removeprefix("tb-").title()
         for name in ("tb-knowledge", "tb-compendium", "tb-config")}
FRAMES = set(PAGES) | {"tb-before", "tb-key", "tb-after"}
CHECKS = {label + "-" + phase for label in PAGES for phase in ("native", "return")}
CHECKS.update(("tb-respawn-clear", "tb-grave-server", "tb-recovered-client", "tb-recovered-server", "tb-final-clear"))


def stage(version, game):
    runtime, file, name, size, digest = PINS[version]
    record = {"project": 243707, "file": file, "path": "mods/" + name, "size": size, "sha512": digest}
    pack.download(record, game)
    return runtime, {"tombstone": name.removesuffix(".jar").rsplit("-", 1)[1]}, {"files": [record]}
