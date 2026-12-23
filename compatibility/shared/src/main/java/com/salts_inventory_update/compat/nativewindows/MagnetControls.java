package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Constructor;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** SuperMartijn642's packets share a single channel. The magnet and the two
 * coil menus accept different actions and consult the active vanilla menu. */
enum MagnetControls {
    HELD("container", "MagnetContainer", 19, 100),
    BASIC("demagnetization_coil_container", "DemagnetizationCoilContainer", 17, 77),
    FILTERED("filtered_demagnetization_coil_container", "FilteredDemagnetizationCoilContainer", 17, 109);

    static final String MOD = "simplemagnets";
    private static final String ROOT = "com.supermartijn642.simplemagnets.";
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();
    private static final Set<String> ITEM_ACTIONS = Set.of("ToggleItems", "ToggleXp", "IncreaseItemRange",
            "DecreaseItemRange", "IncreaseXpRange", "DecreaseXpRange", "ToggleMagnetWhitelist", "ToggleMagnetDurability");
    private static final Set<String> COIL_ACTIONS = Set.of("IncreaseXRange", "IncreaseYRange", "IncreaseZRange",
            "DecreaseXRange", "DecreaseYRange", "DecreaseZRange", "ToggleShowRange");
    final String id;
    private final String menuClass;
    private final int top;
    private final int bottom;

    MagnetControls(String path, String menuClass, int top, int bottom) {
        this.id = "simplemagnets:" + path;
        this.menuClass = "com.supermartijn642.simplemagnets.gui." + menuClass;
        this.top = top;
        this.bottom = bottom;
    }

    DesktopNativeLayout layout(DesktopNativeView view) {
        var body = new DesktopWindowBounds(4, top, view.imageBounds().width() - 8, bottom - top);
        return DesktopNativeLayout.builder().keep("machine", body, 0, 0).build();
    }

    static synchronized void bind(BiConsumer<MenuType<AbstractContainerMenu>,
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>> register) {
        try {
            var channel = Class.forName(ROOT + "SimpleMagnets").getField("CHANNEL").get(null);
            var table = channel.getClass().getDeclaredField("packetsByClass");
            table.setAccessible(true);
            var mappings = (Map<?, ?>) table.get(channel);
            for (var panel : values()) {
                var type = NativeMenuSupport.type(panel.id);
                if (type == null || !REGISTERED.add(type)) continue;
                if (panel == HELD) bindItem(type);
                var actions = panel.actions(mappings);
                register.accept(type, context -> panel.handle(context, actions));
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Simple Magnets controls", error);
        }
    }

    private static void bindItem(MenuType<AbstractContainerMenu> type) throws ReflectiveOperationException {
        var slot = Class.forName(HELD.menuClass).getField("slot");
        DesktopItemSources.register(type, (player, menu) -> {
            try {
                int index = slot.getInt(menu);
                var stack = player.getInventory().getItem(index);
                var item = stack.getItem();
                if (stack.isEmpty() || !item.getClass().getName().equals(ROOT + "AdvancedMagnet"))
                    throw new IllegalStateException("Missing advanced magnet");
                return new DesktopItemSources.Source(index, HELD.id + "/" + index, stack,
                        candidate -> player instanceof ServerPlayer ? candidate == stack : candidate.is(item));
            } catch (IllegalAccessException error) {
                throw new IllegalStateException("No magnet slot", error);
            }
        });
    }

    // Resolve the actual registration order. Unrelated keybinds and client
    // messages on this channel must never be replayed as a menu command.
    private Map<Integer, Constructor<?>> actions(Map<?, ?> mappings) throws ReflectiveOperationException {
        var prefix = ROOT + "packets." + (this == HELD ? "magnet" : "demagnetization_coil") + ".Packet";
        var actions = new HashMap<Integer, Constructor<?>>();
        for (var entry : mappings.entrySet()) {
            var message = (Class<?>) entry.getKey();
            if (!message.getName().startsWith(prefix)) continue;
            String name = message.getName().substring(prefix.length());
            boolean allowed = this == HELD ? ITEM_ACTIONS.contains(name) : COIL_ACTIONS.contains(name)
                    || this == FILTERED && (name.equals("ToggleWhitelist") || name.equals("ToggleDurability"));
            if (!allowed) continue;
            int index = (int) ForeignMenuAccess.invoke(entry.getValue(), "index");
            actions.put(index, this == HELD ? message.getConstructor() : message.getConstructor(BlockPos.class));
        }
        int expected = this == HELD ? ITEM_ACTIONS.size() : COIL_ACTIONS.size() + (this == FILTERED ? 2 : 0);
        if (actions.size() != expected) throw new IllegalStateException("Incomplete control map for " + id);
        return Map.copyOf(actions);
    }

    private void handle(DesktopServerPayloadContext<AbstractContainerMenu> context, Map<Integer, Constructor<?>> actions) {
        var player = context.player();
        var menu = context.menu();
        var data = context.data();
        if (!context.visible() || player.isSpectator() || !menu.getClass().getName().equals(menuClass)
                || !menu.stillValid(player) || data.length != (this == HELD ? 4 : 13)) return;
        var buffer = ByteBuffer.wrap(data);
        var action = actions.get(buffer.getInt());
        if (action == null) return;
        // Coil buttons use an undimensioned block position in the player's world.
        var pos = this == HELD ? null : (BlockPos) ForeignMenuAccess.invoke(menu, "getBlockEntityPos");
        if (this != HELD && (pos == null || buffer.getLong() != pos.asLong() || buffer.get() != 0
                || !pos.closerToCenterThan(player.position(), 8))) return;
        DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
            try {
                var message = pos == null ? action.newInstance() : action.newInstance(pos);
                var packetContext = Class.forName("com.supermartijn642.core.network.PacketContext");
                var receiver = packetContext.getConstructors()[0];
                Object source;
                if (receiver.getParameterCount() == 3) {
                    var side = receiver.getParameterTypes()[0].getField("SERVER").get(null);
                    source = receiver.newInstance(side, player, player.level().getServer());
                } else {
                    var neo = Class.forName("net.neoforged.neoforge.network.handling.ServerPayloadContext");
                    var channel = Class.forName(ROOT + "SimpleMagnets").getField("CHANNEL").get(null);
                    var name = channel.getClass().getDeclaredField("channelName");
                    name.setAccessible(true);
                    source = receiver.newInstance(neo.getConstructors()[0].newInstance(player.connection, name.get(channel)));
                }
                action.getDeclaringClass().getMethod("handle", packetContext).invoke(message, source);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot apply magnet control", error);
            }
        });
        context.broadcastChanges();
    }
}
