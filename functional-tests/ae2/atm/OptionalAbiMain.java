package probe;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.salts_inventory_update.compat.ae2.mixin.NativeClassPatch;
import com.salts_inventory_update.compat.ae2.mixin.NativeDesktopPatchPlugin;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicVerifier;
import probe.logging.ProbeProvider;

/** Uses the release-archive probe's Mixin service and side seams with real, unmodified upstream class data. */
public final class OptionalAbiMain {
    public static boolean server;
    private static ZipFile upstream;
    private static String incompatible;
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
        if (server && (name.startsWith("appeng.client.") || name.startsWith("appeng.init.client.")))
            throw new AssertionError("Dedicated server requested " + name);
        var node = readClass(upstream, name, 0);
        if (name.equals(incompatible)) {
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

    // Regenerate the point-release contract from both pinned jars, independently of the production loader.
    // Only edits with an unchanged prefix can reuse the reviewed deltas.
    private static Map<String, Integer> reviewVariant(Map<String, String> hooks, String baseline, String version)
            throws Exception {
        var tails = new HashMap<String, Integer>();
        var classes = new JsonObject();
        try (var reference = new ZipFile(baseline)) {
            for (String name : hooks.keySet()) {
                var nativeType = readClass(upstream, name, ClassReader.EXPAND_FRAMES);
                var patch = json("ae2-native-patches/" + nativeType.name + ".json");
                var replacements = new JsonObject();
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
                        String reviewed = NativeClassPatch.fingerprint(original);
                        if (!reviewed.equals(change.get("original").getAsString()))
                            throw new AssertionError("Unexpected build pin for " + name + "." + method.name);
                        int prefix = 0;
                        while (prefix < Math.min(original.size(), actual.size())
                                && original.get(prefix).equals(actual.get(prefix))) prefix++;
                        String id = name + "." + method.name + method.desc;
                        for (var edit : change.getAsJsonArray("edits")) {
                            if (edit.getAsJsonObject().get("to").getAsInt() > prefix)
                                throw new AssertionError("Upstream edit overlaps SIU changes to " + id);
                        }
                        tails.put(id, prefix);
                        replacements.addProperty(reviewed, fingerprint);
                        System.out.printf("%s has %d unchanged instructions before native edits%n", id, prefix);
                    }
                }
                if (!replacements.isEmpty()) classes.add(nativeType.name, replacements);
            }
        }
        if (!tails.isEmpty()) {
            var expected = new JsonObject();
            expected.addProperty("nativeVersion", version);
            expected.add("classes", classes);
            System.out.println("Derived point-release contract " + expected);
            if (!expected.equals(json("ae2-native-patches-" + version + "/variant.json")))
                throw new AssertionError("Point-release contract drift");
        }
        return tails;
    }

    private static void apply(NativeDesktopPatchPlugin plugin, String name, String mixin,
                              Map<String, Integer> tails) throws Exception {
        if (!plugin.shouldApplyMixin(name, mixin)) throw new AssertionError("Inactive " + name);
        var node = fetch(name);
        var originals = new HashMap<MethodNode, List<AbstractInsnNode>>();
        for (var method : node.methods) {
            var prefix = tails.get(name + "." + method.name + method.desc);
            if (prefix != null) {
                originals.put(method, Arrays.stream(method.instructions.toArray())
                        .filter(insn -> !(insn instanceof LineNumberNode)).skip(prefix).toList());
            }
        }
        plugin.preApply(name, node, mixin, null);
        if (name.equals("appeng.client.gui.AEBaseScreen") && upstream.getName().contains("-26.1.")) {
            verifySlotHighlights(node, !originals.isEmpty());
        }
        for (var entry : originals.entrySet()) {
            var instructions = Arrays.asList(entry.getKey().instructions.toArray());
            int start = instructions.size() - entry.getValue().size();
            if (start < 0 || !node.methods.contains(entry.getKey())
                    || !instructions.subList(start, instructions.size()).equals(entry.getValue()))
                throw new AssertionError("Lost upstream instructions in " + name + "." + entry.getKey().name);
        }
        for (var method : node.methods) {
            try {
                new Analyzer<>(new BasicVerifier()).analyze(node.name, method);
            } catch (Exception invalid) {
                throw new AssertionError("Invalid patch in " + name + "." + method.name + method.desc, invalid);
            }
        }
    }

    private static void verifySlotHighlights(ClassNode screen, boolean nativeOverrides) {
        var renderer = screen.methods.stream().filter(method -> method.name.equals("extractDesktopRealSlots")
                && method.desc.contains("java/util/function/Function")).findFirst().orElseThrow();
        var calls = Arrays.stream(renderer.instructions.toArray()).filter(MethodInsnNode.class::isInstance)
                .map(MethodInsnNode.class::cast).filter(call -> call.name.startsWith("extractSlotHighlight")
                        || call.name.equals("blitSprite") || call.name.equals("extractSlot")).toList();
        if (!calls.stream().map(call -> call.name).toList()
                .equals(List.of("extractSlotHighlightBack", "extractSlot", "extractSlotHighlightFront")))
            throw new AssertionError("Desktop slots must use one native highlight pair around slot contents");
        for (var call : List.of(calls.getFirst(), calls.getLast())) {
            if (!call.owner.equals(screen.name) || call.getOpcode() != Opcodes.INVOKEVIRTUAL
                    || !call.desc.equals("(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
                throw new AssertionError("Invalid highlight dispatch " + call.name);
            boolean defined = screen.methods.stream().anyMatch(m -> m.name.equals(call.name) && m.desc.equals(call.desc));
            if (nativeOverrides != defined) throw new AssertionError("Unexpected highlight owner " + call.name);
        }
    }

    private static void rejectAlteredClass(NativeDesktopPatchPlugin plugin, String mixinPackage,
                                           Map<String, String> hooks, String target) {
        incompatible = target;
        ProbeProvider.EVENTS.clear();
        plugin.onLoad(mixinPackage);
        if (NativeDesktopPatchPlugin.active() || hooks.entrySet().stream()
                .anyMatch(h -> plugin.shouldApplyMixin(h.getKey(), h.getValue()))
                || ProbeProvider.EVENTS.stream().noneMatch(event -> event.startsWith("warn:")
                && event.contains(target.replace('.', '/'))))
            throw new AssertionError("Unexpected response to altered " + target + ": " + ProbeProvider.EVENTS);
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
            var tails = args[0].equals(args[2]) ? Map.<String, Integer>of() : reviewVariant(hooks, args[2], args[3]);
            var plugin = new NativeDesktopPatchPlugin();
            plugin.onLoad(mixinPackage);
            if (!NativeDesktopPatchPlugin.active()) {
                throw new AssertionError("Activation failed " + ProbeProvider.EVENTS);
            }
            for (var hook : hooks.entrySet()) apply(plugin, hook.getKey(), hook.getValue(), tails);
            rejectAlteredClass(plugin, mixinPackage, hooks, NEGATIVE_TARGET);
            if (!server) rejectAlteredClass(plugin, mixinPackage, hooks, "appeng.client.gui.AEBaseScreen");
            System.out.printf("%s %s applied %d hooks, retained %d point-release tails, rejected altered classes%n",
                    jar.getName(), args[1], hooks.size(), tails.size());
        }
    }
}
