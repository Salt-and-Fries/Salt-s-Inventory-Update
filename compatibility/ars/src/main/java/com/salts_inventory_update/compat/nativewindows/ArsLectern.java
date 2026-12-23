package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.SessionFragments;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Ars addresses its terminal traffic to the player's current screen. A desktop can
 * have independent ledgers, tab selections and cursors, so bind both directions
 * to the exact menu responsible for the native broadcast. */
public final class ArsLectern {
    static final String MOD = "ars_nouveau";
    static final String ID = MOD + ":storage_lectern";
    static final String ROOT = "com.hollingsworth.arsnouveau.";
    static final String MENU = ROOT + "client.container.CraftingTerminalMenu";
    static final String PACKETS = ROOT + "common.network.";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ArsLectern() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD))
            DesktopEnvironment.onServerStarting(server -> register());
    }

    static synchronized void register() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            var type = NativeMenuSupport.type(ID);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.bindNative(type, false);
            // The listing is virtual. The only homogeneous grid of real slots
            // belongs to the recipe and must never be bulk-sorted or emptied.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            DesktopExternalItemSources.register(type, ArsLecternSources::acquire);
            ArsLecternWire.register(type);
        });
    }

    public static boolean reply(ServerPlayer player, Object packet) {
        if (!packet.getClass().getName().startsWith(PACKETS)) return false;
        int kind = switch (packet.getClass().getSimpleName()) {
            case "ServerToClientStoragePacket" -> 1;
            case "UpdateStorageItemsPacket" -> 2;
            case "SetTerminalSettingsPacket" -> 3;
            default -> 0;
        };
        if (kind == 0) return false;
        var menu = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (menu == null || !menu.getClass().getName().equals(MENU)
                || !DesktopSessions.hasOpenSessionMatching(player, open -> open == menu)) return false;
        byte[] data = ArsLecternWire.encode(player, packet, kind);
        SessionFragments.send(data, fragment -> DesktopSessions.sendSessionPayload(
                player, menu.containerId, ArsLecternWire.SNAPSHOT, fragment));
        return true;
    }

    static Object member(Object target, String key) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(key);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException inherited) {
                // The 1.20.1 menu and screen put their storage state on the parent.
            } catch (IllegalAccessException error) {
                throw new IllegalStateException("Cannot access Ars field " + key, error);
            }
        }
        throw new IllegalStateException("Missing Ars field " + key);
    }

    static boolean authorized(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        var player = context.player();
        return menu.getClass().getName().equals(MENU) && context.sessionId() == menu.containerId
                && !player.isSpectator() && context.visible()
                && DesktopSessions.activeNetworkMenu(player).orElse(null) == menu
                && member(menu, "te") instanceof BlockEntity tile && live(player, tile) && menu.stillValid(player);
    }

    static boolean live(ServerPlayer player, BlockEntity tile) {
        return !tile.isRemoved() && tile.getLevel() instanceof ServerLevel owner && owner.getServer() == player.level().getServer()
                && owner.getServer().getLevel(owner.dimension()) == owner && owner.hasChunkAt(tile.getBlockPos())
                && owner.getBlockEntity(tile.getBlockPos()) == tile;
    }

    static boolean validSettings(AbstractContainerMenu menu, int mode, int sort, int search, String tab) {
        return mode >= 0 && mode <= 1 && sort >= 0 && sort <= 1 && search >= 0 && search <= 1
                && (tab == null || ((List<?>) ForeignMenuAccess.invoke(member(menu, "te"), "getTabNames")).contains(tab));
    }

    static void interact(DesktopServerPayloadContext<AbstractContainerMenu> context, boolean all, Runnable action) {
        // Space deposits every main inventory stack. No underlying Ars path knows
        // about other desktop windows' locked portable devices.
        if (all && DesktopItemSources.hasLockedSourceInRange(context.player(), 9, 36)) return;
        var menu = context.menu();
        var previous = menu.getCarried();
        menu.setCarried(context.carriedStack());
        net.minecraft.world.item.ItemStack result;
        try {
            action.run();
            result = menu.getCarried();
        } finally {
            menu.setCarried(previous);
        }
        // Commit last. Forge mirrors this result into every open menu, while
        // NeoForge clears each detached cursor after changing the shared one.
        context.setCarriedStack(result);
        context.broadcastChanges();
    }
}
