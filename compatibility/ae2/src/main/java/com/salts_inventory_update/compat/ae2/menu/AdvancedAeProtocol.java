package com.salts_inventory_update.compat.ae2.menu;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Exact optional ABI used by the runtime and by the hosted checks against publisher JARs. */
public final class AdvancedAeProtocol {
    public static final String ADDON = "net.pedroksl.advanced_ae.";
    public static final String PACKET = ADDON + "network.packet.";
    public static final String LIB = "net.pedroksl.ae2addonlib.";
    public static final String QUICK_MOVE = PACKET + "QuickMovePatternPacket";
    public static final String ARMOR_STYLE = PACKET + "quantumarmor.QuantumArmorStylePacket";
    public static final Map<String, String> ACTION_MENUS = Map.of(
            PACKET + "AdvPatternEncoderChangeDirectionPacket", "AdvPatternEncoderMenu",
            PACKET + "QuantumCrafterTerminalClientAction", "QuantumCrafterTermMenu",
            QUICK_MOVE, "QuantumCrafterTermMenu",
            PACKET + "SetStockAmountPacket", "QuantumCrafterConfigPatternMenu",
            PACKET + "quantumarmor.QuantumArmorUpgradeTogglePacket", "QuantumArmorConfigMenu",
            PACKET + "quantumarmor.QuantumArmorUpgradeValuePacket", "QuantumArmorConfigMenu",
            PACKET + "quantumarmor.QuantumArmorUpgradeFilterPacket", "QuantumArmorConfigMenu",
            PACKET + "quantumarmor.QuantumArmorMagnetPacket", "QuantumArmorConfigMenu",
            ARMOR_STYLE, "QuantumArmorStyleConfigMenu");

    private AdvancedAeProtocol() { }

    public static String library(boolean modern) {
        return LIB + (modern ? "core.network." : "network.");
    }

    public static String configAction(boolean modern) {
        return library(modern) + "serverPacket.AddonConfigButtonPacket";
    }

    public static Map<String, String> actions(boolean modern) {
        var result = new LinkedHashMap<>(ACTION_MENUS);
        if (!modern) result.remove(QUICK_MOVE);
        result.put(library(modern) + "serverPacket.FluidTankItemUsePacket", "ReactionChamberMenu");
        return result;
    }

    public record Callback(String screen, String method, String... fields) { }

    public static Map<String, List<Callback>> updates(boolean modern) {
        String lib = library(modern) + "clientPacket.";
        return Map.of(
                lib + "FluidTankStackUpdatePacket", List.of(
                        new Callback("ReactionChamberScreen", "updateFluidTankContents", "index", "stack")),
                lib + "FluidTankClientAudioPacket", List.of(
                        new Callback("ReactionChamberScreen", "playDownSound", "isInsert")),
                PACKET + "PatternsUpdatePacket", List.of(
                        new Callback("QuantumCrafterScreen", "updateInvalidButtons", "invalidPatterns"),
                        new Callback("QuantumCrafterScreen", "updateEnabledButtons", "enabledPatterns")),
                PACKET + "AdvPatternEncoderPacket", List.of(
                        new Callback("AdvPatternEncoderScreen", "update", "dirMap")),
                PACKET + "PatternConfigServerUpdatePacket", List.of(
                        new Callback("QuantumCrafterConfigPatternScreen", "update", "inputs", "output")),
                PACKET + "quantumarmor.QuantumArmorUpgradeStatePacket", List.of(
                        new Callback("QuantumArmorConfigScreen", "refreshList", "selectedIndex", "states")),
                PACKET + "ClearQuantumCrafterTerminalPacket", List.of(
                        new Callback("QuantumCrafterTermScreen", "clear")),
                PACKET + "QuantumCrafterTerminalPacket", List.of(
                        new Callback("QuantumCrafterTermScreen", "postFullUpdate",
                                "inventoryId", "sortBy", "inventorySize", "slots", "enabledArray", "invalidArray"),
                        new Callback("QuantumCrafterTermScreen", "postIncrementalUpdate",
                                "inventoryId", "slots", "enabledArray", "invalidArray")));
    }

    public static String soundOwner(boolean modern) {
        return LIB + (modern ? "api.IFluidTankScreen" : "client.widgets.FluidTankSlot");
    }

    public static Map<String, List<Callback>> allUpdates() {
        var result = new LinkedHashMap<>(updates(false));
        result.putAll(updates(true));
        return Map.copyOf(result);
    }

    public static Map<String, String> forgeActions() {
        var result = actions(false);
        result.put(PACKET + "AdvPatternEncoderChangeDirectionPacket", "patternencoder.AdvPatternEncoderMenu");
        return Map.copyOf(result);
    }

    public static Map<String, List<Callback>> forgeUpdates() {
        var result = new LinkedHashMap<>(updates(false));
        result.put(PACKET + "quantumarmor.QuantumArmorUpgradeStatePacket",
                List.of(new Callback("QuantumArmorConfigScreen", "refreshList", "selectedIndex", "stack")));
        return Map.copyOf(result);
    }

    public static boolean owns(Object owner, String name) {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            if (name.equals(type.getName())) return true;
        }
        return false;
    }
}
