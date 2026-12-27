package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler.Ordered;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.mixin.StellarEngineeringOwner;
import com.salts_inventory_update.compat.nativewindows.mixin.StellarTabFields;
import com.salts_inventory_update.compat.nativewindows.mixin.StellarVaccineOwner;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.exodusstudio.stellaris.common.menus.engineering_station.EngineUpgradeMenu;
import org.exodusstudio.stellaris.common.menus.engineering_station.RocketStationMenu;
import org.exodusstudio.stellaris.common.menus.engineering_station.SpaceStationPlannerMenu;
import org.exodusstudio.stellaris.common.menus.laboratory.ResearchMenu;
import org.exodusstudio.stellaris.common.menus.laboratory.VaccineMenu;
import org.exodusstudio.stellaris.common.network.packets.InfectionResearchPacket;
import org.exodusstudio.stellaris.common.network.packets.OpenBlockEntityMenusPacket;
import org.exodusstudio.stellaris.common.network.packets.PlanSpaceStationPacket;
import org.exodusstudio.stellaris.common.registries.MenuProviderRegistry;

/** Stellaris has one tab-switch channel for two different machines. A hosted
 * packet may select only another page on the exact same live block entity. */
final class StellarStationActions {
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private StellarStationActions() {}

    static void install() {
        CompatibilityRegistrations.register(StellarMenus.MOD, () -> {
            for (String page : List.of("laboratory_research", "laboratory_vaccine", "rocket_station",
                    "engine_upgrade", "space_station_planner")) {
                var type = NativeMenuSupport.type("stellaris:" + page);
                if (type == null || !INSTALLED.add(type)) continue;
                NativeMenuSupport.bindNative(type, true);
                DesktopServerApi.registerNativePayload(type, OpenBlockEntityMenusPacket.TYPE.id(),
                        (Ordered<AbstractContainerMenu>) StellarStationActions::switchTab);
                if (page.equals("laboratory_research"))
                    DesktopServerApi.registerNativePayload(type, InfectionResearchPacket.TYPE.id(),
                            (Ordered<AbstractContainerMenu>) StellarStationActions::research);
                if (page.equals("space_station_planner"))
                    DesktopServerApi.registerNativePayload(type, PlanSpaceStationPacket.TYPE.id(),
                            (Ordered<AbstractContainerMenu>) StellarStationActions::plan);
            }
        });
    }

    private static BlockEntity owner(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || !context.carriedStack().isEmpty() || player.isSpectator()
                || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu || !menu.stillValid(player)) return null;
        BlockEntity target = switch (menu) {
            case ResearchMenu lab -> lab.blockEntity;
            case StellarVaccineOwner lab -> lab.siu$laboratory();
            case StellarEngineeringOwner station -> station.siu$engineeringStation();
            default -> null;
        };
        if (target == null || target.isRemoved() || target.getLevel() != player.level()
                || player.distanceToSqr(target.getBlockPos().getCenter()) > 64.0
                || player.level().getBlockEntity(target.getBlockPos()) != target) return null;
        return target;
    }

    // Architectury's NetworkAggregator transmits BufCustomPacketPayload on
    // both loaders. Its outer BYTE_ARRAY must be decoded before the mod codec.
    private static byte[] body(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        return DesktopPayloadCodecs.decode(context.player().registryAccess(), ByteBufCodecs.BYTE_ARRAY, context.data());
    }

    private static void switchTab(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var block = owner(context);
        if (block == null) return;
        var player = context.player();
        var request = DesktopPayloadCodecs.decode(player.registryAccess(),
                OpenBlockEntityMenusPacket.STREAM_CODEC, body(context));
        var fields = (StellarTabFields) request;
        if (!block.getBlockPos().equals(fields.siu$position())) return;
        var next = fields.siu$destination();
        boolean allowed = switch (context.menu()) {
            case ResearchMenu ignored -> next == MenuProviderRegistry.VACCINE;
            case VaccineMenu ignored -> next == MenuProviderRegistry.RESEARCH;
            case RocketStationMenu ignored -> next == MenuProviderRegistry.ROCKET_UPGRADE
                    || next == MenuProviderRegistry.SPACE_STATION_PLANNER;
            case EngineUpgradeMenu ignored -> next == MenuProviderRegistry.ROCKET_CRAFTING
                    || next == MenuProviderRegistry.SPACE_STATION_PLANNER;
            case SpaceStationPlannerMenu ignored -> next == MenuProviderRegistry.ROCKET_CRAFTING
                    || next == MenuProviderRegistry.ROCKET_UPGRADE;
            default -> false;
        };
        if (allowed) DesktopSessions.withSessionTransition(player, context.sessionId(),
                () -> OpenBlockEntityMenusPacket.handle(request, new HandlerContext(player)));
    }

    private static void research(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        // A completed countdown can race an output update. The publisher
        // writes the new card directly into slot 1, even when occupied.
        if (!(context.menu() instanceof ResearchMenu lab) || owner(context) == null || lab.getSlot(1).hasItem()) return;
        var player = context.player();
        var request = DesktopPayloadCodecs.decode(player.registryAccess(),
                InfectionResearchPacket.STREAM_CODEC, body(context));
        if (!lab.blockEntity.getBlockPos().equals(request.laboratoryPos())) return;
        DesktopSessions.withSessionTransition(player, context.sessionId(),
                () -> InfectionResearchPacket.handle(request, new HandlerContext(player)));
    }

    private static void plan(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof SpaceStationPlannerMenu) || owner(context) == null) return;
        var player = context.player();
        var request = DesktopPayloadCodecs.decode(player.registryAccess(), PlanSpaceStationPacket.STREAM_CODEC, body(context));
        DesktopSessions.withSessionTransition(player, context.sessionId(),
                () -> PlanSpaceStationPacket.handle(request, new HandlerContext(player)));
    }

    /** The desktop callback is already on the server thread. Queueing again
     * would run the original handlers after their menu had been restored. */
    private record HandlerContext(ServerPlayer player) implements NetworkManager.PacketContext {
        @Override public ServerPlayer getPlayer() { return player; }
        @Override public RegistryAccess registryAccess() { return player.registryAccess(); }
        @Override public Env getEnvironment() { return Env.SERVER; }
        @Override public void queue(Runnable work) { work.run(); }
    }
}
