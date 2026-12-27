package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Exercise each publisher's own client UI and confirm the resulting placement on the server. */
public final class BuildingTools {
    private static final String BRIDGE = "me.cg360.mod.bridging.";
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final boolean fabric;
    private final boolean desktop;
    private final Supplier<?> active;
    private final Consumer<Screen> show;
    private BlockPos start;
    private BlockPos end;
    private BlockPos gap;
    private Vec3 origin;

    public BuildingTools(String version, boolean fabric, boolean desktop, Supplier<?> active, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.desktop = desktop;
        this.active = active;
        this.show = show;
    }

    public static void wand(KeyBindings.Steps steps, Supplier<ItemStack> hovered, Consumer<String> capture) {
        steps.add("wand-help", () -> HostedInput.shift(true), () -> help(hovered.get(), true),
                () -> capture.accept("wand-help"), 8);
        steps.add("wand-release", () -> HostedInput.shift(false), () -> help(hovered.get(), false), () -> {}, 5);
    }

    private static boolean help(ItemStack wand, boolean expanded) {
        String prefix = "additional_lights.txt.";
        String action = Component.translatable(prefix + "item.soul_wand.rightclick").getString();
        String hint = Component.translatable(prefix + "shift").getString();
        var lines = Screen.getTooltipFromItem(Minecraft.getInstance(), wand).stream().map(Component::getString).toList();
        return lines.contains(action) == expanded && lines.contains(hint) != expanded;
    }

    public void schedule(KeyBindings.Steps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Consumer<String> capture, Consumer<String> world, Runnable open, BooleanSupplier inventory,
                         Runnable close) {
        // An upstream render failure in the 26.3 Fabric original stops the client at the first preview.
        // Exercise its independent settings before starting the tape, on both sides of every comparison.
        new BuildingSettings(version, fabric, desktop, active, show).schedule(steps, capture, BuildingTools::enabled);
        steps.add("measure-ready", () -> {
            // Two reference points beside the edge of a real gap. The eye ray must miss
            // every block before Bridging Mod can offer a horizontal placement.
            start = mc.player.blockPosition().below().east();
            end = start.south(2);
            gap = start.east();
            server.accept(player -> {
                var level = player.level();
                level.setBlockAndUpdate(start, Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(end, Blocks.STONE.defaultBlockState());
                for (int x = 0; x < 5; x++)
                    for (int y = 0; y < 5; y++)
                        level.setBlockAndUpdate(gap.east(x).below(y), Blocks.AIR.defaultBlockState());
                player.getInventory().setItem(2, new ItemStack(Blocks.COBBLESTONE));
            });
            KeyBindings.press(mc.options.keyHotbarSlots[0]);
            aim(start);
        }, () -> done.getAsBoolean() && lookingAt(start) && boxes().isEmpty() && mc.level.isEmptyBlock(gap)
                && mc.level.getBlockState(end).is(Blocks.STONE)
                && BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString()
                        .equals("measurements:tape_measure"), () -> {}, 8);
        steps.add("measure-start", this::useTape, () -> measured(start, false), () -> world.accept("measure-start"), 7);
        steps.add("measure-preview", () -> aim(end), () -> lookingAt(end) && measured(end, false),
                () -> world.accept("measure-preview"), 8);
        steps.add("measure-done", this::useTape, () -> measured(end, true), () -> world.accept("measure-done"), 7);
        // The closest annotation sits behind the hotbar when measuring at the player's feet.
        steps.add("measure-retreat", () -> {
            origin = mc.player.position();
            server.accept(player -> player.teleportTo(origin.x - 2, origin.y, origin.z + 1));
        }, () -> done.getAsBoolean() && mc.player.position().distanceToSqr(origin.add(-2, 0, 1)) < 0.01
                && measured(end, true), () -> {}, 6);
        steps.add("measure-read", () -> HostedInput.aim(mc, Vec3.atCenterOf(start.south()).add(0, 0.6, 0)),
                () -> measured(end, true), () -> world.accept("measure-read"), 8);
        steps.add("measure-inventory", open, () -> inventory.getAsBoolean() && measured(end, true),
                () -> capture.accept("measure-inventory"), 8);
        steps.add("measure-resume", close, () -> active.get() == null && measured(end, true),
                () -> world.accept("measure-resume"), 8);
        steps.add("measure-clear", () -> KeyBindings.press(mc.options.keyHotbarSlots[2]),
                () -> boxes().isEmpty() && mc.player.getMainHandItem().is(Blocks.COBBLESTONE.asItem()), () -> {}, 6);
        steps.add("measure-return", () -> server.accept(player -> player.teleportTo(origin.x, origin.y, origin.z)),
                () -> done.getAsBoolean() && mc.player.position().distanceToSqr(origin) < 0.01, () -> {}, 6);
        steps.add("bridge-ready", () -> aim(gap), () -> missed() && enabled(), () -> {}, 5);
        steps.add("bridge-crosshair", () -> {}, () -> missed() && target(), () -> world.accept("bridge-crosshair"), 8);
        steps.add("bridge-off", this::toggle, () -> !enabled() && !target() && missed() && mc.level.isEmptyBlock(gap),
                () -> world.accept("bridge-off"), 8);
        steps.add("bridge-on", this::toggle, () -> enabled() && target() && missed(), () -> {}, 8);
        steps.add("bridge-placed", () -> mc.options.keyUse.setDown(true), () -> {
            boolean placed = mc.level.getBlockState(gap).is(Blocks.COBBLESTONE);
            if (placed) mc.options.keyUse.setDown(false);
            return placed && mc.player.getMainHandItem().isEmpty();
        }, () -> world.accept("bridge-placed"), 8);
        steps.add("bridge-authority", () -> server.accept(player -> {
            if (!player.level().getBlockState(gap).is(Blocks.COBBLESTONE)
                    || !player.getInventory().getItem(2).isEmpty() || !player.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("Server did not confirm single-block bridge");
        }), done, () -> {}, 5);
    }

    private void aim(BlockPos pos) { HostedInput.aim(mc, Vec3.atBottomCenterOf(pos.above())); }

    private boolean missed() { return mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.MISS; }

    private boolean lookingAt(BlockPos pos) {
        return mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && hit.getBlockPos().equals(pos);
    }

    private void useTape() {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, (BlockHitResult) mc.hitResult);
    }

    private static List<?> boxes() {
        return (List<?>) call("com.mrbysco.measurements.client.BoxHandler", "getBoxList");
    }

    private boolean measured(BlockPos last, boolean finished) {
        var boxes = boxes();
        if (boxes.size() != 1) return false;
        Object box = boxes.get(0);
        try {
            AABB bounds = (AABB) box.getClass().getField("box").get(box);
            return (boolean) box.getClass().getMethod("isFinished").invoke(box) == finished
                    && bounds != null && bounds.minX == start.getX() && bounds.minY == start.getY()
                    && bounds.minZ == start.getZ() && bounds.maxX == last.getX() + 1
                    && bounds.maxY == last.getY() + 1 && bounds.maxZ == last.getZ() + 1;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read measurement", e); }
    }

    private static boolean target() { return call(BRIDGE + "raytrace.BridgingStateTracker", "getLastTickTarget") != null; }

    private static boolean enabled() {
        Object config = call(BRIDGE + "BridgingMod", "getConfig");
        try { return (boolean) config.getClass().getMethod("isBridgingEnabled").invoke(config); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Bridging Mod settings", e); }
    }

    private void toggle() {
        try {
            KeyBindings.press((KeyMapping) Class.forName(BRIDGE + "BridgingKeyMappings").getField("TOGGLE_BRIDGING").get(null));
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing bridge switch", e); }
    }

    private static Object call(String owner, String method) {
        try { return Class.forName(owner).getMethod(method).invoke(null); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(owner + "." + method, e); }
    }
}
