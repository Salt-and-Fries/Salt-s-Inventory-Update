package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.autocrafting.autocraftermanager.AutocrafterManagerContainerMenu;
import com.refinedmods.refinedstorage.common.content.KeyMappings;
import com.refinedmods.refinedstorage.common.Platform;
import com.refinedmods.refinedstorage.common.grid.AbstractCraftingGridContainerMenu;
import com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import net.minecraft.network.chat.Component;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class RefinedClient {
    private static final ThreadLocal<Screen> RECIPE_PARENT = new ThreadLocal<>();

    static void withRecipeParent(Screen parent, Runnable action) {
        RECIPE_PARENT.set(parent);
        try { action.run(); }
        finally { RECIPE_PARENT.remove(); }
    }

    public static @Nullable Screen recipeParent() { return RECIPE_PARENT.get(); }

    private RefinedClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(mc -> CompatibilityRegistrations.register("refinedstorage", () ->
                DesktopClientApi.registerNativeMatcher(RefinedVersion.id(), 95, RefinedWindows.install(),
                        lookup -> true, lookup -> new RefinedVersion.View())));
    }

    private static final String UPGRADE = "com.ultramega.refinedwirelessupgrades.common.menu.";

    public static boolean editor(AbstractContainerMenu menu) {
        String type = menu.getClass().getName();
        return type.equals(UPGRADE + "UpgradeContainerMenu") || type.equals(UPGRADE + "MagnetContainerMenu");
    }

    private static int backX(DesktopWindowContext<?, ?> context) {
        // Magnet's upper caption identifies the pickup filter. Preserve that
        // label on the left, separate from the title of the editor.
        return context.contentX() + (context.model().getClass().getName().equals(UPGRADE + "MagnetContainerMenu")
                ? context.contentWidth() - 66 : 2);
    }

    public static boolean back(DesktopWindowContext<?, ?> context, double x, double y) {
        return DesktopNativeRegion.contains(new DesktopWindowBounds(backX(context), context.contentY(), 64, 13), x, y);
    }

    abstract static class Template implements DesktopNativeTemplate<AbstractContainerMenu, Void>, DesktopNativeDialog.Replies {
        private boolean awaitingMonitorSource;

        @Override public @Nullable Runnable userCloseAction(AbstractContainerMenu menu) {
            if (!(menu instanceof AbstractCraftingGridContainerMenu grid)) return null;
            // CraftingGridScreen.onClose performs this operation before closing vanilla's menu.
            return switch (Platform.INSTANCE.getConfig().getCraftingGrid().getCraftingMatrixCloseBehavior()) {
                case CLEAR_TO_INVENTORY -> () -> grid.clear(true);
                case CLEAR_TO_NETWORK -> () -> grid.clear(false);
                case NONE -> null;
            };
        }

        @Override public boolean isCarriedActionHint(net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent component) {
            return component instanceof com.refinedmods.refinedstorage.common.support.tooltip.MouseClientTooltipComponent;
        }

        @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof RefinedRecipeTarget target
                    && context instanceof DesktopNativeContext<?, ?> owner
                    && DesktopEnvironment.isModLoaded("refinedstorage_jei_integration"))
                target.siu$recipeOwner(owner);
            if (context.model() instanceof com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu
                    && context instanceof DesktopInputContext<?, ?> input && DesktopEnvironment.isModLoaded("stepcrafter"))
                RefinedStepSlots.requestOutputs(input);
            awaitingMonitorSource = context.model() instanceof com.refinedmods.refinedstorage.common.autocrafting.monitor.WirelessAutocraftingMonitorContainerMenu
                    && DesktopEnvironment.isModLoaded("universalgrid");
        }

        @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (context.model() instanceof RefinedRecipeTarget target) target.siu$recipeOwner(null);
        }

        @Override public boolean opensNativeDialog(String channel) {
            return RefinedUpdates.FILTER_REPLY.equals(channel);
        }

        @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int index) {
            return context.nativeView().screenType().endsWith(".UpgradeScreen");
        }

        @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> context) {
            if (!editor(context.model())) return;
            // Native ESC commits and returns to the grid. A desktop X closes
            // the entire window, so expose that navigation independently.
            int x = backX(context), y = context.contentY();
            boolean hot = back(context, context.mouseX(), context.mouseY());
            context.sprite(RefinedVersion.button(hot), x, y, 64, 13);
            var title = Component.translatable("gui.back");
            context.text(title, x + (64 - context.fontWidth(title)) / 2, y + 2, 0xFFFFFFFF, true);
        }

        @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (!(context instanceof DesktopInputContext<?, ?> input)) return;
            // The new tab may open before the preceding mutation is acknowledged.
            // Dispatch in its native frame so the host can find the ordered handler.
            // Stop as soon as the request enters the queue, even for a plain monitor.
            if (awaitingMonitorSource && context instanceof DesktopNativeContext<?, ?> owner)
                owner.runNativeAction(screen -> awaitingMonitorSource = !RefinedUniversal.requestMonitorSource(input));
            if (context.model() instanceof RefinedFlowSession flow) flow.siu$flushFlow(input);
            // RS pauses sorting during a wheel transfer, including removal of empty
            // rows. Its keyReleased can go to Inventory or another focused control.
            if (context.model() instanceof com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu grid
                    && !input.shiftDown() && !input.ctrlDown()) {
                var repository = grid.getRepository();
                if (repository.setPreventSorting(false)) repository.sort();
            }
        }

        final void applyUpdate(DesktopWindowContext<AbstractContainerMenu, Void> context, String channel, byte[] data) {
            // The publisher replies with a second, client-selected grid request. Keep it under
            // the same live menu so a closed or hidden tab cannot reopen an item from the world.
            if ("universalgrid:use_universal_grid_on_client".equals(channel)) {
                if (context instanceof DesktopNativeContext<?, ?> owner)
                    owner.runNativeAction(screen -> RefinedUpdates.apply(context.minecraft().player, context.model(), channel, data));
                return;
            }
            RefinedUpdates.apply(context.minecraft().player, context.model(), channel, data);
        }

        private boolean flowDetails(AbstractContainerMenu menu) {
            return menu instanceof RefinedFlowSession flow && flow.siu$showingFlowDetails();
        }

        // These shortcuts belong to the grid even with no focused text widget.
        // Forward a matching press once to the publisher, including its checks
        // for auto-selected search and the platform-specific clear bindings.
        final boolean gridShortcut(DesktopInputContext<AbstractContainerMenu, Void> context,
                                   Predicate<KeyMapping> matches, Consumer<Screen> press) {
            var menu = context.model();
            if (!(menu instanceof AbstractGridContainerMenu || menu instanceof AutocrafterManagerContainerMenu)
                    || !(context instanceof DesktopNativeContext<?, ?> owner)) return false;
            var keys = KeyMappings.INSTANCE;
            if (matches.test(keys.getFocusSearchBar())) return owner.runNativeAction(press);
            if (!(menu instanceof AbstractCraftingGridContainerMenu)) return false;
            var inventory = keys.getClearCraftingGridMatrixToInventory();
            var network = keys.getClearCraftingGridMatrixToNetwork();
            return (inventory != null && matches.test(inventory) || network != null && matches.test(network))
                    && owner.runNativeAction(press);
        }

        // In graph detail onClose() returns to the list. Escape elsewhere retains the desktop policy.
        final boolean leaveFlowDetails(DesktopInputContext<AbstractContainerMenu, Void> context) {
            return flowDetails(context.model()) && context instanceof DesktopNativeContext<?, ?> owner
                    && owner.runNativeAction(Screen::onClose);
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            boolean universal = DesktopEnvironment.isModLoaded("universalgrid")
                    && RefinedUniversal.hasTabs(context.model(), context.minecraft().player);
            return RefinedLayout.compose(context.nativeView(), universal, flowDetails(context.model()));
        }
    }
}
