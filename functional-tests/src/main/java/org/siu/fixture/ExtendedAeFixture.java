package org.siu.fixture;

import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Drive the same ExtendedAE controls in the original and hosted windows. */
public final class ExtendedAeFixture {
    private ExtendedAeFixture() {}

    public static boolean editing(Screen screen) {
        return screen.getClass().getName().equals("com.glodblock.github.extendedae.client.gui.subgui.WorkAreaConfig");
    }

    public static void openArea(Screen screen, BiConsumer<Integer, Integer> click) {
        action(screen, "gui.extendedae.vacuum_interface.set_work_area", click);
    }

    public static List<Integer> pages(String version) {
        return version.equals("1.20.1") ? List.of(1, 2, 0) : List.of(1, 2, 3, 0);
    }

    public static void changePage(Screen screen, String item, BiConsumer<Integer, Integer> click) {
        action(screen, "gui." + item.replace(':', '.') + ".change", click);
    }

    private static void action(Screen screen, String key, BiConsumer<Integer, Integer> click) {
        String label = Component.translatable(key).getString();
        var button = screen.children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(w -> w.getClass().getSimpleName().equals("ActionEPPButton")
                        && label.equals(w.getMessage().getString())).findFirst().orElseThrow();
        press(button, click);
    }

    public static void incrementX(Screen screen, BiConsumer<Integer, Integer> click) {
        // The lower row edits offsets. Its leftmost pair controls X.
        var arrows = screen.children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(w -> w.getClass().getSimpleName().equals("NumberButton"))
                .sorted(Comparator.comparingInt(AbstractWidget::getY).thenComparingInt(AbstractWidget::getX)).toList();
        if (arrows.size() != 12 || arrows.get(5).getY() >= arrows.get(6).getY()
                || arrows.get(6).getX() >= arrows.get(7).getX())
            throw new IllegalStateException("Work area needs six arrow pairs on two distinct rows");
        press(arrows.get(7), click);
    }

    public static void back(Screen screen, BiConsumer<Integer, Integer> click) {
        var tab = screen.children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(w -> w.getClass().getName().equals("appeng.client.gui.widgets.TabButton"))
                .findFirst().orElseThrow();
        press(tab, click);
    }

    private static void press(AbstractWidget button, BiConsumer<Integer, Integer> click) {
        if (!button.visible || !button.active || button.getWidth() <= 0 || button.getHeight() <= 0)
            throw new IllegalStateException("Unusable ExtendedAE button " + button);
        click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    public static void interfacePage(Screen screen, int page, BiConsumer<Integer, Integer> click) {
        try {
            var arrow = screen.getClass().getDeclaredField(page == 1 ? "nextPage" : "prePage");
            arrow.setAccessible(true);
            press((AbstractWidget) arrow.get(screen), click);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Extended Interface page button", failure);
        }
    }

    public static int page(Object menu) {
        try {
            return (int) menu.getClass().getMethod("getPage").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing ExtendedAE page", failure);
        }
    }

    public static void selectMatterBalls(Screen screen, BiConsumer<Integer, Integer> click) {
        var modes = screen.children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(w -> w.visible
                        && w.getClass().getSimpleName().equals("ActionEPPButton"))
                .sorted(Comparator.comparingInt(AbstractWidget::getX)).toList();
        if (modes.size() != 3) throw new IllegalStateException("Expected three Void Cell modes");
        press(modes.get(1), click);
    }

    public static boolean matterBalls(Object menu) {
        try {
            var mode = (Enum<?>) menu.getClass().getField("mode").get(menu);
            return mode != null && mode.name().equals("MATTER_BALLS");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Void Cell mode", failure);
        }
    }

    public static boolean offset(Object menuOrBlock, int x) {
        try {
            return new BlockPos(x, 0, 0).equals(menuOrBlock.getClass().getMethod("getOffset").invoke(menuOrBlock));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing vacuum offset", failure);
        }
    }
}
