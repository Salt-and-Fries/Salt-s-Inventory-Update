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
from pathlib import Path
import re
import subprocess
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
PINNED_SELECTORS = {BOOSTER_SHA512: BOOSTER_SELECTORS, CHUNKS_SHA512: CHUNKS_SELECTORS}


def class_utf8(value):
    encoded = value.encode("ascii")
    return b"\x01" + len(encoded).to_bytes(2, "big") + encoded


def remap_selectors(mapped, mappings, classes):
    """Translate exact CONSTANT_Utf8 selectors and require a byte-identical inverse."""
    methods = {}
    for selectors in classes.values():
        for selector in selectors:
            # An @At target can reference a different method than its injector.
            method, = re.findall(r"m_\d+_", selector)
            methods[selector] = method
    ids = set(methods.values())
    with zipfile.ZipFile(mappings) as archive:
        rows = csv.DictReader(io.StringIO(archive.read("methods.csv").decode("utf8")))
        names = {(row["searge"], row["name"]) for row in rows if row["searge"] in ids}
    if len(names) != len(ids) or dict(names).keys() != ids:
        raise ValueError("Missing or ambiguous mixin method mappings in " + mapped.name)
    translations = dict(names)
    replacement = mapped.with_suffix(".named")
    changes = {}
    with zipfile.ZipFile(mapped) as original, zipfile.ZipFile(replacement, "w") as output:
        for entry in original.infolist():
            data = original.read(entry)
            if selectors := classes.get(entry.filename):
                before = data
                edits = []
                for selector in selectors:
                    method = methods[selector]
                    named = selector.replace(method, translations[method])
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
    if len(changes) != sum(map(len, classes.values())):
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


def remap(java, tool, mappings, sources, output, evidence):
    sources = [path.resolve(strict=True) for path in sources]
    output = output.resolve()
    assert len(sources) == len({path.name for path in sources}), "Input JAR filenames must be unique"
    assert all(path.suffix == ".jar" and path != output / path.name for path in sources), "Preserve original JARs separately"
    output.mkdir(parents=True, exist_ok=True)
    artifacts = []
    for source in sources:
        before = digest(source)
        mapped = output / source.name
        subprocess.run([str(java), "-jar", str(tool), "--input", str(source), "--output", str(mapped),
                        "--task", "SRG_TO_MCP", "--mcp", str(mappings), "--strip-signatures"], check=True)
        assert digest(source) == before, f"Original artifact changed: {source}"
        sha512 = digest(source, "sha512")
        supplemental = {}
        if selectors := PINNED_SELECTORS.get(sha512):
            supplemental["installer_output_sha256"] = digest(mapped)
            supplemental["named_mixin_selectors"] = remap_selectors(mapped, mappings, selectors)
        verify_resources(source, mapped)
        artifacts.append({
            "original": str(source), "original_sha256": before, "original_sha512": sha512,
            "mapped": str(mapped), "mapped_sha256": digest(mapped), "mapped_sha512": digest(mapped, "sha512"),
            **supplemental,
        })
    result = {"schema_version": 1, "operation": "SRG_TO_MCP", "installer_tools": str(tool),
              "installer_tools_sha256": digest(tool), "mappings": str(mappings), "mappings_sha256": digest(mappings),
              "artifacts": artifacts}
    evidence.parent.mkdir(parents=True, exist_ok=True)
    evidence.write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
    print(f"Preserved and remapped {len(artifacts)} original Forge JARs; lineage: {evidence}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--java", type=Path, required=True)
    parser.add_argument("--installer-tools", type=Path, required=True)
    parser.add_argument("--mappings", type=Path, required=True, help="ModDev intermediateToNamed.zip")
    parser.add_argument("--jar", type=Path, action="append", required=True)
    parser.add_argument("--output-directory", type=Path, required=True)
    parser.add_argument("--evidence", type=Path, required=True)
    args = parser.parse_args()
    remap(args.java.resolve(strict=True), args.installer_tools.resolve(strict=True), args.mappings.resolve(strict=True),
          args.jar, args.output_directory, args.evidence.resolve())
