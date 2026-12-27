package com.salts_inventory_update.compat.pocket;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.SessionFragments;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the native counters, hover details, scrolling arrows and wheel handling together. */
public final class PocketWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    public interface Scroll { int siu$pocketScroll(); }

    private final SessionFragments stream = new SessionFragments();
    private int hovered = -1;

    public static void initializeClient() {
        NativeWindowPolish.installTemplate(PocketSessions.MOD, PocketSessions.MENU, PocketWindow::new);
        DesktopClientApi.onClientStarted(client -> {
            PocketSessions.install();
            CompatibilityRegistrations.register(PocketSessions.MOD, () -> {
                var type = NativeMenuSupport.type(PocketSessions.MENU);
                if (type == null) return;
                DesktopMenuFactories.register(type, (mc, player, id, data) -> {
                    var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
                    try {
                        var menu = PocketData.create(id, player.getInventory(), buffer);
                        if (buffer.isReadable()) throw new IllegalArgumentException("Trailing Pocket Storage opening data");
                        return menu;
                    } finally {
                        buffer.release();
                    }
                });
            });
        });
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // The top bevel starts one pixel above the arrow button. Keep both
        // bevels and leave the button and cell hit boxes in publisher coordinates.
        return DesktopNativeLayout.builder().keep("pocket", new DesktopWindowBounds(7, 17, 162, 76), 0, 0).build();
    }

    private static int cell(DesktopWindowContext<?, ?> context, double x, double y) {
        if (!(context instanceof DesktopNativeContext<?, ?> nativeContext)) return -1;
        var point = nativeContext.nativeSourceAt(x, y).orElse(null);
        return point == null ? -1 : PocketAction.cell(point.x(), point.y());
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> context) {
        if (PocketData.DROP) hovered = cell(context, context.mouseX(), context.mouseY());
    }

    @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, KeyEvent event) {
        if (!PocketData.DROP || hovered < 0 || !context.minecraft().options.keyDrop.matches(event.key(), event.scancode()))
            return false;
        return send(context, hovered, false, true);
    }

    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> context,
                                          MouseButtonEvent event, boolean twice) {
        if (event.button() != 0 && event.button() != 1) return false;
        int index = cell(context, event.x(), event.y());
        if (index < 0) return false;
        var player = context.minecraft().player;
        if (player != null && PocketData.hasData(context.carriedStack())) {
            player.sendSystemMessage(Component.translatable("pocketstorage.util.no_data_items"));
            return true;
        }
        return send(context, index, event.button() == 1, false);
    }

    private static boolean send(DesktopInputContext<AbstractContainerMenu, Void> context, int cell,
                                boolean right, boolean drop) {
        // Consume a cell press even if ownership has just changed. Falling through
        // would send the ordinary packet and mutate the publisher's local handler.
        if (context instanceof DesktopNativeContext<?, ?> nativeContext) nativeContext.runNativeAction(screen -> {
            if (!(screen instanceof Scroll grid)) return;
            int index = grid.siu$pocketScroll() + cell;
            if (index >= 0 && index < PocketData.size(context.model()))
                context.sendPayload(PocketData.CHANNEL, new PocketAction(index, !drop && context.shiftDown(),
                        context.ctrlDown(), right, drop).encode());
        });
        return true;
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                         ResourceLocation channel, byte[] fragment) {
        var player = context.minecraft().player;
        if (player == null || !channel.equals(PocketData.CHANNEL) || context.sessionId() != context.model().containerId) return;
        byte[] data = stream.receive(fragment);
        if (data == null) return;
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            var tag = buffer.readNbt();
            if (tag == null || buffer.isReadable()) throw new IllegalArgumentException("Invalid Pocket Storage snapshot");
            PocketData.load(context.model(), player, tag);
        } finally {
            buffer.release();
        }
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) { stream.clear(); }
}
