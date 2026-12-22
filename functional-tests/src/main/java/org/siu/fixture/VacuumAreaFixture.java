package org.siu.fixture;

import java.util.Comparator;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Drive the same ExtendedAE work-area controls in the original and hosted windows. */
public final class VacuumAreaFixture {
    private VacuumAreaFixture() {}

    public static boolean editing(Screen screen) {
        return screen.getClass().getName().equals("com.glodblock.github.extendedae.client.gui.subgui.WorkAreaConfig");
    }

    public static void open(Screen screen, BiConsumer<Integer, Integer> click) {
        String label = Component.translatable("gui.extendedae.vacuum_interface.set_work_area").getString();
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
            throw new IllegalStateException("Unusable work area button " + button);
        click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    public static boolean offset(Object menuOrBlock, int x) {
        try {
            return new BlockPos(x, 0, 0).equals(menuOrBlock.getClass().getMethod("getOffset").invoke(menuOrBlock));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing vacuum offset", failure);
        }
    }
}
