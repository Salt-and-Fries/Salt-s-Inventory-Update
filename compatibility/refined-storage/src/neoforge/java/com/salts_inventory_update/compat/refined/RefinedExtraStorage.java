package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import edivad.extrastorage.autocrafting.advancedautocrafter.AdvancedAutocrafterContainerMenu;
import edivad.extrastorage.network.to_client.AdvancedAutocrafterLockedUpdatePacket;
import edivad.extrastorage.network.to_client.AdvancedAutocrafterNameUpdatePacket;
import edivad.extrastorage.network.to_server.AdvancedAutocrafterNameChangePacket;
import net.minecraft.world.inventory.MenuType;

/** The publisher's NeoForge packet contexts supply only the current player.
 * Use the validated session's menu for those same three operations. */
public final class RefinedExtraStorage {
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private RefinedExtraStorage() {}

    public static void install() {
        for (String name : RefinedTiers.CRAFTERS) {
            var type = NativeMenuSupport.type("extrastorage:" + name);
            if (type == null || !INSTALLED.add(type)) continue;
            RefinedWindows.bind(type, AdvancedAutocrafterNameChangePacket.TYPE,
                    AdvancedAutocrafterNameChangePacket.STREAM_CODEC, (packet, ctx) -> {
                        if (ctx.getPlayer().containerMenu instanceof AdvancedAutocrafterContainerMenu menu)
                            menu.changeName(packet.name());
                    });
        }
    }

    public static void updates() {
        RefinedUpdates.register(AdvancedAutocrafterNameUpdatePacket.TYPE, AdvancedAutocrafterNameUpdatePacket.class,
                AdvancedAutocrafterNameUpdatePacket.STREAM_CODEC, (packet, ctx) -> {
                    if (ctx.getPlayer().containerMenu instanceof AdvancedAutocrafterContainerMenu menu)
                        menu.nameChanged(packet.name());
                });
        RefinedUpdates.register(AdvancedAutocrafterLockedUpdatePacket.TYPE, AdvancedAutocrafterLockedUpdatePacket.class,
                AdvancedAutocrafterLockedUpdatePacket.STREAM_CODEC, (packet, ctx) -> {
                    if (ctx.getPlayer().containerMenu instanceof AdvancedAutocrafterContainerMenu menu)
                        menu.lockedChanged(packet.locked());
                });
    }
}
