"""Check real Relics research on both supported releases and the ATM10 Astral Satchel."""

from . import catalogfiles, forge, pack


PROFILES = {"1.21.1": "atm10", "1.20.1": "forge"}
FORGE = (
    {"project": 445274, "file": 7708970, "path": "mods/relics-1.20.1-0.8.0.13.jar", "size": 1521089,
     "sha512": "b3fae37b4677c9b3488b9c3059abe428c0e0b066e395120ed7936dc70fe7dd5a"
               "828c0c663d17c3a8c59fb5d5316b07427a6afe2fac39de98a12430101d25a37a"},
    {"project": 916747, "file": 9588804, "path": "mods/OctoLib-FORGE-0.5.0.2-1.20.1.jar", "size": 425388,
     "sha512": "fd60f9661bbfa532a87e9b1c40de44f2429a7ebed7e6ff4ccf680d0540ae78cf"
               "2bfa7c78910f8a36c9f6dcafb7a2fdab48c03e37397733cb3877034477248616"},
    {"project": 309927, "file": 6418456, "path": "mods/curios-forge-5.14.1+1.20.1.jar", "size": 398066,
     "sha512": "1373f95fd111c977db2f6adcef8e4eb486a2d926a3e17374692dee4ac3d65857"
               "de6446c16922b531aa5ace2c23c666a7fcc28c720b2917c1e04808d15648ba87"},
    {"project": 419699, "file": 5137938, "path": "mods/architectury-9.2.14-forge.jar", "size": 580602,
     "sha512": "cf67f2050cafa00f0bee42e6d7bef77fdb808ac4f71742f7b4d6d5c1e6ffb495"
               "61a5a252f332d2b78a9767bdb5faa284611790dba303fbdc736ae36d794f61c7"},
)
FRAMES = {"relics-hint", "relics-hold", "relics-research", "relics-experience", "relics-remap"}
CHECKS = {"relics-research-prompt", "relics-experience-hover", "relics-research-interrupted", "relics-research-opened",
          "relics-research-returned", "relics-shift-released", "relics-research-remapped", "relics-item-server", "relics-binding-text"}
SATCHEL_FRAMES = {"relics-open", "relics-filled", "relics-hovered", "relics-dragged",
                  "relics-preview", "relics-distributed", "relics-diamonds", "relics-stone"}
SATCHEL_CHECKS = {"relics-astral-one", "relics-astral-outside", "relics-astral-server",
          "relics-diamonds-server", "relics-stone-server", "relics-pair-server",
          "relics-locked", "relics-real-hit", "relics-outside-hit", "relics-deposited-server", "relics-retention",
          "relics-drag-release", "relics-withdrawn-server", "relics-quick-server",
          "relics-preview-only", "relics-preview-pixels", "relics-distribution-counts", "relics-distribution-server",
          "relics-cancelled", "relics-clean", "relics-final-server"}


OLDER = (
    {"project": 445274, "file": 6879532, "path": "mods/relics-1.21.1-0.10.7.6.jar", "size": 2752737,
     "sha512": "7af59fba04d9b370a8642bf089b89630718861cf386064ee0b758f8701a1ad92"
               "dab978e6e1fc22fe0c14746b9ad2233ebb950b2e482541d0803a4df7c0c83192"},
    {"project": 916747, "file": 6879439, "path": "mods/OctoLib-NEOFORGE-0.6.0.2+1.21.jar", "size": 506125,
     "sha512": "0c815ab15a8f1d5e0e6e829bba6c7d2fc717c63924e0ea1f27baf6c278ce00e5"
               "1226a33a958171c18b91ed6ca8f9663d47ce7585f9f0ceef64ea0f784fcb998a"},
    {"project": 312353, "file": 6871140, "path": "mods/artifacts-neoforge-13.0.7.jar", "size": 978772,
     "sha512": "ccb62421411342c73f17ae5bfcc78c742a18b8470fdf894f214d9a743faffa74"
               "52b623a5cf3bf9917e59f01efee297a8a129ff493b49d1563dfa608efc541752"},
)
ADDONS = {"relicgear-1.20.1", "relicgear-1.21.1", "relicpack-1.21.1"}


def addon(profile, game):
    _, version = profile.split("-")
    if profile == "relicgear-1.21.1":
        return legacy_neoforge(game)
    runtime, expected, receipt = stage(version, game)
    legacy = version == "1.20.1"
    pins = catalogfiles.inputs(version, "forge" if legacy else "neoforge",
                               {"artifacts": "artifacts", "reliquified-artifacts": "rarcompat"} if legacy
                               else {"artifacts": "artifacts"}, {}, ("Native", "Shared"))
    files = [dict(project=int(pin["project_id"]), file=int(pin["version_id"]), path="mods/" + pin["filename"],
                  sha512=pin["sha512"], size=pin["size"]) for pin in pins]
    expected["artifacts"] = "9.5.20" if legacy else "13.2.5"
    if legacy:
        project, file, name, size, digest = forge.CLOTH_CONFIG
        files.append(dict(project=project, file=file, path="mods/" + name, sha512=digest, size=size))
        expected["cloth_config"] = "11.1.165"
        expected["rarcompat"] = "0.5"
    else:
        files.append(next(row for row in pack.read_lock("atm10")["files"] if row["project"] == 1100379))
        expected["reliquified_artifacts"] = "1.0.13"
    for pin in files:
        pack.download(pin, game)
    receipt["files"] = [*receipt["files"], *files]
    return runtime, expected, receipt


def legacy_neoforge(game):
    # 0.9.7 links the pre-0.11 IRelicItem API. Pair it with the releases it shipped against.
    lock = pack.read_lock("atm10")
    files = [p for p in lock["files"] if p["project"] in (309927, 419699)]
    files.extend(OLDER)
    files.append(catalogfiles.shared_files("1.21.1", {"reliquified-artifacts": "rarcompat"})["rarcompat"])
    for pin in files:
        pack.download(pin, game)
    return lock["neoforge"], dict(curios="9.6.1+1.21.1", architectury="13.0.12", relics="0.10.7.6",
                                   octolib="0.6.0.2", artifacts="13.0.7", rarcompat="0.9.7"), {"files": files}


def stage(version, game):
    source = PROFILES[version]
    if source == "forge":
        for pin in FORGE:
            pack.download(pin, game)
        expected = {"relics": "0.8.0.13", "octolib": "0.5.0.2", "curios": "5.14.1+1.20.1", "architectury": "9.2.14"}
        return "47.4.0", expected, {"source": "curseforge-standalone", "files": FORGE}
    lock = pack.read_lock(source)
    pins = {e["project"]: e for e in lock["files"]}
    files = [pins[project] for project in (445274, 916747, 309927, 419699)]
    for pin in files:
        pack.download(pin, game)
    expected = {"relics": "0.12.14", "octolib": "0.6.3.3", "curios": "9.6.1+1.21.1", "architectury": "13.0.12"}
    return lock["neoforge"], expected, {"source": source, "files": files}
