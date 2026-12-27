package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.input.KeyEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class RefinedVersion {
    private RefinedVersion() {}

    static ResourceLocation button(boolean hovered) {
        return ResourceLocation.fromNamespaceAndPath("minecraft", hovered ? "widget/button_highlighted" : "widget/button");
    }

    static ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "refinedstorage/windows");
    }

    // Grid pin subscriptions arrived in Refined Storage 3.
    static void bindGrid(MenuType<AbstractContainerMenu> type) {}
    static void registerUpdates() {}

    static final class View extends RefinedClient.Template {
        @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, KeyEvent event) {
            return event.isEscape() && leaveFlowDetails(context);
        }

        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                            ResourceLocation channel, byte[] data) {
            RefinedUpdates.apply(context.minecraft().player, context.model(), channel.toString(), data);
        }
    }
}
