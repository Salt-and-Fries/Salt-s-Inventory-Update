package org.siu.fixture;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;

/** Read the provider's state independently of any desktop code in both section captures. */
public final class CreativeSectionsFixture {
    private static final String BASE = "net.mcexpanded.fancytabsections.";

    public static CreativeModeTab tab(String namespace) {
        String id = namespace + ":" + namespace;
        var registry = BuiltInRegistries.CREATIVE_MODE_TAB;
        return registry.stream().filter(tab -> id.equals(String.valueOf(registry.getKey(tab)))).findFirst().orElseThrow();
    }

    public static List<?> sections(String namespace) {
        try {
            return (List<?>) Class.forName(BASE + "FancyTabSections").getMethod("getSections", CreativeModeTab.class)
                .invoke(null, tab(namespace));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    public static int row(int index) { return (int) read("getRowForSection", index); }
    public static boolean collapsed(int index) { return (boolean) read("isCollapsed", index); }

    private static Object read(String name, int index) {
        try {
            return Class.forName(BASE + "FTSInternal").getMethod(name, Class.forName(BASE + "Section.Section"))
                .invoke(null, sections("starcatcher").get(index));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    public static boolean indexExpanded() {
        try {
            var option = Class.forName(BASE + "FTSConfig").getField("INDEX_EXPANDED").get(null);
            return (boolean) option.getClass().getMethod("get").invoke(option);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
