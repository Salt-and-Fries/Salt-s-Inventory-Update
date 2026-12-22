package org.siu.fixture;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** Keep both runs on the same lamp and wait for the mod's real texture clock. */
public final class LightsFixture {
    public static final String TAB = "malisisswitchesreborn";
    public static final String QUERY = "industrial lamp";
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

    public void search(Screen screen) {
        try {
            var type = Class.forName("net.minecraft.client.input.CharacterEvent");
            var event = type.getConstructor(int.class);
            var typed = screen.getClass().getMethod("charTyped", type);
            for (char ch : QUERY.toCharArray()) typed.invoke(screen, event.newInstance((int) ch));
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public boolean lamp(ItemStack stack) {
        return (TAB + ":industrial_lamp").equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }
    public void sample() { first = index.get(); }
    public boolean changed() { return first != index.get(); }
}
