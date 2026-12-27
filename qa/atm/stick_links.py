"""Pinned Construction Sticks and one network provider per NeoForge fixture."""
ITEM = "constructionstick:diamond_stick"
SCREEN = "mrbysco.constructionstick.client.StickScreen"
APPLIED = {"ae2-stick-options", "ae2-stick-horizontal", "ae2-stick-reopen"}
REFINED = {name.replace("ae2-", "rs-") for name in APPLIED}
APPLIED_JOB = {"ae2-stick-preview", "ae2-stick-place", "ae2-stick-undo"}
REFINED_JOB = {name.replace("ae2-", "rs-") for name in APPLIED_JOB}
# The unlinked smithing result is exercised after the AE2 job.
APPLIED.update({"ae2-stick-upgrade", "ae2-stick-restrict"})
APPLIED_JOB.update({"ae2-stick-targets", "ae2-stick-replace"})
PORTS = {
    "appliedsticks": {"project": 1452253, "file": 8587998, "path": "mods/appliedsticks-1.21.1-1.2.1.jar", "size": 19380,
                      "sha512": "52dbb8b5eac0058654bd3efc320497ead2463a3780c74ed8fb0b73ecf986fb4c"
                                "49edb090f0299bd56542771e02ca0694b323e7f85fcca890b7e93576392ee3e5"},
    "refinedsticks": {"project": 1460013, "file": 8588010, "path": "mods/refinedsticks-1.21.1-1.2.2.jar", "size": 19902,
                      "sha512": "02143b2ccfcf1f763cd9c533cb3d55317df1946894f0389f9171bc455662456e"
                                "7ec7f166f25211d99411b022e7f51592be93b0ddbae5b25433c749708e103044"},
}


def select(version, provider, files):
    port = PORTS[provider]
    if version == "1.21.1":
        release = {"appliedsticks": "1.2.1", "refinedsticks": "1.2.2"}[provider]
        return [files[1156098], port], {"constructionstick": "1.5.1", provider: release}
    if version == "26.1.2":
        release = {"appliedsticks": "2.0.4", "refinedsticks": "2.0.7"}[provider]
        return [files[1156098], files[port["project"]]], {"constructionstick": "3.2.2", provider: release}
    raise ValueError("Unexpected Construction Sticks version " + version)
