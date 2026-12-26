package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import static com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess.invoke;

/** The original Forge button sends four independent messages against player.containerMenu.
 * Core forwards only the registered channels from this menu's active native input scope. */
final class ArkeniumForgeActions {
    private static final String ROOT = "com.aetherteam.aetherii.";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ArkeniumForgeActions() { }

    static void initialize() {
        if (!DesktopEnvironment.isModLoaded("aether_ii")) return;
        DesktopEnvironment.onServerStarting(server -> DesktopEnvironment.registerIntegration("aether_ii",
                ArkeniumForgeActions::install));
        install();
    }

    static synchronized void install() {
        var type = NativeMenuSupport.type("aether_ii:arkenium_forge");
        if (type == null || !BOUND.add(type)) return;
        try {
            var owner = Class.forName(ROOT + "inventory.menu.ArkeniumForgeMenu");
            var tierType = Class.forName(ROOT + "item.components.ReinforcementTier");
            // 26.1.2 moved costs to registry-backed data. Select the publisher's
            // matching availability and mutation overloads together at registration.
            boolean registryCosts = java.util.Arrays.stream(owner.getMethods())
                    .anyMatch(m -> m.getName().equals("getTierForMaterials") && m.getParameterCount() == 1);
            for (var action : List.of("Rename", "Upgrade", "SlotCharms", "TriggerSound")) {
                var message = Class.forName(ROOT + "network.packet.serverbound.Forge" + action + "Packet");
                var channel = ((CustomPacketPayload.Type<?>) message.getField("TYPE").get(null)).id();
                var codec = (StreamCodec<?, ?>) message.getField("STREAM_CODEC").get(null);
                // One hammer click can emit all four messages. The client previews the tier
                // immediately, but only the server can spend materials and open a real socket.
                DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = c -> {
                    var menu = c.menu();
                    if (!owner.isInstance(menu) || !menu.stillValid(c.player()) || !menu.getSlot(0).hasItem()) return;
                    var packet = NativePayloads.decode(codec, c.data(), c.player());
                    DesktopSessions.withSessionTransition(c.player(), c.sessionId(), () -> {
                        switch (action) {
                            case "Rename" -> invoke(menu, "setItemName", new Class<?>[]{String.class}, invoke(packet, "name"));
                            case "SlotCharms" -> invoke(menu, "slotCharms", new Class<?>[]{Player.class}, c.player());
                            case "TriggerSound" -> invoke(menu, "playSound");
                            case "Upgrade" -> {
                                var tier = invoke(packet, "tier");
                                var registries = c.player().registryAccess();
                                int available = (int) (registryCosts
                                        ? invoke(menu, "getTierForMaterials", new Class<?>[]{RegistryAccess.class}, registries)
                                        : invoke(menu, "getTierForMaterials"));
                                int requested = (int) invoke(tier, "getTierNumber");
                                if (requested < 1 || requested > available) {
                                    c.reject("Forge materials no longer permit this tier");
                                    return;
                                }
                                if (registryCosts)
                                    invoke(menu, "upgradeItem", new Class<?>[]{RegistryAccess.class, tierType}, registries, tier);
                                else invoke(menu, "upgradeItem", new Class<?>[]{tierType}, tier);
                            }
                            default -> throw new IllegalStateException(action);
                        }
                    });
                    c.broadcastChanges();
                };
                DesktopServerApi.registerNativePayload(type, channel, handler);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Aether II forge packets unavailable", failure);
        }
    }
}
