package probe;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.salts_inventory_update.compat.ae2.menu.AdvancedAeProtocol;
import com.salts_inventory_update.compat.ae2.mixin.NativeClassPatch;
import com.salts_inventory_update.compat.ae2.mixin.AE2MixinPlugin;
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
import java.util.Set;
import java.util.zip.ZipFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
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
    private static ZipFile extended;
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
        var node = readClass(name.startsWith("com.glodblock.github.extendedae.") ? extended : upstream, name, 0);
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

    private static final String CPU_MENU = "appeng.menu.me.crafting.CraftingCPUMenu";

    /** Like Mixin Target, retain the original list while the SIU plugin applies its edits. */
    private record InjectionTarget(MethodNode method, InsnList captured, String at) {
        void verify(String callback) {
            // In the reported failure Target.indexOf called toArray on a list with stale links.
            var nodes = captured.toArray();
            if (method.instructions != captured || nodes.length == 0)
                throw new AssertionError("Stale Advanced AE target " + callback);
            for (int i = 0; i < nodes.length; i++) {
                var node = nodes[i];
                if (node == null || captured.indexOf(node) != i
                        || node.getPrevious() != (i == 0 ? null : nodes[i - 1])
                        || node.getNext() != (i + 1 == nodes.length ? null : nodes[i + 1]))
                    throw new AssertionError("Corrupt Advanced AE target " + callback + " at " + i);
            }
            if (at.equals("TAIL") && Arrays.stream(nodes).noneMatch(n -> n.getOpcode() == Opcodes.RETURN))
                throw new AssertionError("Missing Advanced AE TAIL in " + callback);
        }
    }

    private static Map<String, InjectionTarget> advancedTargets(ClassNode menu, ClassNode addon) {
        var targets = new HashMap<String, InjectionTarget>();
        for (var method : addon.methods) {
            if (method.visibleAnnotations == null) continue;
            for (var annotation : method.visibleAnnotations) {
                if (!annotation.desc.equals("Lorg/spongepowered/asm/mixin/injection/Inject;")) continue;
                var values = annotation.values;
                var selector = (String) ((List<?>) values.get(values.indexOf("method") + 1)).getFirst();
                var at = (AnnotationNode) ((List<?>) values.get(values.indexOf("at") + 1)).getFirst();
                var point = (String) at.values.get(at.values.indexOf("value") + 1);
                var matches = menu.methods.stream().filter(m -> selector.equals(m.name)
                        || selector.equals(m.name + m.desc)).toList();
                if (matches.size() != 1 || !Set.of("HEAD", "TAIL").contains(point))
                    throw new AssertionError("Unexpected Advanced AE injector " + selector + " at " + point);
                var target = matches.getFirst();
                targets.put(method.name, new InjectionTarget(target, target.instructions, point));
            }
        }
        if (!targets.keySet().equals(Set.of("onInit", "onSetCPU", "onBroadcastChanges",
                "onCancelCrafting", "onToggleScheduling", "onRemoved"))
                || !targets.get("onInit").at.equals("TAIL"))
            throw new AssertionError("Advanced AE injector drift " + targets.keySet());
        return targets;
    }

    private static void apply(NativeDesktopPatchPlugin plugin, String name, String mixin,
                              Map<String, Integer> tails, ClassNode addon) throws Exception {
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
        var targets = name.equals(CPU_MENU) && addon != null
                ? advancedTargets(node, addon) : Map.<String, InjectionTarget>of();
        plugin.preApply(name, node, mixin, null);
        targets.forEach((callback, target) -> target.verify(callback));
        if (name.equals("appeng.client.gui.AEBaseScreen")) {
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
                        || call.name.equals("blitSprite") || call.name.equals("renderSlotHighlight")
                        || call.name.equals("extractSlot")).toList();
        if (upstream.getName().contains("-19.")) {
            if (!calls.stream().map(call -> call.name).toList().equals(List.of("extractSlot", "renderSlotHighlight")))
                throw new AssertionError("AE2 19 must paint a single native overlay after slot contents");
            var call = calls.getLast();
            if (!call.owner.equals(screen.name) || call.getOpcode() != Opcodes.INVOKEVIRTUAL
                    || !call.desc.equals("(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;IIF)V")
                    || screen.methods.stream().noneMatch(m -> m.name.equals(call.name) && m.desc.equals(call.desc)))
                throw new AssertionError("Missing AE2 19 native highlight " + call.name + call.desc);
            return;
        }
        if (!nativeOverrides) {
            // 26.1.13-beta, 26.2 and 26.3 leave vanilla's two highlight
            // methods private. Calling either directly would fail at first hover.
            if (screen.methods.stream().anyMatch(method -> method.name.startsWith("extractSlotHighlight"))
                    || !calls.stream().map(call -> call.name).toList()
                    .equals(List.of("blitSprite", "extractSlot", "blitSprite")))
                throw new AssertionError("Expected the vanilla slot highlight pair around the item");
            checkStockSprite(renderer, calls.getFirst(), "back");
            checkStockSprite(renderer, calls.getLast(), "front");
            return;
        }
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

    private static void checkStockSprite(MethodNode renderer, MethodInsnNode sprite, String layer) {
        var ops = Arrays.stream(renderer.instructions.toArray()).filter(op -> op.getOpcode() >= 0).toList();
        int end = ops.indexOf(sprite);
        var body = ops.subList(end - 21, end + 1);
        if (!body.stream().map(AbstractInsnNode::getOpcode).toList().equals(List.of(
                25, 25, 180, 166, 25, 182, 153, 25, 178, 18, 184, 25, 180, 7, 100, 25, 180, 7, 100, 16, 16, 182))
                || !((FieldInsnNode) body.get(2)).name.equals("hoveredSlot")
                || !((MethodInsnNode) body.get(5)).name.equals("isHighlightable")
                || !((FieldInsnNode) body.get(8)).name.equals("GUI_TEXTURED")
                || !((LdcInsnNode) body.get(9)).cst.equals("container/slot_highlight_" + layer)
                || !((FieldInsnNode) body.get(12)).name.equals("x")
                || !((FieldInsnNode) body.get(16)).name.equals("y")
                || ((IntInsnNode) body.get(19)).operand != 24 || ((IntInsnNode) body.get(20)).operand != 24
                || !sprite.owner.equals("net/minecraft/client/gui/GuiGraphicsExtractor"))
            throw new AssertionError("Incorrect vanilla " + layer + " highlight or hover bounds");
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

    private static void verifyBroadcastOwners(List<String> owners) throws Exception {
        var plugin = new AE2MixinPlugin();
        String name = "com.salts_inventory_update.compat.ae2.extended.mixin";
        plugin.onLoad(name);
        for (String owner : owners) {
            var node = fetch(owner);
            boolean declared = node.methods.stream().anyMatch(m -> m.name.equals("broadcastChanges") && m.desc.equals("()V"));
            if (declared != plugin.shouldApplyMixin(owner, name + ".ContainerUpdatesMixin"))
                throw new AssertionError("Wrong broadcastChanges target " + owner);
            if (!declared) {
                if (!owner.endsWith(".ContainerModExportBus") || !node.superName.equals("appeng/menu/implementations/UpgradeableMenu")
                        || fetch(node.superName.replace('/', '.')).methods.stream()
                                .noneMatch(m -> m.name.equals("broadcastChanges") && m.desc.equals("()V")))
                    throw new AssertionError("Unverified inherited update for " + owner);
                System.out.println(owner + " inherits AE2 synchronization from " + node.superName);
            }
        }
        System.out.printf("%s checked %d update owners%n", extended.getName(), owners.size());
    }

    private static ClassNode codec(ZipFile addon, ZipFile lib, String name, String role) throws Exception {
        var node = readClass(name.startsWith(AdvancedAeProtocol.LIB) ? lib : addon, name, ClassReader.SKIP_CODE);
        if (!node.interfaces.contains("appeng/core/network/" + role + "Packet"))
            throw new AssertionError("Wrong packet direction " + name);
        for (String field : List.of("TYPE", "STREAM_CODEC")) {
            int access = Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC;
            if (node.fields.stream().noneMatch(f -> f.name.equals(field) && (f.access & access) == access))
                throw new AssertionError("Missing " + name + "." + field);
        }
        return node;
    }

    private static void verifyPacketContracts(ZipFile addon, ZipFile lib, boolean modern) throws Exception {
        var actions = AdvancedAeProtocol.actions(modern);
        var config = codec(addon, lib, AdvancedAeProtocol.configAction(modern), "Serverbound");
        if (config.methods.stream().noneMatch(m -> m.name.equals("modId") && m.desc.equals("()Ljava/lang/String;"))
                || config.methods.stream().noneMatch(m -> m.name.equals("option") && m.desc.equals("()Lappeng/api/config/Setting;")))
            throw new AssertionError("Cannot validate Advanced AE setting ownership");
        for (var action : actions.entrySet()) {
            var node = codec(addon, lib, action.getKey(), "Serverbound");
            if (action.getKey().equals(AdvancedAeProtocol.ARMOR_STYLE)
                    && node.methods.stream().noneMatch(m -> m.name.equals("slots") && m.desc.equals("()Ljava/util/List;")))
                throw new AssertionError("Missing armor selectors on " + node.name);
            readClass(addon, AdvancedAeProtocol.ADDON + "gui." + action.getValue(), ClassReader.SKIP_CODE);
            if (node.methods.stream().noneMatch(m -> m.name.equals("handleOnServer")
                    && m.desc.equals("(Lnet/minecraft/server/level/ServerPlayer;)V")))
                throw new AssertionError("Wrong server handler " + node.name);
            if (action.getKey().equals(AdvancedAeProtocol.QUICK_MOVE)
                    && node.methods.stream().noneMatch(m -> m.name.equals("<init>") && m.desc.equals("(IILjava/util/List;)V")))
                throw new AssertionError("Cannot scope " + node.name + " to a menu");
        }
        verifyCallbacks(addon, lib, actions.size() + 1, modern, false);
    }

    private static ClassNode forgeCodec(ZipFile addon, ZipFile lib, String name, boolean action) throws Exception {
        var node = readClass(name.startsWith(AdvancedAeProtocol.LIB) ? lib : addon, name, ClassReader.SKIP_CODE);
        String buffer = "(Lnet/minecraft/network/FriendlyByteBuf;)V";
        String handler = action ? "serverPacketData" : "clientPacketData";
        String descriptor = action ? "(Lnet/minecraft/server/level/ServerPlayer;)V"
                                   : "(Lnet/minecraft/world/entity/player/Player;)V";
        if (!node.superName.equals("net/pedroksl/ae2addonlib/network/AddonPacket")
                || node.methods.stream().noneMatch(m -> m.name.equals("<init>") && m.desc.equals(buffer)
                        && (m.access & Opcodes.ACC_PUBLIC) != 0)
                || node.methods.stream().noneMatch(m -> m.name.equals("write") && m.desc.equals(buffer))
                || node.methods.stream().noneMatch(m -> m.name.equals(handler) && m.desc.equals(descriptor)
                        && (m.access & Opcodes.ACC_PUBLIC) != 0))
            throw new AssertionError("Wrong Forge packet contract for " + name);
        return node;
    }

    private static void verifyForgePackets(ZipFile addon, ZipFile lib) throws Exception {
        var handler = readClass(lib, AdvancedAeProtocol.library(false) + "NetworkHandler", ClassReader.SKIP_CODE);
        String packet = "(Lnet/pedroksl/ae2addonlib/network/AddonPacket;";
        if (handler.methods.stream().noneMatch(m -> m.name.equals("sendToServer") && m.desc.equals(packet + ")V"))
                || handler.methods.stream().noneMatch(m -> m.name.equals("sendTo")
                        && m.desc.equals(packet + "Lnet/minecraft/server/level/ServerPlayer;)V")))
            throw new AssertionError("Wrong Forge addon handler");
        var actions = AdvancedAeProtocol.forgeActions();
        for (var action : actions.entrySet()) {
            readClass(addon, AdvancedAeProtocol.ADDON + "gui." + action.getValue(), ClassReader.SKIP_CODE);
            var node = forgeCodec(addon, lib, action.getKey(), true);
            if (action.getKey().equals(AdvancedAeProtocol.ARMOR_STYLE)
                    && node.fields.stream().noneMatch(f -> f.name.equals("slots") && f.desc.equals("Ljava/util/List;")))
                throw new AssertionError("Missing Forge armor selectors on " + node.name);
            if (action.getKey().endsWith(".FluidTankItemUsePacket")
                    && node.fields.stream().filter(f -> (f.name.equals("index") || f.name.equals("button"))
                            && f.desc.equals("I")).count() != 2)
                throw new AssertionError("Missing Forge tank action coordinates");
        }
        var config = forgeCodec(addon, lib, AdvancedAeProtocol.configAction(false), true);
        if (config.fields.stream().noneMatch(f -> f.name.equals("modId") && f.desc.equals("Ljava/lang/String;"))
                || config.fields.stream().noneMatch(f -> f.name.equals("option") && f.desc.equals("Lappeng/api/config/Setting;")))
            throw new AssertionError("Cannot validate Forge setting ownership");
        verifyCallbacks(addon, lib, actions.size() + 1, false, true);
    }

    private static void verifyCallbacks(ZipFile addon, ZipFile lib, int actions, boolean modern, boolean forge)
            throws Exception {
        int deliveries = 0;
        var updates = forge ? AdvancedAeProtocol.forgeUpdates() : AdvancedAeProtocol.updates(modern);
        for (var update : updates.entrySet()) {
            var node = forge ? forgeCodec(addon, lib, update.getKey(), false)
                    : codec(addon, lib, update.getKey(), "Clientbound");
            for (var callback : update.getValue()) {
                var screen = readClass(addon, AdvancedAeProtocol.ADDON + "client.gui." + callback.screen(),
                        ClassReader.SKIP_CODE);
                boolean audio = callback.method().equals("playDownSound");
                var receiver = audio ? readClass(lib, AdvancedAeProtocol.soundOwner(modern), ClassReader.SKIP_CODE) : screen;
                var arguments = new StringBuilder("(");
                for (String field : callback.fields()) {
                    if (forge) {
                        var member = node.fields.stream().filter(f -> f.name.equals(field)).findFirst().orElseThrow();
                        if (field.equals("dirMap") && !member.desc.equals("Ljava/util/LinkedHashMap;"))
                            throw new AssertionError("Unexpected encoder direction map");
                        arguments.append(field.equals("dirMap") ? "Ljava/util/HashMap;" : member.desc);
                        continue;
                    }
                    var getter = node.methods.stream().filter(m -> m.name.equals(field) && m.desc.startsWith("()")
                            && (m.access & Opcodes.ACC_PUBLIC) != 0).findFirst().orElseThrow(
                                    () -> new AssertionError("Missing accessor " + node.name + "." + field));
                    arguments.append(getter.desc.substring(2));
                }
                String descriptor = arguments.append(")V").toString();
                if (receiver.methods.stream().noneMatch(m -> m.name.equals(callback.method()) && m.desc.equals(descriptor)
                        && (m.access & Opcodes.ACC_PUBLIC) != 0 && ((m.access & Opcodes.ACC_STATIC) != 0) == audio))
                    throw new AssertionError("Missing native callback " + receiver.name + "." + callback.method() + descriptor);
                deliveries++;
            }
        }
        if (actions != (modern ? 11 : 10) || deliveries != 10)
            throw new AssertionError("Incomplete Advanced AE menu contract");
        System.out.printf("%s and %s checked %d menu actions and %d native callbacks%n",
                addon.getName(), lib.getName(), actions, deliveries);
    }

    private static void verifyActivation(String[] args, Map<String, String> hooks, String mixinPackage, ClassNode addon)
            throws Exception {
        if (!hooks.containsKey(CPU_MENU)) throw new AssertionError("Missing SIU crafting CPU hook");
        var tails = args[0].equals(args[2]) ? Map.<String, Integer>of() : reviewVariant(hooks, args[2], args[3]);
        var plugin = new NativeDesktopPatchPlugin();
        plugin.onLoad(mixinPackage);
        if (!NativeDesktopPatchPlugin.active()) {
            throw new AssertionError("Activation failed " + ProbeProvider.EVENTS);
        }
        for (var hook : hooks.entrySet()) apply(plugin, hook.getKey(), hook.getValue(), tails, addon);
        rejectAlteredClass(plugin, mixinPackage, hooks, NEGATIVE_TARGET);
        if (!server) rejectAlteredClass(plugin, mixinPackage, hooks, "appeng.client.gui.AEBaseScreen");
        System.out.printf("%s %s applied %d hooks, retained %d point-release tails, rejected altered classes%n",
                upstream.getName(), args[1], hooks.size(), tails.size());
    }

    public static void main(String[] args) throws Exception {
        if (args[0].equals("forge-packets")) {
            try (var addon = new ZipFile(args[1]); var lib = new ZipFile(args[2])) {
                verifyForgePackets(addon, lib);
            }
            return;
        }
        server = args[1].equals("server");
        var config = json("salts_inventory_compat.ae2-native.mixins.json");
        if (!config.get("plugin").getAsString().equals(NativeDesktopPatchPlugin.class.getName()))
            throw new AssertionError("Wrong activation plugin");
        var hooks = hooks(config);
        String mixinPackage = config.get("package").getAsString();
        if (args.length == 5 && args[4].equals("portable")) {
            if (!args[3].startsWith("26.2.") && !args[3].startsWith("26.3."))
                throw new AssertionError("Expected a portable-only AE2 release");
            try (var jar = new ZipFile(args[0])) {
                upstream = jar;
                verifyActivation(args, hooks, mixinPackage, null);
            }
            return;
        }
        try (var jar = new ZipFile(args[0]); var advanced = new ZipFile(args[4]); var addonJar = new ZipFile(args[6])) {
            upstream = jar;
            extended = addonJar;
            verifyBroadcastOwners(Arrays.asList(args).subList(8, args.length));
            if (!server) {
                try (var lib = new ZipFile(args[7])) {
                    verifyPacketContracts(advanced, lib, args[3].startsWith("26."));
                }
            }
            var addon = readClass(advanced, args[5], ClassReader.SKIP_CODE);
            verifyActivation(args, hooks, mixinPackage, addon);
            System.out.printf("%s retained all six Advanced AE CPU injection targets%n", advanced.getName());
        }
    }
}
