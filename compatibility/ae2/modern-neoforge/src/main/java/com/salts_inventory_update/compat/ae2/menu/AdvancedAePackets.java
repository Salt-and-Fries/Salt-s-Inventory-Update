package com.salts_inventory_update.compat.ae2.menu;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.fml.ModList;

import appeng.core.network.ClientboundPacket;
import appeng.core.network.ServerboundPacket;
import appeng.core.network.serverbound.ConfigButtonPacket;
import appeng.core.network.serverbound.InventoryActionPacket;
import appeng.core.network.serverbound.QuickMovePatternPacket;
import appeng.menu.AEBaseMenu;

/** The addon ships its own AE2 menu records. Neither world packets nor keybinds are desktop actions. */
public final class AdvancedAePackets {
    private static final String ADDON = "net.pedroksl.advanced_ae.";
    private static final String PACKET = ADDON + "network.packet.";
    private static final String LIB = "net.pedroksl.ae2addonlib.";
    private static final String QUICK_MOVE = PACKET + "QuickMovePatternPacket";
    private static final Map<String, String> ACTION_MENUS = Map.of(
            PACKET + "AdvPatternEncoderChangeDirectionPacket", "AdvPatternEncoderMenu",
            PACKET + "QuantumCrafterTerminalClientAction", "QuantumCrafterTermMenu",
            QUICK_MOVE, "QuantumCrafterTermMenu",
            PACKET + "SetStockAmountPacket", "QuantumCrafterConfigPatternMenu",
            PACKET + "quantumarmor.QuantumArmorUpgradeTogglePacket", "QuantumArmorConfigMenu",
            PACKET + "quantumarmor.QuantumArmorUpgradeValuePacket", "QuantumArmorConfigMenu",
            PACKET + "quantumarmor.QuantumArmorUpgradeFilterPacket", "QuantumArmorConfigMenu",
            PACKET + "quantumarmor.QuantumArmorMagnetPacket", "QuantumArmorConfigMenu",
            PACKET + "quantumarmor.QuantumArmorStylePacket", "QuantumArmorStyleConfigMenu");

    private AdvancedAePackets() { }

    /** Use the original record codecs without requiring either optional JAR at class load. */
    static void register(boolean modern,
            BiConsumer<CustomPacketPayload.Type<?>, StreamCodec<RegistryFriendlyByteBuf, ?>> action,
            BiConsumer<CustomPacketPayload.Type<?>, StreamCodec<RegistryFriendlyByteBuf, ?>> update) {
        var mods = ModList.get();
        if (mods == null || !mods.isLoaded("advanced_ae")) return;
        String library = LIB + (modern ? "core.network." : "network.");
        for (String name : ACTION_MENUS.keySet()) {
            if (modern || !name.equals(QUICK_MOVE)) register(name, ServerboundPacket.class, action);
        }
        register(library + "serverPacket.FluidTankItemUsePacket", ServerboundPacket.class, action);
        register(library + "clientPacket.FluidTankStackUpdatePacket", ClientboundPacket.class, update);
        register(library + "clientPacket.FluidTankClientAudioPacket", ClientboundPacket.class, update);
        for (String name : List.of("AdvPatternEncoderPacket", "PatternsUpdatePacket", "PatternConfigServerUpdatePacket",
                "QuantumCrafterTerminalPacket", "ClearQuantumCrafterTerminalPacket", "quantumarmor.QuantumArmorUpgradeStatePacket")) {
            register(PACKET + name, ClientboundPacket.class, update);
        }
    }

    @SuppressWarnings("unchecked")
    private static void register(String name, Class<?> direction,
            BiConsumer<CustomPacketPayload.Type<?>, StreamCodec<RegistryFriendlyByteBuf, ?>> register) {
        try {
            var packet = Class.forName(name).asSubclass(direction);
            register.accept((CustomPacketPayload.Type<?>) packet.getField("TYPE").get(null),
                    (StreamCodec<RegistryFriendlyByteBuf, ?>) packet.getField("STREAM_CODEC").get(null));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Advanced AE menu codec " + name, e);
        }
    }

    /** Some native widgets send directly through NeoForge instead of AEBaseMenu. */
    public static boolean routeAction(CustomPacketPayload payload) {
        if (!(payload instanceof ServerboundPacket packet) || !(MenuPacketScope.current() instanceof AEBaseMenu menu)
                || menu.desktopSyncId() == null || !menu.getClass().getName().startsWith(ADDON + "gui.")) return false;
        if (!(packet instanceof ConfigButtonPacket || packet instanceof InventoryActionPacket
                || packet instanceof QuickMovePatternPacket || ACTION_MENUS.containsKey(packet.getClass().getName())
                || isTankAction(packet))) return false;
        menu.sendPacketToServer(packet);
        return true;
    }

    private static boolean isTankAction(ServerboundPacket packet) {
        String name = packet.getClass().getName();
        return name.equals(LIB + "core.network.serverPacket.FluidTankItemUsePacket")
                || name.equals(LIB + "network.serverPacket.FluidTankItemUsePacket");
    }

    public static boolean accepts(AEBaseMenu menu, ServerboundPacket packet) {
        if (isTankAction(packet)) {
            if (!owns(menu, ADDON + "gui.ReactionChamberMenu")) return false;
            int index = (int) read(packet, "index");
            int button = (int) read(packet, "button");
            return (index == 0 || index == 1) && (button == 0 || button == 1);
        }
        String expected = ACTION_MENUS.get(packet.getClass().getName());
        if (expected == null) return true; // Native AE2 packet, already allowlisted by DesktopMenuPackets.
        if (!owns(menu, ADDON + "gui." + expected)) return false;
        if (packet.getClass().getName().equals(QUICK_MOVE)) {
            int index = (int) read(packet, "clickedSlot");
            return index >= 0 && index < menu.slots.size();
        }
        return true;
    }

    static ServerboundPacket forMenu(ServerboundPacket packet, int containerId) {
        if (!packet.getClass().getName().equals(QUICK_MOVE)) return packet;
        try {
            return packet.getClass().getConstructor(int.class, int.class, List.class).newInstance(
                    containerId, read(packet, "clickedSlot"), read(packet, "allowedPatternContainers"));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot address Advanced AE pattern move", e);
        }
    }

    public static boolean directUpdate(AEBaseMenu menu, ClientboundPacket packet) {
        return switch (packet.getClass().getName()) {
            case PACKET + "AdvPatternEncoderPacket" -> owns(menu, ADDON + "gui.AdvPatternEncoderMenu");
            case LIB + "core.network.clientPacket.FluidTankClientAudioPacket",
                 LIB + "network.clientPacket.FluidTankClientAudioPacket" -> owns(menu, ADDON + "gui.ReactionChamberMenu");
            default -> false;
        };
    }

    /** Dispatch only to the lifetime-selected content. Minecraft.screen belongs to the entire desktop. */
    public static boolean apply(ClientboundPacket packet, Object screen) {
        switch (packet.getClass().getName()) {
            case LIB + "core.network.clientPacket.FluidTankStackUpdatePacket",
                 LIB + "network.clientPacket.FluidTankStackUpdatePacket" ->
                    deliver(screen, "ReactionChamberScreen", "updateFluidTankContents", packet, "index", "stack");
            case LIB + "core.network.clientPacket.FluidTankClientAudioPacket",
                 LIB + "network.clientPacket.FluidTankClientAudioPacket" -> {
                if (owns(screen, ADDON + "client.gui.ReactionChamberScreen")) {
                    try {
                        String owner = packet.getClass().getName().startsWith(LIB + "core.")
                                ? "api.IFluidTankScreen" : "client.widgets.FluidTankSlot";
                        Class.forName(LIB + owner).getMethod("playDownSound", boolean.class)
                                .invoke(null, read(packet, "isInsert"));
                    } catch (ReflectiveOperationException e) {
                        throw new IllegalStateException("Cannot play Advanced AE tank sound", e);
                    }
                }
            }
            case PACKET + "PatternsUpdatePacket" -> {
                deliver(screen, "QuantumCrafterScreen", "updateInvalidButtons", packet, "invalidPatterns");
                deliver(screen, "QuantumCrafterScreen", "updateEnabledButtons", packet, "enabledPatterns");
            }
            case PACKET + "AdvPatternEncoderPacket" -> deliver(screen, "AdvPatternEncoderScreen", "update", packet, "dirMap");
            case PACKET + "PatternConfigServerUpdatePacket" ->
                    deliver(screen, "QuantumCrafterConfigPatternScreen", "update", packet, "inputs", "output");
            case PACKET + "quantumarmor.QuantumArmorUpgradeStatePacket" ->
                    deliver(screen, "QuantumArmorConfigScreen", "refreshList", packet, "selectedIndex", "states");
            case PACKET + "ClearQuantumCrafterTerminalPacket" ->
                    deliver(screen, "QuantumCrafterTermScreen", "clear", packet);
            case PACKET + "QuantumCrafterTerminalPacket" -> {
                if ((boolean) read(packet, "fullUpdate")) {
                    deliver(screen, "QuantumCrafterTermScreen", "postFullUpdate", packet,
                            "inventoryId", "sortBy", "inventorySize", "slots", "enabledArray", "invalidArray");
                } else {
                    deliver(screen, "QuantumCrafterTermScreen", "postIncrementalUpdate", packet,
                            "inventoryId", "slots", "enabledArray", "invalidArray");
                }
            }
            default -> { return false; }
        }
        return true;
    }

    private static boolean owns(Object owner, String name) {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            if (name.equals(type.getName())) return true;
        }
        return false;
    }

    private static Object read(Object packet, String name) {
        try {
            return packet.getClass().getMethod(name).invoke(packet);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read Advanced AE packet field " + name, e);
        }
    }

    private static void deliver(Object screen, String expected, String method, Object packet, String... names) {
        if (!owns(screen, ADDON + "client.gui." + expected)) return;
        try {
            Class<?>[] types = new Class<?>[names.length];
            Object[] values = new Object[names.length];
            for (int i = 0; i < names.length; i++) {
                var accessor = packet.getClass().getMethod(names[i]);
                types[i] = accessor.getReturnType();
                values[i] = accessor.invoke(packet);
            }
            screen.getClass().getMethod(method, types).invoke(screen, values);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot deliver Advanced AE update to " + expected + "." + method, e);
        }
    }
}
