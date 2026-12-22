"""Hosted Sophisticated Storage tank profiles for both packs and later NeoForge ports."""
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
    "1.21.11": ("21.11.42", {
        "sophisticatedcore": ("1.5.2.2348", 8985874, 1922197,
            "60656cc6ebfbe83b0ee6fd18e5fd7c7e714c5e050c07c792709c09eb3089367b07ce4a25557894c47e542ecb147c051d0ec9dc2a950bb8c0c17afe9b77680b87"),
        "sophisticatedstorage": ("1.5.102.2142", 8985993, 1983530,
            "10a5c8fb4ca8f6b1d2355697dd9dd37b10779f8d9b4d90bcdd6f1473794a5788dc7bae0c7c544a86e407fbc4bf9b82b342e41c36e6c5c88b1ad221b8c207e000"),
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
PORT_MOBILE = {
    "1.21.11": ("0.10.32.361", 8687972, 427887,
        "240abbf0dec925611b439fe7b9d77bad314b5fc2070a6dd0c567434e6f7ff65b889538f56747ba1db6c6f32947b87f593c849f4c7565294ebbb90a155fadef0b"),
    "26.2": ("0.10.43.422", 10466971, 458201,
        "a87025310c64777e3e30f8d1735f6285e157356a06427833bfacc667fb54b9dbffe902ee3f70558c162cdbd92fcf66e950b11eefd1bd04146f41d492500ee04f"),
    "26.3": ("0.10.43.423", 10467075, 457422,
        "153ab48c7b1e80c38d4316f0e8a2300f9fde8d1580f3e0fd46f6d6f13d9b863fc063f9fdbbc6cca5a7508efcde09464515a1608759c1330271801e666b1457a1"),
}
NATIVE_FRAMES = {"tank-filled", "tank-fluid-tooltip", "tank-drained"}
FRAMES = NATIVE_FRAMES | {"sophisticated-netherite-tank", "tank-advanced-pump", "tank-pump-disabled"}
CHECKS = {"tank-survival", "tank-hosted-layout", "tank-client-empty", "tank-four-slot-targets",
          "tank-picked-water", "tank-release-outside", "tank-fill-authority", "tank-drain-authority",
          "tank-inventory-conserved", "tank-tooltip-name", "tank-tooltip-background", "tank-netherite-rail",
          "tank-pump-enable-alignment", "tank-pump-enable-server", "tank-pump-disable-alignment", "tank-pump-disable-server",
          "tank-pump-server", "tank-pump-tab", "sophisticated-netherite-tank-captured-session",
          "sophisticated-netherite-tank-api-definition", "sophisticated-netherite-tank-session-closed"}
VEHICLE_MENUS = {"tank", "barrel", "barrel-settings", "barrel-returned", "limited", "limited-settings", "limited-returned"}
VEHICLE_FRAMES = VEHICLE_MENUS | {"tank-filled", "tank-drained", "barrel-loaded", "limited-loaded"}
VEHICLE_CHECKS = {name + "-hosted" for name in VEHICLE_MENUS} | {
    "tank-fill-authority", "tank-drain-authority", "tank-source-closed", "barrel-source-closed", "limited-source-closed"}
VEHICLE_CHECKS.update(kind + suffix for kind in ("barrel", "limited") for suffix in ("-load", "-escape", "-authority"))
MOUNTED_FRAMES = {"mounted-" + name for name in VEHICLE_FRAMES}
MOUNTED_CHECKS = {"mounted-" + name for name in VEHICLE_CHECKS} | {"tank-survival"}
MOUNTED_CHECKS.update(f"mounted-{kind}-restored" for kind in ("tank", "barrel", "limited"))
MOUNTED_CHECKS.update(f"mounted-{kind}-contents-restored" for kind in ("barrel", "limited"))
RIDING = {"horse-tank": "tank", "horse-barrel": "storage", "horse-limited": "limited_barrel"}
MOBILE_FRAMES = {"moving-" + name for name in VEHICLE_FRAMES}
MOBILE_CHECKS = {"moving-" + name for name in VEHICLE_CHECKS}
MOBILE_FRAMES.update(label + suffix for label in RIDING for suffix in ("", "-saddled"))
MOBILE_CHECKS.update(label + suffix for label in RIDING for suffix in (
    "-mounted-input", "-hosted", "-matched-vehicle", "-saddle-filter", "-saddle-hit", "-authority", "-toggle-input", "-toggle", "-reopen-input",
    "-reopen", "-dismount", "-dismount-nearby", "-source-closed"))


def mobile_evidence(version):
    # This release predates both stationary and moving tanks.
    if version == "1.21.11":
        return tuple({key for key in names if not key.startswith(("moving-tank", "horse-tank"))}
                     for names in (MOBILE_FRAMES, MOBILE_CHECKS))
    return MOBILE_FRAMES, MOBILE_CHECKS


def stage(version, game, *, mounted=False, mobile=False):
    if version in PACK_PROFILES:
        source, releases = PACK_PROFILES[version]
        if mounted:
            # ATM10's Create release includes Flywheel, Ponder and Registrate.
            releases = {mod: release for mod, release in releases.items() if mod != "sophisticatedstorageinmotion"}
            releases.update({"sophisticatedstoragecreateintegration": "0.1.25.260", "create": "6.0.10"})
        lock = pack.read_lock(source)
        neo = lock["neoforge"]
        pins = {item["path"]: item for item in lock["files"]}
        selection = [pins[f"mods/{mod}-{version}-{release}.jar"] for mod, release in releases.items()]
    else:
        source = "curseforge"
        neo, files = PORT_PROFILES[version]
        if mobile:
            files = {**files, "sophisticatedstorageinmotion": PORT_MOBILE[version]}
        releases = {mod: release for mod, (release, *_) in files.items()}
        selection = [{"path": f"mods/{mod}-{version}-{release}.jar", "file": fid, "size": size, "sha512": sha}
                     for mod, (release, fid, size, sha) in files.items()]
    for item in selection:
        pack.download(item, game)
    # Sophisticated mods omit the final build number in their NeoForge metadata.
    expected = {mod: release if mod == "create" else release.rsplit(".", 1)[0] for mod, release in releases.items()}
    return neo, expected, {"source": source, "files": selection}
