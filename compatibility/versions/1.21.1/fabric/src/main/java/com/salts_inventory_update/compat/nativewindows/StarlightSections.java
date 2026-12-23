package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;

/** Eternal Starlight owns section membership and its own tab rebuild. Never construct a second
 * CreativeModeInventoryScreen, which would replace the active menu and carried stack. */
final class StarlightSections implements DesktopBuiltinAttachment {
    private record Bindings(Method find, Method count, Method select, Method toggle, Method rebuild,
                            Constructor<?> button) {}

    static Supplier<DesktopBuiltinAttachment> bind() {
        String root = "cn.leolezury.eternalstarlight.common.";
        try {
            var group = Class.forName(root + "item.tab.ESCreativeModeTab", false, StarlightSections.class.getClassLoader());
            var button = Class.forName(root + "client.gui.screen.widget.CreativeTabSectionButton");
            var methods = new Bindings(group.getMethod("byTab", CreativeModeTab.class), group.getMethod("getSectionCount"),
                group.getMethod("selectSection", int.class), group.getMethod("toggleSection", int.class),
                group.getMethod("forceRebuildContents", CreativeModeTab.ItemDisplayParameters.class),
                button.getConstructor(int.class, int.class, group, int.class, Runnable.class));
            return () -> new StarlightSections(methods);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported Eternal Starlight creative controls", failure);
        }
    }

    private final Bindings bindings;
    private CreativeModeTab tab;
    private Object group;
    private List<Button> buttons = List.of();
    private List<DesktopWindowRegion> bounds = List.of();

    private StarlightSections(Bindings bindings) { this.bindings = bindings; }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        var grid = c.creativeGrid();
        var selected = grid == null ? null : grid.tab();
        if (selected == tab) return bounds;
        tab = selected;
        buttons = List.of();
        bounds = List.of();
        try {
            group = tab == null ? null : bindings.find.invoke(null, tab);
            if (group == null) return bounds;
            int count = (int) bindings.count.invoke(group);
            if (count <= 1) return bounds;
            var controls = new ArrayList<Button>(count);
            var regions = new ArrayList<DesktopWindowRegion>(count);
            for (int i = 0; i < count; i++) {
                controls.add((Button) bindings.button.newInstance(0, 0, group, i, (Runnable) () -> {}));
                regions.add(DesktopWindowRegion.visualAndInteractive(-27 - 28 * (i / 4), 10 + 28 * (i % 4), 24, 24)
                    .withRole(DesktopHitRole.CONTROL));
            }
            buttons = List.copyOf(controls);
            return bounds = List.copyOf(regions);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open Eternal Starlight sections", failure);
        }
    }

    private int hit(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        var regions = regions(c);
        for (int i = 0; i < regions.size(); i++)
            if (regions.get(i).contains(c.windowX(), c.windowY(), x, y)) return i;
        return -1;
    }

    @Override public boolean occludes(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        return hit(c, x, y) >= 0;
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        var regions = regions(c);
        for (int i = 0; i < regions.size(); i++) {
            var region = regions.get(i);
            var button = buttons.get(i);
            button.setPosition(c.windowX() + region.x(), c.windowY() + region.y());
            button.render(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
        }
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        int index = hit(c, x, y);
        if (index < 0) return false;
        c.tooltip(List.of(buttons.get(index).getMessage(), Component.translatable("tab.eternal_starlight.tooltip")), x, y);
        return true;
    }

    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event,
                                          boolean twice) {
        int index = hit(c, event.x(), event.y());
        var player = c.minecraft().player;
        if (index < 0 || event.button() != 0 || player == null) return false;
        try {
            buttons.get(index).playDownSound(c.minecraft().getSoundManager());
            (c.shiftDown() ? bindings.toggle : bindings.select).invoke(group, index);
            bindings.rebuild.invoke(group, new CreativeModeTab.ItemDisplayParameters(player.connection.enabledFeatures(),
                player.canUseGameMasterBlocks() && c.minecraft().options.operatorItemsTab().get(), player.level().registryAccess()));
            c.scrollCreativeGrid(tab, 0);
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot select Eternal Starlight section", failure);
        }
    }
}
