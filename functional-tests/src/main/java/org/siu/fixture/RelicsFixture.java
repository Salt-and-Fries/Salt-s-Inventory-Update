package org.siu.fixture;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared ATM10 setup and observations. All interactions go through Minecraft or NeoForge input. */
public final class RelicsFixture {
    private static final String OVERLAY = "it.hurts.sskirillss.relics.client.astral.AstralStorageOverlay";
    public static final int BAG = 9, SOURCE = 27;
    public static final String NECKLACE = "relics:jellyfish_necklace";
    public static boolean researchHeld;
    private RelicsFixture() {}

    public static boolean description(Object screen) {
        return screen != null && screen.getClass().getSimpleName().equals("RelicDescriptionScreen")
            && screen.getClass().getName().startsWith("it.hurts.sskirillss.relics.client.screen.description.");
    }

    public static int progress() {
        try {
            var field = Class.forName("it.hurts.sskirillss.relics.client.handlers.DescriptionHandler")
                .getDeclaredField("ticksCount");
            field.setAccessible(true);
            return field.getInt(null);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static void researchItem(Player player, Item necklace) {
        player.getInventory().setItem(10, new ItemStack(necklace));
        player.inventoryMenu.broadcastFullState();
    }

    public static void seed(Player player, Item item, boolean unlock) {
        var bag = new ItemStack(item);
        player.getInventory().setItem(BAG, bag);
        player.getInventory().setItem(SOURCE, new ItemStack(Items.STONE, 7));
        if (unlock) {
            try {
                var ability = item.getClass().getMethod("getAbility", LivingEntity.class, ItemStack.class).invoke(item, player, bag);
                var leveling = read(read(read(ability, "getAbilitiesData"), "getRelicData"), "getLevelingData");
                leveling.getClass().getMethod("setRank", int.class).invoke(leveling, 3);
                leveling.getClass().getMethod("setLevel", int.class).invoke(leveling, 10);
                var research = read(ability, "getResearchData");
                research.getClass().getMethod("setLockOpen", boolean.class).invoke(research, true);
                research.getClass().getMethod("setResearched", boolean.class).invoke(research, true);
                ability.getClass().getMethod("setEnabled", boolean.class).invoke(ability, true);
                var management = ability.getClass().getMethod("getRankModifierData", String.class)
                    .invoke(ability, "storage_management");
                management.getClass().getMethod("setEnabled", boolean.class).invoke(management, true);
            } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot prepare researched satchel", failure); }
        }
        if (eligible(player, item) != unlock) throw new IllegalStateException("Relics rejected the requested rank");
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean eligible(Player player, Item item) {
        try {
            return (boolean) item.getClass().getMethod("canManage", Player.class, Slot.class)
                .invoke(null, player, player.inventoryMenu.getSlot(BAG));
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean offhandTotal(Player player, int stored, int inventory, int cursor) {
        var bag = player.inventoryMenu.getSlot(45).getItem();
        if (bag.isEmpty()) return false;
        try {
            int count = 0;
            var entries = (List<?>) bag.getItem().getClass().getMethod("getEntries", ItemStack.class).invoke(null, bag);
            for (Object entry : entries) {
                if (!((ItemStack) read(entry, "stack")).is(Items.STONE)) return false;
                count += (int) read(entry, "amount");
            }
            var held = player.inventoryMenu.getCarried();
            var stack = player.inventoryMenu.getSlot(SOURCE).getItem();
            return count == stored && stack.getCount() == inventory && held.getCount() == cursor
                && (held.isEmpty() || held.is(Items.STONE)) && (stack.isEmpty() || stack.is(Items.STONE));
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean stored(Player player, int expected) {
        try {
            var bag = player.inventoryMenu.getSlot(BAG).getItem();
            if (bag.isEmpty()) return false;
            var entries = (List<?>) bag.getItem().getClass().getMethod("getEntries", ItemStack.class).invoke(null, bag);
            if (expected == 0) return entries.isEmpty();
            if (entries.size() != 1) return false;
            var entry = entries.get(0);
            return ((ItemStack) read(entry, "stack")).is(Items.STONE) && (int) read(entry, "amount") == expected;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean conserved(Player player, int inBag) {
        int inventory = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.is(Items.STONE)) inventory += stack.getCount();
        }
        return stored(player, inBag) && inventory == 7 - inBag && player.inventoryMenu.getCarried().isEmpty();
    }

    private static Object read(Object target, String method) throws ReflectiveOperationException {
        var getter = target.getClass().getDeclaredMethod(method);
        getter.setAccessible(true);
        return getter.invoke(target);
    }

    private static Object field(Object target, String name) {
        try {
            var field = (target == null ? Class.forName(OVERLAY) : target.getClass()).getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean clear() { return field(null, "active") == null && released(); }
    public static boolean released() { return (int) field(null, "button") == -1; }
    private static Object view() { return field(field(null, "active"), "view"); }

    public static boolean ready() {
        try {
            return field(null, "active") != null && (boolean) read(view(), "isReady") && released();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean hovered() { return ready() && field(view(), "hovered") != null; }

    public static double[] center() {
        var view = view();
        return new double[] { (float) field(view, "windowLeft") + (float) field(view, "windowWidth") / 2,
            (float) field(view, "windowTop") + (float) field(view, "windowHeight") / 2 };
    }

    public static double[] icon() {
        try {
            var icon = ((List<?>) field(view(), "icons")).get(0);
            return new double[] { (float) read(icon, "x"), (float) read(icon, "y") };
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static void button(Minecraft mc, int button, int action) {
        try {
            var mouse = mc.mouseHandler;
            var callback = mouse.getClass().getDeclaredMethod("onPress", long.class, int.class, int.class, int.class);
            callback.setAccessible(true);
            var window = mc.getWindow();
            callback.invoke(mouse, window.getClass().getMethod("getWindow").invoke(window), button, action, 0);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static void click(Minecraft mc, int button) {
        button(mc, button, 1);
        button(mc, button, 0);
    }

    /** Move the open field away from the underlying inventory before item gestures. */
    public static void drag(Minecraft mc, Screen screen, double[] from, double[] to) {
        button(mc, 0, 1);
        try {
            var hooks = Class.forName("net.neoforged.neoforge.client.ClientHooks");
            var event = hooks.getMethod("onScreenMouseDragPre", Screen.class, double.class, double.class,
                int.class, double.class, double.class);
            if (!(boolean) event.invoke(null, screen, to[0], to[1], 0, to[0] - from[0], to[1] - from[1]))
                throw new IllegalStateException("Relics did not capture the drag");
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
        finally { button(mc, 0, 0); }
    }
}
