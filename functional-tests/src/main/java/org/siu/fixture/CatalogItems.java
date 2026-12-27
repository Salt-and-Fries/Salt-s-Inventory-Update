package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Check real catalog entries and transfer one exact variant to a free hotbar slot. */
public final class CatalogItems {
    private CatalogItems() {}

    /** Check vanilla's gated items separately from third-party additions to the same tab. */
    public static final class OperatorOption {
        private final Minecraft mc = Minecraft.getInstance();
        private boolean previous;

        public void set(boolean enabled) {
            previous = mc.options.operatorItemsTab().get();
            mc.options.operatorItemsTab().set(enabled);
        }

        public void enable() { mc.options.operatorItemsTab().set(true); }
        public void restore() { mc.options.operatorItemsTab().set(previous); }
        public boolean restored() { return mc.options.operatorItemsTab().get() == previous; }

        public boolean matches(boolean enabled) {
            var tab = CreativeCategoriesFixture.tab("minecraft:op_blocks");
            boolean visible = tab.getDisplayItems().stream().anyMatch(stack ->
                    BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("minecraft:command_block"));
            return mc.player.canUseGameMasterBlocks() && mc.options.operatorItemsTab().get() == enabled && visible == enabled;
        }
    }

    /** Select an actual Creative pickup, then place and use it in survival. */
    static final class Placement {
        private final Minecraft mc = Minecraft.getInstance();
        private final String label;
        private final String id;
        BlockPos pos;

        Placement(String label, String id) {
            this.label = label;
            this.id = id;
        }

        private boolean matches(ItemStack stack) {
            return id.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        }

        void place(KeyBindings.Steps steps, BooleanSupplier inWorld) {
            steps.add(label + "-select", () -> {
                pos = mc.player.blockPosition().east(2);
                HostedInput.aim(mc, Vec3.atBottomCenterOf(pos));
                for (int i = 0; i < 9; i++) {
                    if (matches(mc.player.getInventory().getItem(i))) {
                        KeyBindings.press(mc.options.keyHotbarSlots[i]);
                        return;
                    }
                }
                throw new IllegalStateException("Missing " + id + " in hotbar");
            }, () -> inWorld.getAsBoolean() && !mc.player.isCreative() && matches(mc.player.getMainHandItem()),
                    () -> {}, 6);
            steps.add(label + "-place", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false)),
                    () -> mc.player.getMainHandItem().isEmpty() && id.equals(
                            BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(pos).getBlock()).toString()),
                    () -> HostedInput.aim(mc, Vec3.atCenterOf(pos)), 8);
        }

        void use() {
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos).add(-0.5, 0, 0), Direction.WEST, pos, false));
        }
    }

    public static void pump(String version, KeyBindings.Steps steps, BooleanSupplier inWorld, Consumer<String> capture) {
        var mc = Minecraft.getInstance();
        var pump = new Placement("pump", "rangedpumps:pump");
        var previous = new Object[1];
        pump.place(steps, inWorld);
        steps.add("pump-status", () -> {
            previous[0] = HudEvidence.latest(HudEvidence.hud(mc, version));
            pump.use();
        }, () -> {
            var hud = HudEvidence.hud(mc, version);
            return inWorld.getAsBoolean() && mc.player.containerMenu == mc.player.inventoryMenu
                    && HudEvidence.received(hud, previous[0], Component.translatable("block.rangedpumps.pump.state.energy").getString())
                    && HudEvidence.received(hud, previous[0], Component.translatable("block.rangedpumps.pump.state_empty", 0, 32000).getString());
        }, () -> capture.accept("pump-status"), 8);
    }

    public static void reveal(CatalogProbe sample, IntFunction<ItemStack> cell, Runnable scroll) {
        // Building Blocks and Redstone have many vanilla rows before these items.
        // Show as many variants as fit while retaining the publisher's first entry.
        var entries = sample.category().getDisplayItems();
        int index = 0;
        for (var item : entries) {
            if (sample.matches(item)) break;
            index++;
        }
        int firstRow = Math.min(index / 9, Math.max(0, (entries.size() + 8) / 9 - 5));
        for (int row = 0; row < firstRow; row++) scroll.run();
        for (int i = 0; i < 45; i++) if (sample.matches(cell.apply(i))) return;
        throw new IllegalStateException("No " + sample.mod + " visible in " + sample.id());
    }

    public static void transfer(CatalogProbe sample, int slot, KeyBindings.Steps steps,
                                Supplier<ItemStack> first, Runnable take, Runnable place, Supplier<ItemStack> cursor,
                                Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done, Consumer<String> capture) {
        String mod = sample.label;
        var selected = new ItemStack[1];
        var mc = Minecraft.getInstance();
        steps.add(mod + "-pickup", () -> {
            var stack = first.get();
            if (!sample.found(stack) || !cursor.get().isEmpty() || !mc.player.getInventory().getItem(slot).isEmpty())
                throw new IllegalStateException("Invalid Creative source or occupied destination for " + mod);
            String owner = sample.mod.equals("minecraft") ? "repeatable_trial_vaults" : sample.mod;
            if (BuiltInRegistries.MENU.keySet().stream().anyMatch(id -> id.getNamespace().equals(owner)))
                throw new IllegalStateException("Review newly registered menu for " + mod);
            var lines = Screen.getTooltipFromItem(mc, stack);
            String reset = Component.translatable("tooltip.rtv.can_reset_vaults").getString();
            long resetHints = lines.stream().filter(line -> reset.equals(line.getString())).count();
            if (resetHints != (owner.equals("repeatable_trial_vaults") ? 1 : 0))
                throw new IllegalStateException("Wrong Trial Vault hint count on " + mod + ": " + resetHints);
            if (owner.equals("allthecompressed")) {
                String quantity = Component.translatable("tooltip.allthecompressed.quantity", "9").getString();
                if (lines.stream().noneMatch(line -> quantity.equals(line.getString())))
                    throw new IllegalStateException("Missing compressed block count, observed " + lines);
            }
            if (mod.equals("factory_blocks")) {
                var id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                String key = "item.factory_blocks." + id + ".tooltip";
                String variant = Component.translatable(key).getString();
                if (variant.equals(key) || lines.stream().noneMatch(line -> variant.equals(line.getString())))
                    throw new IllegalStateException("Missing Factory Block variant " + id + " / " + variant);
            }
            selected[0] = stack.copy();
            selected[0].setCount(1);
            take.run();
        }, () -> ItemStack.matches(selected[0], cursor.get()), () -> {}, 5);
        steps.add(mod + "-placed", place, () -> cursor.get().isEmpty()
                && ItemStack.matches(selected[0], mc.player.getInventory().getItem(slot)),
                () -> capture.accept(mod + "-placed"), 8);
        steps.add(mod + "-authority", () -> server.accept(player -> {
            if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                    || !ItemStack.matches(selected[0], player.getInventory().getItem(slot)))
                throw new IllegalStateException("Server did not receive " + selected[0] + " in hotbar slot " + slot);
        }), done, () -> {}, 5);
    }
}
