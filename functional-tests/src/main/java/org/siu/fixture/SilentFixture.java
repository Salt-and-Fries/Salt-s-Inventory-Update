package org.siu.fixture;

import java.util.Set;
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
