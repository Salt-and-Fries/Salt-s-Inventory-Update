package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Shared world and expected machine state for both hosted clients. No SIU classes. */
public final class PowahFixture {
    public static final String REACTOR = "powah-reactor";

    private PowahFixture() {}

    // Coordinates are relative to the native screen, including its exterior buttons.
    public enum Action {
        CABLE_FACE("cable-extract", 13, 13, null),
        REDSTONE("cell-redstone", 182, 38, null),
        CELL_CHANNEL("cell-channel", 25, 61, null),
        EXTEND("cell-extended", 0, 0, "powah:energy_cell_basic"),
        CARD("card-installed", 12, 37, "powah:binding_card"),
        GATE_CHANNEL("gate-channel", 25, 61, null),
        BURN("furnator-active", 95, 26, "minecraft:coal"),
        LAVA("magmator-active", 164, 35, "minecraft:lava_bucket"),
        WATER("thermo-active", 164, 35, "minecraft:water_bucket"),
        GENERATION("reactor-auto", -7, 14, null),
        FUEL("reactor-active", 81, 37, "powah:uraninite");

        public final String label;
        public final int x, y;
        public final String item;

        Action(String label, int x, int y, String item) {
            this.label = "powah-" + label;
            this.x = x;
            this.y = y;
            this.item = item;
        }

        public boolean bucket() { return this == LAVA || this == WATER; }

        public String drainLabel() {
            if (!bucket()) throw new IllegalStateException("No generator tank for " + label);
            return label.replace("-active", "-drained");
        }

        public boolean enoughToDrain(AbstractContainerMenu menu) {
            int amount = fluidAmount(menu);
            return amount >= 1000 && amount <= 2000;
        }

        private int fluidAmount(AbstractContainerMenu menu) {
            return ((Number) call(call(machine(menu), "getTank"), "getFluidAmount")).intValue();
        }

        public Item filledBucket() {
            return this == LAVA ? Items.LAVA_BUCKET : Items.WATER_BUCKET;
        }

        public boolean drained(ServerPlayer player, AbstractContainerMenu menu, ItemStack cursor) {
            var inventory = player.getInventory();
            int remaining = fluidAmount(menu);
            return cursor.isEmpty() && inventory.getItem(9).is(Items.BUCKET)
                    && inventory.getItem(10).is(filledBucket()) && inventory.countItem(filledBucket()) == 1
                    && inventory.countItem(Items.BUCKET) == 1 && remaining >= 0 && remaining <= 1000
                    && applied(menu);
        }

        private static Object machine(AbstractContainerMenu menu) {
            boolean legacy = menu.getClass().getSimpleName().endsWith("Container");
            try {
                return menu.getClass().getField(legacy ? "te" : "blockEntity").get(menu);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Expected a Powah block entity menu", failure);
            }
        }

        public boolean validTransfer(ServerPlayer player, ServerLevel level, AbstractContainerMenu menu, ItemStack cursor) {
            if (!applied(menu) || !cursor.isEmpty() || !player.getInventory().getItem(9).isEmpty()) return false;
            if (this == CARD) return bound(player, level, menu.getSlot(0).getItem());
            return true;
        }

        public boolean ready(AbstractContainerMenu menu) {
            return this == CABLE_FACE ? cableFaces(machine(menu), "ALL") : !applied(menu);
        }

        public boolean applied(AbstractContainerMenu menu) {
            Object tile = machine(menu);
            boolean legacy = menu.getClass().getSimpleName().endsWith("Container");
            return switch (this) {
                case CABLE_FACE -> cableFaces(tile, "EXTRACT");
                case REDSTONE -> call(tile, "getRedstoneMode").toString().equals("ON");
                case CELL_CHANNEL, GATE_CHANNEL -> tile.getClass().getSimpleName().equals(
                        (this == CELL_CHANNEL ? "EnderCell" : "EnderGate") + (legacy ? "Tile" : "BlockEntity"))
                        && call(call(tile, "getChannel"), "get").equals(1);
                case CARD -> menu.getSlot(0).getItem().getItem().getClass().getSimpleName().equals("BindingCardItem");
                case EXTEND -> !menu.getSlot(0).hasItem() && capacity(menu) > 0;
                case GENERATION -> (boolean) call(tile, "isBuilt") && (boolean) call(tile, "isGenModeOn");
                case BURN, LAVA, WATER, FUEL -> ((Number) call(call(tile, "getEnergy"), "getStored")).longValue() > 0;
            };
        }
    }

    public static long capacity(AbstractContainerMenu menu) {
        return ((Number) call(call(Action.machine(menu), "getEnergy"), "getCapacity")).longValue();
    }

    public static long extension(ServerPlayer player, AbstractContainerMenu menu) {
        ItemStack stack = player.getInventory().getItem(9);
        try {
            var item = stack.getItem();
            long amount = (long) item.getClass().getMethod("getExtendedCapacity", ItemStack.class).invoke(item, stack);
            if (amount <= 0 || !menu.getSlot(0).mayPlace(stack) || menu.getSlot(0).y < 1000)
                throw new IllegalStateException("Missing hidden Powah capacity slot");
            return capacity(menu) + amount;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected a Powah extender", failure);
        }
    }

    public static void bind(Minecraft mc) {
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    public static boolean bound(ServerPlayer player, ServerLevel level, ItemStack stack) {
        try {
            var item = stack.getItem();
            var owner = (java.util.Optional<?>) item.getClass().getMethod("getPlayer", ServerLevel.class, ItemStack.class)
                    .invoke(item, level, stack);
            return owner.orElse(null) == player;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Powah card binding", failure);
        }
    }

    public static void stowCard(ServerPlayer player, ServerLevel level) {
        ItemStack card = player.getMainHandItem();
        if (!bound(player, level, card) || !player.getInventory().getItem(9).isEmpty())
            throw new IllegalStateException("Expected the player's bound card and an empty destination");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(9, card);
        player.inventoryMenu.broadcastChanges();
    }

    // Powah 5 has no gauge-click packet. Its generators accept a held bucket on block use.
    public static void moveBucket(ServerPlayer player, boolean intoHand) {
        var inventory = player.getInventory();
        var source = intoHand ? inventory.getItem(9) : player.getMainHandItem();
        var target = intoHand ? player.getMainHandItem() : inventory.getItem(9);
        if (source.getCount() != 1 || (intoHand
                ? !source.is(Items.LAVA_BUCKET) && !source.is(Items.WATER_BUCKET)
                : !source.is(Items.BUCKET) || !target.isEmpty()))
            throw new IllegalStateException("Unexpected Powah bucket state: " + source + " into " + target);
        // Dismantling the previous Furnator may return its remaining fuel to the selected slot.
        if (intoHand && !target.isEmpty()) {
            int spare = 10;
            while (spare < 36 && !inventory.getItem(spare).isEmpty()) spare++;
            if (spare == 36) throw new IllegalStateException("No room to stow " + target);
            inventory.setItem(spare, target);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, intoHand ? source : ItemStack.EMPTY);
        inventory.setItem(9, intoHand ? ItemStack.EMPTY : source);
        player.inventoryMenu.broadcastChanges();
    }

    public static void useGenerator(Minecraft mc, BlockPos origin) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(origin).add(0, 0, -0.5), Direction.NORTH, origin, false));
    }

    // The fixture opens the south arm. No other face may change with it.
    private static boolean cableFaces(Object machine, String south) {
        Object config = call(machine, "getSideConfig");
        try {
            var getType = config.getClass().getMethod("getType", Direction.class);
            for (Direction side : Direction.values()) {
                var mode = (Enum<?>) getType.invoke(config, side);
                if (!mode.name().equals(side == Direction.SOUTH ? south : "ALL")) return false;
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Expected Powah cable side configuration", failure);
        }
    }

    public static List<Action> actions(String label) {
        return switch (label) {
            case "powah-energy_cable" -> List.of(Action.CABLE_FACE);
            case "powah-energy_cell" -> List.of(Action.REDSTONE);
            case "powah-ender_cell" -> List.of(Action.CELL_CHANNEL, Action.EXTEND);
            case "powah-player_transmitter" -> List.of(Action.CARD);
            case "powah-ender_gate" -> List.of(Action.GATE_CHANNEL);
            case "powah-furnator" -> List.of(Action.BURN);
            case "powah-magmator" -> List.of(Action.LAVA);
            case "powah-thermo_generator" -> List.of(Action.WATER);
            case REACTOR -> List.of(Action.GENERATION, Action.FUEL);
            default -> List.of();
        };
    }

    /** Returns true if the caller should skip ordinary single-block placement. */
    public static boolean prepare(String label, ServerLevel level, BlockPos origin, ServerPlayer player,
                                  Block block, Function<String, Item> item, Function<String, Block> lookup, String version) {
        player.getInventory().clearContent();
        for (var action : actions(label)) {
            if (action == Action.CARD)
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item.apply(action.item)));
            else if (action.item != null)
                player.getInventory().setItem(9, new ItemStack(item.apply(action.item),
                        action.bucket() || action == Action.EXTEND ? 1 : 8));
            // A running generator can spend some of the first bucket before the player clicks again.
            if (action.bucket() && !version.equals("1.20.1"))
                player.getInventory().setItem(10, new ItemStack(action.filledBucket()));
        }
        if (label.equals(REACTOR)) {
            // Clear the previous cable and its neighbour before the item's 3x4x3 clearance check.
            level.setBlock(origin, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(origin.south(), Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(origin.north(), Blocks.AIR.defaultBlockState(), 3);
            player.getInventory().setItem(0, new ItemStack(block.asItem(), 36));
        }
        player.inventoryMenu.broadcastChanges();
        if (label.equals(REACTOR)) return true;
        if (label.equals("powah-energy_cable")) level.setBlock(origin.north(), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.below(), (label.equals("powah-thermo_generator") ? Blocks.MAGMA_BLOCK : Blocks.STONE)
                .defaultBlockState(), 3);
        if (!label.equals("powah-ender_gate")) return false;
        var cell = lookup.apply("powah:energy_cell_basic");
        level.setBlock(origin.north(), cell.defaultBlockState(), 3);
        var state = block.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.NORTH);
        level.setBlock(origin, state, 3);
        block.setPlacedBy(level, origin, state, player, new ItemStack(block.asItem()));
        return true;
    }

    public static void placeReactor(Minecraft mc, BlockPos origin) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(
                Vec3.atCenterOf(origin).add(0, -0.5, 0), Direction.UP, origin.below(), false));
    }

    public static boolean built(net.minecraft.world.level.Level level, BlockPos origin,
                                net.minecraft.world.entity.player.Player player) {
        var core = level.getBlockEntity(origin);
        if (core == null || !(boolean) call(core, "isBuilt") || level.getBlockEntity(origin.west().above()) == null)
            return false;
        // Earlier fixtures can drop coal or an Ender Gate into the vacated hand.
        // Check that all 36 reactor pieces were consumed, wherever a pickup landed.
        var piece = level.getBlockState(origin).getBlock().asItem();
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); ++i)
            if (inventory.getItem(i).is(piece)) return false;
        return true;
    }

    // Click the shell facing the player. Powah forwards it to the core, which owns the menu.
    public static BlockHitResult reactorHit(BlockPos origin) {
        var part = origin.west().above();
        return new BlockHitResult(Vec3.atCenterOf(part).add(-0.5, 0, 0), Direction.WEST, part, false);
    }

    private static Object call(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Powah state " + method, failure);
        }
    }
}
