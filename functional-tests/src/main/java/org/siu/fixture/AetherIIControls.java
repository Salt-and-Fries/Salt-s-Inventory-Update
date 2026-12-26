package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The publisher owns the complete Guidebook. The Forge is a separate hosted block menu. */
public final class AetherIIControls {
    private static final String GLOVES = "aether_ii:zanite_gloves";
    private static final String SWORD = "aether_ii:skyroot_shortsword";
    private static final String CHARM = "aether_ii:charm_of_damage_1";
    public static final int CHARM_SLOT = 24;

    private AetherIIControls() {}

    public static void button(Object owner, String version, String name, int index) {
        var screen = (Screen) owner;
        var button = (AbstractWidget) screen.children().stream()
                .filter(child -> child.getClass().getSimpleName().equals(name))
                .skip(index).findFirst().orElseThrow();
        HostedInput.click(screen, version, button.getX() + button.getWidth() / 2.0,
                button.getY() + button.getHeight() / 2.0);
    }

    public static void seedGloves(ServerPlayer player, Function<String, Item> items) {
        player.getInventory().setItem(9, new ItemStack(items.apply(GLOVES)));
        player.inventoryMenu.broadcastFullState();
    }

    public static Slot gloves(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.getClass().getSimpleName().equals("AccessorySlot")
                && slot.getContainerSlot() == 2).findFirst().orElseThrow();
    }

    public static boolean equipped(Player player, boolean equipped) {
        var menu = player.containerMenu;
        var source = player.getInventory().getItem(9);
        var target = gloves(menu).getItem();
        return menu.getCarried().isEmpty() && (equipped ? source : target).isEmpty()
                && one(equipped ? target : source, GLOVES);
    }

    public static boolean returned(Player player, boolean carrying) {
        var cursor = player.inventoryMenu.getCarried();
        var slot = player.getInventory().getItem(9);
        return player.containerMenu == player.inventoryMenu && (carrying ? slot : cursor).isEmpty()
                && one(carrying ? cursor : slot, GLOVES)
                && player.getInventory().countItem((carrying ? cursor : slot).getItem()) == (carrying ? 0 : 1);
    }

    public static AbstractWidget alphaInfo(Screen screen) {
        return screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(button -> "Alpha Info".equals(button.getMessage().getString()))
                .findFirst().orElseThrow();
    }

    public static void seedForge(ServerPlayer player, AbstractContainerMenu menu, Function<String, Item> items) {
        if (menu.getSlot(0).hasItem() || !player.getInventory().getItem(CHARM_SLOT).isEmpty())
            throw new IllegalStateException("Arkenium Forge fixture requires an empty input and charm source");
        menu.getSlot(0).set(new ItemStack(items.apply(SWORD)));
        // Skyroot costs for tiers 1, 2 and 3 are (1,0), (2,1) and (4,3).
        menu.getSlot(1).set(new ItemStack(items.apply("aether_ii:arkenium_plate"), 7));
        menu.getSlot(2).set(new ItemStack(items.apply("aether_ii:corrobonite_crystal"), 4));
        player.getInventory().setItem(CHARM_SLOT, new ItemStack(items.apply(CHARM)));
        player.inventoryMenu.broadcastFullState();
        menu.broadcastFullState();
    }

    public static boolean ready(AbstractContainerMenu menu) {
        return one(menu.getSlot(0).getItem(), SWORD) && !menu.getSlot(3).isActive()
                && menu.getSlot(1).getItem().getCount() == 7 && menu.getSlot(2).getItem().getCount() == 4;
    }

    public static boolean tierThree(Object screen) {
        try {
            var selected = screen.getClass().getDeclaredField("selectedTier");
            selected.setAccessible(true);
            var tier = selected.get(screen);
            return tier != null && (int) tier.getClass().getMethod("getTierNumber").invoke(tier) == 3;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the selected Arkenium Forge tier", failure);
        }
    }

    public static boolean upgraded(AbstractContainerMenu menu) {
        return one(menu.getSlot(0).getItem(), SWORD) && menu.getSlot(3).isActive()
                && !menu.getSlot(1).hasItem() && !menu.getSlot(2).hasItem();
    }

    public static boolean acceptsCharm(ServerPlayer player, AbstractContainerMenu menu) {
        var charm = player.getInventory().getItem(CHARM_SLOT);
        return upgraded(menu) && one(charm, CHARM) && !menu.getSlot(3).hasItem() && menu.getSlot(3).mayPlace(charm)
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static boolean locked(Player player, AbstractContainerMenu menu) {
        return upgraded(menu) && one(menu.getSlot(3).getItem(), CHARM) && !menu.getSlot(3).mayPickup(player)
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                && player.getInventory().getItem(CHARM_SLOT).isEmpty();
    }

    public static boolean collected(ServerPlayer player, AbstractContainerMenu menu) {
        var sword = player.getInventory().getItem(CHARM_SLOT);
        if (!one(sword, SWORD) || !menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        for (int index = 0; index < 11; index++) if (menu.getSlot(index).hasItem()) return false;
        try {
            var charms = Class.forName("com.aetherteam.aetherii.item.components.Charms");
            var holder = charms.getMethod("getCharmHolderForItem", ItemStack.class, int.class).invoke(null, sword, 0);
            var embedded = (ItemStack) holder.getClass().getMethod("getStack").invoke(holder);
            return one(embedded, CHARM) && player.getInventory().countItem(embedded.getItem()) == 0
                    && player.getInventory().countItem(sword.getItem()) == 1;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the upgraded Aether II sword", failure);
        }
    }

    private static boolean one(ItemStack stack, String id) {
        return stack.getCount() == 1 && id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }
}
