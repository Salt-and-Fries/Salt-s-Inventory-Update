"""Hosted Sophisticated Storage and Backpack profiles."""
from . import pack


PACK_PROFILES = {
    "1.21.1": ("atm10", {"sophisticatedcore": "1.5.51.2541", "sophisticatedstorage": "1.6.30.2280",
                        "sophisticatedstorageinmotion": "0.10.40.413"}),
    "26.1.2": ("atm11", {"sophisticatedcore": "1.5.53.2545", "sophisticatedstorage": "1.5.146.2286",
                        "sophisticatedstorageinmotion": "0.10.42.424"}),
}
# Pin the audited CurseForge files outside the two pack manifests as well.
# The runtime reports only the three-part version, so verify all four parts on download.
PORT_PROFILES = {
    "1.20.1": ("47.4.0", {
        "sophisticatedcore": ("1.5.50.2543", 10466961, 1817731,
            "f2006d3cac53e54563ddcaa257e5ec149aa2ccc34f74d416366de5179b23e54b0de00cc770a9b3a6af1d1a163d28caf7a202e52cc46c963466f46c28d44012aa"),
        "sophisticatedstorage": ("1.5.32.2285", 10466946, 2126609,
            "b68f66702ea3e44e3a4fd3fa0749aa31f5c42e16b01c1a3aeb4e5ec5a27faa5019bb9db6138c05a96870c0f2c638d120f486b3dbfbf0734986cbc985b7c2de90"),
        "sophisticatedstorageinmotion": ("0.10.45.412", 10196763, 444705,
            "f22de74beac099f56eafdcdcc9b6364177b5096ef105cbae71d5e7692f6e1928d8fc7c05c1c117e29e9c51588ec1d957c619e37f8653490df7de3da5a2fbc19e"),
    }),
    "1.21.11": ("21.11.42", {
        "sophisticatedcore": ("1.5.2.2348", 8985874, 1922196,
            "afee71dd3d4558ca75dedd13bfc5bf2574b58757b9ec527a9643ffde8d1663c36713dab4a91b49c72222e0895ad5d854de3e904195c18aae49e94fd25797d018"),
        "sophisticatedstorage": ("1.5.102.2142", 8985993, 1983530,
            "116b6ef184813489c19eda7932f1350c09ff0c5788e28cb77de52930f4defc3cc94a1a9ba1add2bc88ce9f2f7e773c48026608b60a95315d89291b1f3df1cd39"),
    }),
    "26.2": ("26.2.0.90", {
        "sophisticatedcore": ("1.5.51.2546", 10467223, 1980538,
            "fbb5db3423a06e588aad62f1c48a58ee91bdbd5866812aa049877e16dafd1b8a39e1d1efc206f92784de14f13932c5634ac7c719f7566087a30b2f49dfdbd2b9"),
        "sophisticatedstorage": ("1.5.146.2287", 10466932, 2212448,
            "52dd1d2153f97fccd1c91cab76c0ee35188aec5a19a00175e32abb9ac81c5a3b2923def79baae1673479834d7d8eae461de67b1a4be53d960e05afd4f340af6d"),
    }),
    "26.3": ("26.3.0.100", {
        "sophisticatedcore": ("1.5.53.2547", 10466885, 1954996,
            "f2f4021f2593c1ca46abc1057b2ccbd256adc5c55e1dfeb0a502dd5401fc5bbb53d9c83330f4f56ec3baf2cb0af6c292ba420b0f7c277660cec733232c359972"),
        "sophisticatedstorage": ("1.5.147.2288", 10466931, 2206658,
            "335eb50c18b16960ac3fc9db7f366de3340345abc9c2a91facd3aca5dbf8fdbbda5ce7ace915e32912de66e74fd24a9703358cabfb3fb25bd9107f93c7e0cec8"),
    }),
}
FORGE_MOUNTED = {
    "create": ("6.0.8", 7178761, 19170905,
        "5b51f5d31437d9bfbf221b67459abd87260d284874e1e23b7ed1d522b23a48059a3b1d2c1c541428da35dc6be15561b4f3c7f36aac6df3a0e8db6a278f6b0316"),
    "sophisticatedstoragecreateintegration": ("0.1.29.261", 9922502, 177317,
        "b8c7fb586d783bfff6b39a7529ee2ee06ecb13e56b42a0ed47bd4241f47f15e885304f0e50e7f770942f263ae595567852213819871a6448357b1b4b5ebcb160"),
}
FORGE_BACKPACK = {
    "create": FORGE_MOUNTED["create"],
    "sophisticatedbackpacks": ("3.26.27.2293", 10219307, 1350084,
        "544bb22c1c3ec4ddec092ef407de4e66713ffec36c95324082f5888e9d5777ae25eaf203d61fee80cfe3f09cac347591fbd100acbaab6d0a117a2bd9120ccf62"),
    "sophisticatedbackpackscreateintegration": ("0.1.13.193", 9151525, 97694,
        "5e55527d2a7b5c5f3664f23450f14e63b2887ab46590aa90083243106f9d313cfdb2bfe43c6e042fa5950e36544128d9f8eb6fae8040877bc5b33a7767741646"),
}
PORT_MOBILE = {
    "1.21.11": ("0.10.32.361", 8687972, 427887,
        "240abbf0dec925611b439fe7b9d77bad314b5fc2070a6dd0c567434e6f7ff65b889538f56747ba1db6c6f32947b87f593c849f4c7565294ebbb90a155fadef0b"),
    "26.2": ("0.10.43.422", 10466971, 458201,
        "a87025310c64777e3e30f8d1735f6285e157356a06427833bfacc667fb54b9dbffe902ee3f70558c162cdbd92fcf66e950b11eefd1bd04146f41d492500ee04f"),
    "26.3": ("0.10.43.423", 10467075, 457422,
        "153ab48c7b1e80c38d4316f0e8a2300f9fde8d1580f3e0fd46f6d6f13d9b863fc063f9fdbbc6cca5a7508efcde09464515a1608759c1330271801e666b1457a1"),
}
PACK_BACKPACK = {"1.21.1": "3.26.27.2292", "26.1.2": "3.26.29.2300"}
PORT_BACKPACK = {
    "1.20.1": FORGE_BACKPACK["sophisticatedbackpacks"],
    "1.21.11": ("3.26.4.2261", 9692655, 1260617,
        "6e005a219d7b02087660dcd127b04e009cc5398c80351bd219d5ba70d4bef799cdeb3705759f2c77e29d4e76496d3d0456509ddb891a4d77a268d95a83322b34"),
    "26.2": ("3.26.28.2301", 10466878, 1406687,
        "ea4a59c19d3f1b03ed93057f497b6ac864991d7723bcef1225656ded0412eb9dc3d92c940354b8ab8a61c9e0ae5ff3af63bbab48ca1efdfece8e1ee64ea60d95"),
    "26.3": ("3.26.30.2302", 10466915, 1408449,
        "c03fa7ae832073058e17d9ac7219ecf7b8ec53e6a28dee94fb53cc0b52e894cb5319480eecb9106cf61c18515b5aa78ec223573eb512e137869458059350b411"),
}
NATIVE_FRAMES = {"tank-filled", "tank-fluid-tooltip", "tank-drained", "tank-bucket-emptied", "tank-bucket-filled"}
DECORATION_FRAMES = {"decoration-barrel", "decoration-picker", "decoration-tint", "decoration-toggle",
                     "decoration-preview", "decoration-output"}
BARRELS = {
    "sophisticated-placed": ("sophisticatedstorage:barrel", "Storage", "storage", "settings"),
    "sophisticated-limited": ("sophisticatedstorage:limited_barrel_2", "LimitedBarrel", "limited_barrel", "limited_barrel_settings"),
}
BARREL_FRAMES = {
    label + suffix: (block, "sophisticatedstorage:" + (settings if suffix == "-settings" else menu),
                     "net.p3pp3rf1y.sophisticatedstorage.client.gui." + screen
                     + ("SettingsScreen" if suffix == "-settings" else "Screen"))
    for label, (block, screen, menu, settings) in BARRELS.items()
    for suffix in ("", "-loaded", "-settings", "-returned", "-transferred")
}
BARREL_FRAMES["sophisticated-placed-search"] = BARREL_FRAMES["sophisticated-placed"]
PUMP_FRAMES = {"sophisticated-netherite-tank", "tank-advanced-pump", "tank-pump-disabled", "tank-filter-water"}
FRAMES = NATIVE_FRAMES | PUMP_FRAMES
BUCKET_CHECKS = {"tank-survival", "tank-hosted-layout", "tank-client-empty", "tank-four-slot-targets",
                 "tank-picked-water", "tank-release-outside", "tank-fill-authority", "tank-drain-authority",
                 "tank-bucket-emptied-authority", "tank-bucket-filled-authority",
                 "tank-inventory-conserved", "tank-tooltip-name", "tank-tooltip-background"}
CHECKS = BUCKET_CHECKS | {
          "tank-pump-direction-authority", "tank-pump-handlers-authority", "tank-pump-world-authority",
          "tank-pump-hand-authority", "tank-filter-water-authority", "tank-filter-clear-authority",
          "tank-netherite-rail",
          "tank-pump-enable-alignment", "tank-pump-enable-server", "tank-pump-disable-alignment", "tank-pump-disable-server",
          "tank-pump-server", "tank-pump-tab", "sophisticated-netherite-tank-captured-session",
          "sophisticated-netherite-tank-api-definition", "sophisticated-netherite-tank-session-closed"}
VEHICLE_MENUS = {"tank", "barrel", "barrel-settings", "barrel-returned", "limited", "limited-settings", "limited-returned"}
VEHICLE_FRAMES = VEHICLE_MENUS | {"tank-filled", "tank-drained", "tank-bucket-emptied", "tank-bucket-filled",
                                  "barrel-loaded", "limited-loaded"}
VEHICLE_CHECKS = {name + "-hosted" for name in VEHICLE_MENUS} | {
    "tank-fill-authority", "tank-drain-authority", "tank-bucket-emptied-authority", "tank-bucket-filled-authority",
    "tank-source-closed", "barrel-source-closed", "limited-source-closed"}
VEHICLE_CHECKS.update(kind + suffix for kind in ("barrel", "limited") for suffix in ("-load", "-escape", "-authority"))
MOUNTED_FRAMES = {"mounted-" + name for name in VEHICLE_FRAMES}
MOUNTED_CHECKS = {"mounted-" + name for name in VEHICLE_CHECKS} | {"tank-survival"}
MOUNTED_CHECKS.update(f"mounted-{kind}-restored" for kind in ("tank", "barrel", "limited"))
MOUNTED_CHECKS.update(f"mounted-{kind}-contents-restored" for kind in ("barrel", "limited"))
BACKPACK_FRAMES = {"mounted-backpack" + suffix for suffix in (
    "", "-loaded", "-settings", "-returned", "-inception", "-nested", "-child", "-parent")}
BACKPACK_CHECKS = {"mounted-backpack" + suffix for suffix in (
    "-hosted", "-load", "-settings-hosted", "-escape", "-returned-hosted", "-authority",
    "-inception", "-nested", "-child-hosted", "-parent-hosted", "-child-source", "-parent-source",
    "-nested-authority", "-source-closed", "-restored", "-contents-restored")} | {"tank-survival"}
STASH_INVENTORY = {"stash-space", "stash-hint", "stash-preview", "stash-match", "stash-reverse"}
STASH_CHEST = {"stash-chest", "stash-chest-marker"}
STASH_BACKPACK = {"stash-contents", "stash-chest-contents"}
STASH_FRAMES = STASH_INVENTORY | STASH_CHEST | STASH_BACKPACK
STASH_CHECKS = {"stash-survival", "stash-space-geometry", "stash-space-deposit", "stash-match-deposit",
                "stash-reverse-deposit", "stash-contents-hosted", "stash-server-contents"}
PORTABLE_FRAMES = {"backpack" + suffix for suffix in (
    "", "-tank-installed", "-tank-filled", "-tank-drained", "-tank-removed",
    "-inception", "-inception-disabled", "-nested", "-child", "-parent")}
PORTABLE_SIU_FRAMES = PORTABLE_FRAMES | {"backpack-mouse", "backpack-chest", "backpack-offhand"}
PORTABLE_CHECKS = {"backpack" + suffix for suffix in (
    "-survival", "-hosted", "-locked", "-inception", "-nested", "-child-hosted", "-child-lock",
    "-child-server-lock", "-parent-hosted", "-parent-lock", "-nested-authority", "-released",
    "-mouse-hosted", "-mouse-contents", "-mouse-child", "-aux-return", "-mouse-release", "-server-release",
    "-tank-installed-server", "-tank-removed-server", "-tank-filled-gauge", "-tank-filled-server",
    "-tank-drained-gauge", "-tank-drained-server", "-water-return", "-tank-return", "-inception-disable-alignment",
    "-inception-disable-server", "-inception-enable-alignment", "-inception-enable-server")}
PORTABLE_CHECKS.update(f"backpack-{source}-{check}" for source in ("chest", "offhand")
                       for check in ("hosted", "locked", "server-lock", "released"))
RIDING = {"horse-tank": "tank", "horse-barrel": "storage", "horse-limited": "limited_barrel"}
MOBILE_FRAMES = {"moving-" + name for name in VEHICLE_FRAMES}
MOBILE_CHECKS = {"moving-" + name for name in VEHICLE_CHECKS}
MOBILE_FRAMES.update(label + suffix for label in RIDING for suffix in ("", "-saddled"))
RIDER_CHECKS = {"-mounted-input", "-hosted", "-matched-vehicle", "-authority", "-toggle-input", "-toggle",
                "-reopen-input", "-reopen", "-dismount", "-dismount-nearby", "-source-closed"}
MOBILE_CHECKS.update(label + suffix for label in RIDING for suffix in RIDER_CHECKS | {"-saddle-filter", "-saddle-hit"})


def mobile_evidence(version):
    # This release predates both stationary and moving tanks.
    if version == "1.21.11":
        return tuple({key for key in names if not key.startswith(("moving-tank", "horse-tank"))}
                     for names in (MOBILE_FRAMES, MOBILE_CHECKS))
    if version.startswith("26."):
        llama = {"llama-barrel" + suffix for suffix in RIDER_CHECKS | {"-carpet-filter", "-carpet-hit"}}
        return MOBILE_FRAMES | {"llama-barrel", "llama-barrel-carpeted"}, MOBILE_CHECKS | llama
    return MOBILE_FRAMES, MOBILE_CHECKS


def check_pack_backpack(mods, version):
    # NeoForge's mod list excludes the final build number from the file name.
    if mods.get("sophisticatedbackpacks") != PACK_BACKPACK[version].rsplit(".", 1)[0]:
        raise RuntimeError("Unexpected pack Sophisticated Backpacks release")


def stage(version, game, *, mounted=False, mobile=False, backpack=False, portable=False, worn=False, decoration=False):
    if worn and (not portable or version not in PACK_PROFILES):
        raise ValueError("Only the two pack releases provide the worn Curios fixture")
    if decoration and (mounted or mobile or backpack or portable):
        raise ValueError("Decoration Table fixtures need only the storage mod")
    if portable and (mounted or mobile or backpack):
        raise ValueError("The portable backpack fixture uses only Backpacks and Core")
    if (mounted or backpack) and (version not in ("1.20.1", "1.21.1") or mobile or (mounted and backpack)):
        raise ValueError("The Create fixture requires a supported standalone bearing profile")
    if version in PACK_PROFILES:
        source, releases = PACK_PROFILES[version]
        if decoration:
            releases = {mod: release for mod, release in releases.items() if mod != "sophisticatedstorageinmotion"}
        if portable or backpack:
            releases = {"sophisticatedcore": releases["sophisticatedcore"], "sophisticatedbackpacks": PACK_BACKPACK[version]}
            if backpack:
                releases.update({"sophisticatedbackpackscreateintegration": "0.2.3.194", "create": "6.0.10"})
        elif mounted:
            # ATM10's Create release includes Flywheel, Ponder and Registrate.
            releases = {mod: release for mod, release in releases.items() if mod != "sophisticatedstorageinmotion"}
            releases.update({"sophisticatedstoragecreateintegration": "0.1.25.260", "create": "6.0.10"})
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        pins = {item["path"]: item for item in lock["files"]}
        selection = [pins[f"mods/{mod}-{version}-{release}.jar"] for mod, release in releases.items()]
        if worn:
            selection.append(next(item for path, item in pins.items() if path.startswith("mods/curios-neoforge-")))
    else:
        source = "curseforge"
        runtime, files = PORT_PROFILES[version]
        if decoration:
            files = {mod: pin for mod, pin in files.items() if mod != "sophisticatedstorageinmotion"}
        if portable:
            files = {"sophisticatedcore": files["sophisticatedcore"], "sophisticatedbackpacks": PORT_BACKPACK[version]}
        elif backpack:
            files = {"sophisticatedcore": files["sophisticatedcore"], **FORGE_BACKPACK}
        elif mounted:
            files = {mod: pin for mod, pin in files.items() if mod != "sophisticatedstorageinmotion"}
            files.update(FORGE_MOUNTED)
        if mobile and "sophisticatedstorageinmotion" not in files:
            files = {**files, "sophisticatedstorageinmotion": PORT_MOBILE[version]}
        releases = {mod: release for mod, (release, *_) in files.items()}
        selection = [{"path": f"mods/{mod}-{version}-{release}.jar", "file": fid, "size": size, "sha512": sha}
                     for mod, (release, fid, size, sha) in files.items()]
    for item in selection:
        pack.download(item, game)
    # Sophisticated mods omit the final build number in their NeoForge metadata.
    expected = {mod: release if version == "1.20.1" or mod == "create" else release.rsplit(".", 1)[0]
                for mod, release in releases.items()}
    if worn:
        expected["curios"] = selection[-1]["path"].removeprefix("mods/curios-neoforge-").removesuffix(f"-{version}.jar") + f"+{version}"
    return runtime, expected, {"source": source, "files": selection}
