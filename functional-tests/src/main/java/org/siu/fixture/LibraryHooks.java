package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/** Real MonoLib commands, PolyLib controls and CorgiLib screen-init listeners. */
public final class LibraryHooks {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final boolean fabric;
    private final Consumer<Supplier<AbstractWidget>> desktopProbe;
    private final Supplier<?> active;
    private final Consumer<Screen> show;

    public LibraryHooks(String version, boolean fabric, Consumer<Supplier<AbstractWidget>> desktopProbe,
                        Supplier<?> active, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.desktopProbe = desktopProbe;
        this.active = active;
        this.show = show;
    }

    public void schedule(HostedSteps steps, Consumer<String> capture, BiConsumer<Integer, Integer> pointer, Runnable resize) {
        if (!version.equals("26.2")) mono(steps, capture);
        new Panel().schedule(steps, capture, pointer);
        if (version.startsWith("26.")) new ShatterSettings(version, this::screen, show).schedule(steps, capture);
        if (version.startsWith("1.")) new Announcements().schedule(steps, capture, resize);
    }

    private Screen screen() { return (Screen) active.get(); }
    private void escape() { CreativeInput.tap(screen(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version)); }

    private void mono(HostedSteps steps, Consumer<String> capture) {
        String item = "minecraft:diamond";
        var data = new PackChat(version, "mono-query", "monolib", "/monolib data main_hand item_id",
                message -> message.<Boolean>visit((style, text) -> item.equals(text) && copyAction(style, item)
                        ? Optional.of(true) : Optional.empty(), Style.EMPTY).orElse(false));
        steps.add("mono-held", () -> {
            var server = mc.getSingleplayerServer();
            server.execute(() -> server.getCommands().performPrefixedCommand(
                    server.createCommandSourceStack().withSuppressedOutput(),
                    "item replace entity @a weapon.mainhand with " + item));
        }, () -> BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).toString().equals(item), () -> {}, 6);
        steps.add("mono-chat", () -> PackChat.open(mc), () -> data.ready(active.get(), false), () -> {}, 5);
        steps.add("mono-query", () -> data.type(active.get()), () -> data.ready(active.get(), true),
                () -> capture.accept("mono-query"), 5);
        steps.add("mono-copy", () -> data.submit(mc, active.get()), () -> active.get() == null && data.answered(mc),
                () -> {}, 5);
        steps.add("mono-reply", () -> PackChat.open(mc), () -> data.ready(active.get(), false),
                () -> capture.accept("mono-reply"), 6);
        if (!version.equals("1.21.11")) {
            var setting = new PackChat(version, "mono-setting", "monolib", "/monolib config get debug",
                    Component.literal("Value debug is false"));
            steps.add("mono-setting", () -> setting.type(active.get()), () -> setting.ready(active.get(), true),
                    () -> capture.accept("mono-setting"), 6);
            steps.add("mono-default", () -> setting.submit(mc, active.get()),
                    () -> active.get() == null && setting.answered(mc), () -> {}, 5);
        }
        steps.add("mono-close", () -> { if (version.equals("1.21.11")) escape(); },
                () -> active.get() == null, () -> {}, 6);
    }

    // Inspect the real reply without replacing the hosted runner's clipboard.
    private boolean copyAction(Style style, String expected) {
        var click = style.getClickEvent();
        if (click == null) return false;
        try {
            boolean classic = CreativeInput.classic(version);
            var action = (Enum<?>) click.getClass().getMethod(classic ? "getAction" : "action").invoke(click);
            return action.name().equals("COPY_TO_CLIPBOARD")
                    && expected.equals(click.getClass().getMethod(classic ? "getValue" : "value").invoke(click));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read MonoLib's copy action", failure);
        }
    }

    /** QA owns the label and callback. PolyLib owns layout, hover, tooltip, skin, activation and close. */
    private final class Panel {
        private static final String ROOT = "net.creeperhost.polylib.client.";
        private static final String GUI = ROOT + "modulargui.";
        private static final String ID = "siu_fixture";
        private Object button;
        private int clicks, tooltips;
        private int x, y;

        void schedule(HostedSteps steps, Consumer<String> capture, BiConsumer<Integer, Integer> pointer) {
            steps.add("poly-editor", () -> {
                show.accept(create());
                pointer.accept(14, 14);
            }, () -> button != null && screen() != null && screen().getClass().getName().equals(GUI + "ModularGuiScreen"),
                    () -> capture.accept("poly-editor"), 10);
            UiParticles particles = new UiParticles(version);
            if (!version.equals("1.20.1")) {
                steps.add("particle-screen", () -> particles.emit(screen()), particles::rendering,
                        () -> capture.accept("particle-screen"), 6);
            }
            steps.add("poly-hover", () -> {
                x = ((Number) WorkshopFixture.read(button, "xCenter")).intValue();
                y = ((Number) WorkshopFixture.read(button, "yCenter")).intValue();
                if (x < 1 || y < 1 || x >= screen().width || y >= screen().height)
                    throw new IllegalStateException("PolyLib button outside screen at " + x + ", " + y);
                tooltips = 0;
                pointer.accept(x, y);
            }, () -> tooltips > 0 && clicks == 0, () -> capture.accept("poly-hover"), 10);
            steps.add("poly-pressed", () -> HostedInput.click(screen(), version, x, y),
                    () -> clicks == 1, () -> capture.accept("poly-pressed"), 5);
            steps.add("poly-close", LibraryHooks.this::escape, () -> active.get() == null && clicks == 1, () -> {}, 6);
            if (version.equals("1.21.1")) {
                // OctoLib hooks Screen.render. PolyLib replaces that method entirely on this release.
                steps.add("particle-pause", () -> {
                    show.accept(new PauseScreen(true));
                    particles.emit(screen());
                }, () -> screen() instanceof PauseScreen && particles.rendering(),
                        () -> capture.accept("particle-pause"), 8);
                steps.add("particle-back", LibraryHooks.this::escape, () -> active.get() == null, () -> {}, 6);
            }
            if (!version.equals("1.20.1")) {
                steps.add("particle-hud", () -> particles.emit(null), () -> active.get() == null && particles.rendering(),
                        () -> capture.accept("particle-hud"), 6);
                steps.add("particle-expired", () -> {}, () -> active.get() == null && particles.expired(),
                        () -> capture.accept("particle-expired"), 5);
            }
        }

        private Screen create() {
            try {
                var type = Class.forName(GUI + "lib.GuiProvider");
                Object provider = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (self, method, args) -> {
                    if (method.isDefault()) return InvocationHandler.invokeDefault(self, method, args);
                    if (!method.getName().equals("buildGui")) throw new UnsupportedOperationException(method.toString());
                    build(args[0]);
                    return null;
                });
                if (version.startsWith("1."))
                    return (Screen) Class.forName(GUI + "ModularGuiScreen").getConstructor(type).newInstance(provider);
                var registry = Class.forName(ROOT + "config.ConfigPanelRegistry");
                var factory = Class.forName(ROOT + "config.GuiProviderFactory");
                Object entryFactory = Proxy.newProxyInstance(factory.getClassLoader(), new Class<?>[]{factory},
                        (self, method, args) -> {
                            if (!method.getName().equals("create")) throw new UnsupportedOperationException(method.toString());
                            return provider;
                        });
                var get = registry.getMethod("get", String.class);
                if (get.invoke(null, ID) != null) throw new IllegalStateException("PolyLib fixture already registered");
                registry.getMethod("registerModularGui", String.class, factory).invoke(null, ID, entryFactory);
                Object entry = get.invoke(null, ID);
                return (Screen) Class.forName(ROOT + "config.ConfigPanelRegistry$ConfigPanelEntry")
                        .getMethod("createScreen", Screen.class).invoke(entry, (Screen) null);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot open PolyLib's modular screen", failure);
            }
        }

        private void build(Object gui) throws ReflectiveOperationException {
            var type = Class.forName(GUI + "elements.GuiButton");
            var parent = Class.forName(GUI + "lib.geometry.GuiParent");
            var root = gui.getClass().getMethod("getRoot").invoke(gui);
            button = type.getMethod("vanilla", parent, Component.class, Runnable.class)
                    .invoke(null, root, Component.literal("PolyLib"), (Runnable) () -> clicks++);
            type.getMethod("setPos", double.class, double.class).invoke(button, mc.getWindow().getGuiScaledWidth()/2. - 50,
                    mc.getWindow().getGuiScaledHeight()/2. - 10);
            type.getMethod("setSize", double.class, double.class).invoke(button, 100., 20.);
            type.getMethod("setTooltipDelay", int.class).invoke(button, 0);
            type.getMethod("setTooltip", Supplier.class).invoke(button, (Supplier<List<Component>>) () -> {
                tooltips++;
                return List.of(Component.literal("Clicks: " + clicks));
            });
        }
    }

    private final class Announcements {
        private static final String ROOT = "corgitaco.corgilib.client.";
        private Object previous, sample;
        private final java.nio.file.Path store = mc.gameDirectory.toPath()
                .resolve("config/corgilib/announcement_store.json");
        private final boolean legacy = version.equals("1.20.1");

        void schedule(HostedSteps steps, Consumer<String> capture, Runnable resize) {
            // After-init listeners shipped on both 1.20.1 loaders and on Fabric 1.21.1.
            // The later NeoForge releases don't call the widget factory.
            if (legacy || version.equals("1.21.1") && fabric) {
                steps.add("corgi-widget", this::open, () -> screen() instanceof PauseScreen && widget() != null,
                        () -> capture.accept("corgi-widget"), 8);
                if (!legacy) {
                    notice(steps, capture, "corgi-notice");
                    scale(steps, capture, resize, "corgi-wide", 1);
                    scale(steps, capture, resize, "corgi-compact", 3);
                    scale(steps, capture, resize, "corgi-restore", 2);
                }
                steps.add("corgi-return", this::closeView, () -> active.get() == null, () -> {}, 6);
                steps.add("corgi-inventory", () -> {
                    try { HostedInput.press(mc.options.keyInventory); }
                    catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
                }, () -> screen() != null && (screen().getClass().getSimpleName().equals("InventoryDesktopScreen")
                        || screen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen)
                        && widget() != null, () -> capture.accept("corgi-inventory"), 10);
                if (desktopProbe != null) desktopProbe.accept(() -> legacy ? dismissButton() : widget());
                if (legacy) {
                    steps.add("corgi-dismiss", this::dismiss, () -> !widget().visible && current() == null
                            && mc.player.inventoryMenu.getCarried().isEmpty(), () -> {}, 6);
                } else notice(steps, capture, "corgi-inventory-notice");
                steps.add("corgi-inventory-return", this::closeSample, () -> active.get() == null, () -> {}, 6);
                steps.add("corgi-clean", () -> {}, () -> current() == previous, () -> {}, 4);
            }
            steps.add("corgi-pause", () -> show.accept(new PauseScreen(true)), () -> screen() instanceof PauseScreen
                    && widget() == null, () -> capture.accept("corgi-pause"), 8);
            steps.add("corgi-close", LibraryHooks.this::escape, () -> active.get() == null, () -> {}, 6);
        }

        private void notice(HostedSteps steps, Consumer<String> capture, String label) {
            steps.add(label, () -> click(widget()), () -> screen() != null && screen().getClass()
                    .getName().equals(ROOT + "screen.widget.EmergencyAnnouncementScreen"),
                    () -> {
                        layout(2);
                        capture.accept(label);
                    }, 10);
        }

        private void scale(HostedSteps steps, Consumer<String> capture, Runnable resize, String label, int scale) {
            steps.add(label, () -> {
                mc.options.guiScale().set(scale);
                resize.run();
            }, () -> mc.getWindow().getGuiScale() == scale && screen().width == mc.getWindow().getGuiScaledWidth(),
                    () -> {
                        layout(scale);
                        if (scale == 3) capture.accept(label);
                    }, 9);
        }

        private AbstractWidget button(String text) {
            return screen().children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                    .filter(w -> w.getMessage().getString().equals(text)).findFirst().orElseThrow();
        }

        private void layout(int scale) {
            var back = button("Back");
            var dismiss = button("Don't Show Again");
            var link = button("Example");
            int right = dismiss.getX() + dismiss.getWidth();
            boolean overlap = back.getX() + back.getWidth() > dismiss.getX();
            if (back.getX() != link.getX() || right != link.getX() + link.getWidth()
                    || back.getY() != dismiss.getY() || back.getY() < link.getY() + link.getHeight()
                    || (scale == 1 && (back.getWidth() != 150 || dismiss.getWidth() != 150))
                    || (desktopProbe != null && overlap)) throw new IllegalStateException("Invalid announcement controls at " + scale);
            System.out.println("CorgiLib scale " + scale + " overlap=" + overlap);
        }

        private void dismiss() {
            if (current() != sample || !Files.notExists(store))
                throw new IllegalStateException("Dismiss only a local sample in an empty hosted game");
            click(dismissButton());
        }

        private AbstractWidget dismissButton() {
            var children = (List<?>) ConfiguredMenu.field(widget(), "children");
            return children.stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                    .filter(w -> w.getMessage().getString().equals("Dismiss")).findFirst().orElseThrow();
        }

        private Object current() {
            try {
                var value = Class.forName(ROOT + "AnnouncementInfo").getDeclaredField("INSTANCE");
                value.setAccessible(true);
                return value.get(null);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read CorgiLib announcement", failure);
            }
        }

        private void open() {
            try {
                var type = Class.forName(ROOT + "AnnouncementInfo");
                var info = type.getConstructor(Component.class, Component.class, Component.class, long.class, String.class)
                        .newInstance(Component.literal("Local QA"), Component.literal("Announcement preview"),
                                Component.literal("Example"), 1L, "https://example.invalid/");
                var value = type.getDeclaredField("INSTANCE");
                value.setAccessible(true);
                previous = value.get(null);
                sample = CompletableFuture.completedFuture(info);
                value.set(null, sample);
                try { show.accept(new PauseScreen(true)); }
                catch (RuntimeException | Error failure) {
                    value.set(null, previous);
                    throw failure;
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot install the local CorgiLib sample", failure);
            }
        }

        private AbstractWidget widget() {
            return screen().children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                    .filter(w -> w.getClass().getName().equals(ROOT + "screen.widget.AnnouncementWidget")
                            || w.getMessage().getString().equals("Help Corgi Taco"))
                    .findFirst().orElse(null);
        }

        private void closeView() {
            if (legacy) escape();
            else {
                var back = button("Back");
                int end = back.getX() + back.getWidth();
                // Upstream's overlapping 150px controls route the center of Back to permanent dismissal.
                // Exercise the exposed edge there and require the corrected center on the desktop.
                if (desktopProbe == null) end = Math.min(end, button("Don't Show Again").getX());
                if (end <= back.getX()) throw new IllegalStateException("No clickable Back action");
                HostedInput.clickWindow(mc, version, (back.getX() + end) / 2., back.getY() + back.getHeight() / 2.);
                if (current() != sample) throw new IllegalStateException("Back permanently dismissed the announcement");
            }
        }

        private void closeSample() {
            try {
                closeView();
                if (legacy) {
                    var saved = com.google.gson.JsonParser.parseString(Files.readString(store)).getAsJsonObject();
                    if (saved.get("unixTime").getAsLong() != 1L) throw new IllegalStateException("Unexpected notice timestamp");
                    Files.delete(store);
                }
            } catch (IOException failure) {
                throw new IllegalStateException("Cannot verify local CorgiLib dismissal", failure);
            } finally {
                try {
                    var value = Class.forName(ROOT + "AnnouncementInfo").getDeclaredField("INSTANCE");
                    value.setAccessible(true);
                    if (value.get(null) == sample || (legacy && value.get(null) == null)) value.set(null, previous);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot restore CorgiLib announcement", failure);
                }
            }
        }

        private void click(AbstractWidget widget) {
            // Screen-init widgets can install input handlers on the loader.
            HostedInput.clickWindow(mc, version, widget.getX() + widget.getWidth()/2., widget.getY() + widget.getHeight()/2.);
        }
    }
}
