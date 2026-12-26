"""Hosted Reliquary reader and dynamic Mob Charm Belt grid."""

from . import pack

MOD = "reliquary"
PROFILES = {
    "1.20.1": ("47.4.0", "2.0.69.1603"),
    "1.21.1": ("atm10", "2.0.87"),
    "1.21.11": ("21.11.42", "2.0.84"),
    "26.1.2": ("atm11", "2.0.103"),
    "26.2": ("26.2.0.90", "2.0.103"),
    "26.3": ("26.3.0.100", "2.0.105"),
}
PINS = {
    "1.20.1": (9692565, "2.0.69.1603", 2249887, "972a06f95b3cfbce9e757d2e86b613deae51c11b1ec5e027aedfe0d223e7ebb0"
                                              "e8364185ff8eeec910c12d12446664f34807b28e342d08da6c6b3bddfd8d676c"),
    "1.21.11": (8661876, "2.0.84.1569", 2230120, "9dbf170ae7dfe97a4a94d9b46daae3c9fe74350c106eaec77f4ed7c6adb6def9"
                                                "9692635506f35baee8e0d0ff659be3cca3eb29c4cf86238e10e53980d24a6773"),
    "26.2": (10466879, "2.0.103.1617", 2242112, "4558c2686ca79a2676b8c77d61f86ea28f7eea51f39e0075b85f0c8c14763af9"
                                               "90f5cba7f754b6928a5a1b3132ed424209567bb83897e7b8d76edc3f602f9e5d"),
    "26.3": (10466872, "2.0.105.1618", 2240996, "2ba669c272a955a9fc24993bafb7a03e0147e1037781df6bbef21afc53e78d58"
                                               "7448ab9a5775bdee994f9ed22d9085cee1f59ad840ad534722774eada54f0469"),
}
ORIGINAL = {"reliq-empty", "reliq-loaded", "reliq-pair", "reliq-reopen", "reliq-tome", "reliq-dense"}
FRAMES = ORIGINAL | {"reliq-covered", "reliq-reflow"}
CHECKS = {"reliq-owner", "reliq-lock", "reliq-ring", "reliq-stored", "reliq-released", "reliq-persistent",
          "reliq-recovered", "reliq-conserved", "reliq-reader", "reliq-return", "reliq-full-grid",
          "reliq-full-server", "reliq-covered-slot", "reliq-edge-targets", "reliq-reflow-server", "reliq-reopen-full",
          "reliq-reflow-targets", "reliq-release-owner"}


def stage(version, game):
    source, release = PROFILES[version]
    if source.startswith("atm"):
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        pin = next(entry for entry in lock["files"] if entry["project"] == 241319)
    else:
        runtime = source
        file, build, size, sha = PINS[version]
        pin = {"project": 241319, "file": file, "path": f"mods/reliquary-{version}-{build}.jar",
               "size": size, "sha512": sha}
    pack.download(pin, game)
    return runtime, {MOD: release}, {"source": source, "files": [pin]}
