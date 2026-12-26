package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** More Red's normal receiver consults player.containerMenu. Desktop sessions
 * resolve their own menu, then run the same recipe lookup on the server. */
final class SolderingActions {
    static final String MOD = "morered";
    static final String TABLE = "morered:soldering_table";
    static final String SELECT = "desktop_soldering_recipe";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private SolderingActions() {}

    static void initialize(Function<String, ?> parseKey) {
        if (DesktopEnvironment.isModLoaded(MOD))
            DesktopEnvironment.onServerStarting(server -> bind(parseKey));
    }

    static void bind(Function<String, ?> parseKey) {
        CompatibilityRegistrations.register(MOD, () -> {
            var type = NativeMenuSupport.type(TABLE);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.bindNative(type, false);
            var channel = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type)).withPath(SELECT);
            DesktopServerApi.registerNativePayload(type, channel,
                    (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
                var menu = context.menu();
                var player = context.player();
                var data = context.data();
                if (!context.visible() || player.isSpectator() || !menu.stillValid(player)
                        || menu.containerId != context.sessionId() || data.length == 0 || data.length > 512) {
                    context.reject("Invalid soldering table selection");
                    return;
                }
                Object key = parseKey.apply(new String(data, StandardCharsets.UTF_8));
                if (key == null) {
                    context.reject("Invalid soldering recipe");
                    return;
                }
                if (key instanceof net.minecraft.resources.ResourceKey<?>) {
                    ForeignMenuAccess.invoke(menu, "onPlayerChoseRecipe",
                            new Class<?>[]{ServerPlayer.class, net.minecraft.resources.ResourceKey.class}, player, key);
                } else {
                    ForeignMenuAccess.invoke(menu, "onPlayerChoseRecipe", new Class<?>[]{key.getClass()}, key);
                }
                context.broadcastChanges();
            });
        });
    }
}
