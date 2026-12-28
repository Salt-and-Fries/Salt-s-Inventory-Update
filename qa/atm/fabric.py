"""Prepare isolated Fabric ports and record both distribution and runtime archives."""
import hashlib
import json
from pathlib import Path
from urllib.parse import quote, unquote, urlsplit
from urllib.request import Request, urlopen
from zipfile import ZipFile
from . import aether, amendments, bumblezone, circuitry, fts, classicpipes, createfly, dank, pack, uncraft


LOCK = Path(__file__).resolve().parents[2] / "compatibility/coverage-targets.json"
# In 1.21.1 the search and food groups are separate enum values.
COOKING_ENUMS = {
    "1.21.1": sorted("FARMERSDELIGHT_COOKING" + suffix for suffix in ("", "_SEARCH", "_MEALS", "_DRINKS", "_MISC")),
    "1.21.11": ["FARMERSDELIGHT_COOKING"] * 2,
}
FEATURES = {
    "backpack": ("sophisticated-core", "sophisticated-backpacks"),
    "stash": ("sophisticated-core", "sophisticated-backpacks"),
    "decoration": ("sophisticated-core", "sophisticated-storage"),
}
# This dependency is listed by project ID without a release in the coverage lock.
CONFIG_PORT = {
    "1.20.1": ("HvR3IdRE", "ForgeConfigAPIPort-v8.0.3-1.20.1-Fabric.jar",
               "15144d6d7b74dfbe2eede6e3b0aa0c841670be1bd6121608bc28f3b1e46846ccd36b506060a081c988da96cf46fce8bf2e55601e3934b9a52d22dc2fa6cbfd32"),
    "1.21.1": ("N5qzq0XV", "ForgeConfigAPIPort-v21.1.6-1.21.1-Fabric.jar",
               "cd9296e78ba969f7aed6e3692aa25eb61c102c79c55ca5f9592576bacaa26feab5d5d48fa30cf07ca852e0f1d42afc4d4558feff69a67b225183d2bc15898cf9"),
}
# RFTools carries McJtyLib's energy API, but needs a separate config port.
# Its minimum Fabric API versions exceed two of the ordinary QA runtimes.
MCJTY_API = {"26.1.2": "0.155.3+26.1.2", "26.2": "0.161.0+26.2", "26.3": "0.164.0+26.3"}
MCJTY_CONFIG = {
    "26.1.2": ("jUe0ucoE", "ForgeConfigAPIPort-v26.1.5-mc26.1.x-Fabric.jar",
               "44951fd147de9282c7a483eec0863e0838e98f68579b4d5852e4aaf038b82f03"
               "558c9dfd05fa3a4e5aa60ce5ede15cbbac59d4527d379494619804740f9a184f"),
    "26.2": ("rSd3GiG8", "ForgeConfigAPIPort-v26.2.1-mc26.2.x-Fabric.jar",
             "948b8d83de61a11aad2fc0bb0744a8b4848c9b2f0663c9aa015389d9560b3fa7"
             "8518e609c44ec90278de0e159a92ebd721ccbdebb453aa455c353e5cd19413bf"),
    "26.3": ("JpKvrr9J", "ForgeConfigAPIPort-v26.3.1-mc26.3.x-Fabric.jar",
             "b9339c21e14beec2eae0ca215317284bcaacef72e1d1dee8b3dfbe2de0eefaa7"
             "58a172446df85419b6534557c479abe972d7d21f4ec194f2d436f9ed4329cb9f"),
}
REFINED = {
    "1.21.1": ("PMoDGaFz", "refinedstorage-fabric-2.0.9.jar",
               "d19c3091c71b1ac5d987d6c6b68b7081ebd145f40c10e25b7054d528f8fc2b3a"
               "873adb5bd34baeca0fc1516d03fdf5d66f635238626c86b87663277a9c361e78"),
    "26.1.2": ("kRu67Bk2", "refinedstorage-fabric-3.2.1.jar",
               "551e089e2af692239c90c852f6754d0fe5f3c5b308f7b232ad37b0893339891e"
               "3b6ad67fb2bcf93ee65681a9792ec7bf332cc86edcdff439d88dd233763dfebe"),
}
CATALOG = {
    "1.21.1": (
        ("u6dRKJwZ", "VCxABAyw", "jei-1.21.1-fabric-19.76.1.484.jar",
         "8751468c71ff32b9e6f34a9826cefb971ba84981965e76e6cec10fa65aaa22fb"
         "2daaded42aa3a8983077917c1e3dd716b180be47ea8b7a4f0b70bc2a2a98edb2"),
        ("7tEfOcA7", "hlx3ja31", "mezz_config-1.21.1-fabric-0.7.5.jar",
         "943fffa88359fc3d05efe6a4b339d648d5f1386d7d1dc6ac0c7cfda8bd6db731"
         "98804e3dcc188d2cde18aace4035d232a5770b0d7358d1d5f65f585032be4227"),
    ),
    "26.1.2": (
        ("u6dRKJwZ", "J55aCpsE", "jei-26.1.2-fabric-29.54.0.123.jar",
         "f6bb33235012e0461748c3af029e97694f271b1773166b15284621151c3e413e"
         "730e709d66dcba190b5ae5265cbdbad825563d59ff65793eb5331f77f26fb2fb"),
        ("7tEfOcA7", "TfW9T1B2", "mezz_config-26.1.2-fabric-0.7.6.jar",
         "2cd92f4b7aa5e96fa917fba4dd49b065f1ed31b2173d2a689531731a89a3c7d9"
         "c63e5002d818626b3247c332f4bd9c866d0fc22590e2cfd7c0dd9ad6eff4a548"),
    ),
}
REFINED_ADDONS = {
    "1.21.1": (
        ("9s6osm5g", "cJ3qekXn", "cloth-config-15.0.166-fabric.jar",
         "f6f45ffb35a534d86cffd04131109c5011843ce910a17599485a9658e0697528"
         "e2735e8f2253fd7fc3ec8f46d7e0404275ff1bac2327644ed7219961aeaf9551"),
        ("P12BuuzS", "Jd2tKGuR", "refinedflowanalytics-fabric-1.21.1-1.0.2.jar",
         "b86993d8b7e9a11318157be8d8278d9e3125819a9c7182da3d4ff3ff155218ec"
         "384cbd77ff67df34b65bdd97f6443c9c06198cd4969194dce09fe03d7b57325b"),
        ("60kmgb0W", "jS1sSUa5", "refinedwirelessupgrades-fabric-1.21.1-2.1.3.jar",
         "54e501a59e9cb066592f4eb6743171decb1b712675ac564f0e1509757267406a"
         "f20cc642a10e6f15962a319bcd0e7a28aff0052686db36ee37f49e19c37874f9"),
        ("gnwGOmBf", "SOkZVgzD", "refinedstorage-quartz-arsenal-fabric-1.0.8.jar",
         "d6c2d921410a0b7571b0422e6b72527f527a0ff7b065908fd6dcfec626af89cc"
         "b00e5df3004f6c9bd568129ab71cbfd4170dc943ee94740c618391475d4b8d7c"),
        ("d0GLcSU4", "8rZJQZFl", "refinedfluidsubstitution-fabric-1.21.1-2.0.1.jar",
         "d2be5acecff8dd5880830c94ef417e77916ef134a364b5d4f4da4ddd8d75da92"
         "148890833ba64448ce065becc8b9d96850e092ec0a95cf25f16f7f3cdf1a9172"),
        ("VzR5wiLo", "cnoKYY2R", "refinedstorage-jei-integration-fabric-1.0.0.jar",
         "d6fd31a62af6792d5a3617792361c0a7553d6ca24849976305d3a3d6458bcb9e"
         "4aa79700b10223983365925bf9b12ba61c1e70621c7a73444cda580bad1c7901"),
        *CATALOG["1.21.1"],
    ),
    "26.1.2": (
        ("9s6osm5g", "otcy0WYn", "cloth-config-26.1.170.jar",
         "78b51350a9a34a24f560587549a9ac63ce07b616f86cbfb80c27e68ae454cf8f"
         "c267dd6149142988fb321592ba2751d49915583cfdae7dffd4be16a0b54e1000"),
        ("P12BuuzS", "Gb4USrAd", "refinedflowanalytics-fabric-26.1.2-2.0.1.jar",
         "8ae573b2c4db7cd8bdea6dd348f025250bacc2acb182e467b9c3db95dc26bb7a"
         "014f4b47518547953af36202d1c1cddb9f577e70e87f9432224d54aa3328993d"),
        ("60kmgb0W", "u5UHksmF", "refinedwirelessupgrades-fabric-26.1.2-3.0.2.jar",
         "e17d0732468cb76f50aafd0750102d22a95a0d8c32e4f183248abc3692eac12c"
         "a7db6e7436b5d2ae995d4b5c896d4ae22507bcd3eba7eba8b03ce7dbe41b2a80"),
        ("gnwGOmBf", "E1Nzouda", "refinedstorage-quartz-arsenal-fabric-2.0.6.jar",
         "43b33f23c30392086de9c4cd78140e7fe1a7c95986d9b241a98dde00c32a19b5"
         "aef3d4ac56131c97ebce9e28083427391afaa34399724519c6b27087d3cd538d"),
        ("d0GLcSU4", "OkD8axMl", "refinedfluidsubstitution-fabric-26.1.2-1.0.2.jar",
         "e10921bd39c62567f78fb0cc7a9526e215606b0c60ff83762491fdb9a1af0873"
         "4405cf8c2714a27a7410f6b2be023a0bb1d5959f78d3b2fa3189b43bcc6b88fd"),
        ("VzR5wiLo", "zyeYfb2E", "refinedstorage-jei-integration-fabric-2.0.1.jar",
         "8be13a2b2ec9117561da3b25f1cbad87a7abecb13083a585d0c4e662b8829336"
         "9406ab99b79006aeb49db76af5b87248747c27caa8d8fdd838532489767f49c6"),
        *CATALOG["26.1.2"],
    ),
}
REFINED_TIERS = {
    "1.21.1": (
        ("nQR8XALE", "JGnBtAKX", "interdimensionalwirelesstransmitter-fabric-1.21.1-0.1.5.jar",
         "3b4da8f57c8a5c4758e6745868da9ddd04ba9188937fd203de336de5b20f54c4"
         "d6cae20cd6d10f685883fbca42cd891aa5b81c9c00c795b206cfb8619bd83fbd"),
        ("UsLNxQgK", "PZfHpGx3", "cabletiers-fabric-1.21.1-0.7.1.jar",
         "35067a5b5a2390660907c10f146c47c769f7e0861b15bd773761075475aa0f4d"
         "e2fcc3eaab695c19bd59b70f2dac74c6d1951fdd6212c8fb29c4ea0082e25f0a"),
        ("kpMfA312", "YgfipwlD", "universalgrid-fabric-1.21.1-0.3.3.jar",
         "9449432ee7adecfb9bf4261ce5ee2672a677aa1e1e589ddecbf5af0e4ae0296"
         "5cbcd6639ca2d8582ed404d010e566cde703013904cfc4873aee0f5fa2bc84967"),
    ),
    "26.1.2": (
        ("nQR8XALE", "sZI8Jl9F", "interdimensionalwirelesstransmitter-fabric-26.1.2-1.0.1.jar",
         "12596cef0c5904f4513ca4b42c471f8be586021babcdc5a20114940dca3c304d"
         "6318eb0c42b4536e6a0000a62e430d1dd53fa1d811364130f0704415aa4efe2e"),
        ("UsLNxQgK", "gq5IsVuD", "cabletiers-fabric-26.1.2-1.0.3.jar",
         "d1d2b3d4eb9ea9f4acb1e6f5643be2aee7f07f8aa9f4ad8bf68d6802452b2d8"
         "9fa3a388b8c1c62608dc3d51b88d3ffea1eb2fb866f83c13f22323e883c52ef45"),
        ("kpMfA312", "TqTL3I8O", "universalgrid-fabric-26.1.2-1.0.3.jar",
         "169624309907fc04deb0bb4fa90d5b2d3548c9807d41ce7d65e8f24326a9d9c"
         "b37247bbe3103dea7a8bc5337aa8a2936a52535f15fb0f7babf478de9667d6db9"),
    ),
}
# Both native and desktop Gradle launchers consume these exact choices as well.
PROFILES = tuple(Path(__file__).with_name("fabric-profiles.txt").read_text(encoding="utf8").splitlines())


OWO = {"project_id": "ccKDOlHs", "version_id": "JB1fLQnc",
       "filename": "owo-lib-0.12.15.4+1.21.jar",
       "sha512": "b9c79035c912ef043722f2a1f0bc0166e0ca047ea5237a86f23198dea487289e"
                 "0a0f92a96e46bd683ffc39e4190b95450d13456b14f6280587635b51c9393a1b"}
TRINKETS = (
            "5aaWibi9", "AHxQGtuC", "trinkets-3.7.2.jar",
            "bedf97c87c5e556416410267108ad358b32806448be24ef8ae1a79ac63b78b48"
            "b9c851c00c845b8aedfc7805601385420716b9e65326fdab21340e8ba3cc4274")
CLOTH_CONFIG = ("9s6osm5g", "2xQdCMyG", "cloth-config-11.1.136-fabric.jar",
     "2da85c071c854223cc30c8e46794391b77e53f28ecdbbde59dc83b3dbbdfc74b"
     "e9e68da9ed464e7f98b4361033899ba4f681ebff1f35edc2c60e599a59796f1c")
ARCHITECTURY = ("lhGA9TYQ", "WbL7MStR", "architectury-9.2.14-fabric.jar",
     "4cb8f009fd522d68a795d2cf5a657bdbe248b32ba7c33cd968f5ab521e9d60e1"
     "98f8a3f6c50e7d960a2b8f50375116be0db1fd44b5710ea758697d8ea70d15de")
POWAH_RELEASES = (
    ("KZO4S4DO", "6beFT60p", "Powah-5.0.11.jar",
     "34463adf1ae235d3e63abd171ead53280d6d1d9ce97a8b12e54f98e9401e7d7c"
     "8f5de3c92a0ef9d54158471cf8ed7f500b4ebe71636e698d8211803d1e47f23a"),
    ARCHITECTURY,
    CLOTH_CONFIG,
)

# Exact Fabric releases. The coverage lock's AE2 build is 15.4.11. Exercise the
# 15.4.12 publisher update here with the add-ons that actually shipped for it.
AE_BASE = (
    "XxWD5pD3", "hRMIJ07u", "appliedenergistics2-fabric-15.4.12.jar",
     "b37fe52ed322ef444637272bb272d012aa24d11a41cfcd7429f1d72b1c6592ec"
     "df908b324a7bcb7175bc193a9dde305cfb189c300d7290bb239e3069c1f303b7"
)
GLODIUM = (
    "UhW5uCKw", "sIc0jtl4", "Glodium-1.20-1.1-fabric.jar",
     "752beae6da1e204fd78d277dd30b28dd8a70dd54f26c665f6e68c9be34d77e93"
     "53975c3ad64804cbd4045e8d7e41447d5bd89e4f3ddcd16308530cf66e3c4f00"
)
AE_REQUESTERS = (
    AE_BASE,
    ("E6BFl96N", "NmhR6jIY", "merequester-fabric-1.20.1-1.1.4.jar",
     "29e7ce3c499298c625c515bfdc3658edcfa50efe3dd7e9841233279fda2b65153"
     "216d736557a3437ed4cbb21b917905b4e145404bf5b6761c5c534677178eebf"),
)
AE_RELEASES = (
    *AE_REQUESTERS,
    ("JiOqfoFM", "Wmmw6SrO", "ExtendedAE-1.20-1.0.2-fabric.jar",
     "89c415a25d4b59e9df3241cdf03f4283ec86cebf39c8cc425e462e45342ebb0b"
     "b69737015621a801a3925d2b2e3338ea4f6a56c3dc47a08fa1ba78f8fba4123c"),
    GLODIUM,
    ("jjuIRIVr", "NINqmdmJ", "megacells-fabric-2.4.6-1.20.1.jar",
     "1a3b63876be10bc8dc4c5fcbb7f9f782e1f7ce42f070cffd871ace519f9ad945"
     "b5cbc28aeb2d810cc8bb671d6fa5dc1dd0188edcb4d2cd00c32a03779402613b"),
    CLOTH_CONFIG,
)


AE_NETWORK = (
    AE_BASE, GLODIUM, CLOTH_CONFIG,
    ("VQhDBNs8", "ydaPp966", "aeinfinitybooster-fabric-2.1.2+mc1.20.1.jar",
     "164abad190db9ebde0964cea7bc58b9f049df3295ccdfd748bc24275c06ab0f5"
     "ac0b40e0a3f00b9b0f31ff68fd71b75801480cc38814a7619f83bdac1fd5a85a"),
)
ANALYSER = {
    "project_id": "961856", "version_id": "5266839", "curseforge": True,
    "filename": "AE2NetworkAnalyzer-1.20-1.0.1-fabric.jar", "size": 828129,
    "sha512": "19050f2df79efabb7744bc63cd82f6a7612d1b83a40cfd4457ef7aa39894910f"
              "da9745945b6662544cdaca12cd65699f4e553bcbe745203dbb94edb6eefd2cea",
}


STEP_CRAFTER = {
    "1.21.1": ("9875229", "stepcrafter-fabric-1.21.1-0.1.12.jar", 599407,
               "41ceb86486e7c759b9435719da1761e98089ef826c37486012c637118f6abb3d"
               "89c456b90f98c4d8ae745f8703ecf38778b570b9f91f33cc0011714d43af9593"),
    "26.1.2": ("9875136", "stepcrafter-fabric-26.1.2-1.0.6.jar", 614767,
               "b6ce162b1eb7c6e57da791bb83d674d23cc6f034e44b8a274b86e99003cc166c"
               "cde1a1ccd9cb49e33445aee7357cea44f851a0a7dba70e1dcad02312b229794b"),
}


def _fabric_pins(module, mc, **options):
    return [{"project_id": str(pin["project"]), "version_id": str(pin["file"]), "filename": Path(pin["path"]).name,
             "size": pin["size"], "sha512": pin["sha512"], "curseforge": True}
            for pin in module.pins(mc + "-fabric", **options)]


# The two Sodium 0.5.13 profiles use the 1.20.1 launcher libraries.
LEGACY_RENDERER = [
    {"project_id": "AANobbMI", "version_id": "OihdIimA", "filename": "sodium-fabric-0.5.13+mc1.20.1.jar",
     "sha512": "81c64f9c2d3402dfa43ee54d8f5a054f5243bfb08984e3addcab9fe885073c79"
               "c43c1c8c41e8f30b625d26a656f82a8e5f370bbbbf222ff1c08f4b324edb7ea4"},
    {"project_id": "Orvt0mRa", "version_id": "nQHYSjxO", "filename": "indium-1.0.36+mc1.20.1.jar",
     "sha512": "7c5a1851f1fc08ae69318e151d07151fabba6cda2a24616c9251e1a4e5b96945"
               "3e88b97d60f926271d60e3511bfc6fa05a64a108466efb7f29bec4519547e0c9"},
]


KOTLIN_NAMED = ("1.20.1", "1.21.1", "1.21.11")


def launch_args(profile):
    if profile in {f"{scene}-{mc}-fabric" for mc in KOTLIN_NAMED for scene in ("fzzy", "observable")}:
        # Fabric Language Kotlin already supplies the exact language runtime.
        return ["-Pkotlin.stdlib.default.dependency=false"]
    if profile in ("aether-1.20.1-fabric", "colorwheel-1.20.1-fabric", "videomods-1.20.1-fabric"):
        return ["-I", "functional-tests/atm-reference/legacy-renderer.init.gradle"]
    return []


def selection(mc, scenario):
    target, = [t for t in json.loads(LOCK.read_bytes())["targets"]
               if t["minecraft"] == mc and t["loader"] == "fabric"]
    if scenario in ("refined", "rsroutes", "rsaddons", "rstiers", "steps"):
        if mc not in REFINED:
            raise ValueError("No matching Refined Storage Fabric release")
        release, filename, digest = REFINED[mc]
        files = [{"project_id": "KDvYkUg3", "version_id": release, "filename": filename, "sha512": digest}]
        if scenario == "steps":
            project, config, filename, digest = next(pin for pin in REFINED_ADDONS[mc] if pin[0] == "9s6osm5g")
            files.append({"project_id": project, "version_id": config, "filename": filename, "sha512": digest})
            release, filename, size, digest = STEP_CRAFTER[mc]
            files.append({"project_id": "1398054", "version_id": release, "filename": filename,
                          "size": size, "sha512": digest, "curseforge": True})
        elif scenario in ("rsaddons", "rstiers"):
            addons = REFINED_ADDONS[mc]
            if scenario == "rstiers":
                # Share only Cloth Config and Quartz Arsenal with the wireless fixture.
                addons = tuple(pin for pin in addons if pin[0] in ("9s6osm5g", "gnwGOmBf")) + REFINED_TIERS[mc]
            files.extend({"project_id": project, "version_id": release, "filename": filename, "sha512": digest}
                         for project, release, filename, digest in addons)
    elif scenario == "energized":
        from . import energized
        files = [energized.PINS[mc]["fabric"]]
    elif scenario == "waystones":
        from . import waystones
        files = waystones.files(mc, "fabric")
    elif scenario == "create":
        from . import create
        files = [create.FABRIC]
    elif scenario in ("fly", "flyjei", "flycolor"):
        # Enchantment Industry requires an exact Dragons Plus release. Keep them
        # with their published parent on the two releases which have both.
        files = createfly.PINS[mc]
        if scenario == "flycolor":
            # The latest Dragons Plus adds an Automated Coloring page. Enchantment
            # Industry requires the older release and cannot share this classpath.
            files = [files[0], createfly.STANDALONE[mc]]
        if scenario != "fly":
            from . import overlays
            files = [*files, overlays.mezz_config(mc, "fabric"), target["integrations"]["jei"]]
        if mc == "26.1.2":
            target["qa_runtime"]["fabric_api"] = MCJTY_API[mc]
    elif scenario == "coven":
        if mc != "1.21.1":
            raise ValueError("Witchery's Fabric port requires Minecraft 1.21.1")
        files = [
            {"project_id": "1125946", "version_id": "6992339", "curseforge": True,
             "filename": "witchery-fabric-0.3.7.jar", "size": 5422822,
             "sha512": "0e0d65aa8be83310bb9f54548d2b713aa1a4580ef0146eab56d6bf2dc7ffec6c"
                       "a68c8f477b334b9ac5034942c6cffb63ecfc6c51b90469466a3842b683b692ec"},
            # Witchery's Fabric platform accesses Trinkets and its bundled CCA modules on startup.
            {"project_id": "5aaWibi9", "version_id": "JagCscwi", "filename": "trinkets-3.10.0.jar",
             "sha512": "3ea846c945a0559696501ff65b373c8ee8fd9b394604e9910b4ed710c3e07cad"
                       "c674a615a2c3b385951a42253a418201975df951b3100053ed39afadc70221c9"},
            {"project_id": "419699", "version_id": "9608862", "curseforge": True,
             "filename": "architectury-13.0.12-fabric.jar", "size": 600949,
             "sha512": "e436b24aa54f9401bd0c3bfff95fd8df1fe44ebb7ea6e41aca0b337e09413265"
                       "fbf96761065b8d7ebf3fabe45bd0fad0dee43d302efbf43e7bb8853dc9c821af"},
            {"project_id": "538392", "version_id": "10412326", "curseforge": True,
             "filename": "modonomicon-1.21.1-fabric-1.123.4.jar", "size": 2629403,
             "sha512": "1687bce040ab1cceac54fc4be453728868f7f331327debb5b5bd3e29e290e36b"
                       "226d51dba32c85ffef48380850346091b6f93e254f4da3ca5031fcc72a363c4f"},
            # The bundled ASM early riser requests the Kotlin language adapter.
            {"project_id": "Ha28R6CL", "version_id": "LcgnDDmT",
             "filename": "fabric-language-kotlin-1.13.7+kotlin.2.2.21.jar",
             "sha512": "0453a8a4eb8d791b5f0097a6628fae6f13b6dfba1e2bd1f91218769123808c43"
                       "96a88bcdfc785f1d6bca348f267b32afc2aa9e0d5ec93a7b35bcfe295268c7bc"},
        ]
    elif scenario in ("miaddons", "mijei"):
        if mc != "1.20.1":
            raise ValueError("Modern Industrialization Fabric requires Minecraft 1.20.1")
        project, release, filename, digest = CLOTH_CONFIG
        files = [{"project_id": project, "version_id": release, "filename": filename, "sha512": digest},
                 {"project_id": "405388", "version_id": "5562363", "curseforge": True,
                  "filename": "Modern-Industrialization-1.8.6.jar", "size": 7223370,
                  "sha512": "da1d05f6eacdd4f5ebb104bf331fcebc757874deb6a0d8d4dfb9954a4bb3411d"
                            "ba19dd24778983a1c5e42616a388e2fb62284a870aeaed7733f933a60ce6fb20"}]
        if scenario == "mijei":
            from . import overlays
            files.extend((overlays.mezz_config(mc, "fabric"), target["integrations"]["jei"]))
        else:
            from . import ftb
            files.extend(_fabric_pins(ftb, mc))
    elif scenario == "lantern":
        files = [{"project_id": "254268", "version_id": "8949980", "curseforge": True,
                  "filename": "torchmaster-fabric-1.21.1-21.1.13.jar", "size": 184884,
                  "sha512": "b29690415f707bb059e222209d11f06a34de24f4666db81e45e1b950bb6866a2"
                            "91a9c1ff459d38722355beeb0ea3b88220979111347b001b5571778f724fd5f0"},
                 # The Fabric release includes owo-sentinel, which otherwise
                 # launches an interactive installer before opening the game.
                 OWO]
    elif scenario in ("oritech", "oriparts"):
        from . import oritech
        if mc != "1.21.1":
            raise ValueError("Oritech Fabric requires Minecraft 1.21.1")
        pins = oritech.FABRIC + (CATALOG[mc] if scenario == "oriparts" else ())
        files = [{"project_id": project, "version_id": release, "filename": filename, "sha512": digest}
                 for project, release, filename, digest in pins]
        release, filename, digest = CONFIG_PORT[mc]
        files.append({"project_id": "ohNO6lps", "version_id": release, "filename": filename, "sha512": digest})
    elif scenario == "circuitry":
        release, version, size, digest = circuitry.FABRIC[mc]
        files = [{"project_id": "461710", "version_id": str(release),
                  "filename": f"redstonepen-{mc}-fabric-{version}.jar",
                  "size": size, "sha512": digest, "curseforge": True}]
    elif scenario == "bumblezone":
        files = bumblezone.FABRIC[mc]
        if mc != "1.20.1":
            api = "0.116.14+1.21.1" if mc == "1.21.1" else MCJTY_API[mc]
            target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api=api)
    elif scenario == "aether":
        release, filename, size, digest = aether.FABRIC[mc]
        files = [{"project_id": "255308", "version_id": str(release), "filename": filename,
                  "size": size, "sha512": digest, "curseforge": True}]
        if mc == "1.20.1":
            project, release, filename, digest = CLOTH_CONFIG
            files.extend([aether.ACCESSORIES, {"project_id": project, "version_id": release,
                                              "filename": filename, "sha512": digest}])
            files.extend(LEGACY_RENDERER)
        else:
            files.append(OWO)  # The 1.21.1 release bundles Accessories.
    elif scenario == "dank":
        release, version, size, digest = dank.FABRIC[mc]
        files = [{"project_id": "335673", "version_id": str(release), "filename": f"dankstorage-fabric-{mc}-{version}.jar",
                  "size": size, "sha512": digest, "curseforge": True}]
        if mc == "1.20.1":
            # v16 calls ForgeConfigRegistry.register on startup despite omitting
            # Forge Config API Port from its fabric.mod.json dependencies.
            release, filename, digest = CONFIG_PORT[mc]
            files.append({"project_id": "ohNO6lps", "version_id": release, "filename": filename, "sha512": digest})
        elif mc == "1.21.1":
            project, config, filename, digest = next(pin for pin in REFINED_ADDONS[mc] if pin[0] == "9s6osm5g")
            files.append({"project_id": project, "version_id": config, "filename": filename, "sha512": digest})
        elif mc == "26.1.2":
            release, filename, digest = MCJTY_CONFIG[mc]
            files.append({"project_id": "ohNO6lps", "version_id": release, "filename": filename, "sha512": digest})
    elif scenario == "adastra":
        from . import adastra
        files = [{"project_id": str(p["project"]), "version_id": str(p["file"]), "filename": Path(p["path"]).name,
                  "size": p["size"], "sha512": p["sha512"], "curseforge": True} for p in adastra.pins(mc + "-fabric")]
    elif scenario == "rftools":
        pins = json.loads(Path(__file__).with_name("rftools.json").read_bytes())[mc + "-fabric"]["files"]
        files = [{"project_id": str(p["project"]), "version_id": str(p["file"]), "filename": Path(p["path"]).name,
                  "size": p["size"], "sha512": p["sha512"], "curseforge": True} for p in pins]
        release, filename, digest = MCJTY_CONFIG[mc]
        files.append({"project_id": "ohNO6lps", "version_id": release, "filename": filename, "sha512": digest})
        target["qa_runtime"]["fabric_api"] = MCJTY_API[mc]
    elif scenario == "reborn":
        pins = json.loads(Path(__file__).with_name("carving.json").read_bytes())["reborn"][mc]["fabric"]
        files = [{"project_id": str(p["project"]), "version_id": str(p["file"]), "filename": Path(p["path"]).name,
                  "size": p["size"], "sha512": p["sha512"], "curseforge": True} for p in pins.values()]
    elif scenario in ("ftb", "fts", "amendments", "myths", "tamed", "pantry", "workbenches"):
        from . import ftb, myths, pantry, workbenches
        module = {"ftb": ftb, "fts": fts, "amendments": amendments, "myths": myths, "tamed": myths,
                  "pantry": pantry, "workbenches": workbenches}[scenario]
        files = _fabric_pins(module, mc, sidebar=True) if scenario == "ftb" else _fabric_pins(module, mc)
        if scenario in ("myths", "tamed") and mc == "1.21.1":
            target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api="0.116.14+1.21.1")
        if scenario in ("amendments", "pantry", "workbenches") and mc == "1.21.1":
            # Moonlight 3.9.6 declares both minimums.
            target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api="0.116.6+1.21.1")
        if scenario in ("amendments", "pantry", "workbenches") and mc == "26.1.2":
            target["qa_runtime"]["fabric_api"] = MCJTY_API[mc]
    elif scenario == "uncraft":
        release, name, size, digest = uncraft.FABRIC[mc]
        files = [{"project_id": "227639", "version_id": str(release), "curseforge": True,
                  "filename": name, "size": size, "sha512": digest}]
        api = "0.116.14+1.21.1" if mc == "1.21.1" else MCJTY_API[mc]
        target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api=api)
    elif scenario == "tempad":
        from . import tempad
        files = tempad.fabric_pins()
    elif scenario == "flow":
        files = [{"project_id": "552758", "version_id": "4760048", "curseforge": True,
                  "filename": "Modern-Dynamics-0.7.0-beta.jar", "size": 649304,
                  "sha512": "dcc45c49ed9c4310bd35d92aa2d88e2026c8fae96b85ef365bf6f4e1fee1b419"
                            "35467c128b8a37439fad9a0ec5f550f6a3da7d040713c18bc0f2adfed4d5a251"}]
    elif scenario == "classicpipes":
        release, size, digest = classicpipes.FABRIC[mc]
        files = [{"project_id": "1351745", "version_id": str(release), "curseforge": True,
                  "filename": f"classicpipes-fabric-{mc}-{classicpipes.release(mc)}.jar",
                  "size": size, "sha512": digest}]
    elif scenario == "quarry":
        from . import quarry
        files = quarry.pins(mc, "fabric")
        if mc == "1.20.1":
            project, version, name, digest = CLOTH_CONFIG
            files.append({"project_id": project, "version_id": version, "filename": name, "sha512": digest})
    elif scenario == "esm":
        from . import esm
        files = [esm.PINS[mc]["fabric"]]
    elif scenario in ("farming", "essentials", "trashslot", "tweaks"):
        from . import craftingtweaks, essentials, farming, trashslot
        fixture = {"farming": farming, "essentials": essentials, "trashslot": trashslot,
                   "tweaks": craftingtweaks}[scenario]
        files = fixture.pins(mc, "fabric")
    elif scenario == "refurbished":
        from . import refurbished
        files = refurbished.PINS[mc]["fabric"]
    elif scenario in ("cookbook", "kitchen"):
        files = json.loads(Path(__file__).with_name("kitchen.json").read_bytes())[mc]["fabric"]
    elif scenario in ("stellaris", "stellarcraft"):
        from . import stellaris
        files = stellaris.PINS[mc]["fabric"]
        target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api="0.116.14+1.21.1" if mc == "1.21.1" else MCJTY_API[mc])
    elif scenario == "colorwheel":
        from . import colorwheel
        files = colorwheel.pins(mc, "fabric")
        if mc == "1.21.1":
            target["qa_runtime"].update(fabric_api="0.116.14+1.21.1")
    elif scenario == "living":
        from . import living
        files = [living.PINS[mc]["fabric"]]
    elif scenario == "jade":
        from . import jade
        files = [jade.PINS[jade.FABRIC[mc]]]
    elif scenario == "configured":
        from . import configured
        files = configured.inputs(mc, "fabric")
    elif scenario == "settinglibs":
        from . import settinglibs
        files = settinglibs.inputs(mc, "fabric")
    elif scenario == "fzzy":
        from . import fzzy
        files = fzzy.inputs(mc, "fabric") + [fzzy.FABRIC_KOTLIN]
    elif scenario == "terrain":
        from . import terrain
        files = terrain.inputs(mc, "fabric")
    elif scenario == "editors":
        from . import editors
        files = editors.inputs(mc, "fabric")
        if mc in ("26.2", "26.3"):
            # Valhelsia Core files 9795441 and 9817279 require the newer loader.
            target["qa_runtime"]["fabric_loader"] = "0.20.1"
    elif scenario == "moonoptions":
        from . import moonoptions
        files = moonoptions.inputs(mc, "fabric")
        if mc == "1.21.1":
            target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api="0.116.6+1.21.1")
        if mc == "26.1.2":
            target["qa_runtime"]["fabric_api"] = MCJTY_API[mc]
    elif scenario == "visualsettings":
        from . import visualsettings
        files = visualsettings.inputs(mc, "fabric")
    elif scenario == "displaymods":
        from . import displaymods
        files = displaymods.inputs(mc, "fabric")
    elif scenario == "modoptions":
        from . import modoptions
        files = modoptions.inputs(mc, "fabric")
    elif scenario == "memoryprompt":
        from . import memoryprompt
        files = memoryprompt.inputs(mc, "fabric")
    elif scenario == "oracle":
        from . import oracle
        files = oracle.inputs(mc, "fabric")
    elif scenario in ("videomods", "sodiumonly"):
        from . import videopack
        target["qa_runtime"]["fabric_loader"] = "0.20.1"
        files = videopack.inputs(mc, "fabric", sodium_only=scenario == "sodiumonly")
    elif scenario == "skyedit":
        from . import skyedit
        files = skyedit.inputs(mc, "fabric")
    elif scenario == "lobby":
        from . import lobby
        files = lobby.inputs(mc, "fabric")
    elif scenario == "carrytools":
        from . import carrytools
        files = carrytools.inputs(mc, "fabric")
    elif scenario == "shrink":
        from . import shrink
        files = shrink.inputs(mc, "fabric")
    elif scenario == "modreports":
        from . import modreports
        files = modreports.inputs(mc, "fabric")
        if mc in MCJTY_API:
            target["qa_runtime"]["fabric_api"] = MCJTY_API[mc]
    elif scenario == "camp":
        from . import camp
        files = camp.inputs(mc, "fabric")
    elif scenario == "glassbrush":
        from . import glassbrush
        files = glassbrush.inputs(mc, "fabric")
    elif scenario == "journey":
        from . import journey
        files = journey.inputs(mc, "fabric")
    elif scenario == "statuslayers":
        from . import statuslayers
        if mc == "26.3":
            target["qa_runtime"]["fabric_loader"] = "0.20.1"
        files = statuslayers.inputs(mc, "fabric")
    elif scenario == "drawlayers":
        from . import drawlayers
        files = drawlayers.inputs(mc, "fabric")
    elif scenario == "worldflow":
        from . import worldflow
        files = worldflow.inputs(mc, "fabric")
    elif scenario == "scriptponder":
        from . import scriptponder
        files = scriptponder.fabric_pins(mc)
    elif scenario == "scriptmenus":
        from . import scriptmenus
        files = scriptmenus.fabric_pins(mc)
    elif scenario == "libhooks":
        from . import libhooks
        files = libhooks.inputs(mc, "fabric")
    elif scenario == "bindings":
        from . import bindings
        files = bindings.fabric_pins(mc)
        if mc == "1.21.1":
            # McJtyLib 9.0.23 requires this patch for its standalone Fabric build.
            target["qa_runtime"]["fabric_api"] = "0.116.6+1.21.1"
    elif scenario == "enchants":
        from . import enchants
        files = list(enchants.inputs(mc, "fabric").values())
    elif scenario == "nutrition":
        from . import nutrition
        files = nutrition.fabric_pins(mc)
    elif scenario == "compasses":
        from . import compasses
        files = compasses.pins(mc, "fabric")
    elif scenario == "elevators":
        from . import elevators
        files = elevators.fabric_pins(mc)
        if mc in MCJTY_CONFIG:
            target["qa_runtime"]["fabric_api"] = MCJTY_API[mc]
    elif scenario == "hamlets":
        from . import hamlets
        files = hamlets.pins(mc, "fabric")
        if mc == "26.3":
            # Mo' Structures bundles Omega Config 1.5.4, which requires Fabric API >= 0.169.4.
            target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api="0.170.0+26.3")
    elif scenario in ("villages", "villagesdata", "villagesprod", "yungs"):
        from . import villages, yungs
        if scenario == "yungs":
            files = yungs.pins(mc, "fabric")
        else:
            module = villages.Data if scenario == "villagesdata" else villages
            files = (villages.pins(mc, fabric_port=True, production=True) if scenario == "villagesprod"
                     else module.pins(mc, fabric_port=True))
        if mc in villages.TRIALS:
            # YUNG's Fabric releases require Cloth.
            cloth = CLOTH_CONFIG if mc == "1.20.1" else next(pin for pin in REFINED_ADDONS[mc] if pin[0] == "9s6osm5g")
            files.append(dict(zip(("project_id", "version_id", "filename", "sha512"), cloth)))
        if scenario in ("villages", "villagesprod") and mc == "1.20.1":
            # Hellish Trials 1.0.7.1 requires Fabric Loader 0.20.1 or newer.
            target["qa_runtime"]["fabric_loader"] = "0.20.1"
    elif scenario == "discoveries":
        from . import discoveries
        files = discoveries.pins(mc, fabric_port=True)
    elif scenario == "landmarks":
        from . import landmarks
        files = landmarks.pins(mc, fabric_port=True)
    elif scenario == "disenchant":
        from . import disenchant
        files = disenchant.PINS[mc]["fabric"]
    elif scenario == "cc":
        from . import cc
        files = [cc.PINS[mc]["fabric"]]
        # These releases require newer Fabric API builds than the baseline.
        api = {"1.21.1": "0.116.18+1.21.1", "26.3": "0.166.2+26.3"}
        if mc in api:
            target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api=api[mc])
    elif scenario == "hosted":
        from . import hosted
        files = hosted.PINS[mc]["fabric"]
    elif scenario == "decor":
        from . import decor
        files = decor.PINS[mc]["fabric"]
    elif scenario == "disposal":
        from . import disposal
        files = disposal.pins(mc, "fabric")
    elif scenario == "collectors":
        from . import collectors
        files = collectors.libraries(mc, "fabric") + [collectors.PINS[mc]["fabric"]]
    elif scenario == "darkmode":
        from . import darkmode
        files = [darkmode.PINS[mc]["fabric"]]
    elif scenario == "sticks":
        from . import sticks
        files = [sticks.PINS[mc]["fabric"]]
    elif scenario == "starlight":
        from . import starlight
        files = [starlight.FABRIC]
        # This port requires Fabric API >= 0.116.6, one patch above the shared runtime.
        target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api="0.116.6+1.21.1")
    elif scenario == "wearables":
        from . import wearables
        files = wearables.fabric_inputs(mc)
    elif scenario == "macaw":
        from . import macaw
        files = macaw.inputs(mc, "fabric")
    elif scenario == "building":
        from . import building
        files = building.inputs(mc, "fabric")
    elif scenario == "observable":
        from . import observable
        files = observable.inputs(mc, "fabric")
    elif scenario == "mobgear":
        from . import mobgear
        files = mobgear.inputs(mc, "fabric")
    elif scenario == "artifactgear":
        from . import artifactgear
        files = artifactgear.inputs(mc, "fabric")
    elif scenario == "edgelights":
        from . import edgelights
        files = edgelights.inputs(mc, "fabric")
    elif scenario == "jetpacks":
        from . import jetpacks
        files = jetpacks.port(mc)
    elif scenario == "catalogitems":
        from . import catalogitems
        files = catalogitems.inputs(mc, "fabric")
        if mc == "26.2":
            # Deimos 2.9 file 10042925 declares >=0.20.1 only for this release.
            target["qa_runtime"]["fabric_loader"] = "0.20.1"
    elif scenario == "inherited":
        from . import inherited
        files = inherited.PINS[mc]["fabric"]
    elif scenario == "vessels":
        from . import vessels
        runtime, files = vessels.fabric_inputs(mc)
        if runtime:
            target["qa_runtime"].update(runtime)
    elif scenario == "stations":
        from . import stations
        files = stations.inputs(mc, "fabric", target["integrations"]["jei"])
        target["qa_runtime"].update(fabric_loader="0.20.1", fabric_api=f"{stations.FABRIC_API[mc]}+{mc}")
    elif scenario == "transmog":
        from . import transmog
        files = [transmog.PINS[mc]["fabric"]]
        if mc == "26.3":
            target["qa_runtime"]["fabric_loader"] = "0.20.1"
    elif scenario == "modonomicon":
        from . import modonomicon
        files = [modonomicon.PINS[mc]["fabric"]]
    elif scenario == "moddiff":
        from . import moddiff
        files = moddiff.inputs(mc, "fabric")
    elif scenario == "cropfood":
        from . import cropguide
        files = cropguide.food(mc, "fabric")
    elif scenario == "cropguide":
        from . import cropguide
        files = cropguide.inputs(mc, "fabric")
    elif scenario == "patchouli":
        from . import patchouli
        files = [patchouli.PINS[mc]["fabric"]]
    elif scenario == "unified":
        from . import unified, overlays
        files = [*unified.inputs(mc, "fabric"), overlays.mezz_config(mc, "fabric"), target["integrations"]["jei"]]
    elif scenario == "tidetabs":
        from . import catalogfiles, create, overlays
        aquatic = catalogfiles.inputs(mc, "fabric", {"create-aquatic-ambitions": "create_aquatic_ambitions"}, {})
        files = [create.AQUATIC_FABRIC, *aquatic, overlays.mezz_config(mc, "fabric"), target["integrations"]["jei"]]
    elif scenario == "dragonworks":
        from . import create, dragonworks, overlays
        files = [create.FABRIC, *dragonworks.addons(mc, "fabric"), overlays.mezz_config(mc, "fabric"),
                 target["integrations"]["jei"]]
    elif scenario == "kinetic":
        from . import create, kinetic, overlays
        files = [create.FABRIC, *kinetic.libraries(mc, "fabric"), *kinetic.addons(mc, "fabric"),
                 overlays.mezz_config(mc, "fabric"), target["integrations"]["jei"]]
    elif scenario == "milltabs":
        from . import create, milltabs, overlays
        files = [create.FABRIC, *milltabs.inputs(mc, "fabric"), overlays.mezz_config(mc, "fabric"),
                 target["integrations"]["jei"]]
    elif scenario == "jeitabs":
        from . import jeitabs, overlays
        files = [*jeitabs.inputs(mc, "fabric"), overlays.mezz_config(mc, "fabric"), target["integrations"]["jei"]]
    elif scenario == "overlays":
        from . import overlays
        files = [*overlays.PINS[mc]["fabric"], target["integrations"]["jei"]]
        if mc == "1.21.1":
            files.append(OWO)
        if mc == "26.2":
            from . import catalogfiles
            files.extend(catalogfiles.inputs(mc, "fabric", {"owo-lib": "owo"}, {}))
    elif scenario == "lootr":
        from . import lootr
        files = [lootr.PINS[mc]["fabric"]]
        if mc in ("1.20.1", "1.21.1", "1.21.11"):
            cloth = CLOTH_CONFIG if mc == "1.20.1" else REFINED_ADDONS[mc][0] if mc == "1.21.1" else (
                "9s6osm5g", "H5PKdRcX", "cloth-config-21.11.169-fabric.jar",
                "c3be6c1c8a94c69a888b5694e88dfece1e4512944bc32b7ca03f9ff0dbff056c"
                "52794598348b661064e68443e973647db76536431c11322a9d66875105ae4d0d")
            files.append(dict(zip(("project_id", "version_id", "filename", "sha512"), cloth)))
    elif scenario == "advancements":
        from . import advancements
        files = [advancements.PINS[mc]["fabric"]]
    elif scenario == "entangled":
        from . import entangled
        files = entangled.inputs(mc, "fabric")
    elif scenario == "corelib":
        files = json.loads(Path(__file__).with_name("corelib.json").read_bytes())[mc]["fabric"]
    elif scenario in ("aefabric", "aerequests", "aenet", "aeworn", "powah"):
        if mc != "1.20.1":
            if scenario == "powah":
                raise ValueError("Powah Fabric requires Minecraft 1.20.1")
            raise ValueError("AE2 Fabric requires the 1.20.1 port")
        releases = {"aefabric": AE_RELEASES, "aerequests": AE_REQUESTERS, "aenet": AE_NETWORK, "powah": POWAH_RELEASES,
                    "aeworn": (AE_BASE, CLOTH_CONFIG, TRINKETS)}
        files = [{"project_id": project, "version_id": release, "filename": filename, "sha512": digest}
                 for project, release, filename, digest in releases[scenario]]
        if scenario in ("aefabric", "aeworn"):
            files.append(target["integrations"]["ae2-wireless-terminals"])
        if scenario == "aefabric":
            from . import overlays
            files.extend((overlays.mezz_config(mc, "fabric"), target["integrations"]["jei"]))
        if scenario == "aenet":
            files.append(ANALYSER)
    else:
        files = [target["integrations"][name] for name in FEATURES[scenario]]
        release, filename, digest = CONFIG_PORT[mc]
        files.append({"project_id": "ohNO6lps", "version_id": release, "filename": filename, "sha512": digest})
    if scenario in ("villages", "editors", "camp", "modreports") and mc == "1.21.1":
        # Cristel Lib needs 0.116.12 or later and Repurposed Structures needs 0.116.14.
        target["qa_runtime"]["fabric_api"] = "0.116.14+1.21.1"
    provided = {"P7dR8mSH", *(f["project_id"] for f in files)}  # Loom supplies Fabric API.
    # Balm 26.1.2.16 requires Fabric API >= 0.155.2. Use the same runtime
    # for every consumer of the shared Balm pin, including Waystones.
    if mc == "26.1.2" and "MBAkmtvl" in provided:
        target["qa_runtime"]["fabric_api"] = MCJTY_API[mc]
    for pin in files:
        for dep in pin.get("dependencies", []):
            if dep["dependency_type"] == "required" and dep["project_id"] not in provided:
                raise RuntimeError(f"Missing required Fabric dependency {dep}")
    return target["qa_runtime"], files


def metadata(path):
    with ZipFile(path) as archive:
        manifest = json.loads(archive.read("fabric.mod.json"), strict=False)
    mod, version = manifest["id"], manifest["version"]
    # Fabric Loader formats numeric components as integers, including
    # ESM's minor version and the dated Storage Delight and Rebind Narrator releases.
    if mod in ("storagedelight", "extremesoundmuffler", "rebind_narrator"):
        release, dash, qualifier = version.partition("-")
        version = ".".join(str(int(part)) for part in release.split(".")) + dash + qualifier
    return mod, version


def stage_single_port(mc, game, pins, mod, release):
    """Stage the Forge or NeoForge file from the same release table as the Fabric ports."""
    loader = "forge" if mc == "1.20.1" else "neoforge"
    pin = pins[loader]
    runtime = "47.4.0"
    if loader == "neoforge":
        target, = [t for t in json.loads(LOCK.read_bytes())["targets"]
                   if t["minecraft"] == mc and t["loader"] == loader]
        runtime = target["qa_runtime"][loader]
    return runtime, {mod: release}, {
        "source": "curseforge" if pin.get("curseforge") else "modrinth",
        "artifacts": [artifact(pin, game)],
    }


def coordinate(pin):
    if pin.get("flywheel"):
        group = "dev.engine-room.flywheel"
    else:
        group = "curseforge" if pin.get("curseforge") else "maven.modrinth"
    return f"{group}:{pin['project_id']}:{pin['version_id']}"


def artifact(pin, game):
    path = game / "mods" / pin["filename"]
    path.parent.mkdir(parents=True, exist_ok=True)
    download(pin, path)
    return {"coordinate": coordinate(pin),
            "filename": path.name, "path": str(path), "sha512": pin["sha512"]}


def download(pin, destination):
    if pin.get("curseforge"):
        pack.download(dict(path=destination.name, file=int(pin["version_id"]), size=pin["size"], sha512=pin["sha512"]),
                      destination.parent)
        return
    filename = quote(pin["filename"], safe="")
    if pin.get("flywheel"):
        url = f"https://maven.createmod.net/dev/engine-room/flywheel/{pin['project_id']}/{pin['version_id']}/{filename}"
    else:
        url = f"https://cdn.modrinth.com/data/{pin['project_id']}/versions/{pin['version_id']}/{filename}"
    req = Request(url, headers={"User-Agent": "SIU-Compatibility-QA/1.0"})
    with urlopen(req, timeout=90) as response:
        data = response.read(32 * 1024 * 1024 + 1)
    if len(data) > 32 * 1024 * 1024 or hashlib.sha512(data).hexdigest() != pin["sha512"]:
        raise RuntimeError("Unverified Fabric archive " + pin["filename"])
    with destination.open("xb") as target:
        target.write(data)


IRIS_SELECTORS = {
    "net/irisshaders/iris/mixin/MixinLevelRenderer": "Lnet/minecraft/class_761;method_22714",
    "net/irisshaders/iris/mixin/entity_render_context/MixinHumanoidArmorLayer": "Lnet/minecraft/class_970;method_4169",
}


def selector_constant(text):
    # CONSTANT_Utf8 for an ASCII Mixin selector, including its exact byte length.
    return b"\x01" + len(text).to_bytes(2, "big") + text.encode("ascii")


def static_iris(source):
    """Complete the two owner-qualified selectors before Loom maps them to named Minecraft."""
    target = source.with_name("static-" + source.name)
    with ZipFile(source) as src, ZipFile(target, "x") as out:
        if b"Fabric-Loom-Mixin-Remap-Type: static" not in src.read("META-INF/MANIFEST.MF").splitlines():
            raise RuntimeError("Expected statically remapped Iris")
        # The dev remapper needs the descriptor for owner-qualified methods.
        # Iris publishes the full selectors in the same JAR's reference map.
        mappings = json.loads(src.read("iris.refmap.json"))["mappings"]
        replacements = {}
        for owner, name in IRIS_SELECTORS.items():
            full, = {value for value in mappings[owner].values() if value.startswith(name + "(")}
            filename = owner + ".class"
            data = src.read(filename)
            before = selector_constant(name)
            if data.count(before) != 1:
                raise RuntimeError(f"Unexpected Iris selector in {owner}")
            replacements[filename] = data.replace(before, selector_constant(full))
        for entry in src.infolist():
            out.writestr(entry, replacements[entry.filename] if entry.filename in replacements else src.read(entry))
    return target


def stage(mc, scenario, directory):
    runtime, files = selection(mc, scenario)
    expected = {"fabricloader": runtime["fabric_loader"], "fabric-api": runtime["fabric_api"]}
    inputs = directory / "fabric-inputs"
    inputs.mkdir()
    (directory / "game/mods").mkdir(parents=True)
    artifacts = []
    for pin in files:
        name = pin["filename"]
        if Path(name).name != name or not name.endswith(".jar"):
            raise RuntimeError("Unexpected Fabric archive name")
        path = inputs / name
        download(pin, path)
        mod, version = metadata(path)
        if scenario == "scriptponder" and mod == "ponderjs" and version != "1.3.1":
            raise RuntimeError("Unexpected Fabric PonderJS release")
        if mod in expected:
            raise RuntimeError("Duplicate Fabric mod " + mod)
        expected[mod] = version
        artifacts.append({"coordinate": coordinate(pin),
                          "filename": name, "path": str(path), "sha512": pin["sha512"]})
        if (mc, scenario, mod) == ("1.21.1", "videomods", "iris"):
            mapped = static_iris(path)
            artifacts[-1].update(loomMod=mod, loomInput=str(mapped),
                                 loomSha512=hashlib.sha512(mapped.read_bytes()).hexdigest())
        # The v2 class tweaker extends both cooking book enums. Let Loom remap
        # this dependency once, while Loader still remaps the distributed SIU JARs.
        if mc in COOKING_ENUMS and (scenario, mod) == ("pantry", "farmersdelight"):
            artifacts[-1]["loomMod"] = mod
        if mc in KOTLIN_NAMED and (scenario, mod) == ("fzzy", "fzzy_config"):
            # Loader remaps bytecode only. The config walker reads Kotlin
            # metadata too, so use Loom's Kotlin extension in this observer.
            artifacts[-1]["loomMod"] = mod
            expected.update({"blue_endless_jankson": "1.2.3", "net_peanuuutz_tomlkt_tomlkt-jvm": "0.3.7",
                             "fabric-permissions-api-v0": "0.6.1" if mc == "1.21.11" else "0.3.1"})
    return {"minecraft": mc, "loader": "fabric", "runtime": runtime,
            "scenario": scenario, "artifacts": artifacts}, expected


def sha256(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def native_inputs(game, fixture):
    """Place only the pinned upstream Fabric archives in the reference launcher."""
    inputs = json.loads(fixture.read_bytes())["artifacts"]
    for entry in inputs:
        source = Path(entry["path"])
        if source.name != entry["filename"] or source.name.startswith("salts_inventory"):
            raise RuntimeError("Unexpected native Fabric input")
        data = source.read_bytes()
        if hashlib.sha512(data).hexdigest() != entry["sha512"]:
            raise RuntimeError("Changed native Fabric input " + source.name)
        if entry.get("loomMod"):
            continue
        with (game / "mods" / source.name).open("xb") as target:
            target.write(data)


def verify_named_archive(mod, mc, runtime):
    with ZipFile(runtime) as jar:
        if mod == "fzzy_config" and mc in KOTLIN_NAMED:
            config = jar.read("me/fzzyhmstrs/fzzy_config/config/Config.class")
            if (b"kotlin/Metadata" not in config or b"net/minecraft/server/level/ServerPlayer" not in config
                    or b"net/minecraft/class_3222" in config):
                raise RuntimeError("Missing named Fzzy server player metadata")
        elif mod == "iris" and mc == "1.21.1":
            hook = jar.read("net/irisshaders/iris/mixin/MixinLevelRenderer.class")
            armor = jar.read("net/irisshaders/iris/mixin/entity_render_context/MixinHumanoidArmorLayer.class")
            if b"renderArmorPiece(" not in armor or b"method_4169" in armor:
                raise RuntimeError("Missing named Iris armor selector")
            if b"renderSnowAndRain(" not in hook or b"method_22714" in hook:
                raise RuntimeError("Missing named Iris rain and snow selector")
        elif mod == "farmersdelight" and mc in COOKING_ENUMS:
            lines = jar.read("farmersdelight.classtweaker").decode().splitlines()
            enums = [line.split() for line in lines if line.startswith("transitive-extend-enum")]
            if (lines[0].split() != ["classTweaker", "v2", "named"] or
                    sorted(row[2] for row in enums) != COOKING_ENUMS[mc] or
                    any(row[1].startswith("net/minecraft/class_") for row in enums)):
                raise RuntimeError("Missing named cooking book enum extensions")
        else:
            raise RuntimeError(f"Unexpected Loom dependency {mod} on {mc}")


def verify(staged, game, report):
    """Production and 26.x clients load the exact published JAR. Older development clients use a named remap."""
    mods = game / "mods"
    if {p.name for p in mods.glob("*.jar")} != {e["filename"] for e in staged if "loomRuntime" not in e}:
        raise RuntimeError("Fabric fixture contains unexpected or missing mods")
    sources = {}
    for entry in staged:
        original = Path(entry["file"]) if "loomRuntime" in entry else mods / entry["filename"]
        if original.is_symlink() or sha256(original) != entry["sha256"] or sha256(Path(entry["file"])) != entry["sha256"]:
            raise RuntimeError("Changed staged Fabric input " + original.name)
        mod, version = metadata(original)
        if report["loadedMods"].get(mod) != version:
            raise RuntimeError("Fabric did not load the expected " + mod)
        if "loomRuntime" in entry:
            runtime = Path(entry["loomRuntime"])
            if (entry["family"] != "upstream" or runtime.resolve() == original.resolve()
                    or runtime.is_symlink() or metadata(runtime) != (mod, version)):
                raise RuntimeError("Unexpected Loom runtime for " + mod)
            verify_named_archive(mod, report["minecraft"], runtime)
            sources[mod] = {"original": original.name, "originalSha256": entry["sha256"],
                            "remapped": runtime.name, "remappedSha256": sha256(runtime)}
    for family, mod in [("core", "salts_inventory_update"), ("compatibility", "salts_inventory_compat")]:
        entry, = [r for r in staged if r["family"] == family]
        source = urlsplit(report[family + "CodeSource"])
        path = Path(unquote(source.path))
        if source.scheme != "file" or source.netloc or path.resolve() != path or path.suffix != ".jar":
            raise RuntimeError(f"Unexpected Fabric code source for {mod}: {path}")
        if report.get("minecraft", "").startswith("26.") or report.get("scenario") == "villagesprod":
            # The published JAR already uses the runtime namespace.
            if path != mods / entry["filename"] or metadata(path)[0] != mod:
                raise RuntimeError(f"Unexpected unmapped code source for {mod}: {path}")
            sources[family] = {"original": entry["filename"], "originalSha256": entry["sha256"],
                               "loaded": path.name, "loadedSha256": sha256(path)}
            continue
        if path.parent != game / ".fabric/processedMods" or not path.name.startswith(mod + "-"):
            raise RuntimeError(f"Unexpected remap location for {mod}: {path}")
        original = metadata(mods / entry["filename"])
        if original[0] != mod or metadata(path) != original:
            raise RuntimeError("Wrong Fabric code source for " + family)
        sources[family] = {"original": entry["filename"], "originalSha256": entry["sha256"],
                           "remapped": path.name, "remappedSha256": sha256(path)}
    return sources
