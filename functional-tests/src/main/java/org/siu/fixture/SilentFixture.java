package org.siu.fixture;

import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Publisher-provided, fully populated book and the work switch shared by all alloy makers. */
public final class SilentFixture {
    public static final String BOOK = "silent-held-blueprint_book";
    public static final int PAGE = 1;
    public static final Set<String> MACHINES = Set.of("silent-metal_alloyer", "silent-alloy_forge",
            "silent-recrystallizer", "silent-refabricator", "silent-crude_mixer", "silent-super_mixer",
            "silent-paint_mixer");

    private SilentFixture() {}

    // Forge 8 sends the selected entity to the invoking player over Silent Lib's own packet.
    // Later jars still contain the screen but removed both the command and its packet.
    public static void nbt(HostedSteps steps, Runnable request, java.util.function.Supplier<?> current,
                           java.util.function.Consumer<String> capture) {
        class Viewer {
            Screen screen() { return (Screen) current.get(); }
            boolean visible() {
                return screen() != null && screen().getClass().getName()
                        .equals("net.silentchaos512.lib.client.gui.nbt.DisplayNBTScreen");
            }
            double offset() {
                return (double) WorkshopFixture.read(ConfiguredMenu.field(screen(), "displayList"), "getScrollAmount");
            }
        }
        var view = new Viewer();
        steps.add("nbt-entity", request, () -> view.visible() && view.offset() == 0,
                () -> capture.accept("nbt-entity"), 10);
        steps.add("nbt-scroll", () -> {
            Screen screen = view.screen();
            HostedInput.scroll(screen, "1.20.1", screen.width / 2., screen.height / 2., -4);
        }, () -> view.visible() && view.offset() > 0, () -> capture.accept("nbt-scroll"), 7);
        steps.add("nbt-close", () -> CreativeInput.tap(view.screen(),
                com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE, true), () -> {
            var player = Minecraft.getInstance().player;
            return current.get() == null && player.containerMenu == player.inventoryMenu
                    && player.inventoryMenu.getCarried().isEmpty();
        }, () -> {}, 6);
    }

    // 4.7.0 has two 27-slot storage items. The 5.x menu register is empty.
    public static String contents(String id) {
        return switch (id) {
            case "silentgems:flower_basket" -> "minecraft:poppy";
            case "silentgems:gem_bag" -> "minecraft:diamond";
            default -> null;
        };
    }

    // Iron Potato has a .desc translation but is a plain Item. SparklingBoneMealItem
    // actually extends the publisher's ItemWithFlavorText in all the 5.x releases.
    public static final String MEAL = "silentgems:sparkling_bone_meal";

    public static void seedFlavor(ServerPlayer player, Item sample) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(sample));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean flavor(Minecraft client) {
        for (var menu : BuiltInRegistries.MENU)
            if (BuiltInRegistries.MENU.getKey(menu).toString().startsWith("silentgems:"))
                throw new IllegalStateException("Review new Silent's Gems menu " + BuiltInRegistries.MENU.getKey(menu));
        var stack = client.player.getInventory().getItem(9);
        var description = Component.translatable("item.silentgems.sparkling_bone_meal.desc").getString();
        return description.equals("Grows glowroses when used on grass")
                && Screen.getTooltipFromItem(client, stack).stream()
                    .filter(line -> line.getStyle().isItalic() && line.getString().equals(description)).count() == 1;
    }

    public static int buttonX(String name) {
        return name.equals("silent-paint_mixer") ? 125 : 95;
    }

    public static boolean working(AbstractContainerMenu menu) {
        try {
            var getter = menu.getClass().getDeclaredMethod("getWorkEnabled");
            getter.setAccessible(true);
            return (boolean) getter.invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Silent Gear work mode", failure);
        }
    }

    public static ItemStack loaded(ItemStack book) {
        try {
            var item = book.getItem();
            return (ItemStack) item.getClass().getMethod("createdFullyLoadedBook").invoke(item);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare Blueprint Book", failure);
        }
    }

    public static void readLegacyBook(ItemStack book) {
        // The 3.x tooltip and opening constructor both migrate Inventory.Size.
        // Exercise a previously inspected original book as well as the fresh SIU case.
        try {
            book.getItem().getClass().getMethod("getInventory", ItemStack.class).invoke(book.getItem(), book);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Blueprint Book", failure);
        }
    }

    public static void requireBookSource(AbstractContainerMenu menu, ItemStack held) {
        try {
            var field = menu.getClass().getDeclaredField("bookSlot");
            field.setAccessible(true);
            int slot = field.getInt(menu);
            if (slot < 0 || menu.getSlot(slot).getItem() != held)
                throw new IllegalStateException("Publisher resolved an incorrect Blueprint Book owner at " + slot);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Blueprint Book source", failure);
        }
    }

    public static boolean selected(ItemStack book, String version) {
        try {
            var argument = version.startsWith("26.") ? Class.forName("net.minecraft.world.item.ItemInstance") : ItemStack.class;
            return (int) book.getItem().getClass().getMethod("getSelectedSlot", argument)
                    .invoke(null, book) == PAGE;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Blueprint Book selection", failure);
        }
    }
}
