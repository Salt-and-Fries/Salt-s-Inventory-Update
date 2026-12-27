package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopCreativeCategory;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Use the publisher's order, saved settings and icon buttons without borrowing a vanilla screen. */
final class AdditionalLights implements DesktopBuiltinAttachment {
    private static final int SIZE = 12, STEP = SIZE + 2;
    private static final List<Component> ORDER = tooltip("toggle_order");
    private static final List<Component> COLOR = tooltip("sort_by_color");
    private final Controls controls;
    private Button order;
    private Button color;

    private AdditionalLights(Controls controls) { this.controls = controls; }

    static void initialize() {
        try {
            var controls = new Controls();
            String path = DesktopEnvironment.isModLoaded("fabricloader") ? "al" : "creative_tab";
            DesktopCreativeCategory.register(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                    Identifier.fromNamespaceAndPath("additional_lights", path)), controls);
            DesktopClientApi.registerBuiltinAttachment(Identifier.fromNamespaceAndPath("salts_inventory_compat", "creative/lights"),
                    DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new AdditionalLights(controls));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported Additional Lights category", failure);
        }
    }

    private static List<Component> tooltip(String key) {
        return List.of(Component.translatable("gui.additional_lights.creative_tab." + key));
    }

    /** Native refresh starts with natural order, applies color within groups, then reverses groups. */
    private static final class Controls implements DesktopCreativeCategory {
        private static final String ROOT = "com.mgen256.al.client.gui.";
        final MethodHandle reversed, colored;
        final Method setReverse, setColor, reverse, sort, button;
        final Object orderSpec, colorSpec;

        Controls() throws ReflectiveOperationException {
            var state = Class.forName(ROOT + "CreativeTabToggleStateCore");
            var lookup = MethodHandles.publicLookup();
            reversed = lookup.unreflect(state.getMethod("isReverseOrderEnabled"));
            colored = lookup.unreflect(state.getMethod("isColorSortEnabled"));
            setReverse = state.getMethod("setReverseOrderEnabled", boolean.class);
            setColor = state.getMethod("setColorSortEnabled", boolean.class);
            var behavior = Class.forName(ROOT + "CreativeTabOrderToggleBehavior");
            reverse = behavior.getDeclaredMethod("reorderByReversingTypeGroups", List.class);
            sort = behavior.getDeclaredMethod("reorderBySortingWithinTypeGroupsByColor", List.class);
            var first = behavior.getDeclaredField("ORDER_BUTTON_VISUAL_SPEC");
            var second = behavior.getDeclaredField("COLOR_SORT_BUTTON_VISUAL_SPEC");
            button = behavior.getDeclaredMethod("createVisualButton", first.getType(), Button.OnPress.class, BooleanSupplier.class);
            for (var member : List.<java.lang.reflect.AccessibleObject>of(first, second, button, reverse, sort))
                member.setAccessible(true);
            orderSpec = first.get(null);
            colorSpec = second.get(null);
        }

        @Override public int controlsWidth() { return STEP + SIZE + 4; }

        @Override public int orderState() {
            return (enabled(reversed) ? 1 : 0) | (enabled(colored) ? 2 : 0);
        }

        @Override public void reorder(List<ItemStack> items) {
            try {
                if (enabled(colored)) sort.invoke(null, items);
                if (enabled(reversed)) reverse.invoke(null, items);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot order Additional Lights", failure);
            }
        }

        static boolean enabled(MethodHandle read) {
            try { return (boolean) read.invokeExact(); }
            catch (Throwable failure) { throw new IllegalStateException("Cannot read Additional Lights toggle", failure); }
        }

        Button icon(boolean isColor) {
            var read = isColor ? colored : reversed;
            var write = isColor ? setColor : setReverse;
            Button.OnPress press = ignored -> {
                try { write.invoke(null, !enabled(read)); }
                catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot change Additional Lights order", failure);
                }
            };
            try {
                var widget = (Button) button.invoke(null, isColor ? colorSpec : orderSpec, press,
                        (BooleanSupplier) () -> enabled(read));
                widget.setSize(SIZE, SIZE);
                widget.setTooltip(null); // SIU routes the same text only for the unobscured owner.
                return widget;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot create Additional Lights toggle", failure);
            }
        }
    }

    private void layout(DesktopWindowBounds bounds) {
        if (order == null) {
            order = controls.icon(false);
            color = controls.icon(true);
        }
        color.setPosition(bounds.x(), bounds.y());
        order.setPosition(bounds.x() + STEP, bounds.y());
    }

    private Button hit(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        var area = c.creativeCategoryControls(controls);
        if (area == null || y < area.y() || y >= area.y() + SIZE || x < area.x() || x >= area.x() + STEP + SIZE)
            return null;
        layout(area);
        if (x < area.x() + SIZE) return color;
        return x >= area.x() + STEP ? order : null;
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return hit(c, x, y) != null;
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        var area = c.creativeCategoryControls(controls);
        if (area == null) return;
        layout(area);
        color.extractRenderState(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
        order.extractRenderState(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
    }

    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                           MouseButtonEvent event, boolean twice) {
        var clicked = hit(c, event.x(), event.y());
        if (clicked == null) return false;
        var grid = c.creativeGrid();
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && grid != null
                && c.creativeItemAt(grid.x() + 8, grid.y() + 8) != null) {
            clicked.onPress(event);
            clicked.playDownSound(c.minecraft().getSoundManager());
            c.scrollCreativeGrid(grid.tab(), 0);
        }
        return true;
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        var hovered = hit(c, x, y);
        if (hovered == null) return false;
        c.tooltip(hovered == order ? ORDER : COLOR, x, y);
        return true;
    }
}
