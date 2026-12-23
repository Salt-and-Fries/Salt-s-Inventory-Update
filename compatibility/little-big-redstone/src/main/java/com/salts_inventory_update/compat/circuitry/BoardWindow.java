package com.salts_inventory_update.compat.circuitry;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.compat.OrderedFrames;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import io.netty.buffer.Unpooled;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.swedz.little_big_redstone.gui.microchip.MicrochipMenu;
import net.swedz.little_big_redstone.gui.microchip.MicrochipScreen;
import net.swedz.little_big_redstone.network.LBRPackets;
import net.swedz.little_big_redstone.network.packet.UpdateComponentsMicrochipMenuPacket;
import net.swedz.little_big_redstone.network.packet.UpdateMicrochipMenuPacket;

abstract class BoardWindow extends CompactNativeTemplate<OrderedFrames> {
    private static final DesktopNativeLayout BOARD = board(false);
    private static final DesktopNativeLayout WITH_ARRAY = board(true);

    BoardWindow() {
        super(view -> BOARD);
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context) {
        var original = context.originalTitle();
        // The block supplies a block.* key while the shipped color labels are item.* only.
        if (original.getContents() instanceof TranslatableContents text
                && text.getKey().startsWith("block.little_big_redstone.") && text.getKey().endsWith("_microchip")
                && !Language.getInstance().has(text.getKey())) {
            String item = "item." + text.getKey().substring("block.".length());
            if (Language.getInstance().has(item)) return Component.translatable(item);
        }
        return original;
    }

    private static DesktopNativeLayout board(boolean array) {
        var builder = DesktopNativeLayout.builder();
        int start = array ? 78 : 0;
        if (array) builder.keep("array", new DesktopWindowBounds(-76, 9, 72, 126), 0, 0);
        return builder.keep("machine", new DesktopWindowBounds(7, 7, 242, 130), start, 0)
                .keep("thermometer", new DesktopWindowBounds(10, 146, 23, 74), start + 246, 28)
                .build();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, OrderedFrames> context) {
        return context.model() instanceof MicrochipMenu board && board.getLogicArrayItemHandler().shouldDisplay()
                ? WITH_ARRAY : BOARD;
    }

    @Override public OrderedFrames createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new OrderedFrames();
    }

    static void receive(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context,
                        Object channel, byte[] data) {
        boolean all = LBRPackets.getType(UpdateMicrochipMenuPacket.class).id().equals(channel);
        if (!all && !LBRPackets.getType(UpdateComponentsMicrochipMenuPacket.class).id().equals(channel)) return;
        var frame = context.state().accept(data);
        if (frame == null || !context.visible() || !(context.model() instanceof MicrochipMenu menu)) return;
        var buffer = Unpooled.wrappedBuffer(frame);
        try {
            if (all) {
                var update = UpdateMicrochipMenuPacket.STREAM_CODEC.decode(buffer);
                if (buffer.isReadable() || update.containerId() != menu.containerId)
                    throw new IllegalArgumentException("Mismatched microchip snapshot");
                menu.microchip().loadFrom(update.microchip());
                if (context instanceof DesktopNativeContext<?, ?> host) host.runNativeAction(screen -> {
                    if (screen instanceof MicrochipScreen board && board.getMenu() == menu)
                        board.handleUpdate(update.rerouteWires());
                });
            } else {
                var update = UpdateComponentsMicrochipMenuPacket.STREAM_CODEC.decode(buffer);
                if (buffer.isReadable() || update.containerId() != menu.containerId)
                    throw new IllegalArgumentException("Mismatched microchip delta");
                applyChanges(menu, update);
            }
        } finally {
            buffer.release();
        }
    }

    @SuppressWarnings("unchecked") // LogicEntry exposes a raw self-typed component.
    private static void applyChanges(MicrochipMenu menu, UpdateComponentsMicrochipMenuPacket update) {
        for (var next : update.entries()) {
            var entry = menu.microchip().components().get(next.slot());
            if (entry != null) entry.component().loadFrom(next.component());
        }
    }
}
