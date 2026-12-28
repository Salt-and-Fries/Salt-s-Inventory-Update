package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Shared prerequisites for the original and desktop hand-use paths. */
public final class MekanismDevices {
    private MekanismDevices() {}

    public static final String READER = "mekanism:seismic_reader";
    public static final String DASHBOARD = "mekanism:portable_qio_dashboard";
    public static final String DICTIONARY = "mekanism:dictionary";

    public static String menu(String item) {
        return item.startsWith("mekanism:personal_") ? "mekanism:personal_storage_item" : item;
    }

    public static boolean claim(String item) {
        return item.startsWith("mekanism:") && !DICTIONARY.equals(item) && !READER.equals(item);
    }

    public static void craftingIngredients(ServerPlayer player) {
        player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 9));
    }

    public static int selectedGrid(AbstractContainerMenu menu) {
        try {
            return (byte) menu.getClass().getMethod("getSelectedCraftingGrid").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("No selected QIO grid", failure);
        }
    }

    public static Slot cell(AbstractContainerMenu menu, int cell) {
        try {
            return (Slot) menu.getClass().getMethod("getCraftingWindowSlot", byte.class, int.class)
                    .invoke(menu, (byte) 0, cell);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect QIO grid slot " + cell, failure);
        }
    }

    public static boolean gridMatches(AbstractContainerMenu menu, boolean crafted) {
        for (int i = 0; i < 10; i++) {
            var stack = cell(menu, i).getItem();
            if (crafted ? !stack.isEmpty() : stack.getCount() != 1 || !stack.is(i == 9 ? Items.EMERALD_BLOCK : Items.EMERALD))
                return false;
        }
        return true;
    }

    public static boolean conserved(ServerPlayer player, AbstractContainerMenu menu, boolean crafted) {
        int blocks = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.is(Items.EMERALD)) return false;
            if (stack.is(Items.EMERALD_BLOCK)) blocks += stack.getCount();
        }
        return blocks == (crafted ? 1 : 0) && gridMatches(menu, crafted)
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static void equip(ServerPlayer p, Item tool, Item helmet) {
        p.getInventory().setItem(0, new ItemStack(tool));
        p.getInventory().setItem(1, new ItemStack(helmet));
        p.inventoryMenu.broadcastFullState();
    }

    public static boolean equipped(Player player, Item tool, Item helmet) {
        return player.getInventory().getItem(0).is(tool) && player.getInventory().getItem(1).is(helmet);
    }

    // The Forge tweaker is 18 px narrower and starts its hotbar 15 px further left.
    public static Slot helmet(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.getContainerSlot() == 1 && !slot.getItem().isEmpty())
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing helmet selector"));
    }

    public static void moduleKey() {
        try {
            var binding = (net.minecraft.client.KeyMapping) Class.forName("mekanism.client.key.MekanismKeyHandler")
                    .getField("moduleTweakerKey").get(null);
            try {
                binding.setDown(true);
            } finally {
                binding.setDown(false);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("No module tweaker binding", failure);
        }
    }

    public static boolean helmetOptions(Object screen) {
        try {
            var windows = (java.util.Collection<?>) screen.getClass().getMethod("getWindows").invoke(screen);
            return windows.stream().anyMatch(w -> w.getClass().getSimpleName().equals("GuiMekaSuitHelmetOptions"));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing equipment windows", failure);
        }
    }

    public static final String ROBIT = "mekanism:robit";

    public static int deploy(Level level, ServerPlayer player, BlockPos pos, Block pad, Item item) {
        level.setBlock(pos, pad.defaultBlockState(), 3);
        var stack = new ItemStack(item);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        player.inventoryMenu.broadcastFullState();
        var robots = level.getEntities((Entity) null, new AABB(pos).inflate(1),
                entity -> entity.getClass().getName().equals("mekanism.common.entity.EntityRobit"));
        if (robots.size() != 1 || !stack.isEmpty()) throw new IllegalStateException("Robit placement failed");
        return robots.get(0).getId();
    }

    public static void interact(Minecraft mc, int id) {
        var robot = mc.level.getEntity(id);
        try {
            // Both legacy probes use interactAt. Later clients merge the two interaction calls.
            ObserverNames.method(mc.gameMode.getClass(), "interactAt", Player.class, Entity.class, EntityHitResult.class,
                    InteractionHand.class).invoke(mc.gameMode, mc.player, robot, new EntityHitResult(robot), InteractionHand.MAIN_HAND);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to interact with Robit", failure);
        }
    }

    public static boolean pickup(Level level, int id) {
        try {
            var robot = level.getEntity(id);
            return (boolean) robot.getClass().getMethod("getDropPickup").invoke(robot);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("No Robit drop pickup state", failure);
        }
    }

    public static void powerReader(Level level, ServerPlayer player, ItemStack stack, Block vibrator) {
        BlockPos pos = player.blockPosition().below(2);
        level.setBlock(pos, vibrator.defaultBlockState(), 3);
        var machine = level.getBlockEntity(pos);
        if (machine == null) throw new IllegalStateException("No seismic vibrator in player chunk");
        try {
            Object storage = machine.getClass().getMethod("getEnergyContainer").invoke(machine);
            Object capacity = storage.getClass().getMethod("getMaxEnergy").invoke(storage);
            var utils = Class.forName("mekanism.common.util.StorageUtils");
            if (capacity instanceof Long) {
                storage.getClass().getMethod("setEnergy", long.class).invoke(storage, capacity);
                utils.getMethod("getFilledEnergyVariant", ItemStack.class).invoke(null, stack);
            } else {
                var energy = Class.forName("mekanism.api.math.FloatingLong");
                storage.getClass().getMethod("setEnergy", energy).invoke(storage, capacity);
                var reader = utils.getMethod("getEnergyContainer", ItemStack.class, int.class).invoke(null, stack, 0);
                var max = Class.forName("mekanism.api.energy.IEnergyContainer").getMethod("getMaxEnergy").invoke(reader);
                utils.getMethod("getFilledEnergyVariant", ItemStack.class, energy).invoke(null, stack, max);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to energize seismic reader and vibrator", failure);
        }
    }
}
