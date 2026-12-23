package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import dev.architectury.networking.NetworkManager;
import java.util.List;
import java.util.Objects;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.exodusstudio.stellaris.common.menus.base.EnergyUsageMenu;
import org.exodusstudio.stellaris.common.network.packets.SyncEnergyUsagePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.exodusstudio.stellaris.common.network.packets.SyncEnergyUsagePacket", remap = false)
abstract class StellarEnergyUsageMixin {
    @Unique private static List<MenuType<AbstractContainerMenu>> siu$consumers;

    @Inject(method = "lambda$handle$0", at = @At("HEAD"), cancellable = true)
    private static void siu$usage(NetworkManager.PacketContext context, SyncEnergyUsagePacket update, CallbackInfo ci) {
        if (siu$consumers == null) {
            siu$consumers = List.of("blender", "cargo_unloader", "electrolyzer", "fuel_refinery", "oxygen_distributor",
                    "pumpjack", "vacuumator").stream().map(name -> NativeMenuSupport.type("stellaris:" + name))
                    .filter(Objects::nonNull).toList();
        }
        for (var type : siu$consumers) {
            if (DesktopClientApi.findHostedMenu(update.containerId(), type) instanceof EnergyUsageMenu menu) {
                menu.getEnergyUsage().set(update.current(), update.max());
                ci.cancel();
                return;
            }
        }
    }
}
