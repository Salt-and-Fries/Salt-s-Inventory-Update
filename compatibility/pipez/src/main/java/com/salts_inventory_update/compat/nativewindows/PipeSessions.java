package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import de.maxhenkel.pipez.corelib.net.Message;
import de.maxhenkel.pipez.gui.ExtractContainer;
import de.maxhenkel.pipez.gui.FilterContainer;
import de.maxhenkel.pipez.gui.IPipeContainer;
import de.maxhenkel.pipez.net.*;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Use the current pipe's real menu, including its side, upgrade and filter registry. */
public final class PipeSessions {
    static final String MOD = "pipez";
    static final String EXTRACT = "pipez:extract";
    static final String FILTER = "pipez:filter";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private PipeSessions() {}

    // Declaration order is the SimpleChannel discriminator in 1.20.1.
    enum Control {
        DISTRIBUTION(CycleDistributionMessage::new),
        REDSTONE(CycleRedstoneModeMessage::new),
        FILTER_MODE(CycleFilterModeMessage::new),
        UPDATE(UpdateFilterMessage::new),
        REMOVE(RemoveFilterMessage::new),
        EDIT(EditFilterMessage::new),
        RETURN(OpenExtractMessage::new);

        final Supplier<Message<?>> create;

        Control(Supplier<Message<?>> create) { this.create = create; }

        boolean accepts(boolean editor) {
            return this == UPDATE || editor == (this == RETURN);
        }
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        CompatibilityRegistrations.register(MOD, () -> {
            bind(EXTRACT, false);
            bind(FILTER, true);
        });
    }

    private static void bind(String id, boolean editor) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, true);
        PipeWire.register(type, editor);
    }

    static void receive(DesktopServerPayloadContext<AbstractContainerMenu> c, Control channel) {
        var player = c.player();
        var menu = c.menu();
        boolean editor = menu instanceof FilterContainer;
        if (!c.visible() || player.isSpectator() || (!editor && !(menu instanceof ExtractContainer))
                || !menu.stillValid(player)) return;
        var pipe = ((IPipeContainer) menu).getPipe();
        if (pipe == null || pipe.isRemoved()) return;
        var bytes = new FriendlyByteBuf(Unpooled.wrappedBuffer(c.data()));
        Message<?> message;
        try {
            Control control = PipeWire.control(channel, bytes);
            if (control == null || !control.accepts(editor) || bytes.readableBytes() < Integer.BYTES) {
                c.reject("Unexpected Pipez message");
                return;
            }
            // Every upstream message ends in the selected pipe index. ExtractScreen
            // switches its own tab locally, so the initial page can legitimately differ.
            int index = bytes.getInt(bytes.writerIndex() - Integer.BYTES);
            if (index < 0 || index >= pipe.getPipeTypes().length
                    || (editor && index != ((FilterContainer) menu).getIndex())) {
                c.reject("Invalid Pipez tab");
                return;
            }
            message = PipeWire.decode(control.create.get(), bytes, player);
            if (bytes.isReadable()) {
                c.reject("Trailing Pipez data");
                return;
            }
        } catch (IndexOutOfBoundsException | DecoderException malformed) {
            c.reject("Incomplete Pipez action");
            return;
        } finally {
            bytes.release();
        }
        // Editing, submitting and cancelling an entry all open a successor menu.
        DesktopSessions.withSessionTransition(player, c.sessionId(), () -> PipeWire.execute(message, player));
    }
}
