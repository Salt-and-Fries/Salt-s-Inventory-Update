"""Additional Cyclops releases on SIU targets, with pack files from their original locks."""
from . import catalogfiles, pack

PROJECTS = {
    "cyclopscore": 232758, "commoncapabilities": 247007, "evilcraft": 74610,
    "integrateddynamics": 236307, "integratedtunnels": 251389, "integratedcrafting": 287357,
    "integratedterminals": 295910, "integratedscripting": 889785,
}
PROFILES = ("1.20.1", "1.21.1", "1.21.11", "26.1.2", "26.2", "26.3")
RUNTIMES = {"1.20.1": "47.4.0", "1.21.11": "21.11.42", "26.2": "26.2.0.90", "26.3": "26.3.0.100"}
PACKS = {
    "1.21.1": ("atm10", {
        "cyclopscore": "1.30.4", "commoncapabilities": "2.11.6", "evilcraft": "1.2.103",
        "integrateddynamics": "1.39.3", "integratedtunnels": "1.13.2", "integratedcrafting": "1.8.3",
        "integratedterminals": "1.11.4", "integratedscripting": "1.1.1",
    }),
    "26.1.2": ("atm11", {
        "cyclopscore": "1.31.8", "commoncapabilities": "2.11.8-403", "evilcraft": "1.2.114",
        "integrateddynamics": "1.37.3", "integratedtunnels": "1.13.4", "integratedcrafting": "1.8.4",
        "integratedterminals": "1.11.4",
    }),
}

# Additional files from ATM-release-links.csv. Scripting is a positive
# dependency check on 26.1.2, outside the actual ATM11 pack.
PINS = {
    "1.20.1": {
        "commoncapabilities": ("2.9.11", 7229322, 251614, "CommonCapabilities-1.20.1-2.9.11.jar",
            "c59e6cb9a4fea96861894375c81aa424c92187dc6b1071f20f415faa0eeff51f"
            "b54d1a4867e69761efff902dbd2f0e68cd47b92867784776fd6ac665fdfc41d7"),
        "cyclopscore": ("1.22.5", 9607385, 924124, "CyclopsCore-1.20.1-1.22.5.jar",
            "613299b8bcaa479d69b466f26a7d90f70ded2a530c349a54f1243768d6eac03a"
            "32b3f2af0d50c856300be5aa2fa0d3983adc4f269760c542ae09b8a7b27de422"),
        "evilcraft": ("1.3.7", 9775769, 2774905, "EvilCraft-1.20.1-1.3.7.jar",
            "f2e6715a7479bfa8ea7bdcec644e858b24850320a5e3705afb396d3ff10eab10"
            "d60156c511e3111e02ad582d6c2e37ae3f439d18cd4ab1aa734c8ff1fb636875"),
        "integratedcrafting": ("1.4.12", 10351806, 320534, "IntegratedCrafting-1.20.1-1.4.12.jar",
            "9923a5f17ace04d1a5df2f811bddfecaccc67e534fbfe2698e3785273b55aabb"
            "d79b8ae797b0eddcf18fffc9c24c16956782cc178947347f2077a273a38bafde"),
        "integrateddynamics": ("1.31.6", 10498985, 4186300, "IntegratedDynamics-1.20.1-1.31.6.jar",
            "9b1a1dbf4c2d7e03d7d1cf01f60ad25ad920fc9a8651085953a60e1d2cd716ff"
            "3dacd8d0d849b2b7e413ccfb404930e7d96ccf2be82e40b08223b6dc90a4a0ab"),
        "integratedscripting": ("1.0.20", 9626911, 38726466, "IntegratedScripting-1.20.1-1.0.20.jar",
            "213a6a1cef9b28d7b203e2f8ddca822fc57853f8957388007f8458c9d7a0e772"
            "42054ec3fb1ca55d204bc336bed6690e2c0b4c7efa86a7339bc50e97b59bef3c"),
        "integratedterminals": ("1.7.2", 9732447, 594828, "IntegratedTerminals-1.20.1-1.7.2.jar",
            "f4c1842aee9678fc0c6ba1827b5ce6f7c257b35dee304591edeb2d8e8fdadcf8"
            "3bae538654606eae015dc00e46667be095c0267e2ef8f03e193acee9dff27222"),
        "integratedtunnels": ("1.10.3", 10472565, 627222, "IntegratedTunnels-1.20.1-1.10.3.jar",
            "e1482aeebe17fa935118db97714092e994e401f6359795d25651ce9fa9984eb4"
            "700124afbed9d44d3952419fd172f9af04a1162267ac5fd207f6cc6729ad9faf"),
    },
    "1.21.11": {
        "commoncapabilities": ("2.9.7", 7828151, 289780, "commoncapabilities-1.21.11-neoforge-2.9.7-331.jar",
            "7d50b4e540022adb0786f56c5fdd27c289ba70af23bca2ef6a938be1c6cca925"
            "d4f35c58d521776ac985ec7947e1973d82f2acea938a1a262b76843f07a43495"),
        "cyclopscore": ("1.25.5", 7828192, 1056784, "cyclopscore-1.21.11-neoforge-1.25.5-964.jar",
            "cd9783fd787ef8d62348e8e73427a1b425873d24a11c6070bf0ccd1177c6d40c"
            "1663379cba24ab5099fc41af8a6733b94eb622085c1c2643f31c299603d0c425"),
        "evilcraft": ("1.2.62", 7828155, 2872385, "evilcraft-1.21.11-neoforge-1.2.62-828.jar",
            "d2ee569b2a18f9649c67d259f5ae0a6b371015f8fd407c8dfa495e40dff207de"
            "c54d5027578ebcf7c99ffde2bcbd0367d87348bfaea35472191d51145ee6d4f7"),
        "integratedcrafting": ("1.1.13", 8387611, 386640, "integratedcrafting-1.21.11-neoforge-1.1.13-588.jar",
            "1660f0eb9610d0086c18fdbcce2afc2f2d5f6ad21d5acd9c873a7ce963b91e17"
            "b8ae2075b33e22817b3575dd2f765f53826369f5045a4098b7d4d568d6ecbb64"),
        "integrateddynamics": ("1.24.1", 7828158, 4475935, "integrateddynamics-1.21.11-neoforge-1.24.1-1692.jar",
            "334f562b3d5c9da6877d3969660060b8bba7be1cb965ff3aacbf3e6644a21f1d"
            "e7f213a27278c84e98dfb73edd635504df13812b5a1cc450fa6f780fff2b6050"),
        "integratedscripting": ("1.0.9", 7828186, 38507628, "integratedscripting-1.21.11-neoforge-1.0.9-348.jar",
            "c71dc9a655b7fb0f779ff1ee165f7e6c0b21e6a27a64c65f970135748f475055"
            "e50ad820166b435f60944cd84cc9f2f7f051b6127ce09ba7f3dbd273cbd4f096"),
        "integratedterminals": ("1.6.6", 8387619, 613819, "integratedterminals-1.21.11-neoforge-1.6.6-790.jar",
            "656a2ef498712728b984e2fa06bbb5e851bd31f8b40f12d1320512657bd07e8c"
            "71e771caf255b0389ee0c7a96618524dec9d4c76ace6edb61c8b3bf03397f5f2"),
        "integratedtunnels": ("1.8.30", 8387603, 709017, "integratedtunnels-1.21.11-neoforge-1.8.30-642.jar",
            "06bea38764d3e7bb87730f7ba9beab1285542d83a315b3ca556a0fa56b9aba3a"
            "dcf63ec468568191354cba0f9f07f30f6c179e629ef949ed9ddc106aeb6ce8a4"),
    },
    "26.1.2": {
        "integratedscripting": ("1.1.2", 9627061, 29517807, "integratedscripting-26.1.2-neoforge-1.1.2.jar",
            "59f8cfcb1ec71fc97822fad9e1ac912a16eb6fd584b59222fbd7cc8112a1c036"
            "1288617dcc5e86a529a2d4ef7a1f68c58e432abd6729750126ee3768a0bf54e3"),
    },
    "26.2": {
        "commoncapabilities": ("2.11.8-379", 8912140, 292208, "commoncapabilities-26.2-neoforge-2.11.8-379.jar",
            "543889d2622d0f945cdb05a93aa5dd3720cbd363c920b81682801c7ca7857c4c"
            "783522c6484ebb2fcd945bb9e9a57149b084d569fe4f24042e2f1aa461ae23cc"),
        "cyclopscore": ("1.30.0-1143", 8912165, 1068991, "cyclopscore-26.2-neoforge-1.30.0-1143.jar",
            "39fdc43644969e37709bf42ec3c0f0d91ce9b4c430e8cc7b9ff00eb0d4d7e5e4"
            "4b21c9fda9f85748f778983a507ec655e7be780f00885423f5200866f799f01b"),
        "evilcraft": ("1.2.98-1108", 8929491, 3038553, "evilcraft-26.2-neoforge-1.2.98-1108.jar",
            "a9cc01bb9d74e9c737b5012005e1c52227980a560aae0a643991b3a0fc4a4aca"
            "e8a77450b73dbcd9f7c8f35188ead1b3db6a32d8f8e8ad38aceef721465a8803"),
        "integratedcrafting": ("1.4.7-800", 8918479, 531447, "integratedcrafting-26.2-neoforge-1.4.7-800.jar",
            "292d822bd30b5b5a08dcf5a8cd7997851c950f78ff192695f3dfbee98424b0d4"
            "16fa765b638ce69dd7e1a092586b52f2f4da1a837b6b43ad79a183debd4eee09"),
        "integrateddynamics": ("1.33.4-2132", 8912146, 4898366, "integrateddynamics-26.2-neoforge-1.33.4-2132.jar",
            "17ca25bddabd3640dd697478f046e0de99756e981c039ccf3b4f94c8b8e3411c"
            "1a8ec4b915853a3b46bf826ff02eba4532cdc749ade475c60952fd7d2446c319"),
        "integratedscripting": ("1.0.22-488", 8912202, 29437630, "integratedscripting-26.2-neoforge-1.0.22-488.jar",
            "c08039ed290e5b31a0bd33b733a429063fc0d8e66c93c08f9e2a7142e697f1e0"
            "295b5006714f79e98854d51a0d0481fa67114e923c1f3532844ef87994ca0d14"),
        "integratedterminals": ("1.7.0-1007", 8912142, 856678, "integratedterminals-26.2-neoforge-1.7.0-1007.jar",
            "b7784af365f8e940fb47308f451477aa723e65ba90fe6f11090a85f043cdb0bb"
            "52c2c5247451dade97b50ef8e555196f270fe1a78ea8dd5898621faa642b46c7"),
        "integratedtunnels": ("1.9.6-776", 8912145, 774945, "integratedtunnels-26.2-neoforge-1.9.6-776.jar",
            "dada0473c13b6b5ac2f51c51a8643fabfc40b9b22bfa1e2661ad65b8ab33905e"
            "855bd379c51710aa3e360c19fa47ab4cd569310c6150747b23559f04411b3adc"),
    },
    "26.3": {
        "commoncapabilities": ("2.11.8-404", 10238029, 292700, "commoncapabilities-26.3-neoforge-2.11.8-404.jar",
            "28aff0e22575170770f4e1af49f22dbdbbaeb74a4870c70bd8ebbb92a6a32dd2"
            "ddb22f0b9f3ab4a78379c029e96cbaf2e6c1c8200725fc178b1b21e4175e801d"),
        "cyclopscore": ("1.30.0-1260", 10238034, 1075633, "cyclopscore-26.3-neoforge-1.30.0-1260.jar",
            "ebddc7d6c41ddd8d4f731947bd0980a1df4926a03df3b7c0f5a90aed4a628f78"
            "9e99e6768ea376f4745c99bb733baf1e90b6eec2b32130fe2a0a57cc8f1ea6ea"),
        "evilcraft": ("1.2.98-1243", 10237962, 3050389, "evilcraft-26.3-neoforge-1.2.98-1243.jar",
            "49e33bece2719e4b520a46b4d4eacad4f80c41bab20ea661dd20ad103c62821f"
            "305b3699cad34aa13e51bf899be41de7cefe5bdd473748443c453d33c6de0ae4"),
        "integratedcrafting": ("1.4.7-900", 10237964, 559555, "integratedcrafting-26.3-neoforge-1.4.7-900.jar",
            "5b196cfeed572af9f21ffdd0d84583734176b8302f30f844aadea2ecb0d71631"
            "09ac09f8b5b30bd794bba10d7e2d1dc1483698f90e3e5df69999828edef36bcb"),
        "integrateddynamics": ("1.33.4-2454", 9626662, 5244139, "integrateddynamics-26.3-neoforge-1.33.4-2454.jar",
            "24fba7e00b72c202a8f2b1edc5ffa3074b15e5caa294c3b0365a6524dbb5cd5b"
            "7c332cf8c00f0e47a43cda6e8463d98eb7c884125065ca664b83dfd4ac578ab6"),
        "integratedscripting": ("1.0.22-746", 10238090, 29517830, "integratedscripting-26.3-neoforge-1.0.22-746.jar",
            "76b0b81d5ce0d6ff44bbe90a24cbe9b798e5ed5be7d7d7447250c15e725aa5cb"
            "04a3ab9d012667ea88aaaed5490a792f33eecd7bfb0e258a04c7116946a2009a"),
        "integratedterminals": ("1.7.0-1126", 10237999, 917684, "integratedterminals-26.3-neoforge-1.7.0-1126.jar",
            "3b78007516cd65caf35bb9d881adafc6c7fb9a8544d56769244cb62aa9de84e1"
            "d70ad46fc4a1aea91380def8eea5a62b06650bf5040681f06c921f48abbabe6b"),
        "integratedtunnels": ("1.9.6-836", 10237972, 793246, "integratedtunnels-26.3-neoforge-1.9.6-836.jar",
            "4295b9d06feec712a38a6460854ca8b8cfdf2386ee9039c196f2a1f0efb57852"
            "9a019868f3bd605f68d75c478f8cd2016948611f853a539d57c4062186f3f33a"),
    },
}


AUDITED = {"1.21.1": {"cyclopscore": "1.30.5", "commoncapabilities": "2.12.0"},
           "26.1.2": {"cyclopscore": "1.31.9", "commoncapabilities": "2.12.1"}}


def stage(mc, game, *modules, audited=False):
    expected = {}
    files = []
    if mc in PACKS:
        source, packed = PACKS[mc]
        lock = pack.read_lock(source)
        runtime = lock["neoforge"]
    else:
        source = "forge" if mc == "1.20.1" else "cyclops"
        runtime = RUNTIMES[mc]
        packed = {}
    replacements = {}
    if audited:
        replacements = catalogfiles.shared_files(mc, {"cyclops-core": "cyclopscore",
                                                       "common-capabilities": "commoncapabilities"})
        source += " with standalone libraries"
    for mod in ("cyclopscore", *modules):
        project = PROJECTS[mod]
        version = packed.get(mod)
        if mod in replacements:
            pin = replacements[mod]
            version = AUDITED[mc][mod]
        elif version is not None:
            pin, = [entry for entry in lock["files"] if entry["project"] == project]
        else:
            version, file_id, size, name, sha = PINS[mc][mod]
            pin = {"project": project, "file": file_id, "path": f"mods/{name}", "size": size, "sha512": sha}
        pack.download(pin, game)
        expected[mod] = version
        files.append(pin)
    return runtime, expected, {"source": source, "files": files}
