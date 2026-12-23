package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.mixin.StellarVehicleInventory;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.MenuType;

/** In 1.4, SimpleContainer.stillValid accepts even a removed vehicle. The
 * Lander menu has no entity field, but keeps the actual cargo on the server.
 * Match by reference once, then track that entity until this session closes. */
final class StellarVehicleSources {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private StellarVehicleSources() {}

    static void install() {
        CompatibilityRegistrations.register(StellarMenus.MOD, () -> {
            for (var vehicle : List.of("rocket_menu", "lander_menu", "rover_menu")) {
                var type = NativeMenuSupport.type("stellaris:" + vehicle);
                if (type == null || !BOUND.add(type)) continue;
                DesktopExternalItemSources.register(type, (player, menu) -> {
                    if (!(player instanceof ServerPlayer owner)) return null;
                    Container cargo = menu.getSlot(0).container;
                    double reach = owner.entityInteractionRange() + 4.0;
                    for (var entity : owner.level().getEntities(owner, owner.getBoundingBox().inflate(reach),
                            candidate -> candidate instanceof StellarVehicleInventory inventory && inventory.siu$cargo() == cargo)) {
                        return new VehicleLease(owner, entity, cargo);
                    }
                    throw new IllegalStateException("Could not locate the Stellaris vehicle owning this cargo");
                });
            }
        });
    }

    private record VehicleLease(ServerPlayer owner, Entity entity, Container cargo)
            implements DesktopExternalItemSources.Lease {
        @Override public boolean isValid() {
            double reach = owner.entityInteractionRange() + 4.0;
            return entity.isAlive() && entity.level() == owner.level()
                    && ((StellarVehicleInventory) entity).siu$cargo() == cargo
                    && entity.getBoundingBox().distanceToSqr(owner.getEyePosition()) <= reach * reach;
        }

        @Override public void close() {
            // No vehicle state is changed by the lease.
        }
    }
}
