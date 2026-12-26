package org.siu.fixture;

import java.util.function.Function;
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

    public static final String DISGUISE = "securitycraft:disguise_module";
    public static final String STORAGE = "sc-storage";
    public static final String STOCK = "sc-stock";
    public static final String WALLS = "sc-walls";
    public static final String LENS = "securitycraft:lens";

    public static boolean storage(String name) {
        return name.equals(STORAGE) || name.equals(STOCK) || name.equals(WALLS);
    }

    public static void fitStorage(String name, ServerPlayer player, Level level, BlockPos pos, String version,
                                  Function<String, Item> items) {
        var device = level.getBlockEntity(pos);
        try {
            device.getClass().getMethod("insertModule", ItemStack.class, boolean.class).invoke(device,
                    new ItemStack(items.apply("securitycraft:storage_module")), false);
            if (name.equals(STORAGE)) {
                // Modern scanners expose the same inventory through a list-backed container.
                @SuppressWarnings("unchecked")
                var contents = (java.util.List<ItemStack>) device.getClass().getMethod("getContents").invoke(device);
                contents.set(36, new ItemStack(Items.GOLD_INGOT, 2));
                device.setChanged();
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot fit Storage Module for " + name, failure);
        }
        if (name.equals(STORAGE)) {
            var lens = new ItemStack(items.apply(LENS));
            dyeLens(lens, version);
            player.getInventory().setItem(10, lens);
        } else {
            var transfer = storageTransfer(name, items);
            player.getInventory().setItem(9, new ItemStack(transfer.item(), transfer.count()));
        }
        var state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, 3);
        player.inventoryMenu.broadcastFullState();
    }

    /** The trading station adds 16 physical slots after the samples and payment inputs.
     * The pocket manager adds 56 after the 36 player slots. Exercise the bottom-right cell of each. */
    public static MachineTransfer storageTransfer(String name, Function<String, Item> items) {
        return switch (name) {
            case STOCK -> new MachineTransfer(24, () -> Items.DIAMOND, 2, MachineTransfer.Effect.INSERT);
            case WALLS -> new MachineTransfer(91, () -> items.apply("securitycraft:block_pocket_wall"), 3,
                    MachineTransfer.Effect.INSERT);
            default -> throw new IllegalArgumentException("Unknown storage transfer " + name);
        };
    }

    public static boolean collected(AbstractContainerMenu menu, Player player, Item lens) {
        var stack = player.getInventory().getItem(11);
        return menu.slots.size() == 74 && menu.getSlot(37).getItem().is(lens)
                && player.getInventory().getItem(10).isEmpty() && !menu.getSlot(36).hasItem()
                && stack.is(Items.GOLD_INGOT) && stack.getCount() == 2 && menu.getCarried().isEmpty();
    }

    /** Sorting packs the walls into the first construction cell. Shift-click returns the same three. */
    public static boolean walls(AbstractContainerMenu menu, Player player, MachineTransfer transfer, boolean returned) {
        if (menu.slots.size() != 92 || !menu.getCarried().isEmpty()) return false;
        var wall = transfer.item();
        for (int i = 36; i < 92; i++) {
            var stack = menu.getSlot(i).getItem();
            if (i == 36 && !returned ? !stack.is(wall) || stack.getCount() != transfer.count() : !stack.isEmpty())
                return false;
        }
        return player.getInventory().countItem(wall) == (returned ? transfer.count() : 0);
    }

    public static boolean savedStairs(AbstractContainerMenu menu) {
        try {
            var state = (BlockState) menu.getClass().getMethod("getSavedState").invoke(menu);
            return state != null && state.is(Blocks.OAK_STAIRS)
                    && state.getValue(BlockStateProperties.HORIZONTAL_FACING) != Direction.NORTH;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect disguise selection", failure);
        }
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

    public static boolean transferOwnership(ServerPlayer player, AbstractContainerMenu menu) {
        try {
            var block = menu.getClass().getField("be").get(menu);
            var ownable = Class.forName("net.geforcemods.securitycraft.api.IOwnable");
            var owned = ownable.getMethod("isOwnedBy", net.minecraft.world.entity.Entity.class);
            if (!(boolean) owned.invoke(block, player) || !menu.stillValid(player)) return false;
            ownable.getMethod("setOwner", String.class, String.class)
                    .invoke(block, "86ba3af2-8852-43bb-b72e-855494b8fd14", "NewOwner");
            return !(boolean) owned.invoke(block, player) && !menu.stillValid(player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change Security Craft owner", failure);
        }
    }

    /** Recheck access as a named guest. A denylist entry takes precedence over an existing grant. */
    public static boolean readerGuest(ServerPlayer player, AbstractContainerMenu menu, String version,
                                      Item module, boolean deny) {
        // When granting access, first prove that transferring ownership alone revokes the old menu.
        if (deny ? !menu.stillValid(player) : !transferOwnership(player, menu)) return false;
        try {
            var reader = menu.getClass().getField("be").get(menu);
            return listGuest(player, reader, version, module, deny)
                    && menu.stillValid(player) == !deny;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot configure keycard reader guest list", failure);
        }
    }

    static boolean listGuest(ServerPlayer player, Object block, String version, Item module, boolean deny)
            throws ReflectiveOperationException {
        var stack = new ItemStack(module);
        var name = player.getName().getString();
        if (version.equals("1.20.1")) {
            var tag = ItemStack.class.getMethod("getOrCreateTag").invoke(stack);
            tag.getClass().getMethod("putString", String.class, String.class).invoke(tag, "Player1", name);
        } else {
            var list = Class.forName("net.geforcemods.securitycraft.components.ListModuleData");
            list.getMethod("addPlayer", ItemStack.class, String.class)
                    .invoke(list.getField("EMPTY").get(null), stack, name);
        }
        var type = block.getClass();
        type.getMethod("insertModule", ItemStack.class, boolean.class).invoke(block, stack, false);
        var entity = net.minecraft.world.entity.Entity.class;
        return (boolean) type.getMethod("isAllowed", entity).invoke(block, player)
                && (boolean) type.getMethod("isDenied", entity).invoke(block, player) == deny;
    }

    public static boolean replace(ServerPlayer player, AbstractContainerMenu menu) {
        try {
            var original = (net.minecraft.world.level.block.entity.BlockEntity) menu.getClass().getField("be").get(menu);
            if (!menu.stillValid(player)) return false;
            var level = player.level();
            var pos = original.getBlockPos();
            var state = original.getBlockState();
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            install(player, level, pos, state);
            var next = level.getBlockEntity(pos);
            return next != null && original != next && original.getClass() == next.getClass() && !menu.stillValid(player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot replace Security Craft block", failure);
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
        MachineTransfer.clearStation(player, level, pos);
        BlockState state = block.defaultBlockState();
        if (id.equals("securitycraft:security_camera")) {
            level.setBlock(pos.north(), Blocks.STONE.defaultBlockState(), 3);
            state = camera(state);
        } else if (id.equals("securitycraft:inventory_scanner")) {
            BlockPos peer = pos.east(2);
            level.setBlock(peer, Blocks.AIR.defaultBlockState(), 3);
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
        var transfer = MachineTransfer.forDevice(id, items);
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
