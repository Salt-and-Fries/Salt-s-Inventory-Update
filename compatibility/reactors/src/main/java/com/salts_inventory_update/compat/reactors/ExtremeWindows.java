package com.salts_inventory_update.compat.reactors;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import it.zerono.mods.zerocore.lib.item.inventory.container.ModTileContainer;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class ExtremeWindows implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private static final int PORT_TOP = 21;
    private static final int PLAYER_TOP = 82;
    private static List<MenuType<AbstractContainerMenu>> types = List.of();
    private boolean acknowledge = ExtremeVersion.REQUIRES_ACK;
    private Runnable releaseSchema;

    private ExtremeWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> {
            ExtremeMenus.register();
            types = ExtremeMenus.IDS.stream().map(NativeMenuSupport::type).filter(Objects::nonNull).toList();
        });
        for (var id : ExtremeMenus.IDS)
            NativeWindowPolish.installTemplate(ExtremeMenus.MOD, id, ExtremeWindows::new);
    }

    public static ModTileContainer<?> find(int id) {
        for (var type : types)
            if (DesktopClientApi.findHostedMenu(id, type) instanceof ModTileContainer<?> menu) return menu;
        return null;
    }

    public static boolean route(AbstractContainerScreen<?> screen, String command, CompoundTag parameters) {
        var menu = screen.getMenu();
        if (!ExtremeMenus.bound(menu)) return false;
        for (var action : ExtremeMenus.Action.values()) {
            if (!action.offered(menu) || !command.equals(action.command())) continue;
            boolean discard = action.dump() && parameters != null && parameters.getBoolean("void");
            return DesktopClientApi.routeNativePayload(screen, ExtremeMenus.ACTION,
                    new byte[]{(byte) action.ordinal(), (byte) (discard ? 1 : 0)}) != DesktopNativePayload.UNHOSTED;
        }
        return false;
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (!acknowledge || !context.visible() || !(context instanceof DesktopNativeContext<?, ?> nativeContext)) return;
        nativeContext.runNativeAction(screen -> {
            if (!(screen instanceof AbstractContainerScreen<?> owner) || owner.getMenu() != context.model()
                    || !(context.model() instanceof ModTileContainer<?> port)) return;
            if (releaseSchema == null) releaseSchema = ExtremeVersion.publish(port);
            if (DesktopClientApi.routeNativePayload(owner, ExtremeMenus.READY, new byte[0])
                    == DesktopNativePayload.QUEUED) acknowledge = false;
        });
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (releaseSchema != null) {
            releaseSchema.run();
            releaseSchema = null;
            acknowledge = ExtremeVersion.REQUIRES_ACK;
        }
    }

    @Override public DesktopWindowBounds nativeSlotBounds(int menuSlotId, DesktopWindowBounds cell) {
        // SlotsGroup translates its children through the control's padding
        // as the panel is laid out. A temporary position in the title strip
        // is never a well. That strip belongs to the status and guide controls.
        return cell.y() < PORT_TOP ? null : cell;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // ZeroCore positions the status LED and the book shortcut inside
        // its title. Keep their hit surfaces on the unused outer margins.
        int width = context.nativeView().imageBounds().width();
        return DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(4, PORT_TOP, width - 8, PLAYER_TOP - PORT_TOP), 0, 0)
                .keep("status", new DesktopWindowBounds(7, 7, 10, 10), 4, 4)
                .keep("guide", new DesktopWindowBounds(width - 18, 6, 12, 12), width - 24, 4)
                .build();
    }
}
