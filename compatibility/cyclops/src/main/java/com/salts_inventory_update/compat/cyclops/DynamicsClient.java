package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.OrderedFrames;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class DynamicsClient {
    private DynamicsClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> DynamicsMenus.bind());
        DynamicsMenus.BLOCKS.forEach(name -> install(name, "machine"));
        DynamicsMenus.ITEMS.forEach(name -> install(name, "editor"));
        DynamicsMenus.PARTS.forEach(DynamicsClient::network);
        network(DynamicsMenus.PORTABLE);
        network(DynamicsMenus.DRIVE);
    }

    private static void network(String id) {
        NativeWindowPolish.installTemplate(id.substring(0, id.indexOf(':')), id,
                () -> new CyclopsWindow(view -> NetworkLayouts.layout(view, id)) {
                    private DesktopWindowBounds regular;
                    private boolean restoreEditor;

                    private boolean expanded(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context) {
                        if (!(context instanceof DesktopNativeContext<?, ?> nativeContext)) return false;
                        for (var widget : nativeContext.nativeView().widgets())
                            if (widget.id().equals("script/focus")) return true;
                        return false;
                    }

                    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context) {
                        if (!id.equals("integratedscripting:part_terminal_scripting")) return;
                        // Track the normal editor before expansion. The focus canvas and
                        // exterior file rail commit separately from the body resize.
                        if (expanded(context)) {
                            restoreEditor = regular != null;
                            return;
                        }
                        if (restoreEditor) {
                            if (context.windowWidth() > regular.width() || context.windowHeight() > regular.height())
                                return;
                            restoreEditor = false;
                            context.windowHandle().moveTo(regular.x(), regular.y());
                        }
                        if (regular == null || regular.x() != context.windowX() || regular.y() != context.windowY()
                                || regular.width() != context.windowWidth() || regular.height() != context.windowHeight())
                            regular = new DesktopWindowBounds(context.windowX(), context.windowY(),
                                    context.windowWidth(), context.windowHeight());
                    }

                    // The publisher opens both request pages with empty names.
                    // The live status stays in the graph, including failed plans.
                    private final Component fallback = switch (id) {
                        case DynamicsMenus.PART_AMOUNT, DynamicsMenus.ITEM_AMOUNT ->
                                Component.translatable("gui.integratedterminals.amount");
                        case DynamicsMenus.PART_PLAN, DynamicsMenus.STORAGE ->
                                Component.translatable("parttype.integratedterminals.terminal_storage");
                        case DynamicsMenus.ITEM_PLAN, DynamicsMenus.PORTABLE ->
                                Component.translatable("item.integratedterminals.terminal_storage_portable");
                        case DynamicsMenus.JOBS, DynamicsMenus.JOB_DETAIL ->
                                Component.translatable("parttype.integratedterminals.terminal_crafting_job");
                        default -> null;
                    };

                    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context) {
                        var original = context.originalTitle();
                        return fallback != null && original.getString().isBlank() ? fallback : original;
                    }

                    @Override public void renderNativeUnderlay(DesktopRenderContext<AbstractContainerMenu, OrderedFrames> context) {
                        if (!id.equals("integratedscripting:part_terminal_scripting")
                                || !(context instanceof DesktopNativeContext<?, ?> nativeContext)) return;
                        for (var panel : nativeContext.nativeView().widgets()) {
                            if (!panel.id().equals("script/focus")) continue;
                            // The white filename normally sits on the dimmed
                            // world, which is outside the native menu capture.
                            int left = context.contentX(), top = context.contentY();
                            context.fill(left, top, left + panel.bounds().width(), top + 10, 0xff373f4c);
                            return;
                        }
                    }
                });
    }

    private static void install(String name, String region) {
        NativeWindowPolish.installTemplate(DynamicsMenus.MOD, DynamicsMenus.MOD + ":" + name,
                () -> new CyclopsWindow(view -> layout(view, name, region)));
    }

    private static DesktopNativeLayout layout(DesktopNativeView view, String name, String region) {
        var plan = DesktopNativeLayout.builder();
        if (name.equals("on_the_dynamics_of_integration"))
            return plan.keep(region, new DesktopWindowBounds(0, 0, 283, 180), 0, 0).build();

        var image = view.imageBounds();
        int bottom = view.slots().stream().filter(DesktopNativeView.Slot::player)
                .mapToInt(slot -> slot.bounds().y()).min().orElse(image.height() - 82) - 1;
        if (name.equals("wrench_config"))
            return plan.keep(region, new DesktopWindowBounds(4, 4, image.width() - 8, bottom - 9), 0, 0)
                    .hide(new DesktopWindowBounds(4, 4, 78, 14)).build();
        int top = switch (name) {
            case "delay", "materializer", "proxy", "variablestore" -> 16;
            default -> 4;
        };
        if (name.equals("variablestore")) bottom = 107;
        boolean programmer = name.equals("logic_programmer") || name.equals("logic_programmer_portable");
        int left = programmer ? 84 : 4;
        plan.keep(region, new DesktopWindowBounds(left, top, image.width() - left - 4, bottom - top), 0, 0);
        switch (name) {
            case "coal_generator" -> plan.hide(new DesktopWindowBounds(4, 4, 74, 11));
            case "mechanical_squeezer", "mechanical_drying_basin" ->
                    plan.hide(new DesktopWindowBounds(4, 4, 150, 10));
            case "materializer" ->
                    plan.exterior("clipboard", new DesktopWindowBounds(-22, 0, 22, 38), -22, 20);
            case "logic_programmer", "logic_programmer_portable" -> {
                // Search, operations and all three variable filters are one native
                // panel. It extends below the input area and moves with the frame.
                plan.exterior("operations", new DesktopWindowBounds(0, 0, 79, 239), -79, 0);
            }
        }
        return plan.build();
    }
}
