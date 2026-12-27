package com.salts_inventory_update.compat.enderio;

import com.enderio.enderio.content.conduits.menu.ConduitMenu;
import com.enderio.enderio.foundation.network.packets.ServerboundOpenConduitFilterMenu;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.compat.enderio.mixin.PickerAccess;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

final class PickerActions {
    private PickerActions() {}

    static boolean handle(AbstractContainerScreen<?> screen, DesktopNativeContext<?, ?> context,
                          DesktopNativeLayout.Point source, int button) {
        if (source.regionId().equals("confirm") && button == 0) {
            context.windowHandle().close();
            return true;
        }
        if (source.regionId().equals("back") && button == 0) {
            // A hand filter's native Back calls Player.closeContainer(), which closes
            // the player's vanilla menu rather than the detached filter. EnderCore
            // marks only hand-backed player slots as unavailable for pickup.
            var player = context.minecraft().player;
            if (player != null && EnderMachines.handFilter(screen.getMenu(), player)) {
                context.windowHandle().close();
            } else if (context instanceof DesktopInputContext<?, ?> input) {
                input.sendPayload(ServerboundOpenConduitFilterMenu.TYPE.id().withPath(ConduitBinding.BACK), new byte[0]);
            }
            return true;
        }
        if (source.regionId().startsWith("conduit-tab-") && screen.getMenu() instanceof ConduitMenu menu) {
            int index = ((int) source.y() - 4) / 24;
            var connected = menu.getConnectedConduits();
            if (button == 0 && index >= 0 && index < connected.size() && connected.get(index) != menu.getConduit()
                    && context instanceof DesktopInputContext<?, ?> input)
                input.sendPayload(ServerboundOpenConduitFilterMenu.TYPE.id().withPath(ConduitBinding.TAB), new byte[] {(byte) index});
            return true;
        }
        return false;
    }

    static void advance(PickerAccess access, boolean forward) {
        if (access.siu$advances()) access.siu$cycle(forward);
    }

    static void choose(PickerAccess access, Enum<?> option) {
        access.siu$choose(option);
    }

    static boolean scroll(AbstractWidget widget, double x, double y, double horizontal, double vertical) {
        return widget.mouseScrolled(x, y, horizontal, vertical);
    }

    static void paint(DesktopRenderContext<?, ?> context, AbstractWidget icon, int x, int y) {
        EnderTemplate.paintIcon(context, icon, x, y);
    }
}
