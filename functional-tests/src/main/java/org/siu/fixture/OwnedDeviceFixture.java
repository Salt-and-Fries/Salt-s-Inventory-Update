package org.siu.fixture;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

/** Make the clicking player the owner via each block's normal placement path. */
public final class OwnedDeviceFixture {
    private OwnedDeviceFixture() {}

    // NativeReference schedules its steps in the mod constructor, before
    // Security Craft has registered its items. Resolve them only during play.
    public record Transfer(int slot, Supplier<Item> resolve, int count, int displayed) {
        private Transfer(int slot, Supplier<Item> resolve, int count) { this(slot, resolve, count, count); }
        public Item item() { return resolve.get(); }

        public boolean delivered(AbstractContainerMenu menu) {
            var result = menu.getSlot(slot).getItem();
            return result.is(item()) && result.getCount() == displayed;
        }

        public boolean linked(AbstractContainerMenu menu) {
            return delivered(menu) && !ItemStack.matches(menu.getSlot(slot).getItem(), new ItemStack(item()));
        }

        public boolean complete(AbstractContainerMenu menu, Player player) {
            var source = player.getInventory().getItem(9);
            return delivered(menu) && menu.getCarried().isEmpty()
                    && (count == 1 ? source.isEmpty() : source.is(item()) && source.getCount() == count);
        }
    }

    public static Transfer transfer(String id, Function<String, Item> items) {
        return switch (id) {
            case "securitycraft:alarm", BOAT -> new Transfer(36, () -> items.apply("securitycraft:smart_module"), 1);
            case "securitycraft:inventory_scanner" -> new Transfer(0, () -> Items.DIAMOND, 3, 1);
            case "securitycraft:secure_trading_station" -> new Transfer(0, () -> Items.EMERALD, 3);
            case "securitycraft:projector" -> new Transfer(0, () -> Items.OAK_STAIRS, 1);
            case "securitycraft:security_camera" -> new Transfer(0, () -> items.apply("securitycraft:lens"), 1);
            case "securitycraft:keycard_reader" -> new Transfer(36, () -> items.apply("securitycraft:keycard_lv1"), 1);
            default -> null;
        };
    }

    public static final String BOAT = "securitycraft:oak_security_sea_boat";
    public static final String TOOL = "securitycraft:universal_block_modifier";

    public static int boat(ServerPlayer player, net.minecraft.server.level.ServerLevel level, BlockPos pos,
                           String version, Function<String, Item> items) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
        var hit = new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(x, y, z),
                Direction.UP, pos.below(), false);
        var item = items.apply(BOAT);
        try {
            net.minecraft.world.entity.Entity boat;
            if (version.equals("1.20.1")) {
                // Forge's factory predates the player argument and only takes the hit coordinates.
                var type = Class.forName("net.geforcemods.securitycraft.entity.SecuritySeaBoat");
                boat = (net.minecraft.world.entity.Entity) type.getConstructor(Level.class, double.class,
                        double.class, double.class).newInstance(level, x, y, z);
                type.getMethod("setOwner", Player.class).invoke(boat, player);
            } else {
                boat = (net.minecraft.world.entity.Entity) item.getClass().getMethod("getBoat", Level.class,
                        net.minecraft.world.phys.HitResult.class, ItemStack.class, Player.class)
                        .invoke(item, level, hit, new ItemStack(item), player);
            }
            if (!level.addFreshEntity(boat)) throw new IllegalStateException("Could not spawn the security sea boat");
            player.getInventory().clearContent();
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(items.apply(TOOL)));
            player.getInventory().setItem(9, new ItemStack(items.apply("securitycraft:smart_module")));
            player.inventoryMenu.broadcastFullState();
            return boat.getId();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not place a security sea boat", failure);
        }
    }

    public static boolean editingBoat(AbstractContainerMenu menu, net.minecraft.world.entity.Entity boat) {
        if (boat == null || !menu.getClass().getName().equals("net.geforcemods.securitycraft.inventory.CustomizeBlockMenu"))
            return false;
        try {
            return menu.getClass().getField("entityId").getInt(menu) == boat.getId()
                    && menu.getClass().getField("moduleInv").get(menu) == boat;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing entity module inventory", failure);
        }
    }

    private static void dyeLens(ItemStack stack, String version) {
        int rgb = 0x008099;
        try {
            if (version.equals("1.20.1")) {
                stack.getItem().getClass().getMethod("setColor", ItemStack.class, int.class)
                        .invoke(stack.getItem(), stack, rgb);
            } else {
                var dye = Class.forName("net.minecraft.world.item.component.DyedItemColor");
                var component = Class.forName("net.minecraft.core.component.DataComponents").getField("DYED_COLOR").get(null);
                Object tint = version.equals("1.21.1") ? dye.getConstructor(int.class, boolean.class).newInstance(rgb, true)
                        : dye.getConstructor(int.class).newInstance(rgb);
                ItemStack.class.getMethod("set", Class.forName("net.minecraft.core.component.DataComponentType"), Object.class)
                        .invoke(stack, component, tint);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare a dyed Security Craft camera lens", failure);
        }
    }

    public static boolean downDisabled(AbstractContainerMenu menu, boolean server) {
        try {
            if (server) {
                var block = menu.getClass().getField("be").get(menu);
                return Boolean.FALSE.equals(block.getClass().getMethod("isSideEnabled", Direction.class)
                        .invoke(block, Direction.DOWN));
            }
            var sides = (java.util.Map<?, ?>) menu.getClass().getField("sideConfig").get(menu);
            return Boolean.FALSE.equals(sides.get(Direction.DOWN));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read laser state", failure);
        }
    }

    public static void place(ServerPlayer player, Level level, BlockPos pos, String id, Block block,
                             String version, Function<String, Item> items) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        BlockState state = block.defaultBlockState();
        if (id.equals("securitycraft:security_camera")) {
            level.setBlock(pos.north(), Blocks.STONE.defaultBlockState(), 3);
            state = camera(state);
        } else if (id.equals("securitycraft:inventory_scanner")) {
            BlockPos peer = pos.east(2);
            install(player, level, peer, state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
        }
        install(player, level, pos, state);
        if (id.equals("securitycraft:laser_block")) {
            // The publisher ignores all six checkboxes without a Smart Module.
            var be = level.getBlockEntity(pos);
            try {
                be.getClass().getMethod("insertModule", ItemStack.class, boolean.class).invoke(be,
                        new ItemStack(items.apply("securitycraft:smart_module")), false);
                level.sendBlockUpdated(pos, state, level.getBlockState(pos), 3);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot install Smart Module in laser", failure);
            }
        }
        if (id.equals("securitycraft:alarm")) {
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                    new ItemStack(items.apply(TOOL)));
        }
        var transfer = transfer(id, items);
        if (transfer != null) {
            var stack = new ItemStack(transfer.item(), transfer.count());
            if (id.equals("securitycraft:security_camera")) dyeLens(stack, version);
            player.getInventory().setItem(9, stack);
        }
        player.inventoryMenu.broadcastFullState();
    }

    @SuppressWarnings("unchecked")
    private static BlockState camera(BlockState state) {
        // The publisher supplies its own direction property excluding "up".
        Property<Direction> facing = (Property<Direction>) state.getBlock().getStateDefinition().getProperty("facing");
        return state.setValue(facing, Direction.SOUTH);
    }

    private static void install(ServerPlayer player, Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
        Block block = state.getBlock();
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
    }
}
