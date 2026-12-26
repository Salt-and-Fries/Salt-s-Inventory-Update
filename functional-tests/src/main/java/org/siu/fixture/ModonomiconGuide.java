package org.siu.fixture;

import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Drive the publisher's actual reader. Forge uses Theurgy's book and introduction. */
public final class ModonomiconGuide {
    private static final String ROOT = "com.klikli_dev.modonomicon.";
    private final String version, book, entry;

    public ModonomiconGuide(String version, boolean theurgy) {
        this.version = version;
        book = theurgy ? "theurgy:the_hermetica" : "siu_books:workshop";
        entry = theurgy ? "theurgy:getting_started/intro" : "siu_books:tools/table";
    }

    private static Object read(Object owner, String method) throws ReflectiveOperationException {
        return owner.getClass().getMethod(method).invoke(owner);
    }

    private static Object registered(String type, String field) throws ReflectiveOperationException {
        return ((Supplier<?>) Class.forName(ROOT + "registry." + type).getField(field).get(null)).get();
    }

    private static Map.Entry<?, ?> find(Object values, String id) {
        var map = (Map<?, ?>) values;
        return map.entrySet().stream().filter(e -> e.getKey().toString().equals(id)).findFirst()
            .orElseThrow(() -> new IllegalStateException("Missing " + id + " in " + map.keySet()));
    }

    private ItemStack create() {
        try {
            var manager = Class.forName(ROOT + "data.BookDataManager").getMethod("get").invoke(null);
            var target = find(read(manager, "getBooks"), book);
            if (version.equals("1.20.1")) return ((ItemStack) read(target.getValue(), "getBookItem")).copy();
            var stack = new ItemStack((Item) registered("ItemRegistry", "MODONOMICON"));
            ItemStack.class.getMethod("set", Class.forName("net.minecraft.core.component.DataComponentType"), Object.class)
                .invoke(stack, registered("DataComponentRegistry", "BOOK_ID"), target.getKey());
            return stack;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot construct " + book, error);
        }
    }

    public void seed(ServerPlayer player) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, create());
        player.getInventory().setItem(9, new ItemStack(Items.CRAFTING_TABLE));
        if (version.equals("26.1.2") || version.equals("26.3")) player.getInventory().setItem(10, new ItemStack(Items.DIRT));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean retained(Player player) {
        var stack = player.getMainHandItem();
        var table = player.getInventory().getItem(9);
        if (stack.getCount() != 1 || table.getCount() != 1 || !table.is(Items.CRAFTING_TABLE)
                || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()) return false;
        try {
            var current = Class.forName(ROOT + "item.ModonomiconItem").getMethod("getBook", ItemStack.class).invoke(null, stack);
            return current != null && read(current, "getId").toString().equals(book);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot identify " + book, error);
        }
    }

    // Fabric presents child screens through a stack. Keep sending input to
    // the host screen, but identify the actual reader at the top of the stack.
    private static Object visible(Object screen) {
        if (screen == null) return null;
        var name = screen.getClass().getName();
        if (!name.equals(ROOT + "gui.FabricMultiLayerScreen") && !name.equals(ROOT + "gui.MultiLayerScreen")) return screen;
        try {
            var layers = (java.util.Stack<?>) screen.getClass().getField("guiLayers").get(screen);
            return layers.isEmpty() ? null : layers.peek();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Modonomicon screen stack", failure);
        }
    }

    public boolean overview(Minecraft mc, Object screen) {
        var current = visible(screen);
        if (!OccultGuide.DICTIONARY.isOpen(mc, current, version) || !retained(mc.player)) return false;
        if (!version.equals("1.20.1")) return true;
        // Fabric can paint the map before its unlock packet arrives. Clicking
        // the dark node at that point is correctly rejected by the publisher.
        try {
            var view = read(current, "getCurrentCategoryScreen");
            var target = find(read(read(view, "getCategory"), "getEntries"), entry).getValue();
            var state = target.getClass().getMethod("getEntryDisplayState", Player.class).invoke(target, mc.player);
            return (boolean) read(state, "isUnlocked");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read entry availability " + entry, failure);
        }
    }

    public boolean reader(Minecraft mc, Object screen) {
        screen = visible(screen);
        if (!OccultGuide.displayed(mc, screen, OccultGuide.intro(version)) || !retained(mc.player)) return false;
        try {
            return read(read(screen, "getEntry"), "getId").toString().equals(entry);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot identify entry " + entry, error);
        }
    }

    // Transform the published node's actual grid position through the current pan and zoom.
    public int[] node(Object overview) {
        try {
            var view = read(visible(overview), "getCurrentCategoryScreen");
            var target = find(read(read(view, "getCategory"), "getEntries"), entry).getValue();
            var zoomField = view.getClass().getDeclaredField("currentZoom");
            zoomField.setAccessible(true);
            float zoom = zoomField.getFloat(view);
            int x = (int) read(target, "getX"), y = (int) read(target, "getY");
            return new int[]{(int) ((30 * x + 15 + (float) read(view, "getXOffset")) * zoom),
                             (int) ((30 * y + 15 + (float) read(view, "getYOffset")) * zoom)};
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot locate " + entry, error);
        }
    }

    public void escape(Screen screen) {
        try {
            CreativeInput.key(screen, com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot leave " + book, error);
        }
    }
}
