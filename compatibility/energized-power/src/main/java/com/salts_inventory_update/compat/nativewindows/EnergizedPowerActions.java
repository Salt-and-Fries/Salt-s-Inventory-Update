package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Only these messages read player.containerMenu. The remaining position-based
 * controls use the mod's own transport unchanged. */
final class EnergizedPowerActions {
    private static final String MOD = "energizedpower";
    private static final String PACKETS = "me.jddev0.ep.networking.packet.";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private EnergizedPowerActions() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD))
            DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(MOD, EnergizedPowerActions::install));
    }

    static void install() {
        try {
            // 2.15 has separate advanced-menu receivers. 3.x unifies all tiers behind IAutoCrafterMenu.
            boolean split = available("CycleAdvancedAutoCrafterRecipeOutput");
            for (var path : List.of("auto_crafter", "advanced_auto_crafter", "elite_auto_crafter")) {
                var type = NativeMenuSupport.type(MOD + ":" + path);
                if (type != null && BOUND.add(type)) {
                    var tier = split && path.equals("advanced_auto_crafter") ? "AdvancedAutoCrafter" : "AutoCrafter";
                    bind(type, "Cycle" + tier + "RecipeOutput", 0);
                    bind(type, "Set" + tier + "PatternInputSlots", 0);
                }
            }
            // Meter clicks were introduced by EP 3. The older 2.x screens
            // have the same machine ids but no interactive fluid surface.
            if (!available("InsertExtractFluidFromFluidMeter")) return;
            for (var path : List.of("advanced_crusher", "advanced_fluid_pump", "advanced_powered_furnace",
                    "advanced_pulverizer", "drain", "elite_powered_furnace", "filtration_plant",
                    "fluid_drainer", "fluid_filler", "fluid_freezer", "fluid_pump", "fluid_tank_small",
                    "fluid_tank_medium", "fluid_tank_large", "fluid_transposer", "plant_growth_chamber",
                    "powered_furnace", "stone_liquefier", "stone_solidifier", "thermal_generator")) {
                var type = NativeMenuSupport.type(MOD + ":" + path);
                if (type == null || !BOUND.add(type)) continue;
                int meters = switch (path) {
                    case "advanced_fluid_pump" -> 4;
                    case "advanced_crusher", "advanced_pulverizer", "filtration_plant", "stone_solidifier" -> 2;
                    default -> 1;
                };
                bind(type, "InsertExtractFluidFromFluidMeter", meters);
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot bind Energized Power menu packets", error);
        }
    }

    private static boolean available(String action) {
        // NeoForge can load a publisher class across modules even when
        // getResource on our own module cannot see its class-file entry.
        try {
            Class.forName(PACKETS + action + "C2SPacket", false, EnergizedPowerActions.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException absent) {
            return false;
        }
    }

    private static Field codecField(Class<?> message) throws NoSuchFieldException {
        try { return message.getField("STREAM_CODEC"); }
        catch (NoSuchFieldException fabric2) { return message.getField("PACKET_CODEC"); }
    }

    private static <T extends net.minecraft.world.inventory.AbstractContainerMenu> void bind(
            MenuType<T> type, String action, int meters) throws ReflectiveOperationException {
        var message = Class.forName(PACKETS + action + "C2SPacket");
        var channel = ((CustomPacketPayload.Type<?>) message.getField("ID").get(null)).id();
        var codec = (StreamCodec<?, ?>) codecField(message).get(null);
        DesktopServerApi.registerNativePayload(type, channel, c -> {
            var menu = c.menu();
            if (!menu.stillValid(c.player()) || !c.visible()) return;
            var owner = (BlockEntity) ForeignMenuAccess.invoke(menu, "getBlockEntity");
            var level = c.player().level();
            var data = NativePayloads.buffer(c.data(), c.player().registryAccess());
            Object packet;
            try {
                // Every permitted message begins with the target block position.
                // Inspect it before invoking the original codec and receiver.
                data.markReaderIndex();
                if (owner == null || owner.isRemoved() || owner.getLevel() != level
                        || data.readableBytes() < 8 || !owner.getBlockPos().equals(data.readBlockPos())
                        || level.getBlockEntity(owner.getBlockPos()) != owner) {
                    c.reject("Energized Power action does not belong to this machine");
                    return;
                }
                if (meters > 0) {
                    if (data.readableBytes() != 5) { c.reject("Invalid fluid meter action"); return; }
                    int tank = data.readInt();
                    if (tank < 0 || tank >= meters) { c.reject("Missing fluid meter"); return; }
                }
                data.resetReaderIndex();
                packet = decode(codec, data);
                if (data.isReadable()) { c.reject("Trailing machine action data"); return; }
            } finally { data.release(); }
            DesktopSessions.withSessionTransition(c.player(), c.sessionId(), () -> {
                if (meters > 0) {
                    // The 1.21.1 NeoForge receiver broadcasts after replacing the bucket.
                    c.withNativeCursor(() -> NativePayloads.dispatch(packet, c.player()));
                } else {
                    NativePayloads.dispatch(packet, c.player());
                    c.broadcastChanges();
                }
            });
        });
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object decode(StreamCodec codec, net.minecraft.network.RegistryFriendlyByteBuf buffer) {
        return codec.decode(buffer);
    }
}
