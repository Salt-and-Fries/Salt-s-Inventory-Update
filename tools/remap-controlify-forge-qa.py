"""Run ModDev's genuine SRG_TO_MCP tool on original packaged Forge QA inputs.

Only QA copies are produced. Published dependencies and final Salt artifacts are
preserved, hashed, and linked to their named-runtime derivatives in the evidence.
See neoforged/ModDevGradle LEGACY.md and tasks/RemapOperation.java.
"""
import argparse
import csv
import hashlib
import io
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
import zipfile


# These Forge 1.20.1 releases embed SRG selectors in mixin annotations without a
# refmap. ModDev's SrgMcpRenamer translates member references but leaves these
# string constants untouched. Only the named QA derivative needs this step.
BOOSTER_SHA512 = ("52ef295ecce7f679b6e502e4abdfb7ca57465b7df2b44fbf63c1af35311dfd04"
                  "bf5c201ce00bd30712fcca399b4bf7567aaa45f27dff27bf80f9a29920caddca")
BOOSTER_MIXINS = "uk/co/hexeption/aeinfinitybooster/mixins/"
BOOSTER_SELECTORS = {
    BOOSTER_MIXINS + "MixinRestrictedInputSlot.class": ("m_5857_",),
    BOOSTER_MIXINS + "MixinWirelessBlockEntityRemove.class": ("m_7651_",),
    BOOSTER_MIXINS + "MixinWirelessMenu.class": ("m_38946_", "Lappeng/menu/AEBaseMenu;m_38946_()V"),
}
CHUNKS_SHA512 = ("5efbb6dd2d44365bdb7250611a4b38e4868fd040b89bb3e3351845b8c43f9341"
                 "c7d743b45802e4e07731e1547f08b14187e74606be1dad8296e0c105ca33d9b7")
CHUNKS_MIXINS = "dev/ftb/mods/ftbchunks/core/mixin/"
CHUNKS_SELECTORS = {
    CHUNKS_MIXINS + "UtilMixin.class": ("m_137580_",),
    CHUNKS_MIXINS + "ArmorStandMixin.class": ("m_7111_",),
    CHUNKS_MIXINS + "ChunkMapMixin.class": ("m_183879_",),
    CHUNKS_MIXINS + "ClientPacketListenerMixin.class": ("m_5771_", "m_183388_", "m_6773_"),
    CHUNKS_MIXINS + "GuiMixin.class": ("m_280523_",),
    CHUNKS_MIXINS + "PistonBaseBlockMixin.class": (
        "m_60181_", "Lnet/minecraft/world/level/block/piston/PistonStructureResolver;m_60436_()Ljava/util/List;"),
}
BWG_SHA512 = ("975e6e170138afb8058de8ccc4d237dc3922779a0d5d26d849da8d6470eff0c7"
              "903ef67373eeae631c15dee4acbcf69c49ebeb52291be6c4de710df61419a5ce")
CORGI_SHA512 = ("877085c2cab93fe23b09b3e52063fee0c2cfa83dfcd40c62c3c130b8a721e68b"
                "1b46bd7cda0b15b86e5d00aae7f0132c8438c9a3287846db2b2a1c489d20cf0b")
TREES_SHA512 = ("dd38a4af1a591cf2fcda2c3eedbb2f1aaae924edf443f56833595455dbe91528"
                "539ad73b5cedba398b6de095c75ec94c262d260eaef8be79a826c742a72e2ba1")
BUMBLEZONE_SHA512 = ("563d8357fca4b7f622bfbac533ca38c71b9915686a5fa0fd6fabda0ccfd933f6"
                     "af43b692a5d74d20414b43e46f72ec1ed4e5e71259e9d0b35a069d4765dccaab")
BWG_MIXINS = "net/potionstudios/biomeswevegone/mixin/"
CORGI_MIXINS = "corgitaco/corgilib/mixin/"
TREES_MIXINS = "dev/corgitaco/ohthetreesyoullgrow/mixin/"
# Both libraries inject into chunk ticks and the serializer. These published
# selectors include descriptors, unlike the bare names used by BWG itself.
CHUNK_TICK = ("m_8714_(Lnet/minecraft/world/level/chunk/LevelChunk;I)V",)
CHUNK_SERIALIZER = (
    "m_63454_(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;)Lnet/minecraft/nbt/CompoundTag;",
    "Lnet/minecraft/world/level/chunk/ChunkAccess;m_183407_()Lnet/minecraft/world/level/levelgen/blending/BlendingData;",
    "m_188230_(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/ai/village/poi/PoiManager;"
    "Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/world/level/chunk/ProtoChunk;",
)
PURGER_SHA512 = ("e2eb43a5f45fe97fc74534a4da31b0671e188002eb9d8b2f5244a7870e21802e"
                 "d5b9969e164dcbac4f3d8f981d9630ba93ba6c6d1535fcc8175df1dbdbc1a120")
PINNED_SELECTORS = {
    BOOSTER_SHA512: BOOSTER_SELECTORS,
    CHUNKS_SHA512: CHUNKS_SELECTORS,
    # The Controlling and vanilla variants of Purger 1.4.0 use the same two annotations.
    PURGER_SHA512: {
        f"dev/zeddevstuff/keybindspurger/mixin/{prefix}KeyBinds{suffix}Mixin.class": (selector,)
        for prefix in ("CC", "")
        for suffix, selector in (("Screen", "m_7856_()V"),
                                 ("ListCategoryEntry", "m_6311_(Lnet/minecraft/client/gui/GuiGraphics;IIIIIIIZF)V"))
    },
    BWG_SHA512: {
        BWG_MIXINS + "ChunkStatusMixin.class": ("m_156246_",),
        BWG_MIXINS + "EatBlockGoalMixin.class": (
            "m_8036_", "Lnet/minecraft/world/entity/Mob;m_20183_()Lnet/minecraft/core/BlockPos;",
            "m_8037_", "Lnet/minecraft/core/BlockPos;m_7495_()Lnet/minecraft/core/BlockPos;"),
        BWG_MIXINS + "SurfaceSystemMixin.class": (
            "m_224648_", "Lnet/minecraft/world/level/chunk/ChunkAccess;m_5885_(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"),
    },
    CORGI_SHA512: {
        CORGI_MIXINS + "MixinServerLevel.class": CHUNK_TICK,
        CORGI_MIXINS + "chunk/MixinChunkSerializer.class": CHUNK_SERIALIZER,
        CORGI_MIXINS + "MixinStructureBlock.class": (
            "m_6227_(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;"
            "Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;"
            "Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",),
        CORGI_MIXINS + "client/MixinMouseHandler.class": (
            "m_91526_(JDD)V", "Lnet/minecraft/client/Minecraft;m_91265_()Lnet/minecraft/client/gui/screens/Overlay;"),
    },
    TREES_SHA512: {
        TREES_MIXINS + "MixinServerLevel.class": CHUNK_TICK,
        TREES_MIXINS + "chunk/MixinChunkSerializer.class": CHUNK_SERIALIZER,
        TREES_MIXINS + "chunk/MixinRegionFileStorage.class": (
            "m_63706_(Lnet/minecraft/world/level/ChunkPos;)Lnet/minecraft/nbt/CompoundTag;",
            "Lnet/minecraft/nbt/NbtIo;m_128928_(Ljava/io/DataInput;)Lnet/minecraft/nbt/CompoundTag;"),
    },
}


def annotation_selectors(value):
    """Include nested @At anchors, MixinExtras, @Accessor and @Invoker targets."""
    if isinstance(value, dict):
        for part in value.values():
            yield from annotation_selectors(part)
    elif isinstance(value, (tuple, list)):
        for part in value:
            yield from annotation_selectors(part)
    elif isinstance(value, str) and re.fullmatch(r"(?:L[\w$/]+;)?[mf]_\d+_(?:\(.*|:.*)?", value):
        yield value


COLORFUL_HEARTS_SHA512 = ("4f0c9400669b36b6504b495856d8b3f3ae6885ef41ba596f41a94ef7f39e88e9"
                          "76e91e2d49312ce9b155abdbbaf19acaf9ac0530e3557486b969dab79438734c")
IMMEDIATELYFAST_SHA512 = ("7fe3a5a42c72c220e4aad0f7e525d491fbc3efd90365c69dee45fe3bd68c84d3"
                          "f12293200850aa919b599faf780d811c72b11b329aef1c1e9a6808bcf789a1a9")
TECTONIC_SHA512 = ("96840393db8e50645d80ee1a04fdecf11b8e9ce5aa807fc1be626429d874fd5b"
                   "7cb57a6ed8d7d7e2448a3e3f43ef3826f33abeafd430c6d852cb1b1af6c793b2")
DUMMY_SHA512 = ("3ad3237a847cdbfc93df1eb0eaa75552e9a1aca871e04106948317ee930b04e6"
                "e1d84fb776f3d21bd17ceb5bf033833562bf7294c7579a4e6f5abbf86f1aa32f")
# These providers put SRG selectors directly into annotations without a refmap.
# Pin the full reviewed annotation manifests independently of InstallerTools.
ANNOTATION_MANIFESTS = {
    DUMMY_SHA512: ("net/mehvahdjukaar/dummmmmmy/mixins/",
                   "f009d1b524a1e30d3596f2759fb75ed8ff11ed492927a9f60231bfe48904df92"),
    COLORFUL_HEARTS_SHA512: ("terrails/colorfulhearts/mixin/",
                             "0b5473044d2e1a94e1f80bbc30fd15c9a3a41088410fc13dab1fa8c2d5126004"),
    IMMEDIATELYFAST_SHA512: ("net/raphimc/immediatelyfast/",
                             "cb2aeb78a3589dd259318caa033e5385e196d03359430009cbb773a36848257f"),
    BUMBLEZONE_SHA512: ("com/telepathicgrunt/the_bumblezone/mixin/",
                       "398a2988ad5853cace87ce78ff292f60ac94f223a49bff345feeb618d4479352"),
    TECTONIC_SHA512: ("dev/worldgen/tectonic/mixin/",
                     "6919adb554f6fa047f9963fd5773923b2121dc55d1df326786c6af9faab782a1"),
}


def embedded_selectors(source, prefix, expected):
    # Arbitrary strings and ordinary member references must not be rewritten.
    from controlify_classfile import read_class
    classes = {}
    with zipfile.ZipFile(source) as archive:
        for path in archive.namelist():
            if path.startswith(prefix) and path.endswith(".class"):
                annotations = []
                read_class(archive.read(path), annotation_sink=annotations)
                if selectors := sorted(set(annotation_selectors(annotations))):
                    classes[path] = selectors
    manifest = hashlib.sha256(json.dumps(classes, sort_keys=True).encode()).hexdigest()
    if manifest != expected:
        raise ValueError(f"Unexpected {prefix} annotation manifest {manifest}, {len(classes)} classes, "
                         f"{sum(map(len, classes.values()))} selectors")
    return classes


def class_utf8(value):
    encoded = value.encode("ascii")
    return b"\x01" + len(encoded).to_bytes(2, "big") + encoded


def remap_selectors(mapped, mappings, classes):
    """Translate exact CONSTANT_Utf8 selectors and require a byte-identical inverse."""
    members = {}
    for selectors in classes.values():
        for selector in selectors:
            member, = re.findall(r"[mf]_\d+_", selector)
            members[selector] = member
    ids = set(members.values())
    names = set()
    with zipfile.ZipFile(mappings) as archive:
        for prefix, filename in (("m_", "methods.csv"), ("f_", "fields.csv")):
            if any(member.startswith(prefix) for member in ids):
                rows = csv.DictReader(io.StringIO(archive.read(filename).decode("utf8")))
                names.update((row["searge"], row["name"]) for row in rows if row["searge"] in ids)
    if len(names) != len(ids) or dict(names).keys() != ids:
        raise ValueError("Missing or ambiguous mixin member mappings in " + mapped.name)
    translations = dict(names)
    replacement = mapped.with_suffix(".named")
    changes = {}
    remaining = set(classes)
    with zipfile.ZipFile(mapped) as original, zipfile.ZipFile(replacement, "w") as output:
        for entry in original.infolist():
            data = original.read(entry)
            if selectors := classes.get(entry.filename):
                # Multiple mixins can target the same method. Require each
                # class exactly once even when the receipt shares a mapping.
                if entry.filename not in remaining:
                    raise ValueError("Duplicate mixin class " + entry.filename)
                remaining.remove(entry.filename)
                before = data
                edits = []
                for selector in selectors:
                    member = members[selector]
                    named = selector.replace(member, translations[member])
                    old, new = class_utf8(selector), class_utf8(named)
                    if data.count(old) != 1:
                        raise ValueError(f"Unexpected mixin selector in {entry.filename}: {selector}")
                    # mayPlace and broadcastChanges are also the names of the
                    # injectors themselves. Only reverse the updated constant.
                    offset = data.index(old)
                    edits.append((offset, old, new))
                    data = data[:offset] + new + data[offset + len(old):]
                    changes[selector] = named
                restored = data
                for offset, old, new in reversed(edits):
                    if restored[offset:offset + len(new)] != new:
                        raise ValueError("Invalid mapped selector at " + entry.filename)
                    restored = restored[:offset] + old + restored[offset + len(new):]
                if restored != before:
                    raise ValueError("Non-reversible mixin remap in " + entry.filename)
            output.writestr(entry, data)
    if remaining:
        raise ValueError("Missing mixin classes in " + mapped.name)
    replacement.replace(mapped)
    return changes


def digest(path, algorithm="sha256"):
    return hashlib.new(algorithm, Path(path).read_bytes()).hexdigest()


def verify_resources(source, mapped, label=None):
    """Namespace remapping must preserve actual mod resources and bundled libraries."""
    with zipfile.ZipFile(source) as original, zipfile.ZipFile(mapped) as output:
        label = label or str(source)
        expected = set(original.namelist())
        found = set(output.namelist())
        signatures = {name for name in expected if name.upper().startswith("META-INF/")
                      and name.upper().endswith((".SF", ".RSA", ".DSA", ".EC"))}
        # Some Forge InstallerTools versions retain the original companion
        # (QuarryPlus .EC, Immersive Engineering .DSA). Require the publisher's
        # matching SF and verify the entire retained resource byte for byte.
        retained = {name for name in signatures & found if name.upper().endswith((".EC", ".DSA"))
                    and name.rsplit(".", 1)[0] + ".SF" in signatures}
        signatures -= retained
        resources = expected - signatures
        assert resources == found, (f"Remapping changed JAR entries: {label}, "
                                    f"missing={sorted(resources - found)[:10]}, "
                                    f"unexpected={sorted(found - resources)[:10]}")
        for name in resources:
            if name.endswith(".class") or name == "META-INF/MANIFEST.MF":
                continue
            if name.endswith(".jar"):
                # ModDev's official tool also remaps JarJar children and strips their signatures.
                verify_resources(io.BytesIO(original.read(name)), io.BytesIO(output.read(name)), label + "!" + name)
            else:
                assert original.read(name) == output.read(name), f"Remapping changed mod resource: {label}!{name}"


# Crash Assistant 1.11.12 for Forge bundles two repeated empty directory
# records in its desktop reporter. InstallerTools rewrites even that child JAR.
CRASH_ASSISTANT_SHA512 = ("ec1e471ce72c5e920d110ef38ba6bb2d256fdca62e1a4edde1761021b394e407"
                          "17943af53e64a57e332e1d2aea8fc8666d88bb8ca7bc624d526ecfc460535f3d")


CRASH_MIXINS = "dev/kostromdan/mods/crash_assistant/"
CRASH_SELECTORS = {
    CRASH_MIXINS + "common/mixin/CrashReportCategoryMixin.class": (
        "m_128156_(Ljava/lang/StackTraceElement;Ljava/lang/StackTraceElement;)Z",),
    CRASH_MIXINS + "common/mixin/MinecraftMixin.class": ("m_91395_()V", "m_91394_()V"),
    CRASH_MIXINS + "common/mixin/TitleScreenMixin.class": ("m_86600_()V",),
    CRASH_MIXINS + "forge/mixin/LoadingErrorScreenMixin.class": ("m_7856_()V",),
}


def remap_crash_selectors(mapped, mappings):
    """InstallerTools remaps the nested methods but leaves the injection strings in SRG."""
    child = "META-INF/jarjar/crash_assistant-forge.jar"
    replacement = mapped.with_suffix(".named")
    with tempfile.TemporaryDirectory() as temp, zipfile.ZipFile(mapped) as original:
        nested = Path(temp) / "crash_assistant-forge.jar"
        nested.write_bytes(original.read(child))
        changes = remap_selectors(nested, mappings, CRASH_SELECTORS)
        with zipfile.ZipFile(replacement, "w") as output:
            for entry in original.infolist():
                output.writestr(entry, nested.read_bytes() if entry.filename == child else original.read(entry))
    replacement.replace(mapped)
    return changes


def stage_reporter(source, staged):
    child = "META-INF/jarjar/app.jar"
    directories = {"META-INF/versions/", "META-INF/versions/9/"}
    with zipfile.ZipFile(source) as original, zipfile.ZipFile(staged, "x") as output:
        for entry in original.infolist():
            data = original.read(entry)
            if entry.filename == child:
                buffer = io.BytesIO()
                with zipfile.ZipFile(io.BytesIO(data)) as app, zipfile.ZipFile(buffer, "w") as cleaned:
                    for item in app.infolist():
                        payload = app.read(item)
                        if item.filename in cleaned.NameToInfo:
                            if payload or item.filename not in directories:
                                raise ValueError("Unexpected duplicate reporter entry " + item.filename)
                            directories.remove(item.filename)
                        else:
                            cleaned.writestr(item, payload)
                data = buffer.getvalue()
            output.writestr(entry, data)
    if directories:
        raise ValueError("Missing duplicate reporter directories")
    verify_resources(source, staged)


def remap(java, tool, mappings, sources, output, evidence, asm=None):
    launcher = [str(java), "-jar", str(tool)]
    if asm is not None:
        # InstallerTools 3.0.4 embeds an ASM reader through Java 23. ImmediatelyFast
        # includes a multi-release Reflect library with Java 24 classes. Remap the
        # entire archive with the same tool, putting the newer reader first.
        launcher = [str(java), "-cp", os.pathsep.join(map(str, (asm, tool))), "net.neoforged.installertools.ConsoleTool"]
    sources = [path.resolve(strict=True) for path in sources]
    output = output.resolve()
    assert len(sources) == len({path.name for path in sources}), "Input JAR filenames must be unique"
    assert all(path.suffix == ".jar" and path != output / path.name for path in sources), "Preserve original JARs separately"
    output.mkdir(parents=True, exist_ok=True)
    artifacts = []
    for source in sources:
        before = digest(source)
        mapped = output / source.name
        sha512 = digest(source, "sha512")
        supplemental = {}
        with tempfile.TemporaryDirectory() as temp:
            installer_input = source
            if sha512 == CRASH_ASSISTANT_SHA512:
                installer_input = Path(temp) / source.name
                stage_reporter(source, installer_input)
                supplemental["deduplicated_reporter_input_sha256"] = digest(installer_input)
            subprocess.run([*launcher, "--input", str(installer_input), "--output", str(mapped),
                            "--task", "SRG_TO_MCP", "--mcp", str(mappings), "--strip-signatures"], check=True)
        assert digest(source) == before, f"Original artifact changed: {source}"
        selectors = (embedded_selectors(source, *ANNOTATION_MANIFESTS[sha512])
                     if sha512 in ANNOTATION_MANIFESTS else PINNED_SELECTORS.get(sha512))
        if selectors:
            supplemental["installer_output_sha256"] = digest(mapped)
            supplemental["named_mixin_selectors"] = remap_selectors(mapped, mappings, selectors)
        if sha512 == CRASH_ASSISTANT_SHA512:
            supplemental["installer_output_sha256"] = digest(mapped)
            supplemental["named_mixin_selectors"] = remap_crash_selectors(mapped, mappings)
        verify_resources(source, mapped)
        artifacts.append({
            "original": str(source), "original_sha256": before, "original_sha512": sha512,
            "mapped": str(mapped), "mapped_sha256": digest(mapped), "mapped_sha512": digest(mapped, "sha512"),
            **supplemental,
        })
    result = {"schema_version": 1, "operation": "SRG_TO_MCP", "installer_tools": str(tool),
              "installer_tools_sha256": digest(tool), "mappings": str(mappings), "mappings_sha256": digest(mappings),
              "artifacts": artifacts}
    if asm is not None:
        result.update(asm_reader=str(asm), asm_reader_sha256=digest(asm))
    evidence.parent.mkdir(parents=True, exist_ok=True)
    evidence.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print(f"Preserved and remapped {len(artifacts)} original Forge JARs; lineage: {evidence}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--java", type=Path, required=True)
    parser.add_argument("--installer-tools", type=Path, required=True)
    parser.add_argument("--asm-reader", type=Path)
    parser.add_argument("--mappings", type=Path, required=True, help="ModDev intermediateToNamed.zip")
    parser.add_argument("--jar", type=Path, action="append", required=True)
    parser.add_argument("--output-directory", type=Path, required=True)
    parser.add_argument("--evidence", type=Path, required=True)
    args = parser.parse_args()
    remap(args.java.resolve(strict=True), args.installer_tools.resolve(strict=True), args.mappings.resolve(strict=True),
          args.jar, args.output_directory, args.evidence.resolve(), args.asm_reader)
