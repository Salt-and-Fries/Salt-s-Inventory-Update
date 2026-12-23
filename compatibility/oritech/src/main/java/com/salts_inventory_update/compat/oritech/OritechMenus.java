package com.salts_inventory_update.compat.oritech;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import rearth.oritech.api.networking.NetworkManager;
import rearth.oritech.client.ui.OritechScreenHandler;
import rearth.oritech.client.ui.OritechScreenHandler.FluidContainerInteractionPacket;

public final class OritechMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String MOD = "oritech";
    static final List<String> MACHINES = List.of(
            "tank", "storage", "charger", "equipmentcharger", "drone", "unstable_container", "schrodingers_safe",
            "power_pole", "energy_transmission_pole", "treefeller", "tree_cutter", "laser", "shrinker", "addon_splicer",
            "grinder", "fragment_forge", "cooler", "industrial_chiller", "pulverizer", "basic_generator",
            "powered_furnace", "placer", "destroyer", "fertilizer", "lava_generator", "bio_generator", "fuel_generator",
            "assembler", "foundry", "centrifuge", "steam_engine", "atomic_forge", "refinery", "tainted_refinery",
            "catalyst", "enchanter", "stabilized_enchanter", "accelerator", "fuel_port", "augmenter_inv");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private OritechMenus() {}

    static String menuId(String key) {
        return MOD + ":" + key + (key.equals("fragment_forge") ? "" : "_screen");
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            for (String key : MACHINES) {
                var type = NativeMenuSupport.type(menuId(key));
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, true);
                DesktopServerApi.registerWindow(type, new OritechMenus());
                DesktopServerApi.registerNativePayload(type, FluidContainerInteractionPacket.PACKET_ID.id(),
                        (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) OritechMenus::transfer);
            }
        });
    }

    @SuppressWarnings("unchecked") // Oritech exposes its own registry-aware codec as raw StreamCodec.
    private static void transfer(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        if (!(context.menu() instanceof OritechScreenHandler menu) || !context.visible()
                || player.isSpectator() || !menu.stillValid(player) || context.carriedStack().isEmpty()
                || menu.blockEntity.isRemoved() || player.level().getBlockEntity(menu.blockPos) != menu.blockEntity) {
            context.reject("Inactive Oritech tank");
            return;
        }
        StreamCodec<RegistryFriendlyByteBuf, FluidContainerInteractionPacket> codec =
                NetworkManager.getAutoCodec(FluidContainerInteractionPacket.class);
        var action = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
        if (!menu.blockPos.equals(action.position()) || action.tankIndex() < 0
                || action.tankIndex() >= menu.fluidStorages.size()) {
            context.reject("Invalid Oritech tank target");
            return;
        }
        DesktopSessions.withSessionTransition(player, context.sessionId(), () -> FluidTransfer.apply(action, player));
        context.broadcastChanges();
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof OritechScreenHandler;
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
}
