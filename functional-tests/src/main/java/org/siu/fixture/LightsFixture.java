package org.siu.fixture;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Keep both runs on the same lamp and wait for the mod's real texture clock. */
public final class LightsFixture {
    public static final String TAB = "malisisswitchesreborn";
    public static final String QUERY = "industrial lamp";
    public static final String LAMP = TAB + ":industrial_lamp";
    private static final String COLOURS = "dev.mostlyharmless.malisisswitchesreborn.client.IndustrialLightCatalogueColours";
    private final AtomicInteger index;
    private int first;

    public LightsFixture() {
        try {
            var field = Class.forName(COLOURS).getDeclaredField("COLOUR_INDEX");
            field.setAccessible(true);
            index = (AtomicInteger) field.get(null);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public boolean outside() {
        try {
            return !(boolean) Class.forName(COLOURS).getMethod("isCatalogueRendering").invoke(null);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public boolean lamp(ItemStack stack) {
        return LAMP.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    public static boolean browser(String version) {
        return version.equals("1.21.1") || version.equals("26.1.2");
    }

    public static void prepare(ServerPlayer player, Item lamp) {
        player.getInventory().setItem(9, new ItemStack(lamp));
        player.inventoryMenu.broadcastFullState();
    }

    public void sample() { first = index.get(); }
    public boolean changed() { return first != index.get(); }
}
