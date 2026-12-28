package org.siu.fixture;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Materialise IE's actual structure palette and call the publisher's
 * formation operation with its unrotated trigger. No menu is constructed here. */
public final class EngineeringStructure {
    public static final String SHELF = "ie-formed-shelf", CRATE = "immersiveengineering:crate";
    private static final String REGISTRY = "blusunrize.immersiveengineering.common.blocks.multiblocks.IEMultiblocks";
    private final Map<BlockPos, BlockState> previous = new LinkedHashMap<>();

    public record Toggle(String frame, String field, int x, int y, int width) {
        public boolean read(AbstractContainerMenu menu) {
            try {
                Object value = menu.getClass().getField(field).get(menu);
                return (Boolean) ((java.util.function.Supplier<?>) value).get();
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read " + field + " from " + menu, error);
            }
        }
    }

    public static Toggle toggle(String label) {
        return switch (label) {
            case "ie-formed-assembler" -> new Toggle("ie-recursive", "recursiveIngredients", 162, 69, 16);
            case "ie-formed-mixer" -> new Toggle("ie-output", "outputAll", 106, 61, 30);
            case "ie-formed-shelf" -> new Toggle("ie-side", "backside", 266, 138, 16);
            default -> null;
        };
    }

    public static final String SMELTER = "ie-formed-alloy_smelter";

    /** One gold and one silver, fueled through the real smelter. No change to the machine timer. */
    public record Alloy(Item silver, Item electrum) {
        public void supply(ServerPlayer owner, AbstractContainerMenu menu) {
            var inventory = owner.getInventory();
            inventory.setItem(9, new ItemStack(Items.GOLD_INGOT));
            inventory.setItem(10, new ItemStack(silver));
            inventory.setItem(11, new ItemStack(Items.COAL));
            menu.broadcastChanges();
            owner.inventoryMenu.broadcastChanges();
        }

        public boolean supplied(Player player) {
            var bag = player.getInventory();
            return bag.getItem(9).is(Items.GOLD_INGOT) && bag.getItem(10).is(silver) && bag.getItem(11).is(Items.COAL);
        }

        private boolean running(AbstractContainerMenu menu) {
            try {
                // These are the same four synced values IE uses to draw the flame and arrow.
                var data = (ContainerData) menu.getClass().getMethod("getStateView").invoke(menu);
                return data.get(0) > 0 && data.get(1) > 0 && data.get(3) > 0 && data.get(3) * 2 <= data.get(2);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read the alloy smelter state", failure);
            }
        }

        private boolean pair(ItemStack stack) {
            return stack.is(electrum) && stack.getCount() == 2;
        }

        public boolean stored(Player owner, AbstractContainerMenu menu, ItemStack cursor) {
            var bag = owner.getInventory();
            if (!cursor.isEmpty() || !pair(bag.getItem(9)) || bag.countItem(electrum) != 2) return false;
            for (int i = 0; i < 4; i++) if (menu.getSlot(i).hasItem()) return false;
            return bag.countItem(Items.GOLD_INGOT) == 0 && bag.countItem(silver) == 0 && bag.countItem(Items.COAL) == 0;
        }

        public void operate(HostedSteps steps, Supplier<Player> player, Supplier<AbstractContainerMenu> menu,
                            Supplier<ItemStack> cursor, IntConsumer playerSlot, IntConsumer station, Consumer<String> capture) {
            for (int i = 0; i < 3; i++) {
                int index = i;
                var item = List.of(Items.GOLD_INGOT, silver, Items.COAL).get(i);
                steps.add("ie-alloy-pick-" + i, () -> playerSlot.accept(9 + index),
                        () -> cursor.get().is(item) && cursor.get().getCount() == 1, () -> {}, 5);
                steps.add("ie-alloy-insert-" + i, () -> station.accept(index), () -> cursor.get().isEmpty()
                        && (index == 2 || menu.get().getSlot(index).getItem().is(item)), () -> {}, 5);
            }
            steps.add("ie-alloy-running", () -> {}, () -> running(menu.get()), () -> capture.accept("ie-alloy-running"), 6);
            steps.add("ie-alloy-finished", () -> {}, () -> pair(menu.get().getSlot(3).getItem()),
                    () -> capture.accept("ie-alloy-finished"), 8);
            steps.add("ie-alloy-collect", () -> station.accept(3), () -> pair(cursor.get()), () -> {}, 6);
            steps.add("ie-alloy-store", () -> playerSlot.accept(9), () -> stored(player.get(), menu.get(), cursor.get()),
                    () -> capture.accept("ie-alloy-stored"), 8);
        }
    }

    public static boolean pattern(AbstractContainerMenu menu) {
        for (int i = 0; i < 9; i++) {
            var sample = menu.getSlot(i).getItem();
            if (!sample.is(net.minecraft.world.item.Items.IRON_INGOT) || sample.getCount() != 1) return false;
        }
        return menu.getCarried().isEmpty();
    }

    public static void giveCrate(ServerPlayer player, net.minecraft.world.item.Item crate) {
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(crate));
        player.inventoryMenu.broadcastFullState();
    }

    public static void insertCrate(net.minecraft.client.Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    public static int activeCells(AbstractContainerMenu menu) {
        int count = 0;
        for (int i = 0; i < menu.slots.size() - 36; i++)
            if (menu.getSlot(i).isActive()) count++;
        return count;
    }

    public void form(ServerPlayer player, Level level, BlockPos origin, String id, Block expected) {
        String key = id.substring(id.indexOf(':') + 1).toUpperCase(Locale.ROOT);
        try {
            Object machine = Class.forName(REGISTRY).getField(key).get(null);
            Class<?> type = machine.getClass();
            var blocks = (List<?>) type.getMethod("getStructure", Level.class).invoke(machine, level);
            // The shared launcher also compiles against newer game versions.
            // Select the two record components by type, independent of mappings.
            var fields = Arrays.stream(blocks.get(0).getClass().getRecordComponents()).toList();
            var position = fields.stream().filter(f -> f.getType() == BlockPos.class).findFirst().orElseThrow().getAccessor();
            var state = fields.stream().filter(f -> f.getType() == BlockState.class).findFirst().orElseThrow().getAccessor();
            Map<BlockPos, BlockState> palette = new LinkedHashMap<>();
            for (var info : blocks) {
                var value = (BlockState) state.invoke(info);
                if (!value.isAir()) palette.put((BlockPos) position.invoke(info), value);
            }
            // Anchor the bottom course first. The radio tower overhang at
            // x=0 starts ten blocks up and would sink its base below bedrock.
            // ShelfLogic opens only on a crate bank. The support frame at
            // y=0 explicitly passes the click back to vanilla.
            var corner = palette.keySet().stream().filter(pos -> !key.equals("SHELF") || pos.getY() > 0)
                    .min(Comparator.<BlockPos>comparingInt(pos -> pos.getY())
                    .thenComparingInt(pos -> pos.getX()).thenComparingInt(pos -> pos.getZ())).orElseThrow();
            var base = origin.subtract(corner);
            palette.forEach((offset, value) -> {
                var pos = base.offset(offset);
                previous.put(pos, level.getBlockState(pos));
                level.setBlock(pos, value, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                if (level.getBlockState(pos) != value)
                    throw new IllegalStateException("Cannot place " + id + " material " + value + " at " + pos);
            });
            var trigger = base.offset((BlockPos) type.getMethod("getTriggerOffset").invoke(machine));
            boolean formed = (boolean) type.getMethod("createStructure", Level.class, BlockPos.class,
                    Direction.class, Player.class).invoke(machine, level, trigger, Direction.SOUTH, player);
            if (!formed || !formed(level, origin, expected))
                throw new IllegalStateException("Could not form " + id + " at " + origin + ", got " + level.getBlockState(origin));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot assemble " + id, error);
        }
    }

    public static boolean formed(Level level, BlockPos origin, Block expected) {
        return level.getBlockState(origin).is(expected) && level.getBlockEntity(origin) != null;
    }

    public void restore(Level level, BlockPos origin) {
        // Trigger normal disassembly before replacing the individual materials.
        level.setBlockAndUpdate(origin, Blocks.AIR.defaultBlockState());
        previous.forEach((pos, value) -> level.setBlock(pos, value, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        previous.clear();
    }
}
