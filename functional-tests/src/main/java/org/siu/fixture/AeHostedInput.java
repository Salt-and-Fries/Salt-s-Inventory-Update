package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

/** Real modifier state on the hosted display and temporary bindings for unbound controls. */
final class AeHostedInput {
    private AeHostedInput() {}

    @FunctionalInterface
    interface Action {
        void run() throws ReflectiveOperationException;
    }

    static void click(KeyMapping mapping, Action consume) throws ReflectiveOperationException {
        var previous = (InputConstants.Key) KeyMapping.class.getMethod("getKey").invoke(mapping);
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

    static void modified(String modifier, Action action) {
        if (!"github-hosted".equals(System.getenv("RUNNER_ENVIRONMENT"))
                || !"true".equals(System.getenv("GITHUB_ACTIONS"))
                || System.getenv("DISPLAY") == null)
            throw new IllegalStateException("Physical modifiers require the isolated hosted display");
        try {
            var glfw = Class.forName("org.lwjgl.glfw.GLFW");
            var poll = glfw.getMethod("glfwPollEvents");
            try (var control = Modifier.open(glfw, modifier)) {
                try {
                    control.set(true);
                    poll.invoke(null);
                    action.run();
                } finally {
                    control.set(false);
                    poll.invoke(null);
                }
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot use " + modifier + " on the hosted display", failure);
        }
    }

    // XTest installs extension hooks on the connection it uses. Own that
    // connection and close it while Xtst is still loaded. Never install its
    // callbacks on the display GLFW closes during JVM shutdown.
    private record Modifier(Object display, int scan, Object event, Object sync, Object closeDisplay)
            implements AutoCloseable {
        static Modifier open(Class<?> glfw, String modifier) throws ReflectiveOperationException {
            var library = Class.forName("com.sun.jna.NativeLibrary");
            var instance = library.getMethod("getInstance", String.class);
            var function = library.getMethod("getFunction", String.class);
            int key = glfw.getField("GLFW_KEY_LEFT_" + modifier).getInt(null);
            int scan = (int) glfw.getMethod("glfwGetKeyScancode", int.class).invoke(null, key);
            if (scan < 0) throw new IllegalStateException("Missing hosted modifier key");
            var x11 = instance.invoke(null, "X11");
            var event = function.invoke(instance.invoke(null, "Xtst"), "XTestFakeKeyEvent");
            var sync = function.invoke(x11, "XSync");
            var close = function.invoke(x11, "XCloseDisplay");
            var open = function.invoke(x11, "XOpenDisplay");
            var display = Class.forName("com.sun.jna.Function").getMethod("invokePointer", Object[].class)
                    .invoke(open, (Object) new Object[] {null});
            if (display == null) throw new IllegalStateException("Missing hosted X11 display");
            return new Modifier(display, scan, event, sync, close);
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
