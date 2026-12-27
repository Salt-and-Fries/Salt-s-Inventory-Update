"""Pinned scripting runtime for isolated NeoForge and Forge content profiles."""
from . import forge, pack

FORGE = (
    (238086, 8020595, "kubejs-forge-2001.6.5-build.26.jar", 1658792,
     "71ef9e5eb5f3bead86b635b42ad305d075c6487e631217b281d938193dcdc5fe"
     "0ff6bae8c86dd4e069726223a66e8690c0610f736c5a62910f60fd80edd575c1"),
    (416294, 6186971, "rhino-forge-2001.2.3-build.10.jar", 1798244,
     "4eb6a635f3eff3baa158539bd55344421cf69b15e28f7da8bf55f370a11c071f"
     "3525063a6f81b67fbfca550ad8aaab7e6208df87f65ca6ed2851edd46f032b58"),
    forge.ARCHITECTURY,
)
NEO = (
    (238086, 10221309, "kubejs-neoforge-26.1.2-8.0.9.jar", 2217897,
     "0a8c750108bfc677cc28d81747468ffbc442e5ca9becb84ef459b0dc0880746f"
     "2a1af50835488a579324954cc55707137637c9f67f073a1350e7dc1657464ca5"),
)

def pins(entries):
    return [{"project": p, "file": f, "path": "mods/" + n, "size": size, "sha512": digest}
            for p, f, n, size, digest in entries]


def runtime(version, expected):
    if version == "1.20.1":
        expected.update(kubejs="2001.6.5-build.26", rhino="2001.2.3-build.10", architectury="9.2.14")
        return pins(FORGE)
    expected["rhino"] = "2101.2.8-build.91"
    atm10 = {pin["project"]: pin for pin in pack.read_lock("atm10")["files"]}
    if version == "1.21.1":
        expected["kubejs"] = "2101.7.2-build.381"
        return [atm10[238086], atm10[416294]]
    if version != "26.1.2":
        raise ValueError(version)
    # KubeJS 8.0.9 initializes TextIcons on the first registry event,
    # even though its metadata lists Better Advanced Tooltips as optional.
    expected.update(kubejs="26.1.2-8.0.9", betteradvancedtooltips="2601.1.0-build.11")
    tooltips, = [pin for pin in pack.read_lock("atm11")["files"] if pin["project"] == 1637623]
    return [atm10[416294], tooltips, *pins(NEO)]
