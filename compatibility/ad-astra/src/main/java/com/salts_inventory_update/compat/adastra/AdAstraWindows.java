package com.salts_inventory_update.compat.adastra;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Publisher menu factories and actions, with desktop validation of the actual owner. */
public final class AdAstraWindows {
    private static final RegistrationSet<MenuType<?>> MACHINES = RegistrationSet.identity();
    private static final RegistrationSet<MenuType<?>> OTHER = RegistrationSet.identity();

    private AdAstraWindows() {}

    /** Block-addressed native packets may act only on the player's live machine. */
    public static Optional<BlockEntity> machine(BlockPos pos, Player player, Level level) {
        if (!(player instanceof ServerPlayer) || player.level() != level || player.distanceToSqr(pos.getCenter()) > 64
                || !level.isLoaded(pos)) return Optional.empty();
        var block = level.getBlockEntity(pos);
        if (block == null || block.isRemoved() || block.getLevel() != level || !block.getBlockPos().equals(pos))
            return Optional.empty();
        boolean open = DesktopSessions.hasOpenSessionMatching(player, menu -> {
            String name = menu.getClass().getName();
            return (name.startsWith("earth.terrarium.adastra.") || name.startsWith("ad_astra_giselle_addon."))
                    && MACHINES.contains(menu.getType()) && owner(menu) == block && menu.stillValid(player);
        });
        return open ? Optional.of(block) : Optional.empty();
    }

    private static Object owner(AbstractContainerMenu menu) {
        try {
            return menu.getClass().getMethod("getEntity").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Ad Astra menu owner", failure);
        }
    }

    public static void initializeCommon() {
        bind();
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static synchronized void bind() {
        for (var spec : AdAstraSpec.all()) {
            var type = NativeMenuSupport.type(spec.menu);
            if (type == null || !(spec.vehicle ? OTHER : MACHINES).add(type)) continue;
            int cargo = switch (spec.menu) {
                case "ad_astra:rocket_menu" -> 8;
                case "ad_astra:rover_menu" -> 16;
                default -> 0;
            };
            if (spec.menu.equals("ad_astra:lander_menu")) {
                // Native quick move starts the player range at 10, stranding recovery
                // cell 10. All eleven cells are ordinary take-only slots with no hooks.
                DesktopMenuBindings.register(type, menu -> menu.slots.size(), true);
            } else {
                NativeMenuSupport.bindNative(type, true);
            }
            // Keep fuel, return cells, batteries, recipes and outputs out of generic sorting.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index >= 0 && slot.index < cargo
                    && !(slot.container instanceof Inventory));
            if (spec.vehicle) DesktopExternalItemSources.register(type, AdAstraWindows::vehicleLease);
        }
        // Planet selection is a full-screen destination picker, including its own back stack.
        var planets = NativeMenuSupport.type("ad_astra:planets_menu");
        if (planets != null && OTHER.add(planets)) DesktopServerApi.registerWindow(planets,
                new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) { return false; }
                });
    }

    private static DesktopExternalItemSources.Lease vehicleLease(Player player, AbstractContainerMenu menu) {
        if (!(player instanceof ServerPlayer server)) return null;
        try {
            if (owner(menu) instanceof Entity vehicle
                    && vehicle.getClass().getMethod("inventory").invoke(vehicle) == menu.getSlot(0).container)
                return new VehicleLease(server, vehicle);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Ad Astra vehicle inventory", failure);
        }
        throw new IllegalStateException("Ad Astra vehicle does not own this menu");
    }

    // BaseEntityContainerMenu.stillValid always returns true. Keep the exact vehicle
    // with its final inventory for the lifetime of this session, never a reused entity ID.
    private record VehicleLease(ServerPlayer player, Entity vehicle) implements DesktopExternalItemSources.Lease {
        @Override public boolean isValid() {
            return vehicle.isAlive() && vehicle.level() == player.level()
                    && vehicle.getBoundingBox().distanceToSqr(player.getEyePosition()) <= 64;
        }

        @Override public void close() {
            // Opening a vehicle acquires no mutable state on the entity.
        }
    }
}
