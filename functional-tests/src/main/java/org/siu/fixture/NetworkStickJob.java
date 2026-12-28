package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Three possible supports and three network blocks. Left/Right must exclude the upper neighbor. */
public record NetworkStickJob(StickFixture network) {

    private static BlockPos support(BlockPos origin) {
        return origin.north().above();
    }

    public void prepare(ServerPlayer player, ServerLevel level, BlockPos origin, Function<String, Block> blocks) {
        if (network == StickFixture.REFINED)
            RefinedFixture.place(player, level, origin.south().west(), blocks.apply("refinedstorage:grid"));
        placeSupports(level, origin);
    }

    private static void placeSupports(ServerLevel level, BlockPos origin) {
        var support = support(origin);
        for (var pos : List.of(support, support.north(), support.above()))
            level.setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 3);
    }

    /** Exercise the publisher's inventory-backed route without either network provider. */
    public static void standalone(HostedSteps steps, String version, Supplier<BlockPos> origin,
                                  Supplier<?> screen, net.minecraft.world.item.Item stick,
                                  Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                                  Consumer<String> options, Consumer<String> world) {
        Minecraft mc = Minecraft.getInstance();
        var shortcut = new StickFixture.Shortcut(version);
        steps.add("construction-stock", () -> server.accept(player -> {
            placeSupports((ServerLevel) player.level(), origin.get());
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(stick));
            player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 2));
            player.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(stick)
                && mc.player.getInventory().countItem(Items.COBBLESTONE) == 2, () -> {}, 12);
        steps.add("construction-open", shortcut::open, () -> shortcut.ready(screen.get())
                && !StickFixture.horizontal(mc.player.getMainHandItem()), () -> options.accept("construction-open"), 7);
        steps.add("construction-horizontal", () -> StickFixture.change(screen.get(), (x, y) ->
                        HostedInput.click((net.minecraft.client.gui.screens.Screen) screen.get(), version, x, y)),
                () -> StickFixture.horizontal(mc.player.getMainHandItem()), () -> options.accept("construction-horizontal"), 7);
        steps.add("construction-close", () -> ((net.minecraft.client.gui.screens.Screen) screen.get()).onClose(),
                () -> screen.get() == null, () -> {}, 6);
        steps.add("construction-setting-server", () -> server.accept(player -> {
            if (!StickFixture.horizontal(player.getMainHandItem())) throw new IllegalStateException("Setting was lost");
        }), done, () -> {}, 5);
        steps.add("construction-reopen", shortcut::open, () -> shortcut.ready(screen.get())
                && StickFixture.horizontal(mc.player.getMainHandItem()), () -> options.accept("construction-reopen"), 7);
        steps.add("construction-return", () -> ((net.minecraft.client.gui.screens.Screen) screen.get()).onClose(),
                () -> screen.get() == null && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 6);
        steps.add("construction-preview", () -> aim(mc, origin.get()), () -> placementPreview(origin.get(), version),
                () -> world.accept("construction-preview"), 9);
        for (boolean undo : List.of(false, true)) {
            String label = undo ? "construction-undo" : "construction-place";
            scheduleUse(steps, label, origin, undo, world);
            steps.add(label + "-server", () -> server.accept(player -> {
                Level level = player.level();
                BlockPos base = support(origin.get());
                if (player.isCreative() || !changed(player, level, origin.get(), undo)
                        || !player.getMainHandItem().is(stick) || !StickFixture.horizontal(player.getMainHandItem())
                        || !player.inventoryMenu.getCarried().isEmpty() || !level.getBlockState(base).is(Blocks.COBBLESTONE)
                        || !level.getBlockState(base.north()).is(Blocks.COBBLESTONE)
                        || !level.getBlockState(base.above()).is(Blocks.COBBLESTONE))
                    throw new IllegalStateException("Unexpected stick balance at " + label);
            }), done, () -> {}, 5);
        }
    }

    private static boolean placementPreview(BlockPos origin, String version) {
        var target = support(origin).west();
        var expected = Set.of(target, target.north());
        try {
            String client = "mrbysco.constructionstick.client.";
            var renderer = Class.forName(client + "RenderBlockPreview");
            if (version.startsWith("26.")) return expected.equals(renderer.getField("previewBlocks").get(null));
            var field = renderer.getDeclaredField("stickJob");
            field.setAccessible(true);
            var instance = version.equals("1.20.1") ? Class.forName(client + "ClientHandler")
                    .getField("renderBlockPreview").get(null) : null;
            var job = field.get(instance);
            return job != null && expected.equals(job.getClass().getMethod("getBlockPositions").invoke(job));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the active stick outline", failure);
        }
    }

    private static void transfer(ServerLevel level, BlockPos origin, boolean supply) {
        try {
            var drive = level.getBlockEntity(origin.south());
            var node = drive.getClass().getMethod("getMainNode").invoke(drive);
            var grid = Class.forName("appeng.api.networking.IManagedGridNode").getMethod("getGrid").invoke(node);
            AePartFixture.transfer(grid, Items.COBBLESTONE, supply ? 3 : 1, supply);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot access the stick's ME network", failure);
        }
    }

    public void stock(ServerPlayer player, ServerLevel level, BlockPos origin) {
        if (player.isCreative() || player.getInventory().countItem(Items.COBBLESTONE) != 0)
            throw new IllegalStateException("Expected survival mode without loose cobblestone");
        if (network == StickFixture.APPLIED) {
            transfer(level, origin, true);
            if (!WirelessTerminalFixture.serverStock(level.getServer(), origin, Items.COBBLESTONE, 3))
                throw new IllegalStateException("Missing cobblestone in the ME drive");
            return;
        }
        var grid = origin.south().west();
        if (!RefinedFixture.stored(level, grid, 0))
            throw new IllegalStateException("Expected an empty Refined Storage network");
        RefinedBurst.transfer(player, level, grid, List.of(Items.COBBLESTONE), 3, true);
        if (!RefinedFixture.stored(level, grid, Items.COBBLESTONE, 3))
            throw new IllegalStateException("Could not stock the linked network");
    }

    public static void aim(Minecraft mc, BlockPos origin) {
        HostedInput.aim(mc, Vec3.atCenterOf(support(origin)).add(-0.5, 0, 0));
    }

    public boolean preview(BlockPos origin) {
        var target = support(origin).west();
        try {
            var jobs = Class.forName("com.benbenlaw." + network.mod + ".client.ClientStickJobHandler");
            return Set.of(target, target.north()).equals(jobs.getMethod("getPositions").invoke(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the linked stick preview", failure);
        }
    }

    public static void place(Minecraft mc, BlockPos origin) {
        useBlock(mc, support(origin));
    }

    private static void useBlock(Minecraft mc, BlockPos pos) {
        var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(-0.5, 0, 0), Direction.WEST, pos, false);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }

    public static void scheduleUse(HostedSteps steps, String label, Supplier<BlockPos> origin, boolean undo,
                                   Consumer<String> capture) {
        Minecraft mc = Minecraft.getInstance();
        var key = undo ? new UndoKey() : null;
        // SDL delivers the key change on a later event loop turn. Let the mod's real
        // input listener tell the server before the use packet, then wait for release.
        if (undo) steps.add(label + "-press", key::press, key::down, () -> {}, 3);
        steps.add(label, () -> {
            if (!undo) {
                place(mc, origin.get());
                return;
            }
            try {
                if (!key.down()) throw new IllegalStateException("Stick Undo key not held");
                useBlock(mc, support(origin.get()).west());
            } finally {
                KeyBindings.hold(key.binding, false);
            }
        }, () -> (!undo || !key.down()) && changed(mc.player, mc.level, origin.get(), undo), () -> {
            if (undo) key.restore();
            capture.accept(label);
        }, 8);
    }

    private static final class UndoKey {
        private KeyMapping binding;
        private InputConstants.Key previous;

        void press() {
            try {
                var handler = Class.forName("mrbysco.constructionstick.client.KeybindHandler");
                binding = (KeyMapping) handler.getField("KEY_UNDO").get(null);
                previous = HostedInput.key(binding);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read Undo binding", failure);
            }
            binding.setKey(InputConstants.getKey("key.keyboard.f7"));
            KeyMapping.resetMapping();
            KeyBindings.hold(binding, true);
        }

        boolean down() { return binding.isDown(); }

        void restore() {
            binding.setKey(previous);
            KeyMapping.resetMapping();
        }
    }

    private static boolean changed(Player player, Level level, BlockPos origin, boolean undo) {
        var target = support(origin).west();
        var state = undo ? Blocks.AIR : Blocks.COBBLESTONE;
        return level.getBlockState(target).is(state) && level.getBlockState(target.north()).is(state)
                && level.getBlockState(target.above()).isAir()
                && player.getInventory().countItem(Items.COBBLESTONE) == (undo ? 2 : 0);
    }

    public boolean balanced(ServerPlayer player, ServerLevel level, BlockPos origin, boolean undo) {
        var stick = player.getMainHandItem();
        var support = support(origin);
        return changed(player, level, origin, undo) && network.linked(stick, origin)
                && StickFixture.horizontal(stick) && player.inventoryMenu.getCarried().isEmpty()
                && level.getBlockState(support).is(Blocks.COBBLESTONE)
                && level.getBlockState(support.north()).is(Blocks.COBBLESTONE)
                && level.getBlockState(support.above()).is(Blocks.COBBLESTONE)
                && (network == StickFixture.REFINED
                    ? RefinedFixture.stored(level, origin.south().west(), Items.COBBLESTONE, 1)
                    : WirelessTerminalFixture.serverStock(level.getServer(), origin, Items.COBBLESTONE, 1)
                        && WirelessTerminalFixture.serverStock(level.getServer(), origin, WirelessTerminalFixture.STOCK));
    }

    // After Undo the two recovered blocks are in the player's inventory. Use a
    // fresh, unlinked smithing result so the offhand alone supplies replacements.
    public static void replacement(ServerPlayer player, ServerLevel level) {
        if (!player.getOffhandItem().isEmpty() || player.getInventory().countItem(Items.COBBLESTONE) != 2)
            throw new IllegalStateException("Unbalanced inventory before replacement");
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(level).withEntity(player)
                .withSuppressedOutput(), "item replace entity @s weapon.mainhand with " + StickFixture.ITEM
                        + "[constructionstick:replacement=true]");
        if (StickFixture.horizontal(player.getMainHandItem()))
            throw new IllegalStateException("Expected a new stick");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SPRUCE_PLANKS, 3));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean targets(BlockPos origin, String version) {
        try {
            var support = support(origin);
            var expected = Set.of(support, support.north());
            if (version.equals("1.21.1")) {
                // Applied Sticks 1.2.1 also renders unlinked sticks, cancelling the base highlight.
                var field = Class.forName("com.benbenlaw.appliedsticks.event.ClientEvents").getDeclaredField("stickJob");
                field.setAccessible(true);
                var job = field.get(null);
                return job != null && expected.equals(job.getClass().getMethod("getBlockPositions").invoke(job));
            }
            var renderer = Class.forName("mrbysco.constructionstick.client.RenderBlockPreview");
            return expected.equals(renderer.getField("previewBlocks").get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the replacement preview", failure);
        }
    }

    public static boolean replaced(Player player, Level level, BlockPos origin) {
        var pos = support(origin);
        return player.getOffhandItem().is(Items.SPRUCE_PLANKS) && player.getOffhandItem().getCount() == 1
                && level.getBlockState(pos).is(Blocks.SPRUCE_PLANKS)
                && level.getBlockState(pos.north()).is(Blocks.SPRUCE_PLANKS)
                && level.getBlockState(pos.above()).is(Blocks.COBBLESTONE)
                && level.getBlockState(pos.west()).isAir() && level.getBlockState(pos.west().north()).isAir();
    }

    public static boolean replacementsBalanced(ServerPlayer player, ServerLevel level, BlockPos origin) {
        int loose = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(12)).stream()
                .map(ItemEntity::getItem).filter(item -> item.is(Items.COBBLESTONE)).mapToInt(ItemStack::getCount).sum();
        var stick = player.getMainHandItem();
        return replaced(player, level, origin) && StickFixture.replacement(stick) && StickFixture.horizontal(stick)
                && !StickFixture.APPLIED.linked(stick, origin) && player.inventoryMenu.getCarried().isEmpty()
                && loose + player.getInventory().countItem(Items.COBBLESTONE) == 4
                && WirelessTerminalFixture.serverStock(level.getServer(), origin, Items.COBBLESTONE, 1);
    }

    // The same radio is subsequently used for diagnostics and a single-key wireless withdrawal.
    public static void restoreRadio(ServerLevel level, BlockPos origin) {
        transfer(level, origin, false);
        var support = support(origin);
        for (var pos : List.of(support, support.north(), support.above())) level.destroyBlock(pos, false);
        if (!WirelessTerminalFixture.serverStock(level.getServer(), origin, Items.COBBLESTONE, 0))
            throw new IllegalStateException("Unexpected remaining cobblestone");
    }
}
