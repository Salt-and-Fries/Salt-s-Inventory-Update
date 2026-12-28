package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Drive JourneyMap through the registered world keys, map layer events and waypoint editor. */
public final class JourneyMapFlow {
    private static final String MARKER = "siubase";
    private final String version;
    private final Supplier<Screen> current;
    private final Consumer<String> capture;
    private Screen map;
    private int zoom;
    private int initial;

    public JourneyMapFlow(String version, Supplier<Screen> current, Consumer<String> capture) {
        this.version = version;
        this.current = current;
        this.capture = capture;
    }

    public void schedule(HostedSteps steps) {
        steps.add("journey-about", () -> press("kbFullscreenToggle"), () -> showing("AboutScreen"),
                () -> capture.accept("journey-about"), 15);
        steps.add("journey-map", () -> button("jm.common.close"), () -> showing("Fullscreen"), () -> {
            map = current.get();
            zoom = zoom();
            capture.accept("journey-map");
        }, 18);
        steps.add("journey-zoom", () -> wheel(1), () -> current.get() == map && zoom() != zoom,
                () -> capture.accept("journey-zoom"), 8);
        steps.add("journey-unzoom", () -> wheel(-1), () -> current.get() == map && zoom() == zoom, () -> {}, 7);
        steps.add("journey-popup", () -> HostedInput.click(map, version, map.width / 2 + 43, map.height / 2 + 22,
                        InputConstants.MOUSE_BUTTON_RIGHT),
                () -> showing("FullScreenPopupMenu"), () -> capture.accept("journey-popup"), 8);
        steps.add("journey-parent", this::escape, () -> current.get() == map && zoom() == zoom, () -> {}, 6);
        steps.add("journey-exit", this::escape, () -> current.get() == null, () -> {}, 8);
        steps.add("journey-reopen", () -> press("kbFullscreenToggle"), () -> showing("Fullscreen"), () -> {}, 10);
        steps.add("journey-release", this::escape, () -> current.get() == null, () -> {}, 7);
        steps.add("journey-editor", () -> {
            initial = waypoints().size();
            press("kbCreateWaypoint");
        }, () -> showing("WaypointEditor"), () -> capture.accept("journey-editor"), 10);
        steps.add("journey-focus", () -> CreativeInput.clickSearch(current.get(), version, name(), false),
                () -> name().isFocused(), () -> {}, 4);
        steps.add("journey-name", () -> {
            try {
                CreativeInput.replace(current.get(), name(), MARKER, CreativeInput.classic(version));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Waypoint input failed", failure);
            }
        }, () -> MARKER.equals(name().getValue()), () -> capture.accept("journey-name"), 6);
        steps.add("journey-save", () -> button("jm.waypoint.save"),
                () -> current.get() == null && saved(), () -> {}, 10);
        steps.add("journey-manager", () -> press("kbWaypointManager"), () -> showing("WaypointManager") && saved(),
                () -> capture.accept("journey-manager"), 12);
        steps.add("journey-close", this::escape, () -> current.get() == null && saved(), () -> {}, 8);
    }

    private void button(String key) {
        var label = Component.translatable(key).getString();
        var button = BuildingSettings.widgets(current.get()).stream()
                .filter(w -> w.visible && w.active && label.equals(w.getMessage().getString()))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing button " + label));
        HostedInput.click(current.get(), version, button.getX() + 5, button.getY() + 5);
    }

    private boolean showing(String type) {
        return current.get() != null && current.get().getClass().getSimpleName().equals(type);
    }

    private void escape() {
        CreativeInput.tap(current.get(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    private int zoom() {
        return (int) WorkshopFixture.read(map, "getZoom");
    }

    private void wheel(int delta) {
        HostedInput.scroll(map, version, map.width / 2, map.height / 2, delta);
    }

    private EditBox name() {
        return (EditBox) WorkshopFixture.member(current.get(), "nameTextBox");
    }

    private static Object instance(String type) {
        try {
            return Class.forName("journeymap." + type).getMethod("getInstance").invoke(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing JourneyMap service " + type, failure);
        }
    }

    private static void press(String key) {
        Object handler = instance("client.event.handlers.KeybindingHandler");
        Object wrapper = WorkshopFixture.member(handler, key);
        KeyBindings.press((KeyMapping) WorkshopFixture.read(wrapper, "getKeyBinding"));
    }

    private static Collection<?> waypoints() {
        return (Collection<?>) WorkshopFixture.read(instance("common.waypoint.WaypointStore"), "getAll");
    }

    private boolean saved() {
        var points = waypoints();
        return points.size() == initial + 1 && points.stream()
                .filter(point -> MARKER.equals(WorkshopFixture.read(point, "getName"))).count() == 1;
    }
}
