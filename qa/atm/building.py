"""Creative pickup, Measurements box lifecycle, Additional Lights wand and Bridging assist."""
from . import catalogfiles, catalogitems, fabric

PROFILES = catalogitems.PROFILES
MOD_MENU = {
    "1.20.1": ("lEkperf6", "7.2.2",
        "9a7837e04bb34376611b207a3b20e5fe1c82a4822b42929d5b410809ec4b88ff3cac8821c4568f880775bafa3c079dfc7800f8471356a4046248b12607e855eb"),
    "1.21.1": ("6lgOkclV", "11.0.5",
        "92e8e96267ff18d320903090f2ad9b32408a218919f5a0d578e232ad774c89d49a34a8271806652be7d6283f24e98432bc4af7f95855e78b843f9100d68696c7"),
    "1.21.11": ("cLkYaVuL", "17.0.1",
        "cb68cc39c8da66d05a1d2054a0e7b62144881e0cdb5fd681bc4f337b1313fafac394246f4e0aa0c4b6343db9e9750250a00c1bb72689b762da685ce1ccfee51f"),
    "26.1.2": ("ZJ6YTrMY", "18.0.2",
        "37393e1d4a23a548463e92eb0687af69034ee7c308bd1d2d27d78df0292f124c4463f19d4b53128b59cda4e02d01d7ae09f06456d10abde19b6e450163e50e97"),
    "26.2": ("iRo7AZXf", "20.0.3",
        "c8224aa7a460d0c56ccb9978a112e4ad0d3eb17e2796e0c468a2392d220749f4f602838a11b3666145462c26078a879ab8a2fc177aa440f58e189c92a0088d6e"),
    "26.3": ("Gu63yAGP", "21.0.2",
        "981670d772d33c463f817d7c93b2197ff3aad482a891795c12ce1d58f9415df436844f6ac8ebad48c15ec450e52c35964dd303aef8bcd53ff773104e0760688d"),
}
FRAMES, CHECKS = catalogitems.transfers({"measurements"})
CONTROLS = dict.fromkeys(("measure-start", "measure-preview", "measure-done", "measure-read", "measure-resume",
                          "bridge-crosshair", "bridge-off", "bridge-placed"), "")
CONTROLS["measure-inventory"] = "net.minecraft.client.gui.screens.inventory.InventoryScreen"
CONTROLS["bridge-options"] = "dev.isxander.yacl3.gui.YACLScreen"
CONTROLS["cloth-options"] = CONTROLS["cloth-expand"] = "me.shedaniel.clothconfig2.gui.GlobalizedClothConfigScreen"
CHECKS.update(CONTROLS)
CHECKS.update({"measure-ready", "measure-clear", "measure-retreat", "measure-return",
               "bridge-ready", "bridge-on", "bridge-authority", "bridge-close",
               "cloth-collapse", "cloth-options-close"})


def additional(mods):
    if "additional_lights" not in mods:
        return set(), set()
    frames, checks = catalogitems.transfers({"additional_lights"})
    if mods["additional_lights"].startswith("3."):
        ordering = {"lights-controls", "lights-reverse", "lights-color", "lights-reopen", "lights-search"}
        frames.update(ordering)
        checks.update(ordering | {"lights-scroll", "lights-ordinary", "lights-reset", "lights-restore"})
    return frames | {"wand-help"}, checks | {"wand-help", "wand-release"}


def settings(mc, mods, desktop):
    fabric = "modmenu" in mods
    section = "net.neoforged.neoforge.client.gui.ConfigurationScreen$ConfigurationSectionScreen"
    cloth = "me.shedaniel.clothconfig2.gui.ClothConfigScreen"
    frames = {}
    checks = {"building-parent", "building-return"}
    if not fabric and mc != "1.20.1":
        checks.add("building-config-port")
    if mc != "1.20.1" or fabric:
        frames["measure-options"] = cloth if fabric and mc.startswith("1.") else section
        if frames["measure-options"] == section:
            frames["measure-fields"] = section
    if mc not in ("1.20.1", "1.21.1"):
        frames["lights-options"] = section
        if fabric:
            frames["lights-options"] = cloth if mc == "1.21.11" else "com.mgen256.al.client.gui.AdditionalLightsConfigScreen"
            if mc.startswith("26."):
                checks.update(("lights-change", "lights-cancel", "lights-verify"))
    if desktop:
        frames["core-options"] = "com.salts_inventory_update.client.SaltsInventoryConfigScreen"
        if fabric:
            frames["compat-options"] = frames["core-options"]
    return frames, checks | frames.keys() | {name + "-close" for name in frames}


def mod_menu(mc):
    file, version, sha512 = MOD_MENU[mc]
    return dict(mod="modmenu", project_id="mOgUt4GM", version_id=file,
                filename=f"modmenu-{version}.jar", sha512=sha512)


def inputs(mc, loader):
    projects = {"bridging-mod": "bridgingmod", "measurements": "measurements", "yacl": "yet_another_config_lib_v3"}
    if (mc, loader) != ("1.20.1", "fabric"):
        projects["additional-lights"] = "additional_lights"
    projects["cloth-config"] = "cloth-config" if loader == "fabric" else "cloth_config"
    if loader == "neoforge" or (loader == "fabric" and mc.startswith("26.")):
        projects["forge-config-api-port"] = "forgeconfigapiport"
    pins = catalogfiles.inputs(mc, loader, projects, {}, ("Native", "Shared"))
    if loader == "fabric":
        pins.append(mod_menu(mc))
    return pins


def stage(mc, game):
    loader = "forge" if mc == "1.20.1" else "neoforge"
    files = inputs(mc, loader)
    expected = {}
    for pin in files:
        mod = pin["mod"]
        name = pin["filename"][:-4]
        if mod == "bridgingmod":
            release = name.split("-", 1)[1].removesuffix(f".{loader}-release").replace("-", "+")
        elif mod == "yet_another_config_lib_v3":
            release = name.split("-", 1)[1].replace("-26.", "+26.")
        elif mod == "cloth_config":
            release = name.removesuffix("-" + loader).rsplit("-", 1)[1]
        elif mod == "forgeconfigapiport":
            release = name.split("-v", 1)[1].split("-", 1)[0]
        else:
            release = name.rsplit("-", 1)[1]
        expected[mod] = release
    return catalogfiles.runtime(mc, loader), expected, {"artifacts": [fabric.artifact(pin, game) for pin in files]}
