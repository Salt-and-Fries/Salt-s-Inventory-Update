package probe;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.salts_inventory_update.compat.ae2.mixin.NativeClassPatch;
import com.salts_inventory_update.compat.ae2.mixin.NativeDesktopPatchPlugin;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicVerifier;
import probe.logging.ProbeProvider;

/** Uses the release-archive probe's Mixin service and side seams with real, unmodified upstream class data. */
public final class OptionalAbiMain {
    public static boolean server;
    private static ZipFile upstream;
    private static boolean incompatible;
    private static final String NEGATIVE_TARGET = "appeng.menu.AEBaseMenu";

    private static ClassNode readClass(ZipFile jar, String name, int flags) throws IOException, ClassNotFoundException {
        var entry = jar.getEntry(name.replace('.', '/') + ".class");
        if (entry == null) throw new ClassNotFoundException(name);
        try (var stream = jar.getInputStream(entry)) {
            var node = new ClassNode();
            new ClassReader(stream).accept(node, flags);
            return node;
        }
    }

    public static ClassNode fetch(String name) throws IOException, ClassNotFoundException {
        var node = readClass(upstream, name, 0);
        if (incompatible && name.equals(NEGATIVE_TARGET)) {
            for (var method : node.methods) {
                if (method.instructions.size() != 0) method.instructions.insert(new InsnNode(Opcodes.NOP));
            }
        }
        return node;
    }

    private static JsonObject json(String path) throws IOException {
        try (var stream = OptionalAbiMain.class.getResourceAsStream("/" + path)) {
            if (stream == null) throw new IOException("Missing " + path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static String target(String mixin) throws IOException {
        var hook = new ClassNode();
        new ClassReader(mixin).accept(hook, ClassReader.SKIP_CODE);
        for (var annotation : hook.invisibleAnnotations) {
            if (annotation.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;")) {
                var targets = (List<?>) annotation.values.get(annotation.values.indexOf("targets") + 1);
                if (targets.size() == 1) return (String) targets.getFirst();
            }
        }
        throw new AssertionError("Missing unique @Mixin target on " + mixin);
    }

    private static Map<String, String> hooks(JsonObject config) throws IOException {
        var manifest = new HashSet<String>();
        for (var entry : json("ae2-native-patches/manifest.json").getAsJsonArray("classes")) {
            String name = entry.getAsJsonObject().get("class").getAsString().replace('/', '.');
            if (!manifest.add(name)) throw new AssertionError("Duplicate " + name);
        }
        var hooks = new LinkedHashMap<String, String>();
        for (String group : List.of("mixins", "client")) {
            for (var entry : config.getAsJsonArray(group)) {
                String mixin = config.get("package").getAsString() + "." + entry.getAsString();
                String name = target(mixin);
                if (!manifest.remove(name)) throw new AssertionError("Untracked or duplicate " + name);
                if (!server || group.equals("mixins")) hooks.put(name, mixin);
            }
        }
        if (!manifest.isEmpty()) throw new AssertionError("Missing mixin registrations " + manifest);
        if (!hooks.containsKey(NEGATIVE_TARGET)) throw new AssertionError("Missing common menu hook");
        return hooks;
    }

    // On a mismatch, report every affected method, including where the reviewed and new bodies start to differ.
    // Never accept a fingerprint discovered in the probe as an alternative patch.
    private static void diagnose(Map<String, String> hooks, String baseline) throws Exception {
        try (var reference = new ZipFile(baseline)) {
            for (String name : hooks.keySet()) {
                var nativeType = readClass(upstream, name, ClassReader.EXPAND_FRAMES);
                var patch = json("ae2-native-patches/" + nativeType.name + ".json");
                for (var entry : patch.getAsJsonArray("changes")) {
                    var change = entry.getAsJsonObject();
                    for (var method : nativeType.methods) {
                        if (!method.name.equals(change.get("name").getAsString())
                                || !method.desc.equals(change.get("desc").getAsString())) continue;
                        var actual = NativeClassPatch.method(method).getAsJsonArray("instructions");
                        String fingerprint = NativeClassPatch.fingerprint(actual);
                        if (fingerprint.equals(change.get("original").getAsString())) continue;
                        var before = readClass(reference, name, ClassReader.EXPAND_FRAMES).methods.stream()
                                .filter(m -> m.name.equals(method.name) && m.desc.equals(method.desc))
                                .findFirst().orElseThrow();
                        var original = NativeClassPatch.method(before).getAsJsonArray("instructions");
                        int prefix = 0;
                        while (prefix < Math.min(original.size(), actual.size())
                                && original.get(prefix).equals(actual.get(prefix))) prefix++;
                        System.err.printf("Changed %s.%s%s fingerprint=%s commonPrefix=%d lengths=%d/%d stack=%d locals=%d%n",
                                name, method.name, method.desc, fingerprint, prefix, original.size(), actual.size(),
                                method.maxStack, method.maxLocals);
                    }
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        server = args[1].equals("server");
        var config = json("salts_inventory_compat.ae2-native.mixins.json");
        if (!config.get("plugin").getAsString().equals(NativeDesktopPatchPlugin.class.getName()))
            throw new AssertionError("Wrong activation plugin");
        var hooks = hooks(config);
        String mixinPackage = config.get("package").getAsString();
        try (var jar = new ZipFile(args[0])) {
            upstream = jar;
            var plugin = new NativeDesktopPatchPlugin();
            plugin.onLoad(mixinPackage);
            if (!NativeDesktopPatchPlugin.active()) {
                diagnose(hooks, args[2]);
                throw new AssertionError("Activation failed " + ProbeProvider.EVENTS);
            }
            for (var hook : hooks.entrySet()) {
                String name = hook.getKey();
                if (!plugin.shouldApplyMixin(name, hook.getValue())) throw new AssertionError("Inactive " + name);
                var node = fetch(name);
                plugin.preApply(name, node, hook.getValue(), null);
                for (var method : node.methods) {
                    try {
                        new Analyzer<>(new BasicVerifier()).analyze(node.name, method);
                    } catch (Exception invalid) {
                        throw new AssertionError("Invalid patch in " + name + "." + method.name + method.desc, invalid);
                    }
                }
            }

            incompatible = true;
            plugin.onLoad(mixinPackage);
            if (NativeDesktopPatchPlugin.active() || hooks.entrySet().stream()
                    .anyMatch(h -> plugin.shouldApplyMixin(h.getKey(), h.getValue()))
                    || ProbeProvider.EVENTS.stream().noneMatch(event -> event.startsWith("warn:") && event.contains("AEBaseMenu")))
                throw new AssertionError("Unexpected response to altered menu " + ProbeProvider.EVENTS);
            System.out.printf("%s %s activated and applied %d hooks, rejected altered menu%n", jar.getName(), args[1], hooks.size());
        }
    }
}
