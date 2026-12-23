package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.OrderedFrames;
import com.salts_inventory_update.compat.RegistrationSet;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import wile.redstonepen.blocks.ControlBox.ControlBoxUiContainer;

/** Redstone Pen's ordinary listener broadcast checks only the player's current
 * menu number. Separate owner-scoped port updates from editor input. */
public final class PenSessions implements DesktopServerWindowHandler<AbstractContainerMenu, PenSessions.Poll> {
    static final String ID = "redstonepen:ct_control_box";
    static final ResourceLocation CODE = ResourceLocation.tryParse("salts_inventory_compat:redstonepen/code");
    static final ResourceLocation START = ResourceLocation.tryParse("salts_inventory_compat:redstonepen/start");
    static final ResourceLocation VALUES = ResourceLocation.tryParse("salts_inventory_compat:redstonepen/values");
    private static final int MAX_CODE = 1024; // GuiTextEditing.MultiLineTextBox
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    static final class Poll {
        CompoundTag previous;
        int remaining;
    }

    public static void initializeCommon() {
        // The loader can initialize Compatibility before Redstone Pen registers its menu.
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        CompatibilityRegistrations.register("redstonepen", PenSessions::bind);
    }

    private static void bind() {
        var type = NativeMenuSupport.type(ID);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, false);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerWindow(type, new PenSessions());
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = PenSessions::edit;
        DesktopServerApi.registerNativePayload(type, CODE, handler);
        DesktopServerApi.registerNativePayload(type, START, handler);
    }

    private static void edit(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !(context.menu() instanceof ControlBoxUiContainer menu)
                || menu.player() != player || !menu.stillValid(player)) return;
        var box = menu.te();
        if (box == null || box.isRemoved()) return;
        var data = context.data();
        if (CODE.equals(context.channel()) && data.length <= MAX_CODE * 3) {
            String code = new String(data, StandardCharsets.UTF_8);
            if (code.length() <= MAX_CODE) {
                box.setCode(code);
                return;
            }
        } else if (START.equals(context.channel()) && data.length == 1 && (data[0] == 0 || data[0] == 1)) {
            // Same two changes as onClientPacketReceived("enabled"), without
            // broadcasting the entire program to other players' menu numbers.
            box.setEnabled(!box.getEnabled());
            box.setRcaPlayerUUID(box.getEnabled() && data[0] == 1 ? player.getUUID() : null);
            return;
        }
        context.reject("Invalid control box edit");
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public Poll createState(DesktopServerSessionContext<AbstractContainerMenu, Poll> context) {
        return new Poll();
    }

    @Override public void visibilityChanged(DesktopServerSessionContext<AbstractContainerMenu, Poll> context, boolean visible) {
        context.state().previous = null;
        context.state().remaining = 0;
    }

    @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, Poll> context) {
        if (!context.visible() || !(context.menu() instanceof ControlBoxUiContainer menu)
                || --context.state().remaining > 0 || !menu.stillValid(context.player())) return;
        // Match containerTick's two skipped ticks between polls. Send only
        // changed values after the opening snapshot, never overwrite typing.
        var poll = context.state();
        poll.remaining = 3;
        var box = menu.te();
        if (box == null || box.isRemoved()) return;
        var snapshot = menu.composeServerData(box, true);
        if (poll.previous != null) snapshot.remove("code");
        if (snapshot.equals(poll.previous)) return;
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeNbt(snapshot);
            OrderedFrames.send(buffer.nioBuffer(), bytes ->
                    DesktopSessions.sendSessionPayload(context.player(), context.sessionId(), VALUES, bytes));
            snapshot.remove("code");
            poll.previous = snapshot;
        } finally {
            buffer.release();
        }
    }
}
