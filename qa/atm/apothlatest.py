"""Apotheosis releases in the UI audit beyond the two pack versions."""

from . import apotheosis, attributes, pack, patchouli

PROFILES = {
    "1.21.1": ("8.9.1", 10463756, 7292376,
               "6925c115b97c5cd57e62b410167fc576a1f058aaf2c3a25d262bd335ffd2ede6"
               "5d840d0bcc6ea99d30eb809059f85f530b8db5513aca2ee14c2a04966924e7dd"),
    "26.1.2": ("9.2.0", 10479740, 7342422,
               "fcde6d9e4fde890e957a979571ba205edfbb5a7fe80ad9f773ae3a2af3c23c7d"
               "7b65f15149bc1066ab8345904b7a90ca159b62cbc0e7b28e0434768f2f43837e"),
}
PLACEBO = {"project": 283644, "file": 10477815, "path": "mods/Placebo-26.1.2-10.0.3.jar", "size": 366675,
           "sha512": "acdaaf9f7b411353410dade52737f69baa862b2a185a5fd2c831d966d9ee8d8f"
                     "66a71d397f8c7642b20e7d597cc7a6d19d05d46ead446eed52e30339a1c07ab0"}
FRAMES = apotheosis.FRAMES
CHECKS = apotheosis.CHECKS


def archive(version):
    release, file_id, size, digest = PROFILES[version]
    return {"project": 313970, "file": file_id, "path": f"mods/Apotheosis-{version}-{release}.jar",
            "size": size, "sha512": digest}


def stage(version, game):
    source, attrs, placebo = attributes.PROFILES[version]
    lock = pack.read_lock(source)
    release = PROFILES[version][0]
    pins = {pin["project"]: pin for pin in lock["files"]}
    # 9.2.0 requires 10.0.3. Keep 10.0.2 on the separate ATM11 release.
    if version == "26.1.2":
        pins[PLACEBO["project"]] = PLACEBO
        placebo = "10.0.3"
    pins[313970] = archive(version)
    files = [pins[project] for project in (313970, 283644, 898963, 1063926, 306770)]
    for pin in files:
        pack.download(pin, game)
    expected = {"apotheosis": release, "placebo": placebo, "apothic_attributes": attrs,
                "apothic_enchanting": apotheosis.PROFILES[version][1], "patchouli": patchouli.PACKS[version][1]}
    return lock["neoforge"], expected, {"source": source, "files": files}
