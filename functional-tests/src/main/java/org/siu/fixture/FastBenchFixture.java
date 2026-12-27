package org.siu.fixture;

import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Test the live flag in memory without editing the player's config or inventing a replacement widget. */
public final class FastBenchFixture {
    private FastBenchFixture() {}

    /** Two logs, a blocked transfer, two nearly full destinations, then a normal empty one. */
    public static void prepare(SimpleContainer storage, AbstractContainerMenu grid, int pass) {
        if (pass == 0) {
            if (grid.getSlot(1).hasItem() || grid.getSlot(0).hasItem())
                throw new IllegalStateException("Occupied crafting grid");
            grid.getSlot(1).set(new ItemStack(Items.OAK_LOG, 2));
            for (int i = 0; i < storage.getContainerSize(); i++)
                if (storage.getItem(i).isEmpty()) storage.setItem(i, new ItemStack(Items.DIRT, 64));
        } else if (pass == 1) {
            int remaining = 2;
            for (int i = 0; i < storage.getContainerSize() && remaining > 0; i++) {
                if (!storage.getItem(i).is(Items.DIRT)) continue;
                storage.setItem(i, new ItemStack(Items.OAK_PLANKS, 62));
                remaining--;
            }
            if (remaining != 0) throw new IllegalStateException("Missing split destinations");
        } else {
            for (int i = 0; i < storage.getContainerSize(); i++)
                if (storage.getItem(i).is(Items.OAK_PLANKS) || storage.getItem(i).is(Items.DIRT))
                    storage.setItem(i, ItemStack.EMPTY);
        }
        grid.broadcastFullState();
    }

    public static boolean recipe(AbstractContainerMenu grid, AbstractContainerMenu destination,
                                 int logs, int planks, boolean fastbench) {
        var result = grid.getSlot(0);
        var input = grid.getSlot(1).getItem();
        if (fastbench != result.getClass().getName().equals("dev.shadowsoffire.fastbench.util.CraftResultSlotExt")
                || !grid.getCarried().isEmpty() || !destination.getCarried().isEmpty()
                || (logs == 0 ? result.hasItem() || !input.isEmpty()
                        : !result.getItem().is(Items.OAK_PLANKS) || result.getItem().getCount() != 4
                        || !input.is(Items.OAK_LOG) || input.getCount() != logs)) return false;
        int total = 0;
        for (int i = 0; i < 36; i++) {
            var stack = destination.getSlot(i).getItem();
            if (stack.isEmpty() && (logs == 2 || planks == 128)) return false;
            if (stack.is(Items.OAK_PLANKS)) total += stack.getCount();
        }
        return total == planks;
    }

    public static boolean hidden() {
        try {
            return Class.forName("dev.shadowsoffire.fastbench.FastBench").getField("removeBookButton").getBoolean(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    public static void hide(boolean value) {
        try {
            Class.forName("dev.shadowsoffire.fastbench.FastBench").getField("removeBookButton").setBoolean(null, value);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    /** The isolated profile uses the vanilla green book on a neutral panel. A dead button can still be drawn. */
    public static int greenPixels(Path capture, int x, int y, int guiWidth) {
        try {
            var image = ImageIO.read(capture.toFile());
            double scale = image.getWidth() / (double) guiWidth;
            int count = 0;
            for (int v = 2; v < 16; v++) {
                for (int u = 2; u < 18; u++) {
                    int rgb = image.getRGB((int) ((x + u + 0.5) * scale), (int) ((y + v + 0.5) * scale));
                    int green = (rgb >> 8) & 255;
                    if (green > Math.max((rgb >> 16) & 255, rgb & 255) + 20) count++;
                }
            }
            return count;
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read " + capture, failure);
        }
    }

    public static void assertNativeButton(Screen screen, boolean visible) {
        try {
            var matcher = Class.forName("dev.shadowsoffire.fastbench.ClientHandler")
                .getDeclaredMethod("isBookButton", ImageButton.class);
            matcher.setAccessible(true);
            int found = 0;
            for (var child : screen.children()) {
                if (child instanceof ImageButton button && Boolean.TRUE.equals(matcher.invoke(null, button))) {
                    if (button.visible != visible) throw new IllegalStateException("Unexpected native visibility " + screen);
                    found++;
                }
            }
            if (found != 1) throw new IllegalStateException("Expected one native recipe widget on " + screen + ", got " + found);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
