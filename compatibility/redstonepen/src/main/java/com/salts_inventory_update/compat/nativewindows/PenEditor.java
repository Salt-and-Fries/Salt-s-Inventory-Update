package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.compat.OrderedFrames;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import wile.redstonepen.blocks.ControlBox.ControlBoxUiContainer;

/** Retain the textured editor, symbol/error gutter and port readouts. The
 * original 238x206 canvas has an empty left margin and a player-only hotbar.
 * The multiline editor extends through y=181 inclusive, one row below
 * the visible text background. Cropping the hitbox makes it lose focus. */
public final class PenEditor extends CompactNativeTemplate<OrderedFrames> {
    private PenEditor() {
        super(view -> DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(12, 0, 226, 182), 0, 0).build());
    }

    public static void initializeClient() {
        NativeWindowPolish.installTemplate("redstonepen", PenSessions.ID, PenEditor::new);
    }

    public static boolean useOriginalTransport(AbstractContainerScreen<?> screen, String action, CompoundTag values) {
        var outcome = switch (action) {
            case "codeupdate" -> DesktopClientApi.routeNativePayload(screen, PenSessions.CODE,
                    values.getString("code").getBytes(StandardCharsets.UTF_8));
            case "enabled" -> DesktopClientApi.routeNativePayload(screen, PenSessions.START,
                    new byte[]{(byte) (values.getBoolean("withrca") ? 1 : 0)});
            default -> throw new IllegalArgumentException("Unexpected control box edit");
        };
        System.out.println("SIU_PEN action=" + action + " outcome=" + outcome + " hosted="
                + (DesktopClientApi.findHostedMenu(screen.getMenu().containerId, screen.getMenu().getType()) == screen.getMenu()));
        return outcome == DesktopNativePayload.UNHOSTED;
    }

    @Override public OrderedFrames createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new OrderedFrames();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context,
                                        ResourceLocation channel, byte[] data) {
        if (!PenSessions.VALUES.equals(channel) || !(context.model() instanceof ControlBoxUiContainer menu)) return;
        var frame = context.state().accept(data);
        if (frame == null || !context.visible()) return;
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(frame));
        try {
            var snapshot = buffer.readNbt();
            if (snapshot == null || buffer.isReadable()) throw new IllegalArgumentException("Invalid control box frame");
            // The publisher stores just one pending update. Preserve opening
            // code if port data arrives again before the next client tick.
            menu.onServerPacketReceived(menu.containerId, menu.fetchReceivedServerData().merge(snapshot));
        } finally {
            buffer.release();
        }
    }
}
