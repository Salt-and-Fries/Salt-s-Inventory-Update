package com.salts_inventory_update.compat.neural;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import com.salts_inventory_update.compat.neural.mixin.DeepLearnerNotifier;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The cyan machine bezels are part of the artwork. Only the separate lower
 * inventory texture is removed. Preserve the publisher's slot and button coordinates. */
public final class NeuralWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    enum Mode { EMPTY, FIXED, QUEUE, INVALID_SHELL }
    private static final String MOD = "hostilenetworks";
    private static final int TOP = DesktopInsets.SALT.top();
    private final String path;
    private final boolean modern;
    private final Function<AbstractContainerMenu, Mode> mode;

    private NeuralWindow(String path, boolean modern, Function<AbstractContainerMenu, Mode> mode) {
        this.path = path;
        this.modern = modern;
        this.mode = mode;
    }

    public static void initializeClient() {
        install(false, ignored -> Mode.EMPTY);
    }

    static void install(boolean modern, Function<AbstractContainerMenu, Mode> mode) {
        for (var path : new String[]{"sim_chamber", "loot_fabricator", "deep_learner", "data_center"}) {
            if (!modern && path.equals("data_center")) continue;
            NativeWindowPolish.installTemplate(MOD, MOD + ":" + path, () -> new NeuralWindow(path, modern, mode));
        }
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        // A detached menu may already contain the learner's models when its
        // screen registers for future slot changes. Replay the occupied cells
        // once so that screen can select a model without mutating the items.
        if (context.model() instanceof DeepLearnerNotifier learner) {
            var listener = learner.siu$modelListener();
            for (int i = 0; i < 4; i++)
                if (context.model().getSlot(i).hasItem()) listener.accept(i);
        }
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return Component.translatable((path.equals("deep_learner") ? "item." : "block.") + MOD + "." + path);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var menu = context.model();
        var state = mode.apply(menu);
        int models = 0;
        if (path.equals("deep_learner")) {
            for (int i = 0; i < 4; i++) if (menu.getSlot(i).hasItem()) models++;
        }
        int title = state == Mode.QUEUE
                ? context.fontWidth(Component.translatable("hostilenetworks.gui.queue_current")) : 0;
        return compose(path, modern, state, models, title);
    }

    @Override public void renderNativeUnderlay(DesktopRenderContext<AbstractContainerMenu, Void> context) {
        // Back the cut title area and the queue caption with the machine panel color.
        if (path.equals("data_center") || path.equals("loot_fabricator"))
            context.fill(context.contentX(), context.contentY(), context.contentX() + context.contentWidth(),
                    context.contentY() + context.contentHeight(), 0xFF111111);
    }

    public static int lastDrop(int size) {
        return Math.max(0, size - 1);
    }

    static DesktopNativeLayout compose(String path, boolean modern, Mode state, int models, int titleWidth) {
        var plan = DesktopNativeLayout.builder();
        switch (path) {
            case "sim_chamber" -> {
                plan.keep("chamber", new DesktopWindowBounds(8, 0, 216, 141), 0, 0);
                plan.exterior("model", new DesktopWindowBounds(-14, 0, 18, 18), -18, TOP);
                if (modern) {
                    int right = 216 + DesktopInsets.SALT.horizontal();
                    plan.exterior("redstone", new DesktopWindowBounds(228, 0, 18, 18), right, TOP);
                    plan.exterior("simulation", new DesktopWindowBounds(228, 20, 18, 18), right, TOP + 20);
                }
            }
            case "loot_fabricator" -> {
                plan.keep("fabricator", new DesktopWindowBounds(0, 0, 176, 83), 0, 0);
                if (modern) plan.exterior("redstone", new DesktopWindowBounds(-22, 0, 18, 18), -18, TOP);
                if (state == Mode.FIXED)
                    plan.exterior("mode", new DesktopWindowBounds(180, 0, 18, 18),
                            176 + DesktopInsets.SALT.horizontal(), TOP);
                if (state == Mode.QUEUE) {
                    plan.keep("mode", new DesktopWindowBounds(180, 0, 18, 18), 180, 0);
                    plan.keep("clear", new DesktopWindowBounds(200, 0, 18, 18), 200, 0);
                    plan.keep("queue", new DesktopWindowBounds(180, 20, Math.max(54, titleWidth + 1), 64), 180, 20);
                }
            }
            case "deep_learner" -> {
                plan.keep("models", new DesktopWindowBounds(41, 0, 256, 140), 0, 0);
                if (models > 0) plan.exterior("entity", new DesktopWindowBounds(-41, 0, 75, 101), -75, TOP);
                if (models > 1) {
                    plan.exterior("previous", new DesktopWindowBounds(-27, 105, 24, 24), -63, TOP + 105);
                    plan.exterior("next", new DesktopWindowBounds(-1, 105, 24, 24), -37, TOP + 105);
                }
            }
            case "data_center" -> {
                plan.keep("center", new DesktopWindowBounds(0, 0, 230, 128), 0, 0);
                plan.hide(new DesktopWindowBounds(5, 3, 123, 13));
                if (state == Mode.INVALID_SHELL) {
                    plan.region(new DesktopNativeRegion("warning", new DesktopWindowBounds(0, 225, 230, 44),
                            0, 128, false, java.util.List.of(), false));
                }
                plan.exterior("redstone", new DesktopWindowBounds(-22, 0, 18, 18), -18, TOP);
            }
            default -> throw new IllegalArgumentException("Unknown neural panel " + path);
        }
        return plan.build();
    }
}
