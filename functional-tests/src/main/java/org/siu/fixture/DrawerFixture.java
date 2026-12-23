package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A drawer's front mutates its contents. Aim at the body to open its controls. */
public final class DrawerFixture {
    public static final String ADDON = "titanium:addon_container";
    public static final String ARMORY = "functionalstorage:armory_cabinet";
    public static final String OAK = "functionalstorage:oak_1";
    public static final String COPPER = "functionalstorage:copper_upgrade";

    private DrawerFixture() {}

    public static List<String> blocks(String version) {
        var names = new ArrayList<>(List.of("oak_1", "oak_2", "oak_4", "framed_4", "fluid_1", "fluid_2", "fluid_4",
                "ender_drawer", "compacting_drawer", "simple_compacting_drawer", "compacting_framed_drawer",
                "framed_simple_compacting_drawer", "storage_controller", "framed_storage_controller"));
        if (!version.equals("1.20.1")) {
            names.add("framed_fluid_4");
            names.add("armory_cabinet");
        }
        return names;
    }

    public static boolean controller(String name) {
        return name.startsWith("drawer-") && name.endsWith("storage_controller");
    }

    public static void seed(Level level, BlockPos pos, ServerPlayer player, String id, Item copper) {
        if (id.equals(OAK)) {
            player.getInventory().setItem(9, new ItemStack(copper));
            player.inventoryMenu.broadcastFullState();
        }
        if (!id.equals(ARMORY)) return;
        // One non-match before 40 swords. Filtering and moving to the second
        // row puts the lone diamond sword in visible slot 0 (backing index 9).
        var tile = level.getBlockEntity(pos);
        try {
            var field = tile.getClass().getField("handler");
            var storage = field.get(tile);
            var set = field.getType().getMethod("setStackInSlot", int.class, ItemStack.class);
            for (int slot = 0; slot <= 40; slot++) {
                Item item = slot == 0 ? Items.IRON_AXE : slot == 9 ? Items.DIAMOND_SWORD : Items.IRON_SWORD;
                set.invoke(storage, slot, new ItemStack(item));
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare Armory Cabinet", error);
        }
    }

    public static Slot upgrade(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.x == 10 && slot.y == 70).findFirst().orElseThrow();
    }

    public static boolean priority(Level level, BlockPos pos) {
        return integer(level.getBlockEntity(pos), "getPriority") == 47;
    }

    public static boolean filtered(AbstractContainerMenu menu, int row) {
        return integer(menu, "getFilteredSlotCount") == 40 && integer(menu, "getScrollRow") == row
                && menu.getSlot(0).getItem().is(row == 0 ? Items.IRON_SWORD : Items.DIAMOND_SWORD);
    }

    private static int integer(Object owner, String getter) {
        try {
            return (int) owner.getClass().getMethod(getter).invoke(owner);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect drawer " + getter, error);
        }
    }

    public static void aim(Minecraft mc, BlockPos pos) {
        // getHit performs a separate server ray trace against the player's view.
        var delta = Vec3.atCenterOf(pos).subtract(mc.player.getEyePosition());
        mc.player.setYRot((float) Math.toDegrees(Math.atan2(-delta.x, delta.z)));
        mc.player.setXRot((float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalDistance())));
    }

    public static BlockHitResult hit(Minecraft mc, BlockPos pos) {
        var hit = mc.level.clip(new ClipContext(mc.player.getEyePosition(), Vec3.atCenterOf(pos),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(pos))
            throw new IllegalStateException("Missed drawer " + pos);
        return hit;
    }
}
