package org.siu.fixture;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Exercise the real configured key handler, network packet and held-item provider. */
public final class ArtificeFixture {
    public static final String INSERT = "irons_artifice:lead_core_modifier";
    public static final String MENU = "irons_artifice:gun";

    public static final String BOX = "irons_artifice:bullet_box";
    public static final String AMMO = "irons_artifice:bullet";
    private static final String ITEM = "io.redspace.irons_artifice.item.";
    private ArtificeFixture() {}

    public static void bullets(Player player, Item box, Item bullet) {
        var inv = player.getInventory();
        inv.setItem(10, new ItemStack(box));
        try {
            var store = box.getClass().getMethod("storeInPouches", Inventory.class, ItemStack.class);
            for (int n : new int[]{64, 7}) {
                if ((int) store.invoke(null, inv, new ItemStack(bullet, n)) != n)
                    throw new IllegalStateException("Could not fill bullet box");
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare the Artifice bullet box", failure);
        }
    }

    public static boolean selection(Player owner, ItemStack stack, int index, boolean legacy) {
        if (stack.isEmpty()) return false;
        try {
            var type = Class.forName(ITEM + "BulletContainerItem");
            if (!type.isInstance(stack.getItem()) || (int) type.getMethod("count", ItemStack.class).invoke(null, stack) != 71
                || (int) type.getMethod("numberOfStacksToShow", ItemStack.class).invoke(null, stack) != 2) return false;
            int actual = legacy
                ? (int) Class.forName(ITEM + "BulletContainerSelection").getMethod("get", Player.class).invoke(null, owner)
                : (int) type.getMethod("selectedIndex", ItemStack.class).invoke(null, stack);
            return actual == index;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the Artifice bullet box", failure);
        }
    }

    public static void wheel(Minecraft mc, boolean modern) {
        try {
            var mouse = mc.mouseHandler;
            long window = (long) mc.getWindow().getClass().getMethod(modern ? "handle" : "getWindow").invoke(mc.getWindow());
            var scroll = mouse.getClass().getDeclaredMethod("onScroll", long.class, double.class, double.class);
            scroll.setAccessible(true);
            scroll.invoke(mouse, window, 0.0, -1.0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot scroll the native bullet box", failure);
        }
    }

    public static void open() {
        try {
            var key = (KeyMapping) Class.forName("io.redspace.irons_artifice.client.Keybinds")
                .getField("OPEN_MODIFIER_MENU").get(null);
            // The mod consumes the click from its regular client tick handler.
            HostedInput.click(key, () -> {});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot activate the Artifice modifier key", failure);
        }
    }
}
