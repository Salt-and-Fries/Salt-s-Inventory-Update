package org.siu.fixture;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;

/** Detect a new live menu or a previously unused machine becoming available. */
public final class EnviroFixture {
    private EnviroFixture() {}

    /** Both controller dialogs expose their Back button relative to the native panel. */
    public static void back(Screen screen, String version) {
        try {
            var field = screen.getClass().getDeclaredField("back");
            field.setAccessible(true);
            var button = field.get(screen);
            int x = (int) button.getClass().getMethod("getActualX").invoke(button);
            int y = (int) button.getClass().getMethod("getActualY").invoke(button);
            HostedInput.click(screen, version, x + 6, y + 6);
        } catch (ReflectiveOperationException cause) {
            throw new IllegalStateException("Cannot locate the Void Miner Back button", cause);
        }
    }

    public static void checkRegistry() {
        var menus = BuiltInRegistries.MENU.keySet().stream().map(Object::toString)
                .filter(id -> id.startsWith("envirocore:") || id.startsWith("envirotech:") || id.startsWith("valkyrielib:"))
                .collect(Collectors.toSet());
        if (!menus.equals(Set.of("envirocore:assembler", "envirocore:lens_grinder", "envirocore:memory_programmer",
                "envirocore:rgb_controller", "envirotech:void_miner", "valkyrielib:info_tablet")))
            throw new IllegalStateException("Unexpected Environmental menu set " + menus);
        var absent = Set.of("envirocore:crusher", "envirocore:crystallizer", "envirocore:solar_distiller");
        if (BuiltInRegistries.BLOCK.keySet().stream().map(Object::toString).anyMatch(absent::contains))
            throw new IllegalStateException("An additional Environmental machine needs route coverage");
    }
}
