package org.siu.fixture;

import java.lang.reflect.Array;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A powered one-block Create contraption. Assembly, interaction, and restoration belong to Create. */
public final class MountedStorageFixture {
    private MountedStorageFixture() {}

    public static String blockId(String item) {
        return (item.equals("backpack") ? "sophisticatedbackpacks:" : "sophisticatedstorage:") + item;
    }

    public static final String INCEPTION = "sophisticatedbackpacks:inception_upgrade";
    public static final String CHILD = "sophisticatedbackpacks:iron_backpack";

    /** The Fabric port stores droplets, while Forge-family stacks use millibuckets. */
    public static boolean backpackWater(AbstractContainerMenu menu, boolean fabric, boolean full) {
        try {
            var upgrades = (java.util.Map<?, ?>) menu.getClass().getMethod("getUpgradeContainers").invoke(menu);
            var tank = upgrades.get(0);
            if (tank == null || !tank.getClass().getSimpleName().equals("TankUpgradeContainer")) return false;
            var wrapper = tank.getClass().getMethod("getUpgradeWrapper").invoke(tank);
            var contents = wrapper.getClass().getMethod("getContents").invoke(wrapper);
            var amount = (Number) contents.getClass().getMethod("getAmount").invoke(contents);
            return amount.longValue() == (full ? (fabric ? 81_000 : 1_000) : 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect backpack tank contents", failure);
        }
    }

    /** Only the four stash inputs may change between the surrounding pack probes. */
    public static final class PackStash {
        private List<ItemStack> previous;
        private Item bag;

        public void seed(ServerPlayer player, Item backpack) {
            if (!player.inventoryMenu.getCarried().isEmpty()) throw new IllegalStateException("Occupied stash cursor");
            previous = player.inventoryMenu.slots.stream().map(slot -> slot.getItem().copy()).toList();
            bag = backpack;
            seedStash(player, backpack);
        }

        public boolean deposited(Player player) {
            var inv = player.getInventory();
            return inv.getItem(9).is(bag) && inv.getItem(9).getCount() == 1 && inv.getItem(10).isEmpty()
                    && inv.getItem(11).isEmpty() && inv.getItem(12).isEmpty() && player.inventoryMenu.getCarried().isEmpty();
        }

        public void restore(ServerPlayer player) {
            if (player.containerMenu != player.inventoryMenu || !deposited(player))
                throw new IllegalStateException("Backpack still open or stash input missing");
            for (int i = 9; i <= 12; i++) player.getInventory().setItem(i, previous.get(i).copy());
            player.inventoryMenu.broadcastChanges();
            if (!restored(player)) throw new IllegalStateException("Stash changed pack inventory");
        }

        public boolean restored(Player player) {
            if (!player.inventoryMenu.getCarried().isEmpty() || player.inventoryMenu.slots.size() != previous.size()) return false;
            for (int i = 0; i < previous.size(); i++) {
                if (!ItemStack.matches(previous.get(i), player.inventoryMenu.getSlot(i).getItem())) return false;
            }
            return true;
        }
    }

    public static void seedStash(ServerPlayer player, Item bag) {
        var inventory = player.getInventory();
        inventory.setItem(9, new ItemStack(bag));
        inventory.setItem(10, new ItemStack(Items.STONE, 3));
        inventory.setItem(11, new ItemStack(Items.STONE, 5));
        inventory.setItem(12, new ItemStack(Items.DIRT, 7));
        player.inventoryMenu.broadcastChanges();
    }

    public static boolean stashedContents(AbstractContainerMenu menu, int dirtCount) {
        var stone = menu.getSlot(0).getItem();
        var dirt = menu.getSlot(1).getItem();
        return stone.is(Items.STONE) && stone.getCount() == 8 && dirt.is(Items.DIRT) && dirt.getCount() == dirtCount
                && menu.getCarried().isEmpty();
    }

    public static void seedBackpack(ServerPlayer player, Function<String, Item> lookup) {
        var inventory = player.getInventory();
        if (!inventory.getItem(12).isEmpty() || !inventory.getItem(13).isEmpty())
            throw new IllegalStateException("Occupied backpack input cells");
        inventory.setItem(12, new ItemStack(lookup.apply(INCEPTION)));
        inventory.setItem(13, new ItemStack(lookup.apply(CHILD)));
        player.inventoryMenu.broadcastChanges();
    }

    public static Slot firstUpgrade(AbstractContainerMenu menu) {
        try {
            var slots = (java.util.List<?>) menu.getClass().getField("upgradeSlots").get(menu);
            return (Slot) slots.get(0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate mounted backpack upgrade", failure);
        }
    }

    public static boolean firstLevel(AbstractContainerMenu menu) {
        try {
            return (boolean) menu.getClass().getMethod("isFirstLevelStorage").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect backpack nesting", failure);
        }
    }

    /** Invoke the installed loader's ordinary key pre-event subscriber, including key matching. */
    public static void openBackpackNative(net.minecraft.client.gui.screens.Screen current, String version,
                                          boolean mounted, boolean fabric) {
        try {
            var screen = Class.forName("net.minecraft.client.gui.screens.Screen");
            int key = com.mojang.blaze3d.platform.InputConstants.KEY_B;
            String listener = mounted ? "net.p3pp3rf1y.sophisticatedbackpackscreateintegration.init.ModContentClient"
                                      : "net.p3pp3rf1y.sophisticatedbackpacks.client.KeybindHandler";
            if (fabric) {
                Class.forName(listener).getMethod("handleGuiKeyPress", screen, int.class, int.class, int.class)
                        .invoke(null, current, key, 0, 0);
                return;
            }
            String root = version.equals("1.20.1") ? "net.minecraftforge." : "net.neoforged.neoforge.";
            var pre = Class.forName(root + "client.event.ScreenEvent$KeyPressed$Pre");
            Object event;
            if (version.equals("1.20.1") || version.equals("1.21.1")) {
                event = pre.getConstructor(screen, int.class, int.class, int.class).newInstance(current, key, 0, 0);
            } else {
                var input = Class.forName("net.minecraft.client.input.KeyEvent");
                var pressed = input.getConstructor(int.class, int.class, int.class).newInstance(key, 0, 0);
                event = pre.getConstructor(screen, input).newInstance(current, pressed);
            }
            Class.forName(listener).getMethod("handleGuiKeyPress", pre).invoke(null, event);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot invoke backpack key binding", failure);
        }
    }

    public static BlockPos bearing(BlockPos origin, String item) {
        // Leave restored blocks intact, including their contents.
        return switch (item) {
            case "barrel" -> origin.north();
            case "limited_barrel_2" -> origin.south();
            default -> origin;
        };
    }

    public static boolean contentsRestored(ServerLevel level, BlockPos bearing) {
        try {
            Object blockEntity = level.getBlockEntity(bearing.above());
            Object wrapper = blockEntity.getClass().getMethod("getStorageWrapper").invoke(blockEntity);
            Object handler = Class.forName("net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper")
                    .getMethod("getInventoryHandler").invoke(wrapper);
            var slot = Class.forName("net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler")
                    .getMethod("getStackInSlot", int.class);
            return MovingStorageFixture.sample((ItemStack) slot.invoke(handler, 0));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect disassembled storage", failure);
        }
    }

    public static void assemble(ServerLevel level, ServerPlayer player, BlockPos origin, String item,
                                Function<String, Block> lookup, Function<String, Item> itemLookup) {
        Block storage = lookup.apply(blockId(item));
        Block bearing = lookup.apply("create:mechanical_bearing");
        Block motor = lookup.apply("create:creative_motor");
        level.setBlock(origin.above(), storage.defaultBlockState(), 3);
        // BackpackItem places its block itself, so the block's vanilla asItem() is air.
        var stack = new ItemStack(itemLookup.apply(blockId(item)));
        storage.setPlacedBy(level, origin.above(), level.getBlockState(origin.above()), player, stack);
        if (item.equals("backpack")) {
            // BackpackItem initializes the placed block's wrapper with the actual stack.
            Object backpack = level.getBlockEntity(origin.above());
            try {
                backpack.getClass().getMethod("setBackpack", ItemStack.class).invoke(backpack, stack);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot initialize Create backpack", failure);
            }
        }
        level.setBlock(origin, bearing.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP), 3);
        level.setBlock(origin.below(), motor.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP), 3);
    }

    public static Entity rotating(Minecraft mc, BlockPos origin) {
        var bearing = mc.level.getBlockEntity(origin);
        if (bearing == null || !mc.level.isEmptyBlock(origin.above())) return null;
        try {
            return (Entity) bearing.getClass().getMethod("getMovedContraption").invoke(bearing);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Create bearing", failure);
        }
    }

    public static void interact(Minecraft mc, int entityId, String minecraft) {
        try {
            // Create normally sends this for the clicked local block. The bearing's first
            // block is its anchor, hence ZERO regardless of the entity's current rotation.
            var type = Class.forName("com.simibubi.create.content.contraptions.sync.ContraptionInteractionPacket");
            if ("1.20.1".equals(minecraft)) {
                var entity = Class.forName("com.simibubi.create.content.contraptions.AbstractContraptionEntity");
                var packet = type.getConstructor(entity, InteractionHand.class, BlockPos.class, Direction.class)
                        .newInstance(mc.level.getEntity(entityId), InteractionHand.MAIN_HAND, BlockPos.ZERO, Direction.UP);
                var channel = Class.forName("com.simibubi.create.AllPackets").getMethod("getChannel").invoke(null);
                channel.getClass().getMethod("sendToServer", Object.class).invoke(channel, packet);
                return;
            }
            var packet = type.getConstructor(InteractionHand.class, int.class, BlockPos.class, Direction.class)
                    .newInstance(InteractionHand.MAIN_HAND, entityId, BlockPos.ZERO, Direction.UP);
            var payload = Class.forName("net.minecraft.network.protocol.common.custom.CustomPacketPayload");
            var others = Array.newInstance(payload, 0);
            Class.forName("net.neoforged.neoforge.network.PacketDistributor")
                    .getMethod("sendToServer", payload, others.getClass()).invoke(null, packet, others);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot send Create interaction", failure);
        }
    }

    public static void disassemble(ServerLevel level, BlockPos origin) {
        level.removeBlock(origin, false);
        level.setBlock(origin.below(), Blocks.STONE.defaultBlockState(), 3);
    }
}
