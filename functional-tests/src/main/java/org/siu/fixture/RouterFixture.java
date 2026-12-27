package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared physical inputs for the stock and hosted Modular Routers probes. */
public final class RouterFixture {
    public static final String ROUTER = "modularrouters:modular_router";
    public static final String PULLER = "modularrouters:puller_module_1";
    public static final String MOD_FILTER = "modularrouters:mod_filter";
    public static final String TAG_FILTER = "modularrouters:tag_filter";
    public static final String SWORD = "minecraft:diamond_sword";
    public static final String BASIC = "modularrouters:module_basic";
    public static final int MODULE = 37;

    private RouterFixture() {}

    /** Keep the observer independent of the optional addon.
     * Read the actual data components to distinguish edits from transient button animation. */
    public record Chemical(String step, int x, int y, String holder, String defaults, String property) {
        public static Chemical forItem(String id) {
            return switch (id) {
                case "mekanisticrouters:chemical_module_mk1" -> new Chemical("mr-direction", 156, 52,
                        "CHEMICAL_SETTINGS", "ChemicalSettings", "direction");
                case "mekanisticrouters:chemical_refill_module" -> new Chemical("mr-section", 177, 40,
                        "REFILL_SETTINGS", "ChemicalRefillModule$RefillSettings", "section");
                default -> null;
            };
        }

        public String read(ItemStack stack) {
            String pkg = "com.matyrobbrt.mekanisticrouters.";
            try {
                var entry = Class.forName(pkg + "MekRouters").getField(holder).get(null);
                var type = ((java.util.function.Supplier<?>) entry).get();
                var value = ItemStack.class.getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                        .invoke(stack, type);
                if (value == null) value = Class.forName(pkg + "item." + defaults).getField("DEFAULT").get(null);
                return ((Enum<?>) value.getClass().getMethod(property).invoke(value)).name();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read " + holder + " from the module", failure);
            }
        }
    }

    public static void prepare(ServerPlayer owner, Function<String, Item> item) {
        owner.getInventory().clearContent();
        owner.getInventory().setItem(9, new ItemStack(item.apply(PULLER)));
        owner.getInventory().setItem(10, new ItemStack(item.apply(MOD_FILTER)));
        owner.getInventory().setItem(13, new ItemStack(Items.DIAMOND, 5));
        for (var dialog : Dialog.FILTERS)
            owner.getInventory().setItem(dialog.source(), new ItemStack(item.apply(dialog.item)));
        owner.inventoryMenu.broadcastFullState();
    }

    /** The same installed module holds these entries beside the regex and inspection filters. */
    public enum ListFilter {
        TAG("tag", "tag_filter", 3), BULK("bulk", "bulk_item_filter", 4);

        public static final int BULK_SAMPLE = 17;
        public final String label, id;
        public final int slot, source;

        ListFilter(String name, String item, int index) {
            label = "mr-installed-" + name;
            id = "modularrouters:" + item;
            slot = index;
            source = 11 + index;
        }

        public boolean persisted(AbstractContainerMenu parent, net.minecraft.world.entity.player.Player player,
                                 Item item, Object selected, boolean populated) {
            var stack = parent.getSlot(slot).getItem();
            var bag = player.getInventory();
            if (!stack.is(item) || stack.getCount() != 1 || !parent.getCarried().isEmpty()
                    || parent.getSlot(1).hasItem() || parent.getSlot(2).hasItem()
                    || !ItemStack.matches(bag.getItem(source), new ItemStack(item)) || bag.countItem(item) != 1
                    || !ItemStack.matches(bag.getItem(13), new ItemStack(Items.DIAMOND, 5))
                    || bag.countItem(Items.DIAMOND) != 5) return false;
            try {
                if (player instanceof ServerPlayer owner && !roundTrip(parent, owner)) return false;
                if (this == TAG) return (populated ? List.of(selected) : List.of())
                        .equals(item.getClass().getMethod("getTagList", ItemStack.class).invoke(null, stack));
                return (int) item.getClass().getMethod("getSize", ItemStack.class).invoke(item, stack) == (populated ? 1 : 0);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing installed filter data for " + id, failure);
            }
        }

        // Reload the actual installed module through its persistent component codec. Compare
        // all nine addresses with the active server menu, including the two deliberately empty ones.
        private static boolean roundTrip(AbstractContainerMenu parent, ServerPlayer owner) throws ReflectiveOperationException {
            var locator = parent.getClass().getMethod("getLocator").invoke(parent);
            var module = (ItemStack) locator.getClass().getMethod("getModuleStack", net.minecraft.world.entity.player.Player.class)
                    .invoke(locator, owner);
            var ops = RegistryOps.create(JsonOps.INSTANCE, owner.level().registryAccess());
            var data = ItemStack.CODEC.encodeStart(ops, module).result().orElseThrow();
            var saved = ItemStack.CODEC.parse(ops, data).result().orElseThrow();
            if (!ItemStack.matches(module, saved)) return false;
            var handler = Class.forName("me.desht.modularrouters.container.handler.BaseModuleHandler$ModuleFilterHandler");
            var router = parent.getClass().getMethod("getRouter").getReturnType();
            var loaded = handler.getConstructor(ItemStack.class, router).newInstance(saved, null);
            var read = handler.getMethod("getStackInSlot", int.class);
            for (int i = 0; i < 9; i++)
                if (!ItemStack.matches(parent.getSlot(i).getItem(), (ItemStack) read.invoke(loaded, i))) return false;
            return true;
        }
    }

    /** These three publisher screens have no menu of their own. */
    public enum Dialog {
        REGEX("mr-regex", "regex_filter", "filter.RegexFilterScreen", "getRegexList", ".*iron.*", 1),
        APPEND("mr-append", "regex_filter", "filter.RegexFilterScreen", "getRegexList", ".*gold.*", 1),
        INSPECT("mr-inspect", "inspection_filter", "filter.InspectionFilterScreen", "getComparisonList", "7", 2),
        SYNC("mr-sync", "sync_upgrade", "upgrade.SyncUpgradeScreen", "getTunedValue", "3", -1);

        public static final List<Dialog> FILTERS = List.of(REGEX, INSPECT);
        public static final List<Dialog> EDITS = List.of(REGEX, APPEND, INSPECT);
        public final String label, item;
        public final int slot;
        private final String screenClass, getter, text;

        Dialog(String label, String id, String screenClass, String getter, String text, int slot) {
            this.label = label;
            item = "modularrouters:" + id;
            this.screenClass = "me.desht.modularrouters.client.gui." + screenClass;
            this.getter = getter;
            this.text = text;
            this.slot = slot;
        }

        public int source() { return 10 + slot; }
        public String heldLabel() { return this == SYNC ? label : label.replace("mr-", "mr-held-"); }

        public boolean open(Object screen) {
            return screen != null && screen.getClass().getName().equals(screenClass);
        }

        private EditBox input(Object screen) {
            var edit = ((Screen) screen).children().stream().filter(EditBox.class::isInstance)
                    .map(EditBox.class::cast).findFirst();
            if (edit.isPresent()) return edit.get();
            // 12.1.1 dispatches text through its own manager outside Screen.children().
            try {
                var manager = screen.getClass().getMethod("getOrCreateTextFieldManager").invoke(screen);
                var fields = (List<?>) field(manager, "textFields");
                if (fields.size() != 1) throw new IllegalStateException("Wrong editor count in " + label);
                return (EditBox) fields.get(0);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing input in " + label, failure);
            }
        }

        public void type(Object active, String version) {
            type(active, version, text, this == INSPECT);
        }

        private void type(Object active, String version, String value, boolean chooseComparison) {
            var screen = (Screen) active;
            var edit = input(active);
            if (chooseComparison) {
                // The first two buttons on the entry row cycle None to Durability and >.
                int centerY = edit.getY() + edit.getHeight() / 2;
                var selectors = screen.children().stream().filter(AbstractWidget.class::isInstance)
                        .map(AbstractWidget.class::cast).filter(button -> button.visible && button.active
                                && button.getClass().getSimpleName().equals("ExtendedButton")
                                && button.getY() <= centerY && centerY < button.getY() + button.getHeight()
                                && button.getX() < edit.getX()).toList();
                if (selectors.size() != 2) throw new IllegalStateException("Missing inspection selectors");
                for (var button : selectors)
                    HostedInput.click(screen, version, button.getX() + button.getWidth() / 2, centerY);
            }
            HostedInput.click(screen, version, edit.getX() + 3, edit.getY() + 3);
            try {
                CreativeInput.replace(screen, edit, value, CreativeInput.classic(version));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot type in " + label, failure);
            }
        }

        public void addEntry(Object active, String version) {
            var screen = (Screen) active;
            var button = addButton(screen);
            if (!button.active) throw new IllegalStateException("Inactive Add control in " + label);
            HostedInput.click(screen, version, button.getX() + 4, button.getY() + 4);
        }

        public static void close(Object active, String version) {
            CreativeInput.tap((Screen) active, InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
        }

        public boolean displayed(Object screen) {
            if (!open(screen)) return false;
            if (this == SYNC) return text.equals(input(screen).getValue());
            try {
                return matches(field(screen, this == INSPECT ? "comparisonList" : "regexList"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect " + label, failure);
            }
        }

        public boolean saved(ItemStack stack, Item expected) {
            if (!stack.is(expected) || stack.getCount() != 1) return false;
            try {
                return matches(expected.getClass().getMethod(getter, ItemStack.class).invoke(null, stack));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect " + item, failure);
            }
        }

        private boolean matches(Object value) throws ReflectiveOperationException {
            if (this == SYNC) return value.equals(Integer.valueOf(text));
            if (this == REGEX) return List.of(text).equals(value);
            if (this == APPEND) return List.of(REGEX.text, text).equals(value);
            var entries = (List<?>) field(value, "items");
            return entries.size() == 1 && ((Number) field(entries.get(0), "target")).longValue() == Long.parseLong(text)
                    && ((Enum<?>) field(entries.get(0), "subject")).name().equals("DURABILITY")
                    && ((Enum<?>) field(entries.get(0), "op")).name().equals("GT");
        }

        private static Object field(Object object, String name) throws ReflectiveOperationException {
            var field = object.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(object);
        }

        public static void equip(ServerPlayer player, Item item) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            player.inventoryMenu.broadcastFullState();
        }
    }

    /** The comparison component is a separate unbounded list. Preserve row
     * order and the Match Any setting as the seventh entry is added and removed. */
    public static final class Comparisons {
        private Comparisons() {}

        public static void append(Object active, String version, int size) {
            Dialog.INSPECT.type(active, version, Integer.toString(6 + size), size == 2);
            Dialog.INSPECT.addEntry(active, version);
        }

        public static boolean displayed(Object active, int size) {
            if (!Dialog.INSPECT.open(active)) return false;
            try {
                return matches(Dialog.field(active, "comparisonList"), size);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read comparison rows", failure);
            }
        }

        public static boolean saved(ItemStack stack, int size) {
            try {
                var method = stack.getItem().getClass().getMethod("getComparisonList", ItemStack.class);
                return matches(method.invoke(null, stack), size);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect saved comparison rows", failure);
            }
        }

        private static boolean matches(Object comparisons, int size) throws ReflectiveOperationException {
            var rows = (List<?>) Dialog.field(comparisons, "items");
            if (rows.size() != size || (boolean) Dialog.field(comparisons, "matchAll")) return false;
            for (int i = 0; i < rows.size(); i++) {
                var row = rows.get(i);
                if (((Number) Dialog.field(row, "target")).longValue() != 7 + i
                        || !((Enum<?>) Dialog.field(row, "subject")).name().equals("DURABILITY")
                        || !((Enum<?>) Dialog.field(row, "op")).name().equals("GT")) return false;
            }
            return true;
        }

        public static boolean bottom(Object active) {
            var screen = (Screen) active;
            return arrow(screen, "▲").active && !arrow(screen, "▼").active;
        }

        public static void page(Object active, String version, String glyph) {
            var screen = (Screen) active;
            var arrow = arrow(screen, glyph);
            if (!arrow.active) throw new IllegalStateException("Expected an enabled page control " + glyph);
            HostedInput.click(screen, version, arrow.getX() + 8, arrow.getY() + 8);
        }

        private static AbstractWidget arrow(Screen screen, String glyph) {
            return screen.children().stream().filter(AbstractWidget.class::isInstance)
                    .map(AbstractWidget.class::cast).filter(w -> w.visible && glyph.equals(w.getMessage().getString()))
                    .findFirst().orElseThrow();
        }

        public static void last(Object active, String version, boolean delete) {
            var screen = (Screen) active;
            var buttons = screen.children().stream().filter(AbstractWidget.class::isInstance)
                    .map(AbstractWidget.class::cast).filter(w -> w.visible && w.active
                            && w.getClass().getSimpleName().equals("DeleteButton")).toList();
            if (buttons.size() != 6) throw new IllegalStateException("Expected six visible comparison controls");
            var last = buttons.get(5);
            if (delete) HostedInput.click(screen, version, last.getX() + 8, last.getY() + 8);
            else HostedInput.scroll(screen, version, last.getX() + 36, last.getY() + 8, -1);
        }
    }

    private static AbstractWidget addButton(Object active) {
        return ((Screen) active).children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(w -> w.visible && w.getClass().getSimpleName().equals("AddButton"))
                .findFirst().orElseThrow();
    }

    public static boolean addEnabled(Object active) {
        return addButton(active).active;
    }

    /** Both FILTER_STRINGS codecs cap these lists at six. Use the publisher's setters. */
    public enum FullFilter {
        MOD("Mod", "mods", List.of("modularrouters", "mekanism", "quark", "create", "ae2", "botania")),
        REGEX("Regex", "regexList", List.of("stone", "logs", "sand", "dirt", "gravel", "cobble"));

        private final String property, field;
        private final List<String> rows;

        FullFilter(String type, String field, List<String> rows) {
            property = type + "List";
            this.field = field;
            this.rows = rows;
        }

        public void seed(ItemStack stack) {
            try {
                stack.getItem().getClass().getMethod("set" + property, ItemStack.class, List.class).invoke(null, stack, rows);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot fill " + property, failure);
            }
        }

        public boolean saved(ItemStack stack) {
            try {
                return rows.equals(stack.getItem().getClass().getMethod("get" + property, ItemStack.class).invoke(null, stack));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read " + property, failure);
            }
        }

        public boolean displayed(Object active) {
            try {
                return rows.equals(Dialog.field(active, field)) && !addEnabled(active);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read " + field, failure);
            }
        }

        public static void tryRegex(Object active, String version) {
            Dialog.REGEX.type(active, version);
            var screen = (Screen) active;
            CreativeInput.tap(screen, InputConstants.KEY_RETURN, CreativeInput.classic(version));
            var button = addButton(screen);
            HostedInput.click(screen, version, button.getX() + 4, button.getY() + 4);
        }
    }

    public static boolean installed(AbstractContainerMenu menu, Item item) {
        return menu.slots.size() > MODULE && menu.getSlot(MODULE).getItem().is(item);
    }

    public static boolean nested(AbstractContainerMenu menu, Item filter) {
        var ghost = menu.getSlot(0).getItem();
        return ghost.is(filter) && ghost.getCount() == 1;
    }

    /** Only the installed copy may change. Neither the original filter nor its sample is consumed. */
    public static boolean nestedSaved(AbstractContainerMenu menu, net.minecraft.world.entity.player.Player player,
                                      Item filter, boolean added) {
        var inventory = player.getInventory();
        return nested(menu, filter) && saved(menu.getSlot(0).getItem(), added)
                && ItemStack.matches(inventory.getItem(10), new ItemStack(filter)) && inventory.countItem(filter) == 1
                && ItemStack.matches(inventory.getItem(13), new ItemStack(Items.DIAMOND, 5))
                && inventory.countItem(Items.DIAMOND) == 5 && menu.getCarried().isEmpty();
    }

    public static boolean eco(AbstractContainerMenu menu) {
        try {
            var router = menu.getClass().getMethod("getRouter").invoke(menu);
            return (boolean) router.getClass().getMethod("getEcoMode").invoke(router);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the active router", failure);
        }
    }

    public static boolean speed(ItemStack stack, float expected) {
        try {
            var data = Class.forName("me.desht.modularrouters.core.ModDataComponents");
            var type = ((java.util.function.Supplier<?>) data.getField("FLINGER_SETTINGS").get(null)).get();
            var settings = ItemStack.class.getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                    .invoke(stack, type);
            return settings != null && ((Float) settings.getClass().getMethod("speed").invoke(settings)) == expected;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Flinger settings", failure);
        }
    }

    public static boolean copied(AbstractContainerMenu menu, ItemStack carried) {
        return copied(menu, carried, 0);
    }

    public static boolean copied(AbstractContainerMenu menu, ItemStack carried, int slot) {
        var filter = menu.getSlot(slot).getItem();
        return filter.is(Items.DIAMOND) && filter.getCount() == 1
                && carried.is(Items.DIAMOND) && carried.getCount() == 5;
    }

    public static boolean saved(ItemStack stack, boolean added) {
        try {
            return expected(added).equals(stack.getItem().getClass().getMethod("getModList", ItemStack.class)
                    .invoke(null, stack));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the held Mod Filter", failure);
        }
    }

    /** Each candidate is a real publisher button. The ninth row crosses the inventory boundary. */
    public record TagChoice(Object value, int count, int lastY, boolean visible) {
        public static boolean showing(Object screen) {
            try {
                return (boolean) Dialog.field(screen, "tagSelectorShowing");
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing router tag chooser", failure);
            }
        }

        public boolean selected(Object screen) {
            try {
                return !showing(screen) && value.equals(Dialog.field(screen, "selectedTag"));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing router tag selection", failure);
            }
        }

        public static TagChoice last(Object screen) {
            try {
                var tags = (List<?>) Dialog.field(screen, "candidateTags");
                var buttons = (List<?>) Dialog.field(screen, "optionButtons");
                int last = tags.size() - 1;
                if (last < 1 || buttons.size() != tags.size() || !showing(screen))
                    throw new IllegalStateException("Wrong router tag candidates " + tags);
                var top = buttons.stream().map(AbstractWidget.class::cast).filter(b -> b.visible).findFirst().orElseThrow();
                var end = (AbstractWidget) buttons.get(last);
                return new TagChoice(tags.get(last), tags.size(), 44 + end.getY() - top.getY(), end.visible);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing router tag choices", failure);
            }
        }

        public boolean saved(ItemStack stack) {
            return saved(stack, List.of(value));
        }

        public static boolean saved(ItemStack stack, List<?> expected) {
            try {
                return expected.equals(stack.getItem().getClass().getMethod("getTagList", ItemStack.class)
                        .invoke(null, stack));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing router tag list", failure);
            }
        }
    }

    public static boolean displayed(Object screen, boolean added) {
        try {
            var mods = screen.getClass().getDeclaredField("mods");
            mods.setAccessible(true);
            return expected(added).equals(mods.get(screen));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the active Mod Filter list", failure);
        }
    }

    /** The long, six-line filter description crosses the right edge in the staged 640-wide viewport. */
    public static void verifyHelp(java.awt.image.BufferedImage image, double scale, int edge, int y) {
        int text = 0, background = 0;
        for (int row = y; row < y + 42; row++) {
            for (int x = edge + 4; x < edge + 42; x++) {
                int pixel = image.getRGB((int) (x * scale), (int) (row * scale));
                int red = (pixel >> 16) & 255, green = (pixel >> 8) & 255, blue = pixel & 255;
                if (red >= 195 && green >= 195 && blue >= 195) text++;
                if (red < 100 && green < 100 && blue < 100) background++;
            }
        }
        if (text < 8 || background < 250)
            throw new IllegalStateException("Module help clipped beyond the window: " + text + " text, " + background + " background");
    }

    public static boolean help(Object screen) {
        try {
            Object help = screen.getClass().getMethod("getMouseOverHelp").invoke(screen);
            var active = help.getClass().getDeclaredField("active");
            active.setAccessible(true);
            return active.getBoolean(help);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect module help", failure);
        }
    }

    private static java.util.List<String> expected(boolean added) {
        return added ? java.util.List.of("minecraft") : java.util.List.of();
    }
}
