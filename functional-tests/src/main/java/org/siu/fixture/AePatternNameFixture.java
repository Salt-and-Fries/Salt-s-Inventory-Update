package org.siu.fixture;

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

    // XTest installs extension hooks on the connection it uses. Own that
    // connection and close it while Xtst is still loaded. Never install its
    // callbacks on the display GLFW closes during JVM shutdown.
    private record Control(Object display, int scan, Object event, Object sync, Object closeDisplay)
            implements AutoCloseable {
        static Control open(Class<?> glfw) throws ReflectiveOperationException {
            var library = Class.forName("com.sun.jna.NativeLibrary");
            var instance = library.getMethod("getInstance", String.class);
            var function = library.getMethod("getFunction", String.class);
            int key = glfw.getField("GLFW_KEY_LEFT_CONTROL").getInt(null);
            int scan = (int) glfw.getMethod("glfwGetKeyScancode", int.class).invoke(null, key);
            if (scan < 0) throw new IllegalStateException("Missing hosted control key");
            var x11 = instance.invoke(null, "X11");
            var event = function.invoke(instance.invoke(null, "Xtst"), "XTestFakeKeyEvent");
            var sync = function.invoke(x11, "XSync");
            var close = function.invoke(x11, "XCloseDisplay");
            var open = function.invoke(x11, "XOpenDisplay");
            var display = Class.forName("com.sun.jna.Function").getMethod("invokePointer", Object[].class)
                    .invoke(open, (Object) new Object[] {null});
            if (display == null) throw new IllegalStateException("Missing hosted X11 display");
            return new Control(display, scan, event, sync, close);
        }

        void set(boolean down) throws ReflectiveOperationException {
            var invoke = Class.forName("com.sun.jna.Function").getMethod("invokeInt", Object[].class);
            if ((int) invoke.invoke(event, (Object) new Object[] {display, scan, down ? 1 : 0, 0L}) == 0)
                throw new IllegalStateException("Hosted X server rejected Ctrl event");
            invoke.invoke(sync, (Object) new Object[] {display, 0});
        }

        @Override
        public void close() throws ReflectiveOperationException {
            try {
                Class.forName("com.sun.jna.Function").getMethod("invokeInt", Object[].class)
                        .invoke(closeDisplay, (Object) new Object[] {display});
            } finally {
                java.lang.ref.Reference.reachabilityFence(event);
            }
        }
    }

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
            var glfw = Class.forName("org.lwjgl.glfw.GLFW");
            var poll = glfw.getMethod("glfwPollEvents");
            var down = Class.forName("lu.kolja.expandedae.api.misc.KeybindUtil").getMethod("isCtrlDown");
            try (var control = Control.open(glfw)) {
                try {
                    control.set(true);
                    poll.invoke(null);
                    if (!(boolean) down.invoke(null)) throw new IllegalStateException("GLFW did not receive Ctrl");
                    pick.accept(slot);
                } finally {
                    control.set(false);
                    poll.invoke(null);
                }
            }
            if ((boolean) down.invoke(null)) throw new IllegalStateException("Ctrl still pressed");
        } catch (ReflectiveOperationException failure) {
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
