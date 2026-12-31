package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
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
    public static final int BAG = 9, SOURCE = 27, SECOND = 17, DIAMONDS = 30;
    public static int researchKey = -1;
    private RelicsFixture() {}

    public static int leftShift() { return InputConstants.getKey("key.keyboard.left.shift").getValue(); }

    public static boolean hasSatchel(String release) {
        return release.equals("0.12.14");
    }

    public static int rebind(String release, boolean remap) {
        try {
            var owner = hasSatchel(release) ? "RelicsHotkeys" : "HotkeyRegistry";
            var mapping = (KeyMapping) Class.forName("it.hurts.sskirillss.relics.init." + owner)
                .getField("RESEARCH_RELIC").get(null);
            var key = remap ? InputConstants.getKey("key.keyboard.k") : mapping.getDefaultKey();
            mapping.setKey(key);
            KeyMapping.resetMapping();
            return key.getValue();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean description(Object screen) {
        return screen != null && screen.getClass().getSimpleName().equals("RelicDescriptionScreen")
            && screen.getClass().getName().startsWith("it.hurts.sskirillss.relics.client.screen.description.");
    }

    public static net.minecraft.client.gui.components.AbstractWidget experienceBar(Object screen) {
        if (!description(screen)) throw new IllegalStateException("Expected the Relics research page");
        for (var child : ((Screen) screen).children()) {
            if (child instanceof net.minecraft.client.gui.components.AbstractWidget bar && bar.visible
                    && child.getClass().getSimpleName().equals("RelicExperienceWidget")) return bar;
        }
        throw new IllegalStateException("Missing Relics experience bar");
    }

    public static int progress() {
        try {
            var field = Class.forName("it.hurts.sskirillss.relics.client.handlers.DescriptionHandler")
                .getDeclaredField("ticksCount");
            field.setAccessible(true);
            return field.getInt(null);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static Item sample(java.util.Map<String, String> mods) {
        boolean modern = mods.containsKey("reliquified_artifacts");
        boolean addon = modern || mods.containsKey("rarcompat");
        String id = addon ? "artifacts:night_vision_goggles" : "relics:jellyfish_necklace";
        var items = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        var item = items.stream().filter(candidate -> id.equals(String.valueOf(items.getKey(candidate))))
                .findFirst().orElseThrow();
        if (addon) {
            String owner = modern ? "it.hurts.shatterbyte.reliquified_artifacts." : "it.hurts.octostudios.rarcompat.";
            if (!item.getClass().getName().equals(owner + "items.hat.NightVisionGogglesItem"))
                throw new IllegalStateException("Expected Reliquified Artifacts replacement, got " + item.getClass());
        }
        return item;
    }

    public static void researchItem(Player player, Item sample) {
        player.getInventory().setItem(10, new ItemStack(sample));
        player.inventoryMenu.broadcastFullState();
    }

    public static void seed(Player player, Item item, boolean unlock) {
        equip(player, item, BAG, unlock);
        player.getInventory().setItem(SOURCE, new ItemStack(Items.STONE, 7));
        player.inventoryMenu.broadcastFullState();
    }

    private static void equip(Player player, Item item, int id, boolean unlock) {
        var bag = new ItemStack(item);
        player.getInventory().setItem(id, bag);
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
        if (eligible(player, item, id) != unlock) throw new IllegalStateException("Relics rejected the requested rank");
    }

    public static boolean eligible(Player player, Item item) {
        return eligible(player, item, BAG);
    }

    private static boolean eligible(Player player, Item item, int id) {
        try {
            return (boolean) item.getClass().getMethod("canManage", Player.class, Slot.class)
                .invoke(null, player, player.inventoryMenu.getSlot(id));
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static void secondBag(Player player) {
        var menu = player.inventoryMenu;
        if (!distributed(player) || menu.getSlot(SECOND).hasItem() || menu.getSlot(DIAMONDS).hasItem())
            throw new IllegalStateException("Expected the two released stacks and empty setup slots");
        equip(player, menu.getSlot(BAG).getItem().getItem(), SECOND, true);
        menu.getSlot(DIAMONDS).set(new ItemStack(Items.DIAMOND, 3));
        menu.broadcastFullState();
    }

    public static boolean pair(Player player, int first, int second) {
        var menu = player.inventoryMenu;
        var item = menu.getSlot(BAG).getItem().getItem();
        return player.containerMenu == menu && menu.getCarried().isEmpty() && menu.getSlot(SECOND).getItem().is(item)
            && eligible(player, item) && eligible(player, item, SECOND)
            && stored(player, first) && stored(player, SECOND, Items.DIAMOND, second)
            && player.getInventory().countItem(Items.STONE) == 72 - first
            && player.getInventory().countItem(Items.DIAMOND) == 3 - second
            && menu.getSlot(SOURCE).getItem().getCount() == 36 - first
            && menu.getSlot(SOURCE + 1).getItem().getCount() == 36
            && menu.getSlot(DIAMONDS).getItem().getCount() == 3 - second;
    }

    public static boolean managing(Player player, int id) {
        return ready() && field(field(null, "active"), "slot") == player.inventoryMenu.getSlot(id);
    }

    /** Reproduce ItemMixin's metric update on copies, including a simultaneous contents change. */
    private static void checkRetentionTick(Player player, ItemStack stack, java.util.function.BiPredicate<ItemStack, ItemStack> accepts,
                                           boolean satchel) throws ReflectiveOperationException {
        var copy = stack.copy();
        var item = stack.getItem().getClass();
        var relic = item.getMethod("getRelicData", LivingEntity.class, ItemStack.class).invoke(stack.getItem(), player, copy);
        var stats = read(relic, "getStatisticData");
        var time = stats.getClass().getMethod("getMetricData", String.class).invoke(stats, "retention_time");
        var tick = time.getClass().getMethod("addValue", double.class);
        tick.invoke(time, 1D);
        if (!accepts.test(stack, copy) || accepts.test(copy, stack))
            throw new IllegalStateException("Expected only a forward Relics retention tick for " + stack);
        if (satchel) {
            var emptied = copy.copy();
            item.getMethod("setEntries", ItemStack.class, List.class).invoke(null, emptied, List.of());
            if (accepts.test(stack, emptied)) throw new IllegalStateException("Accepted a changed nested inventory");
        }
        tick.invoke(time, 1D);
        if (accepts.test(stack, copy)) throw new IllegalStateException("Accepted multiple ticks");
    }

    public static void retention(Player player, java.util.function.BiPredicate<ItemStack, ItemStack> accepts) {
        try {
            checkRetentionTick(player, player.inventoryMenu.getSlot(BAG).getItem(), accepts, true);
            checkRetentionTick(player, player.inventoryMenu.getSlot(10).getItem(), accepts, false);
            if (!conserved(player, 7)) throw new IllegalStateException("Modified player inventory");
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    /** The held-icon distribution path only activates for an entry larger than a vanilla stack. */
    public static void largeEntry(Player player, boolean offhand) {
        try {
            var menu = player.inventoryMenu;
            if (offhand) {
                // Seven from the original deposit, five from inventory drops and five from the chest.
                if (!menu.getSlot(BAG).getItem().isEmpty() || !offhandTotal(player, 17, 0, 0))
                    throw new IllegalStateException("Unexpected inventory after astral drops");
                menu.getSlot(BAG).set(menu.getSlot(45).remove(1));
            } else if (!conserved(player, 7)) throw new IllegalStateException("Unexpected native inventory");
            var bag = menu.getSlot(BAG).getItem();
            var item = bag.getItem();
            var ability = item.getClass().getMethod("getAbility", LivingEntity.class, ItemStack.class).invoke(item, player, bag);
            var leveling = read(read(read(ability, "getAbilitiesData"), "getRelicData"), "getLevelingData");
            leveling.getClass().getMethod("setRank", int.class).invoke(leveling, 5);
            var modifier = ability.getClass().getMethod("getRankModifierData", String.class).invoke(ability, "infinite_stacks");
            modifier.getClass().getMethod("setEnabled", boolean.class).invoke(modifier, true);
            if (!(boolean) item.getClass().getMethod("hasInfiniteStacks", Player.class, ItemStack.class).invoke(null, player, bag))
                throw new IllegalStateException("Infinite stacks not unlocked");
            var entries = (List<?>) item.getClass().getMethod("getEntries", ItemStack.class).invoke(null, bag);
            var old = entries.get(0);
            var large = old.getClass().getMethod("withAmount", int.class).invoke(old, 72);
            item.getClass().getMethod("setEntries", ItemStack.class, List.class).invoke(null, bag, List.of(large));
            menu.broadcastFullState();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean held() {
        if (field(null, "active") == null) return false;
        try { return read(view(), "getHeld") != null; }
        catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean previewing(Player player) {
        return held() && ((java.util.Map<?, ?>) field(field(null, "active"), "dragSlots")).size() == 2
            && stored(player, 72) && player.inventoryMenu.getCarried().isEmpty()
            && player.inventoryMenu.getSlot(SOURCE).getItem().isEmpty()
            && player.inventoryMenu.getSlot(SOURCE + 1).getItem().isEmpty();
    }

    public static boolean distributed(Player player) {
        if (!stored(player, 0) || !player.inventoryMenu.getCarried().isEmpty()) return false;
        int count = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if ((i == SOURCE || i == SOURCE + 1) && (!stack.is(Items.STONE) || stack.getCount() != 36)) return false;
            if (stack.is(Items.STONE)) count += stack.getCount();
        }
        return count == 72;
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
        return stored(player, BAG, Items.STONE, expected);
    }

    private static boolean stored(Player player, int id, Item item, int expected) {
        try {
            var bag = player.inventoryMenu.getSlot(id).getItem();
            if (bag.isEmpty()) return false;
            var entries = (List<?>) bag.getItem().getClass().getMethod("getEntries", ItemStack.class).invoke(null, bag);
            if (expected == 0) return entries.isEmpty();
            if (entries.size() != 1) return false;
            var entry = entries.get(0);
            return ((ItemStack) read(entry, "stack")).is(item) && (int) read(entry, "amount") == expected;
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

    /** Leave the lone central icon untouched when moving a full satchel out of the way. */
    public static double[] emptySpace() {
        var point = center();
        point[0] += 40;
        return point;
    }

    public static void moveFull(Minecraft mc, Screen screen) {
        // Accounting for the offset of the grab keeps both the frame and its decorations on screen.
        drag(mc, screen, emptySpace(), new double[] { mc.getWindow().getGuiScaledWidth() - 92, 100 });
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
        try { crossing(screen, from, to); }
        finally { button(mc, 0, 0); }
    }

    public static void crossing(Screen screen, double[] from, double[] to) {
        try {
            var hooks = Class.forName("net.neoforged.neoforge.client.ClientHooks");
            var event = hooks.getMethod("onScreenMouseDragPre", Screen.class, double.class, double.class,
                int.class, double.class, double.class);
            if (!(boolean) event.invoke(null, screen, to[0], to[1], 0, to[0] - from[0], to[1] - from[1]))
                throw new IllegalStateException("Relics did not capture the drag");
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }
}
