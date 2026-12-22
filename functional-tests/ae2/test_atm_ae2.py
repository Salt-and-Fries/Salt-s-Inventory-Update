"""Hosted AE2 plugin preflight for the ATM10 8.8 and ATM11 1.0.0 distributions.

Dispatch remote.yml with suite=unit and profile=functional-tests/ae2/test_atm_ae2.py.
The native jars are data for ASM. Never put them on the executing classpath.
"""
import hashlib
import importlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile
import time
import unittest
from urllib.error import URLError
from urllib.request import Request, urlopen
from zipfile import ZipFile

from qa.atm import ae2, pack


HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
AE2 = ROOT / "compatibility/ae2"
MIXIN = Path("java/com/salts_inventory_update/compat/ae2/mixin")
SEAMS = HERE.parent / "release-archive/optional-native-abi/source"
CENTRAL = "https://repo.maven.apache.org/maven2"
LIBRARIES = {
    f"{CENTRAL}/org/ow2/asm/asm/9.10.1/asm-9.10.1.jar":
        "ed825d10ab1399c8c0cb669e688cf0c8c82629b4c8399b58352b68e92ca10fcb",
    f"{CENTRAL}/org/ow2/asm/asm-tree/9.10.1/asm-tree-9.10.1.jar":
        "3dfb0d5b6a106cd40b5b250e39935fbf2f927f4477546a5369a3ac609cf0506b",
    f"{CENTRAL}/org/ow2/asm/asm-analysis/9.10.1/asm-analysis-9.10.1.jar":
        "dede75a21306b65974ecd8f87114ff6970f09fb794157a4ca09ab25c888c2bfc",
    f"{CENTRAL}/com/google/code/gson/gson/2.14.0/gson-2.14.0.jar":
        "2cbd119bf1961c28788310963dc80ba65f58cdeec1dd139c8bdb1240faa2c36f",
    f"{CENTRAL}/org/slf4j/slf4j-api/2.0.17/slf4j-api-2.0.17.jar":
        "7b751d952061954d5abfed7181c1f645d336091b679891591d63329c622eb832",
    "https://maven.fabricmc.net/net/fabricmc/sponge-mixin/0.15.4+mixin.0.8.7/sponge-mixin-0.15.4+mixin.0.8.7.jar":
        "4631f67da980ae2ac9e6e285a7df4680645e2f37a6a14acc775f97982162c2a2",
}

# Each pack's exact CurseForge file has a byte-identical Modrinth release.
# Also exercise the reviewed build pin so an ATM change cannot silently displace it.
TARGETS = {
    "1.21.1": [
        ("19.2.18", "KDnFUmMm", "39bc4cf733a4321631e2637a1a6dfd3527135fdac1b572534e6fd1f9eab7a6dd"
                               "92d56c5fa066263c95149c9b20cabdd1fd3dff80bea515381b1d2d754cad26c3"),
        # ATM10 file 9676922
        ("19.2.20", "7Ac6mXbf", "5caab83d4f4134d0161f22307aaf642c6ba89756490a2170986b236efca9ce2b"
                               "2aa95a1ba82d483227702369bc3cac7aaa4e45fec885059f8b5da4f0d30205b9"),
    ],
    "26.1.2": [
        ("26.1.13-beta", "nVSxZcom", "4c1fda04fc6bb0b5833530624dabc85968191fb9793deb51aaa59759fde86a4c"
                                    "df877e723d86e38675c4ae506a4ef25cf3951eaada12e4399004805ea6b48daa"),
        # ATM11 file 10466986
        ("26.1.16-beta", "7Si4j5q4", "d11f9c7da0c962720ca04a28a39df070133d5a034d96ec053657dbf386651d87"
                                    "f3d76a05822835a170b444324eac09fdd8b6da6cd9da9b30311836f90c65d5f3"),
    ],
}


def download(directory, url, expected):
    mirrors = (CENTRAL, "https://maven-central.storage-download.googleapis.com/maven2",
               "https://repo1.maven.org/maven2")
    for attempt in range(3):
        source = url.replace(CENTRAL, mirrors[attempt], 1)
        try:
            with urlopen(Request(source, headers={"User-Agent": "Salt-and-Fries/SIU-compatibility"}), timeout=45) as response:
                data = response.read()
            break
        except (URLError, TimeoutError) as failure:
            if attempt == 2:
                raise RuntimeError(f"Cannot download {url} from {source}") from failure
            print(f"Retrying pinned dependency after {source} returned {failure}", flush=True)
            time.sleep(2 ** attempt)
    actual = hashlib.new("sha512" if len(expected) == 128 else "sha256", data).hexdigest()
    if actual != expected:
        raise ValueError(f"Unexpected artifact for {source}: {actual}")
    dest = directory / url.rsplit("/", 1)[1]
    dest.write_bytes(data)
    return dest


class AtmAe2Test(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.directory = Path(cls.enterClassContext(tempfile.TemporaryDirectory()))
        cls.libraries = [download(cls.directory, url, pin) for url, pin in LIBRARIES.items()]

    def compile_probe(self, minecraft, name):
        source = AE2 / "versions" / minecraft / "neoforge/src/main"
        classes = self.directory / name
        classes.mkdir()
        subprocess.run([
            "javac", "-proc:none", "-cp", os.pathsep.join(map(str, self.libraries)), "-d", classes,
            *sorted((SEAMS / "org").rglob("*.java")), SEAMS / "probe/logging/ProbeProvider.java",
            HERE / "atm/OptionalAbiMain.java",
            AE2 / "src/main/java/com/salts_inventory_update/compat/ae2/menu/AdvancedAeProtocol.java",
            AE2 / "src/main" / MIXIN / "AE2MixinPlugin.java",
            AE2 / "src/main" / MIXIN / "NativeInstructionCodec.java",
            AE2 / "src/main" / MIXIN / "NativeClassPatch.java",
            source / MIXIN / "NativeDesktopPatchPlugin.java",
            *sorted((source / MIXIN / "nativehooks").glob("*.java")),
        ], check=True, timeout=60)
        provider = classes / "META-INF/services/org.slf4j.spi.SLF4JServiceProvider"
        provider.parent.mkdir(parents=True)
        provider.write_text("probe.logging.ProbeProvider\n", encoding="utf-8")
        return os.pathsep.join(map(str, [classes, source / "resources", *self.libraries]))

    def test_forge_packets(self):
        # The test harness references the modern activation plugin. This mode only
        # reads the legacy Forge packet classes, without initializing that plugin.
        classpath = self.compile_probe("1.21.1", "forge-packets")
        pin, = (dict(project=project, file=file, path=path, size=size, sha512=digest)
                for project, file, path, size, digest in ae2.FORGE_FILES if project == 1084104)
        pack.download(pin, self.directory)
        advanced = self.directory / pin["path"]
        with ZipFile(advanced) as addon:
            embedded, = [path for path in addon.namelist() if path.startswith("META-INF/jarjar/ae2addonlib-")
                         and path.endswith(".jar")]
            library = self.directory / Path(embedded).name
            library.write_bytes(addon.read(embedded))
        subprocess.run(["java", "-cp", classpath, "probe.OptionalAbiMain", "forge-packets", advanced, library],
                       check=True, timeout=30)

    def exercise(self, minecraft):
        source = AE2 / "versions" / minecraft / "neoforge/src/main"
        classpath = self.compile_probe(minecraft, minecraft)
        jars = [download(self.directory,
                         f"https://cdn.modrinth.com/data/XxWD5pD3/versions/{file}/appliedenergistics2-{version}.jar",
                         pin) for version, file, pin in TARGETS[minecraft]]
        lock = pack.read_lock({"1.21.1": "atm10", "26.1.2": "atm11"}[minecraft])
        pin, = [item for item in lock["files"] if item["project"] == 1084104]
        pack.download(pin, self.directory)
        advanced = self.directory / pin["path"]
        extended_pin, = [item for item in lock["files"] if item["project"] == 892005]
        pack.download(extended_pin, self.directory)
        extended = self.directory / extended_pin["path"]
        wrapper = (source / MIXIN.parent / "extended/mixin/ContainerUpdatesMixin.java").read_text(encoding="utf-8")
        owners = re.findall(r'"((?:appeng|com\.glodblock)\.[.\w]+)"', wrapper)
        self.assertIn("com.glodblock.github.extendedae.container.ContainerModExportBus", owners)
        self.assertIn("appeng.menu.implementations.PatternAccessTermMenu", owners)
        with ZipFile(advanced) as addon:
            config = json.loads(addon.read("mixins.aae.json"))
            self.assertIn("cpu.MixinCraftingCPUMenu", config["mixins"])
            cpu_mixin = config["package"] + ".cpu.MixinCraftingCPUMenu"
            embedded, = [path for path in addon.namelist() if path.startswith("META-INF/jarjar/ae2addonlib-")
                         and path.endswith(".jar")]
            library = self.directory / Path(embedded).name
            library.write_bytes(addon.read(embedded))
        for (version, _, _), jar in zip(TARGETS[minecraft], jars, strict=True):
            for side in ("client", "server"):
                with self.subTest(jar=jar.name, side=side):
                    subprocess.run(["java", "-cp", classpath, "probe.OptionalAbiMain", jar, side, jars[0], version,
                                    advanced, cpu_mixin, extended, library, *owners],
                                   check=True, timeout=90)

    def test_atm10(self):
        self.exercise("1.21.1")

    def test_atm11(self):
        self.exercise("26.1.2")

    def test_portable_pins(self):
        targets = json.loads((ROOT / "compatibility/coverage-targets.json").read_bytes())["targets"]
        for mc in ("26.2", "26.3"):
            build, = [t["integrations"]["ae2"] for t in targets if t["minecraft"] == mc and t["loader"] == "neoforge"]
            base = download(self.directory, build["download_url"], build["sha512"])
            classpath = self.compile_probe(mc, "portable-" + mc)
            pin, = [dict(project=project, file=file, path=name, size=size, sha512=digest)
                    for project, file, name, size, digest in ae2.EXTRA_FILES[mc] if project == 223794]
            jars = {build["version"]: base}
            if pin["sha512"] != build["sha512"]:
                pack.download(pin, self.directory)
                jars[ae2.PINS[mc][1]["ae2"]] = self.directory / pin["path"]
            for version, jar in jars.items():
                for side in ("client", "server"):
                    with self.subTest(jar=jar.name, side=side):
                        subprocess.run(["java", "-cp", classpath, "probe.OptionalAbiMain",
                                        jar, side, base, version, "portable"], check=True, timeout=90)

    def test_addon_field_ownership(self):
        classes = self.directory / "addon-fields"
        native = AE2 / "src/main" / MIXIN.parent / "nativeview"
        subprocess.run(["javac", "-proc:none", "-d", classes, native / "AddonFields.java",
                        native / "AdvancedAeLayout.java", HERE / "atm/AddonFieldsProbe.java"],
                       check=True, timeout=30)
        subprocess.run(["java", "-cp", classes, "com.salts_inventory_update.compat.ae2.nativeview.AddonFieldsProbe"],
                       check=True, timeout=30)

    def test_equipment_selectors_remain_native_in_each_visibility_patch(self):
        sys.path.insert(0, str(ROOT / "tools"))
        try:
            generator = importlib.import_module("generate-ae2-native-deltas")
        finally:
            sys.path.pop(0)
        for path in (AE2 / "versions").glob("*/*/src/main/resources/ae2-native-patches*/appeng/menu/AEBaseMenu.json"):
            with self.subTest(file=path):
                patch = json.loads(path.read_bytes())
                method, = (m for m in patch["methods"] if m["name"] == "isPlayerInventorySlot")
                nodes = method["instructions"]
                self.assertEqual(nodes[9]["constant"], {"kind": "string", "value": "AAE_ARMOR"})
                self.assertEqual([n["name"] for n in nodes if n.get("owner") == "appeng/menu/SlotSemantics"],
                                 ["PLAYER_INVENTORY", "PLAYER_HOTBAR"])
                self.assertEqual((nodes[13]["op"], nodes[13]["label"]), (154, "o3"))
                generator.validate_labels(method)
                original = list(nodes)
                nodes[7:16] = [nodes[14]]
                generator.armor_selector_visibility(patch)
                self.assertEqual(nodes, original)
                generator.armor_selector_visibility(patch)
                self.assertEqual(nodes, original)

    def test_slot_renderers_reproduce_from_transfer(self):
        def renderer(minecraft, loader="neoforge", suffix=""):
            path = (AE2 / "versions" / minecraft / loader / "src/main/resources"
                    / ("ae2-native-patches" + suffix) / "appeng/client/gui/AEBaseScreen.json")
            return next(m for m in json.loads(path.read_bytes())["methods"]
                        if m["name"] == "extractDesktopRealSlots" and "java/util/function/Function" in m["desc"])

        sys.path.insert(0, str(ROOT / "tools"))
        try:
            transfer = importlib.import_module("transfer-ae2-native-deltas")
            ae19 = importlib.import_module("transfer-ae2-legacy-common-deltas")
            ae15 = importlib.import_module("transfer-ae2-15-screen-deltas")
        finally:
            sys.path.pop(0)
        source = transfer.remap_pipeline(renderer("26.3"))
        self.assertEqual(renderer("26.2"), transfer.adapt_added_method(source, "26.2-neoforge"))
        stock = (AE2 / "versions/26.1.2/neoforge/src/main/resources"
                 / "ae2-native-patches-26.1.13-beta/extractDesktopRealSlots.json")
        self.assertEqual(json.loads(stock.read_bytes()), renderer("26.2"))
        self.assertEqual(renderer("26.1.2"), transfer.adapt_added_method(source, "26.1.2-neoforge"))
        source = ae19.legacy_inventory({"methods": [renderer("26.3")]}, ae19.SCREEN)
        native = ae19.desktop_graphics_method(source["methods"][0])
        self.assertEqual(renderer("1.21.1"), native)
        target = ae15.adapt({"class": ae15.SCREEN, "methods": [native]})
        ae15.legacy_slot_highlight_contract(target)
        for loader in ("forge", "fabric"):
            with self.subTest(loader=loader):
                self.assertEqual(renderer("1.20.1", loader), target["methods"][0])
                runtime = renderer("1.20.1", loader, "-runtime")["instructions"]
                calls = [n for n in runtime if n.get("name") == "renderCustomSlotHighlight"]
                graphics = "net/minecraft/class_332" if loader == "fabric" else "net/minecraft/client/gui/GuiGraphics"
                self.assertEqual([(ae15.SCREEN, f"(L{graphics};III)V")], [(n["owner"], n["desc"]) for n in calls])
                self.assertNotIn("container/slot_highlight_", json.dumps(runtime))
