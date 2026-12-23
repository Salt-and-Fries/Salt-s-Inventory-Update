package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Preserve the publisher's variable-height listing, order slot and two mode tabs.
 * Only the native player panel is removed. Every reply stays with its original screen. */
public abstract class OccultStorageWindow implements DesktopNativeTemplate<AbstractContainerMenu, SessionFragments> {
    private static final ThreadLocal<Screen> REPLY = new ThreadLocal<>();

    static void install(Supplier<OccultStorageWindow> factory) {
        if (!DesktopEnvironment.isModLoaded(OccultStorage.MOD)) return;
        DesktopClientApi.onClientStarted(client -> OccultStorage.register());
        for (var path : OccultStorage.MENUS)
            NativeWindowPolish.installTemplate(OccultStorage.MOD, "occultism:" + path, factory::get);
    }

    @Override public SessionFragments createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new SessionFragments();
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        var original = context.originalTitle();
        String key = original.getString();
        return switch (key) {
            case "stable_wormhole", "storage_controller" -> Component.translatable("block.occultism." + key);
            case "storage_remote" -> Component.translatable("item.occultism.storage_remote");
            default -> original;
        };
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, SessionFragments> context) {
        int rows = ((OccultStorage.Geometry) context.model()).siu$rows();
        return layout(context.nativeView(), rows);
    }

    static DesktopNativeLayout layout(DesktopNativeView view, int rows) {
        var grid = view.slotBounds(1, 9).orElseThrow();
        var order = view.slotBounds(10).orElseThrow();
        boolean modern = order.x() < 0;
        int top = -(modern ? 24 : 33) - 18 * rows;
        int left = grid.x() - (modern ? 63 : 36);
        int height = grid.y() + grid.height() + (modern ? 6 : 5) - top;
        int pad = modern ? 5 : 12;
        var terminal = new DesktopWindowBounds(left, top, modern ? 218 : 176, height);
        var request = new DesktopWindowBounds(order.x() - pad, order.y() - pad, 18 + pad * 2, 18 + pad * 2);
        // On classic screens these tabs used to sit beside the now-detached player inventory.
        int width = modern ? 26 : 24;
        var tabs = new DesktopWindowBounds(modern ? -2 : 27, modern ? 0 : 72, width, 58);
        return DesktopNativeLayout.builder().keep("terminal", terminal, 0, 0)
            .exterior("order", request, -request.width() - 4, 25)
            .exterior("mode", tabs, -width, 20 + height - tabs.height()).build();
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        if (context instanceof DesktopInputContext<?, ?> input) OccultWire.refresh(input);
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        context.state().clear();
    }

    public static Screen replyTarget(Screen original) {
        Screen target = REPLY.get();
        return target == null ? original : target;
    }

    protected void receive(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context, Object key, byte[] part) {
        if (!OccultWire.snapshot(key)) return;
        byte[] update = context.state().receive(part);
        if (update == null || !(context instanceof DesktopNativeContext<?, ?> nativeContext)) return;
        nativeContext.runNativeAction(screen -> {
            var client = context.minecraft();
            var buffer = OccultWire.buffer(Unpooled.wrappedBuffer(update), client.player);
            var previous = REPLY.get();
            try {
                String name = switch (buffer.readUnsignedByte()) {
                    case 1 -> "MessageUpdateStacks";
                    case 2 -> "MessageUpdateLinkedMachines";
                    default -> throw new IllegalArgumentException("Unknown Occultism storage update");
                };
                var packet = OccultStorage.decode(buffer, name);
                REPLY.set(screen);
                OccultWire.received(packet, "onClientReceived", Minecraft.class, client, Player.class, client.player);
            } finally {
                if (previous == null) REPLY.remove();
                else REPLY.set(previous);
                buffer.release();
            }
        });
    }
}
