"""Pinned Forbidden & Arcanus machines and full-screen research journal."""

from . import pack

MOD = "forbidden_arcanus"
ROOT = "com.stal111.forbidden_arcanus.client.gui.screen."
PROFILES = {
    "1.20.1": ("47.4.0", "1.20.1-2.2.6", "1.1.2"),
    "1.21.1": ("atm10", "2.6.2", "1.1.6"),
    "26.1.2": ("atm11", "2.8.0", "1.1.7"),
    "26.2": ("26.2.0.90", "2.8.0", "1.1.7"),
    "26.3": ("26.3.0.100", "2.8.0", "1.1.9"),
}
PINS = {
    "1.20.1": [
        (5198323, "forbidden_arcanus-1.20.1-2.2.6.jar", 2783387,
         "7cb486768fac70011c02f3fb2136ae4dd331253edbc70f1240417b22f6daa43e"
         "07dd9748b9a92ebe5153cb0d4f397b764e820f8366a6d0f39b9f08e0fbea6388"),
        (5189548, "valhelsia_core-forge-1.20.1-1.1.2.jar", 203313,
         "cf8ab2951432209e83be5ddfd9eddc8c31d9e01b64d66194bb2c9dac08943090"
         "75839a7d1f9a9356f8a6f1ca76f4d8d6b3736123767a920f403173c1b7060bbf")],
    "26.2": [
        (9778517, "forbidden_arcanus-neoforge-26.2-2.8.0.jar", 3704528,
         "73454225d130793d1d8a9fd05a12f741f0c96d99e4ec776eaf0bcb37834d2338"
         "8d15b0f828d7d3680c27e66e16e2613a42c2af18ed844891c6e7e7131bb92338"),
        (9778500, "valhelsia_core-neoforge-26.2-1.1.7.jar", 114760,
         "fdef094af2782dabd9ab404cfb96644607a14a98fda847e2a7fdb2c718e29c4e"
         "2114325f5e56c181c972f4bf054374a3750f09eac072a00f7c253909f09ad479")],
    "26.3": [
        (10216121, "forbidden_arcanus-neoforge-26.3-2.8.0.jar", 3699653,
         "af37ce7d386961c4edeb3b380b465402dd22ff258c23de35265b8db09ef33bfd"
         "a9e277068de8e3f277f2a622372e0bb4ef2e81281decd17fb878f57297c754c9"),
        (10216104, "valhelsia_core-neoforge-26.3-1.1.9.jar", 127266,
         "6ec9192c4fd8a934b564dc8ab1c5cb012962331514ac40ab927d3895eba54237"
         "8a82eec240bc3df020962429accd7fd35f79ff8939a2750143767641d0f7f6bb")],
}
FRAMES = {"fa-forge", "fa-clibano"}
CHECKS = set()


def blocks(mc):
    forge = "hephaestus_forge_tier_1" if mc == "1.21.1" else "hephaestus_forge"
    result = {"fa-forge": MOD + ":" + forge}
    if mc != "1.20.1":
        result["fa-research"] = MOD + ":research_desk"
    if mc.startswith("26."):
        result["fa-wand"] = MOD + ":wand_desk"
    result["fa-clibano"] = MOD + ":clibano_center"
    return result


def screens(mc):
    return {
        "fa-forge": ("HephaestusForgeScreen", "hephaestus_forge", 45),
        "fa-clibano": ("ClibanoScreen", "clibano", 41 if mc.startswith("26.") else 43),
        "fa-wand": ("wand.WandDeskScreen", "wand_desk", 40),
        "fa-research": ("research.ResearchScreen", "research_desk", 0),
    }


def stage(version, game):
    source, release, core = PROFILES[version]
    projects = (309858, 416935)
    if source.startswith("atm"):
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        records = [next(entry for entry in lock["files"] if entry["project"] == project) for project in projects]
    else:
        runtime = source
        records = [{"project": project, "file": file, "path": "mods/" + path, "size": size, "sha512": sha}
                   for project, (file, path, size, sha) in zip(projects, PINS[version], strict=True)]
    for record in records:
        pack.download(record, game)
    return runtime, {MOD: release, "valhelsia_core": core}, {"source": source, "files": records}
