package com.salts_inventory_update.compat.apotheosis;

import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The publisher addresses stats, offer clues and reroll results to the current
 * screen. Capture them at their originating menu, including changes caused
 * by a quick move from another desktop window. Flush after the slot update. */
public final class ApothUpdates {
    private static final Map<AbstractContainerMenu, ApothUpdates> OPEN = new IdentityHashMap<>();
    private final ServerPlayer player;
    private final int session;
    private final ApothMenus route;
    private final Object[] clues = new Object[3];
    private Object stats;
    private Object result;

    private ApothUpdates(ServerPlayer player, int session, ApothMenus route) {
        this.player = player;
        this.session = session;
        this.route = route;
    }

    static void open(DesktopServerSessionContext<AbstractContainerMenu, Void> context, ApothMenus route) {
        var menu = context.menu();
        OPEN.put(menu, new ApothUpdates(context.player(), context.sessionId(), route));
        // A pre-filled table can produce its first clues before capture.
        if (route.table()) menu.slotsChanged(menu.getSlot(0).container);
    }

    static void close(AbstractContainerMenu menu) { OPEN.remove(menu); }

    public static boolean capture(AbstractContainerMenu menu, Player player, Object packet) {
        var update = OPEN.get(menu);
        if (update == null || update.player != player || update.session != menu.containerId) return false;
        if (update.route.table()) {
            if (packet.getClass().getName().equals(ApothNetwork.STATS)) {
                update.stats = packet;
                java.util.Arrays.fill(update.clues, null);
                return true;
            }
            if (packet.getClass().getName().equals(ApothNetwork.CLUE)) {
                int slot = (int) field(packet, "slot");
                if (slot < 0 || slot >= update.clues.length) throw new IllegalArgumentException("Invalid clue index");
                update.clues[slot] = packet;
                return true;
            }
        } else if (packet.getClass().getName().equals(ApothNetwork.REROLL)) {
            update.result = packet;
            return true;
        }
        return false;
    }

    static void flush(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        var update = OPEN.get(context.menu());
        if (update == null || !context.visible()) return;
        if (update.stats != null) {
            ApothNetwork.send(context, update.stats);
            update.stats = null;
        }
        for (int i = 0; i < update.clues.length; i++) {
            if (update.clues[i] == null) continue;
            ApothNetwork.send(context, update.clues[i]);
            update.clues[i] = null;
        }
        if (update.result != null) {
            ApothNetwork.send(context, update.result);
            update.result = null;
        }
    }

    /** The older release exposes fields where the newer releases use records. */
    static Object field(Object target, String name) {
        // Raven inherits the clue cache from ApothEnchantmentScreen.
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException inherited) {
                continue;
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException("Inaccessible upstream field " + name, failure);
            }
        }
        throw new IllegalStateException("Missing upstream field " + name);
    }
}
