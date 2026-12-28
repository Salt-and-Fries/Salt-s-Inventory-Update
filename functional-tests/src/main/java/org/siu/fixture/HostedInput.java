package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Real modifier state on the hosted display and temporary bindings for unbound controls. */
public final class HostedInput {
    private HostedInput() {}

    public static void holdForPlacement(ServerPlayer player, BlockPos pos, Item controller) {
        player.level().setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(controller));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean aimedForPlacement(BlockPos pos, Item controller) {
        var mc = Minecraft.getInstance();
        if (!mc.player.getMainHandItem().is(controller)) return false;
        aim(mc, Vec3.atBottomCenterOf(pos).add(0, -0.05, 0));
        return mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(pos.below())
                && hit.getBlockPos().relative(hit.getDirection()).equals(pos);
    }

    public static Button respawn(Object screen) {
        if (!(screen instanceof DeathScreen death)) return null;
        String label = Component.translatable("deathScreen.respawn").getString();
        return death.children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(button -> button.active && button.visible && button.getMessage().getString().equals(label))
                .findFirst().orElse(null);
    }

    public static void revive(Screen screen, String version) {
        var button = respawn(screen);
        click(screen, version, button.getX() + 5, button.getY() + 5);
    }

    public static void interact(Minecraft mc, int id, String version) {
        var entity = mc.level.getEntity(id);
        var mode = mc.gameMode;
        try {
            if (version.startsWith("26.")) mode.getClass()
                .getMethod("interact", Player.class, Entity.class, EntityHitResult.class, InteractionHand.class)
                .invoke(mode, mc.player, entity, new EntityHitResult(entity), InteractionHand.MAIN_HAND);
            else ObserverNames.method(mode.getClass(), "interact", Player.class, Entity.class, InteractionHand.class)
                .invoke(mode, mc.player, entity, InteractionHand.MAIN_HAND);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot interact with entity " + id, failure);
        }
    }

    public static BlockHitResult hit(Minecraft mc, BlockPos pos) {
        // The Forge engineering table is hollow at the center. Extend the
        // player's sightline into the model so the ray can reach its base.
        var eye = mc.player.getEyePosition();
        var end = Vec3.atCenterOf(pos);
        var hit = mc.level.clip(new ClipContext(eye, end.add(end.subtract(eye).scale(0.3)),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals(pos))
            throw new IllegalStateException("Missed " + mc.level.getBlockState(pos) + " at " + pos + " from " + eye);
        return hit;
    }

    /** Aim at a visible piece of the actual outline for thin panels and floor addons. */
    public static BlockHitResult outlineHit(Minecraft mc, BlockPos pos) {
        var eye = mc.player.getEyePosition();
        for (var box : mc.level.getBlockState(pos).getShape(mc.level, pos).toAabbs()) {
            var point = Vec3.atLowerCornerOf(pos).add(box.getCenter());
            var hit = mc.level.clip(new ClipContext(eye, point, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)) return hit;
        }
        throw new IllegalStateException("No line of sight to " + mc.level.getBlockState(pos) + " at " + pos);
    }

    public static void aim(Minecraft mc, Vec3 target) {
        // Drawers and older Pipez releases raycast from the server player's view.
        var delta = target.subtract(mc.player.getEyePosition());
        mc.player.setYRot((float) Math.toDegrees(Math.atan2(-delta.x, delta.z)));
        mc.player.setXRot((float) -Math.toDegrees(Math.atan2(delta.y, delta.horizontalDistance())));
    }

    /** Scroll one notch in the world through the game's normal mouse callback. */
    public static void wheel(Minecraft mc, String version) {
        try {
            var mouse = mc.mouseHandler;
            String getter = CreativeInput.classic(version) ? "getWindow" : "handle";
            long window = (long) ObserverNames.method(mc.getWindow().getClass(), getter).invoke(mc.getWindow());
            var scroll = ObserverNames.declaredMethod(mouse.getClass(), "onScroll", long.class, double.class, double.class);
            scroll.setAccessible(true);
            scroll.invoke(mouse, window, 0.0, -1.0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot scroll the hosted mouse", failure);
        }
    }

    static void rightClickHud(Minecraft mc, String version, double x, double y) {
        windowButton(mc, version, x, y, InputConstants.MOUSE_BUTTON_RIGHT);
    }

    /** Route the click through the loader's input hooks as well as the current screen. */
    public static void clickWindow(Minecraft mc, String version, double x, double y) {
        windowButton(mc, version, x, y, InputConstants.MOUSE_BUTTON_LEFT);
    }

    static void middleClick(Minecraft mc, String version) {
        windowButton(mc, version, mc.getWindow().getGuiScaledWidth() / 2., mc.getWindow().getGuiScaledHeight() / 2., 2);
    }

    static long moveWindow(Minecraft mc, String version, double x, double y) {
        try {
            var mouse = mc.mouseHandler;
            var window = mc.getWindow();
            boolean classic = CreativeInput.classic(version);
            long handle = (long) ObserverNames.method(window.getClass(), classic ? "getWindow" : "handle").invoke(window);
            var move = ObserverNames.declaredMethod(mouse.getClass(), "onMove", long.class, double.class, double.class);
            move.setAccessible(true);
            move.invoke(mouse, handle, x * window.getScreenWidth() / window.getGuiScaledWidth(),
                    y * window.getScreenHeight() / window.getGuiScaledHeight());
            return handle;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot move window pointer", e); }
    }

    public static void windowButton(Minecraft mc, String version, double x, double y, int button) {
        try {
            var mouse = mc.mouseHandler;
            long handle = moveWindow(mc, version, x, y);
            if (CreativeInput.classic(version)) {
                var press = ObserverNames.declaredMethod(mouse.getClass(), "onPress", long.class, int.class, int.class, int.class);
                press.setAccessible(true);
                press.invoke(mouse, handle, button, 1, 0);
                press.invoke(mouse, handle, button, 0, 0);
            } else {
                var info = Class.forName(ObserverNames.type("net.minecraft.client.input.MouseButtonInfo"));
                var event = info.getConstructor(int.class, int.class).newInstance(button, 0);
                var press = ObserverNames.declaredMethod(mouse.getClass(), "onButton", long.class, info, int.class);
                press.setAccessible(true);
                press.invoke(mouse, handle, event, 1);
                press.invoke(mouse, handle, event, 0);
            }
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot deliver window click", e); }
    }

    public static void shiftClick(Screen screen, String version, double x, double y) {
        shiftButton(screen, version, x, y, InputConstants.MOUSE_BUTTON_LEFT);
    }

    public static void scroll(Screen screen, String version, double x, double y, double delta) {
        try {
            if (version.equals("1.20.1"))
                ObserverNames.method(Screen.class, "mouseScrolled", double.class, double.class, double.class)
                        .invoke(screen, x, y, delta);
            else ObserverNames.method(Screen.class, "mouseScrolled", double.class, double.class, double.class, double.class)
                    .invoke(screen, x, y, 0D, delta);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot scroll " + screen.getClass().getName(), error);
        }
    }

    public static void altClick(Screen screen, String version, double x, double y) {
        // The two Cooking pack releases use GLFW. One reads the key, the other reads the event.
        modified("ALT", button(screen, version, x, y, InputConstants.MOUSE_BUTTON_LEFT, 4));
    }

    public static void click(Screen screen, String version, double x, double y) {
        click(screen, version, x, y, InputConstants.MOUSE_BUTTON_LEFT);
    }

    static void click(Screen screen, String version, double x, double y, int mouseButton) {
        try {
            button(screen, version, x, y, mouseButton, 0).run();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot click a native control", failure);
        }
    }

    private static Action button(Screen screen, String version, double x, double y, int mouseButton, int modifiers) {
        return () -> {
            screen.mouseMoved(x, y);
            transition(screen, version, x, y, mouseButton, modifiers, true);
            transition(screen, version, x, y, mouseButton, modifiers, false);
        };
    }

    /** One continuous primary-button gesture, including release when a movement handler fails. */
    public static void drag(Screen screen, String version, double x, double y, double endX, double endY) {
        drag(screen, version, x, y, endX, endY, false);
    }

    /** Some editors acquire the piece under the first drag event, not under the press. */
    public static void dragFromItem(Screen screen, String version, double x, double y, double endX, double endY) {
        drag(screen, version, x, y, endX, endY, true);
    }

    private static void drag(Screen screen, String version, double x, double y, double endX, double endY, boolean pick) {
        int left = InputConstants.MOUSE_BUTTON_LEFT;
        try {
            transition(screen, version, x, y, left, 0, true);
            try {
                if (version.equals("1.20.1") || version.equals("1.21.1")) {
                    var move = ObserverNames.method(Screen.class, "mouseDragged", double.class, double.class, int.class, double.class, double.class);
                    if (pick) move.invoke(screen, ++x, y, left, 1d, 0d);
                    move.invoke(screen, endX, endY, left, endX - x, endY - y);
                } else {
                    var info = Class.forName(ObserverNames.type("net.minecraft.client.input.MouseButtonInfo"));
                    var button = info.getConstructor(int.class, int.class).newInstance(left, 0);
                    var event = Class.forName(ObserverNames.type("net.minecraft.client.input.MouseButtonEvent"));
                    var point = event.getConstructor(double.class, double.class, info);
                    var move = ObserverNames.method(Screen.class, "mouseDragged", event, double.class, double.class);
                    if (pick) move.invoke(screen, point.newInstance(++x, y, button), 1d, 0d);
                    move.invoke(screen, point.newInstance(endX, endY, button), endX - x, endY - y);
                }
            } finally {
                transition(screen, version, endX, endY, left, 0, false);
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot drag on " + screen.getClass().getName(), error);
        }
    }

    static void transition(Screen screen, String version, double x, double y, int mouseButton, int modifiers,
                           boolean down) throws ReflectiveOperationException {
        if (version.equals("1.20.1") || version.equals("1.21.1")) {
            ObserverNames.method(Screen.class, down ? "mouseClicked" : "mouseReleased", double.class, double.class, int.class)
                    .invoke(screen, x, y, mouseButton);
            return;
        }
        // Modern vanilla checks modifiers carried by the mouse event, while
        // native mod controls can still query the physical Shift key.
        var info = Class.forName(ObserverNames.type("net.minecraft.client.input.MouseButtonInfo"));
        var type = Class.forName(ObserverNames.type("net.minecraft.client.input.MouseButtonEvent"));
        var button = info.getConstructor(int.class, int.class).newInstance(mouseButton, modifiers);
        var event = type.getConstructor(double.class, double.class, info).newInstance(x, y, button);
        if (down) ObserverNames.method(Screen.class, "mouseClicked", type, boolean.class).invoke(screen, event, false);
        else ObserverNames.method(Screen.class, "mouseReleased", type).invoke(screen, event);
    }

    public static void shiftButton(Screen screen, String version, double x, double y, int mouseButton) {
        Action click = button(screen, version, x, y, mouseButton, 1);
        if (!version.equals("26.3")) {
            modified("SHIFT", click);
            return;
        }
        requireHostedDisplay();
        try {
            // 26.3 uses SDL_GetKeyboardState for native modifier checks.
            // Pump the X11 key transitions without consuming queued events.
            withKey(null, 0, click);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot use SDL Shift on the hosted display", failure);
        }
    }

    @FunctionalInterface
    interface Action {
        void run() throws ReflectiveOperationException;
    }

    /** Forge exposes the active key directly. Vanilla and Fabric expose its serialized binding. */
    static InputConstants.Key key(KeyMapping mapping) throws ReflectiveOperationException {
        try {
            return (InputConstants.Key) KeyMapping.class.getMethod("getKey").invoke(mapping);
        } catch (NoSuchMethodException vanilla) {
            return InputConstants.getKey(mapping.saveString());
        }
    }

    static void click(KeyMapping mapping, Action consume) throws ReflectiveOperationException {
        var previous = key(mapping);
        var temporary = InputConstants.getKey("key.keyboard.f23");
        try {
            mapping.setKey(temporary);
            KeyMapping.resetMapping();
            KeyMapping.click(temporary);
            consume.run();
        } finally {
            mapping.setKey(previous);
            KeyMapping.resetMapping();
        }
    }

    /** An oωo component can temporarily hide a slot without changing its item or index. */
    public static void disableFirstSlot(Minecraft client, boolean disabled) {
        var slot = client.player.inventoryMenu.getSlot(9);
        try {
            Class.forName("io.wispforest.owo.util.pond.OwoSlotExtension")
                    .getMethod("owo$setDisabledOverride", boolean.class).invoke(slot, disabled);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot change oωo slot state", error);
        }
        if (slot.isActive() == disabled) throw new IllegalStateException("Slot override did not take effect");
    }

    static void requireHostedDisplay() {
        if (!"github-hosted".equals(System.getenv("RUNNER_ENVIRONMENT"))
                || !"true".equals(System.getenv("GITHUB_ACTIONS"))
                || System.getenv("DISPLAY") == null)
            throw new IllegalStateException("Physical keys require the isolated hosted display");
    }

    /** Exercise the configured binding through the game's normal key event handlers. */
    static void press(KeyMapping mapping) throws ReflectiveOperationException {
        requireHostedDisplay();
        var key = key(mapping);
        if (CreativeInput.sdlKeys()) withKey(null, sdlSymbol(key.getValue()), () -> {});
        else withKey(Class.forName("org.lwjgl.glfw.GLFW"), key.getValue(), () -> {});
    }

    private static int sdlSymbol(int scan) throws ReflectiveOperationException {
        if (scan == InputConstants.KEY_LSHIFT) return 0xffe1;
        if (scan == InputConstants.KEY_LALT) return 0xffe9;
        // SDL_SCANCODE_F1 .. F12 and XK_F1 .. F12 both increase in key order.
        if (scan >= 58 && scan <= 69) return 0xffbe + scan - 58;
        // SDL_SCANCODE_KP_1 .. KP_0 are sequential. X11 starts with XK_KP_0.
        if (scan >= 89 && scan <= 98) return 0xffb0 + (scan - 88) % 10;
        // Printable ASCII keycodes (including the chat key) are also X11 keysyms.
        int symbol = CreativeInput.sdlCode(scan);
        if (symbol < 32 || symbol > 126) throw new IllegalArgumentException("No X11 keysym for scancode " + scan);
        return symbol;
    }

    private static void withKey(Class<?> glfw, int key, Action action) throws ReflectiveOperationException {
        var poll = glfw == null ? Class.forName("org.lwjgl.sdl.SDLEvents").getMethod("SDL_PumpEvents")
                : glfw.getMethod("glfwPollEvents");
        try (var control = Modifier.open(glfw, key)) {
            try {
                control.set(true);
                poll.invoke(null);
                action.run();
            } finally {
                control.set(false);
                poll.invoke(null);
            }
        }
    }

    /** Hold or release an existing binding across a hosted capture. */
    static void hold(KeyMapping mapping, boolean down) throws ReflectiveOperationException {
        var key = key(mapping);
        hold(key.getValue(), down);
    }

    static void hold(int key, boolean down) throws ReflectiveOperationException {
        requireHostedDisplay();
        if (CreativeInput.sdlKeys()) {
            try (var control = Modifier.open(null, sdlSymbol(key))) {
                control.set(down);
                Class.forName("org.lwjgl.sdl.SDLEvents").getMethod("SDL_PumpEvents").invoke(null);
            }
            return;
        }
        var glfw = Class.forName("org.lwjgl.glfw.GLFW");
        try (var control = Modifier.open(glfw, key)) {
            control.set(down);
            glfw.getMethod("glfwPollEvents").invoke(null);
        }
    }

    /** Hold across native input ticks on SDL, where GLFW polling does not exist. */
    public static void shift(boolean down) {
        requireHostedDisplay();
        try (var shift = Modifier.open(null, 0)) {
            shift.set(down);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change hosted Shift state", failure);
        }
    }

    public static void control(String version, Runnable action) {
        if (!version.equals("26.3")) {
            modified("CONTROL", action::run);
            return;
        }
        requireHostedDisplay();
        try {
            withKey(null, 0xffe3, action::run); // XK_Control_L
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot send hosted Control gesture", failure);
        }
    }

    static void modified(String modifier, Action action) {
        requireHostedDisplay();
        try {
            var glfw = Class.forName("org.lwjgl.glfw.GLFW");
            withKey(glfw, glfw.getField("GLFW_KEY_LEFT_" + modifier).getInt(null), action);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot use " + modifier + " on the hosted display", failure);
        }
    }

    // XTest installs extension hooks on the connection it uses. Own that
    // connection and close it while Xtst is still loaded. Never install its
    // callbacks on the display GLFW closes during JVM shutdown.
    private record Modifier(Object display, int scan, Object event, Object sync, Object closeDisplay)
            implements AutoCloseable {
        static Modifier open(Class<?> glfw, int key) throws ReflectiveOperationException {
            var library = Class.forName("com.sun.jna.NativeLibrary");
            var instance = library.getMethod("getInstance", String.class);
            var function = library.getMethod("getFunction", String.class);
            int scan = 0;
            var x11 = instance.invoke(null, "X11");
            var event = function.invoke(instance.invoke(null, "Xtst"), "XTestFakeKeyEvent");
            var sync = function.invoke(x11, "XSync");
            var close = function.invoke(x11, "XCloseDisplay");
            var open = function.invoke(x11, "XOpenDisplay");
            var display = Class.forName("com.sun.jna.Function").getMethod("invokePointer", Object[].class)
                    .invoke(open, (Object) new Object[] {null});
            if (display == null) throw new IllegalStateException("Missing hosted X11 display");
            try {
                if (glfw != null) {
                    scan = (int) glfw.getMethod("glfwGetKeyScancode", int.class).invoke(null, key);
                } else {
                    // Default to XK_Shift_L. Resolve the actual X11 keycode on the hosted display.
                    var lookup = function.invoke(x11, "XKeysymToKeycode");
                    scan = (int) Class.forName("com.sun.jna.Function").getMethod("invokeInt", Object[].class)
                        .invoke(lookup, (Object) new Object[] {display, key == 0 ? 0xffe1L : (long) key});
                }
                if (scan <= 0) throw new IllegalStateException("Missing hosted modifier key");
                return new Modifier(display, scan, event, sync, close);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                new Modifier(display, scan, event, sync, close).close();
                throw failure;
            }
        }

        void set(boolean down) throws ReflectiveOperationException {
            var invoke = Class.forName("com.sun.jna.Function").getMethod("invokeInt", Object[].class);
            if ((int) invoke.invoke(event, (Object) new Object[] {display, scan, down ? 1 : 0, 0L}) == 0)
                throw new IllegalStateException("Hosted X server rejected modifier event");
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
}
