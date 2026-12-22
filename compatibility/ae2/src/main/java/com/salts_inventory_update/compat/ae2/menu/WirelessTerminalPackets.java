package com.salts_inventory_update.compat.ae2.menu;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * WTLib's selector looks up the universal item through player.containerMenu.
 * Only its selected terminal name (or cycle direction) crosses the desktop
 * boundary. The server supplies the actual item, locator, menu and opener.
 */
public final class WirelessTerminalPackets {
    private static final String WT = "de.mari_023.ae2wtlib.";
    private static final String NETWORK = WT + "networking.";
    private static final String SELECT = NETWORK + "SelectTerminalPacket";
    private static final String CYCLE = NETWORK + "CycleTerminalPacket";
    private static final String LEGACY_CYCLE = NETWORK + "c2s.CycleTerminalPacket";
    private static final String HOTKEY = "appeng.core.network.serverbound.HotkeyPacket";
    private static final String DEFINITION = WT + "api.registration.WTDefinition";
    private static final int MAX_NAME_BYTES = 256;

    private WirelessTerminalPackets() {}

    public static boolean route(Object packet, ItemStack source, Consumer<byte[]> send) {
        try {
            var type = packet.getClass();
            switch (type.getName()) {
                case HOTKEY -> {
                    // WTLib 26's TerminalSelectionPanel sends a global AE2 hotkey. Running
                    // it globally can reopen a different item's menu and leave this WUT
                    // ticking with another terminal's settings. Resolve only this selector.
                    if (source.isEmpty() || !source.getItem().getClass().getName().equals(WT + "api.terminal.ItemWUT"))
                        return false;
                    var hotkey = (String) type.getMethod("hotkey").invoke(packet);
                    var definition = Class.forName(DEFINITION);
                    var hotkeyName = definition.getMethod("hotkeyName");
                    for (var terminal : (Collection<?>) definition.getMethod("wirelessTerminals").invoke(null)) {
                        if (hotkey.equals(hotkeyName.invoke(terminal))) {
                            var name = (String) definition.getMethod("terminalName").invoke(terminal);
                            send.accept(name.getBytes(StandardCharsets.UTF_8));
                            return true;
                        }
                    }
                    return false;
                }
                case LEGACY_CYCLE -> {
                    var buffer = (ByteBuf) type.getMethod("getPacketBuffer").invoke(packet);
                    try {
                        if (buffer.readableBytes() != 1) throw new IllegalStateException("Unexpected WTLib cycle payload");
                        send.accept(new byte[]{buffer.readByte()});
                    } finally {
                        buffer.release();
                    }
                }
                case CYCLE -> send.accept(new byte[]{
                        (byte) ((boolean) type.getMethod("isRightClick").invoke(packet) ? 1 : 0)});
                case SELECT -> {
                    var definition = type.getMethod("terminal").invoke(packet);
                    var name = (String) definition.getClass().getMethod("terminalName").invoke(definition);
                    send.accept(name.getBytes(StandardCharsets.UTF_8));
                }
                default -> { return false; }
            }
            return true;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read WTLib terminal choice", e);
        }
    }

    private static Object selection(ItemStack stack, byte[] data) throws ReflectiveOperationException {
        if (stack.isEmpty() || data.length == 0 || data.length > MAX_NAME_BYTES) return null;
        String item = stack.getItem().getClass().getName();
        boolean legacy = item.equals(WT + "wut.ItemWUT");
        if (!legacy && !item.equals(WT + "api.terminal.ItemWUT")) return null;
        if (data.length == 1 && (data[0] == 0 || data[0] == 1)) {
            return Class.forName(legacy ? LEGACY_CYCLE : CYCLE).getConstructor(boolean.class).newInstance(data[0] == 1);
        }
        if (legacy) return null;
        var type = Class.forName(DEFINITION);
        var available = (Collection<?>) type.getMethod("wirelessTerminals").invoke(null);
        var key = type.getMethod("terminalName");
        var name = new String(data, StandardCharsets.UTF_8);
        for (var definition : available) {
            if (!name.equals(key.invoke(definition))) continue;
            var installed = Class.forName(WT + "api.terminal.WUTHandler").getMethod("hasTerminal", ItemStack.class, type);
            if (!(boolean) installed.invoke(null, stack, definition)) return null;
            return Class.forName(SELECT).getConstructor(type).newInstance(definition);
        }
        return null;
    }

    public static void switchTerminal(DesktopServerPayloadContext<?> request, ItemStack stack) {
        var player = request.player();
        var menu = request.menu();
        if (!menu.stillValid(player)) {
            request.reject("Wireless menu is no longer valid");
            return;
        }
        try {
            var packet = selection(stack, request.data());
            if (packet == null) {
                request.reject("Terminal not installed on this item");
                return;
            }
            var previous = player.containerMenu;
            menu.setCarried(request.carriedStack());
            player.containerMenu = menu;
            try {
                DesktopSessions.withSessionTransition(player, request.sessionId(), () -> process(player, packet));
            } finally {
                try {
                    if (DesktopSessions.hasOpenSessionMatching(player, candidate -> candidate == menu))
                        request.setCarriedStack(menu.getCarried());
                    else menu.setCarried(player.inventoryMenu.getCarried().copy());
                    request.broadcastChanges();
                } finally {
                    if (player.containerMenu == menu) player.containerMenu = previous;
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot resolve WTLib terminal choice", e);
        }
    }

    private static void process(Player player, Object packet) {
        try {
            var type = packet.getClass();
            var buffer = type.getName().equals(LEGACY_CYCLE)
                    ? (ByteBuf) type.getMethod("getPacketBuffer").invoke(packet) : null;
            try {
                type.getMethod("processPacketData", Player.class).invoke(packet, player);
            } finally {
                if (buffer != null) buffer.release();
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot switch wireless terminal", e);
        }
    }
}
