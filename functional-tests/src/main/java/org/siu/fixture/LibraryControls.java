package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

/** A test consumer of the published controls. No test screen is installed in the shipping JAR. */
final class LibraryControls extends Screen {
    private static final String ARROW = "com.epherical.epherolib.client.";
    private static final String SCROLL = "org.cyclops.cyclopscore.client.gui.component.WidgetScrollBar";
    private final boolean arrows, links, bar;
    private final Runnable back;
    private AbstractWidget up, down, discord, patreon, scroll;
    private int value, firstRow, discordClicks, patreonClicks, frames;

    LibraryControls(String version, boolean fabric, Runnable back) {
        super(Component.literal("Shared controls"));
        arrows = CreativeInput.classic(version);
        links = version.equals("1.21.1");
        bar = fabric && !version.equals("1.20.1");
        this.back = back;
    }

    static void verifyOwners(String version, boolean fabric) {
        var owners = Set.of("cobweb", "epherolib", "valhelsia_core", "cyclopscore", "valkyrielib");
        if (fabric && version.equals("1.20.1")) {
            // This Fabric release ships tablet art but has no content module of its own.
            var items = BuiltInRegistries.ITEM.keySet().stream().filter(id -> id.getNamespace().equals("valkyrielib")).toList();
            if (!items.isEmpty()) throw new IllegalStateException("Unexpected ValkyrieLib items " + items);
        }
        var menus = BuiltInRegistries.MENU.keySet().stream().filter(id -> owners.contains(id.getNamespace())).toList();
        if (!menus.isEmpty()) throw new IllegalStateException("Unexpected shared library menus " + menus);
        var tabs = BuiltInRegistries.CREATIVE_MODE_TAB;
        var registered = tabs.keySet().stream().filter(id -> owners.contains(id.getNamespace())).map(Object::toString).toList();
        if (fabric && !version.equals("1.20.1")) {
            // Cyclops registers a default category even without a content mod. Check the
            // populated display lists so an empty tab cannot leak into the player's strip.
            var mc = Minecraft.getInstance();
            net.minecraft.world.item.CreativeModeTabs.tryRebuildTabContents(mc.level.enabledFeatures(),
                    false, mc.level.registryAccess());
            if (!registered.equals(java.util.List.of("cyclopscore:default")))
                throw new IllegalStateException("Unexpected shared library tabs " + registered);
            var tab = tabs.stream().filter(t -> tabs.getKey(t).toString().equals("cyclopscore:default"))
                    .findFirst().orElseThrow();
            if (tab.shouldDisplay() || !tab.getDisplayItems().isEmpty())
                throw new IllegalStateException("Unexpected visible Cyclops category " + tab.getDisplayItems());
        } else if (!registered.isEmpty()) {
            throw new IllegalStateException("Unexpected shared library tabs " + registered);
        }
        if (version.startsWith("26.")) {
            // The 1.3 releases contain the art but no longer ship SmallIconButton.
            var resources = Minecraft.getInstance().getResourceManager();
            var id = BuiltInRegistries.ITEM.keySet().iterator().next().getClass();
            try {
                for (String name : new String[]{"small_button", "small_button_highlight", "arrow_down", "arrow_up"}) {
                    var path = id.getMethod("parse", String.class).invoke(null,
                            "epherolib:textures/gui/widgets/" + name + ".png");
                    var stream = net.minecraft.server.packs.resources.ResourceProvider.class.getMethod("open", id);
                    try (var input = (java.io.InputStream) stream.invoke(resources, path);
                         var image = NativeImage.read(input)) {
                        if (image.getWidth() <= 0 || image.getHeight() <= 0)
                            throw new IllegalStateException("Empty widget " + path);
                    }
                }
            } catch (ReflectiveOperationException | IOException failure) {
                throw new IllegalStateException("Missing EpheroLib widget art", failure);
            }
        }
    }

    void schedule(HostedSteps steps, String version, Supplier<?> active, Consumer<Screen> show,
                  BooleanSupplier atParent, Consumer<String> capture) {
        if (!arrows && !bar) return;
        steps.add("editor-widgets", () -> { frames = 0; show.accept(this); },
                () -> frames >= 2 && active.get() == this && children().size() == (arrows ? 2 : 0) + (links ? 2 : 0) + (bar ? 1 : 0),
                () -> capture.accept("editor-widgets"), 8);
        if (arrows) {
            steps.add("editor-increment", () -> HostedInput.click(this, version, up.getX() + 3, up.getY() + 3),
                    () -> value == 1, () -> {}, 4);
            steps.add("editor-decrement", () -> HostedInput.click(this, version, down.getX() + 3, down.getY() + 3),
                    () -> value == 0, () -> {}, 4);
        }
        if (links) {
            steps.add("editor-discord", () -> clickLink(version, discord),
                    () -> frames >= 2 && discordClicks == 1 && patreonClicks == 0, () -> capture.accept("editor-discord"), 5);
            steps.add("editor-patreon", () -> clickLink(version, patreon),
                    () -> frames >= 2 && discordClicks == 1 && patreonClicks == 1, () -> capture.accept("editor-patreon"), 5);
        }
        if (bar) {
            steps.add("editor-scroll", () -> wheel(version, -1), () -> frames >= 2 && firstRow == 1,
                    () -> capture.accept("editor-scroll"), 5);
            steps.add("editor-scroll-back", () -> wheel(version, 1), () -> frames >= 2 && firstRow == 0, () -> {}, 4);
        }
        steps.add("editor-widgets-close", () -> CreativeInput.tap(this, InputConstants.KEY_ESCAPE,
                CreativeInput.classic(version)), atParent, () -> {}, 5);
    }

    private void clickLink(String version, AbstractWidget link) {
        frames = 0;
        HostedInput.click(this, version, link.getX() + 4, link.getY() + 5);
    }

    private void wheel(String version, int amount) {
        frames = 0;
        HostedInput.scroll(this, version, scroll.getX() + 4, scroll.getY() + 8, amount);
    }

    @Override public void onClose() { back.run(); }

    @Override protected void init() {
        // A burst of catch-up ticks can finish an input step before the next frame is displayed.
        addRenderableOnly((graphics, x, y, delta) -> frames++);
        try {
            if (arrows) {
                up = addRenderableWidget(button("INCREMENT", -12, ignored -> value++));
                down = addRenderableWidget(button("DECREMENT", 12, ignored -> value--));
            }
            if (links) {
                discord = addRenderableWidget(link("Discord", -18, ignored -> discordClicks++));
                patreon = addRenderableWidget(link("Patreon", 4, ignored -> patreonClicks++));
            }
            if (bar) {
                var type = Class.forName(SCROLL);
                var callback = Class.forName(SCROLL + "$IScrollCallback");
                var listener = Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[] {callback},
                        (proxy, method, args) -> {
                            if (!method.getName().equals("onScroll")) throw new IllegalStateException(method.toString());
                            firstRow = (int) args[0];
                            return null;
                        });
                var ctor = type.getConstructor(int.class, int.class, int.class, Component.class, callback, int.class);
                scroll = (AbstractWidget) ctor.newInstance(width / 2 + 16, height / 2 - 36, 72,
                        Component.literal("Rows"), listener, 3);
                type.getMethod("setTotalRows", int.class).invoke(scroll, 9);
                addRenderableWidget(scroll);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create the shared widgets", failure);
        }
    }

    private AbstractWidget link(String name, int offset, Button.OnPress action) throws ReflectiveOperationException {
        var type = Class.forName(ARROW + "widgets." + name + "Button");
        return (AbstractWidget) type.getConstructor(int.class, int.class, Button.OnPress.class)
                .newInstance(width / 2 - 65, height / 2 + offset, action);
    }

    private AbstractWidget button(String name, int offset, Button.OnPress action) throws ReflectiveOperationException {
        var type = Class.forName(ARROW + "SmallIconButton");
        var icon = Class.forName(ARROW + "Icon");
        var builder = type.getMethod("buttonBuilder", Component.class, Button.OnPress.class)
                .invoke(null, Component.literal(name), action);
        var api = builder.getClass();
        api.getMethod("pos", int.class, int.class).invoke(builder, width / 2 - 24, height / 2 + offset);
        api.getMethod("setIcon", icon).invoke(builder, icon.getField(name).get(null));
        return (AbstractWidget) api.getMethod("build").invoke(builder);
    }
}
