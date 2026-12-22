package org.siu.fixture;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** ExpandedAE 1.4 reads GLFW's live Ctrl state rather than Minecraft's key event modifiers. */
public final class AePatternNameFixture {
    private static final String NAME = "Crusher feed";

    private AePatternNameFixture() {}

    private static Slot input(Object menu) throws ReflectiveOperationException {
        return ((Slot[]) menu.getClass().getMethod("getProcessingInputSlots").invoke(menu))[0];
    }

    public static void open(Object menu, Consumer<Slot> pick) {
        if (!"github-hosted".equals(System.getenv("RUNNER_ENVIRONMENT"))
                || !"true".equals(System.getenv("GITHUB_ACTIONS"))
                || System.getenv("DISPLAY") == null)
            throw new IllegalStateException("Physical modifiers require the isolated hosted display");
        try {
            var slot = input(menu);
            if (!slot.hasItem() || !slot.isActive()) throw new IllegalStateException("No first processing input");
            var poll = Class.forName("org.lwjgl.glfw.GLFW").getMethod("glfwPollEvents");
            var down = Class.forName("lu.kolja.expandedae.api.misc.KeybindUtil").getMethod("isCtrlDown");
            var robot = new Robot();
            try {
                robot.keyPress(KeyEvent.VK_CONTROL);
                robot.waitForIdle();
                poll.invoke(null);
                if (!(boolean) down.invoke(null)) throw new IllegalStateException("GLFW did not receive Ctrl");
                pick.accept(slot);
            } finally {
                robot.keyRelease(KeyEvent.VK_CONTROL);
                robot.waitForIdle();
                poll.invoke(null);
            }
            if ((boolean) down.invoke(null)) throw new IllegalStateException("Ctrl still pressed");
        } catch (AWTException | ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot activate the ExpandedAE naming shortcut", failure);
        }
    }

    public static boolean editing(Screen screen) {
        return screen.getClass().getName().equals("lu.kolja.expandedae.screen.SetProcessingPatternNameScreen");
    }

    public static void edit(Screen screen) {
        var field = screen.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast)
                .filter(box -> box.visible && box.active).findFirst().orElseThrow();
        if (!field.getValue().equals(new ItemStack(Items.RAW_IRON).getHoverName().getString()))
            throw new IllegalStateException("Wrong item in name editor");
        field.setValue(NAME);
    }

    public static void confirm(Screen screen, BiConsumer<Integer, Integer> click) {
        String label = Component.translatable("gui.ae2.Set").getString();
        var button = screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(w -> w.visible && w.active && label.equals(w.getMessage().getString())).findFirst().orElseThrow();
        click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    public static boolean renamed(Object menu) {
        try {
            var generic = Class.forName("appeng.api.stacks.GenericStack");
            var stack = generic.getMethod("fromItemStack", ItemStack.class).invoke(null, input(menu).getItem());
            if (stack == null || (long) generic.getMethod("amount").invoke(stack) != 3) return false;
            var key = generic.getMethod("what").invoke(stack);
            var value = (ItemStack) key.getClass().getMethod("toStack").invoke(key);
            return value.is(Items.RAW_IRON) && NAME.equals(value.getHoverName().getString());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot verify named pattern", failure);
        }
    }
}
