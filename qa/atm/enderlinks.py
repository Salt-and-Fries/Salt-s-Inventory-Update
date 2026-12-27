"""Enderthing key inventories and Ender Storage pouch frequencies."""

from . import draconic, pack

PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
SCREENS = {
    "enderthing:passcode": ("dev.gigaherz.enderthing.gui.PasscodeScreen", (36,)),
    "enderthing:key": ("dev.gigaherz.enderthing.gui.KeyScreen", (63,)),
    "enderstorage:ender_item_storage": ("codechicken.enderstorage.client.gui.GuiEnderItemStorage", (45, 63, 90)),
}
FRAMES = {"link-code", "link-set", "link-pack", "link-vault"}
CHECKS = {"link-editor", "link-palette", "link-save", "link-label-22", "link-label-35", "link-label-66", "link-label-100",
          "link-pack-locks", "link-pack-held", "link-pack-released", "link-key-route", "link-key-server",
          "link-key-take", "link-key-return", "link-key-close", "link-lock-install",
          "link-private-locks", "link-private-held", "link-private-revoke", "link-private-released",
          "link-bound-install", "link-bound-uuid", "link-other-install", "link-other-uuid"}
CHECKS.add("link-vanilla-storage")
CHECKS.update(f"{route}-obstruct-{probe}" for route in ("link", "link-vault")
              for probe in ("denied", "shut-viewer", "shut-lid"))
CHECKS.update(f"link-{route}-{state}-{probe}" for route in ("vanilla", "key", "vault", "bound", "other")
              for state in ("active", "shut") for probe in ("viewer", "lid"))
CHECKS.update(f"link-{route}-{probe}" for route in ("vanilla", "key", "vault")
              for probe in ("retained", "restored", "hidden-shut-viewer", "hidden-shut-lid",
                            "resumed-active-viewer", "resumed-active-lid"))
THINGS = {
    "1.20.1": (244421, 4582536, "Enderthing-1.20-1.4.6.jar", 174391,
        "bb0d34484d8216b8a8c117f6914c567ba4ef2652964dae7d4915de478bd0ce1e"
        "37e6792ac30b2b489a345f86b1aa5f19ca391233e6f8176077a3e34f43f826af"),
    "1.21.1": (244421, 5518232, "Enderthing-1.21-1.5.3.jar", 176518,
        "be46414725114a68cc165dd150c7a5df1c0ce01a9cade3f38623138248a27952"
        "51cdef48067df70029ac2338f91e9c148a8fcc153e58e2df278ae6491ff93b79"),
    "1.21.11": (244421, 7825444, "Enderthing-1.21.11-1.9.1.jar", 190077,
        "516c04cc3e43ddc706a6a0dde1e6b087391f9bd7af57abf5de9a3a25122ce396"
        "2691840b6cd9e817313e92fb2f23a9b4b6c1b3c368879cc9cff8140853146e10"),
    "26.2": (244421, 8615343, "Enderthing-26.2-1.11.2.jar", 187970,
        "7d3804fb518f8587fee4cbc060b9ad150c76218e65d3b5b38357189ebf1f0e60"
        "2fcb51f2f5c70c76c9376eb8f6028e2ed6af9bb196b0ce724cf74e34fbbbb782"),
    "26.3": (244421, 9345675, "Enderthing-26.3-1.12.0.jar", 186940,
        "859ef7b5c0ee95048acfcb6e4e3541d8d6dd0b4c7445049ff8e76e69813cd341"
        "e2a6393828485f9d38d7e3c12b052100a6a8a4619a1f70cf75f471c98b25a837"),
}
CHESTS = {
    "1.20.1": (245174, 5292573, "EnderStorage-1.20.1-2.11.0.188-universal.jar", 246017,
        "10a14c81575a8f1827e0fae5b8d2ec477053b7f9962348233e9f6c5b3e92cd7a"
        "45ce0af3b67175d485636f8fed3a873177f8ccd7e19ef36b8391fb1c1f423e9a"),
    "1.21.11": (245174, 10493576, "EnderStorage-1.21.11-2.14.0.194.jar", 282397,
        "7a002b74b655a87f905d857c5c88c4a74e19d1efd69433ab4321a5716c2d170f"
        "8b15d57c4aefa58e9372a7718688cb4526a8a747a74d3522b9bb72f368dbb9c5"),
}
LIBRARY = (242818, 10493569, "CodeChickenLib-1.21.11-4.7.0.536.jar", 1398748,
        "401f6572d25d1767c09365fe851302faa14857d0a547ea309f54ef91cd5320f2"
        "027446462c95456bc9a9ceb309e0781174ee41821d0d887a3186c8f2b7dd8822")


def routes(mc):
    menus = {"link-code": ("enderthing:pack", "enderthing:passcode"),
             "link-set": ("enderthing:pack", "enderthing:passcode"),
             "link-pack": ("enderthing:pack", "enderthing:key"),
             "link-vault": ("enderthing:key_chest", "enderthing:key"),
             "link-private": ("enderthing:pack", "enderthing:key"),
             "link-bound": ("enderthing:key_chest", "enderthing:key"),
             "link-other": ("enderthing:key_chest", "enderthing:key"),
             "link-global": ("enderthing:pack", "enderthing:key")}
    if mc.startswith("1."):
        menus.update({"link-chest": ("enderstorage:ender_chest", "enderstorage:ender_item_storage"),
                      "link-retuned": ("enderstorage:ender_chest", "enderstorage:ender_item_storage"),
                      "link-pouch": ("enderstorage:ender_pouch", "enderstorage:ender_item_storage"),
                      "link-owned": ("enderstorage:ender_pouch", "enderstorage:ender_item_storage")})
    return menus


def _pin(spec):
    project, file, name, size, digest = spec
    return dict(project=project, file=file, path="mods/" + name, size=size, sha512=digest)


def configure(mc, game):
    # Exercise both alternatives to ATM10's default 3 x 9 without multiplying
    # launches. Forge remaps the mods from a separate directory, but CCL
    # always reads its legacy .cfg from the running client's game directory.
    size = {"1.20.1": 0, "1.21.11": 2}[mc]
    config = game / "config" / "EnderStorage.cfg"
    config.parent.mkdir(parents=True, exist_ok=True)
    config.write_text(f'I:"item_storage_size"={size}\n', encoding="utf-8")
    return {"item_storage_size": size}


def stage(mc, game):
    pins = []
    runtime = {"1.20.1": "47.4.0", "1.21.11": "21.11.42", "26.2": "26.2.0.90", "26.3": "26.3.0.100"}.get(mc)
    source = "forge" if mc == "1.20.1" else "neoforge"
    if mc in ("1.21.1", "26.1.2"):
        source = "atm10" if mc == "1.21.1" else "atm11"
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
        projects = (242818, 245174) if source == "atm10" else (244421,)
        pins.extend(p for p in lock["files"] if p["project"] in projects)
    if mc != "26.1.2":
        pins.append(_pin(THINGS[mc]))
    if mc in CHESTS:
        pins.append(_pin(CHESTS[mc]))
        pins.append(next(pin for pin in draconic.FORGE if pin["project"] == 242818)
                    if mc == "1.20.1" else _pin(LIBRARY))
    expected = {"enderthing": {"1.20.1": "1.4.6", "1.21.1": "1.5.3", "1.21.11": "1.9.1",
                               "26.1.2": "1.10.3", "26.2": "1.11.2", "26.3": "1.12.0"}[mc]}
    if mc.startswith("1."):
        expected["enderstorage"], expected["codechickenlib"] = {
            "1.20.1": ("2.11.0.188", "4.4.0.528"), "1.21.1": ("2.13.0.191", "4.6.1.529"),
            "1.21.11": ("2.14.0.194", "4.7.0.536")}[mc]
    for pin in pins:
        pack.download(pin, game)
    return runtime, expected, {"source": source, "files": pins}
