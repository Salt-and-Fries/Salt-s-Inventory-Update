package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Exercise the station's real open/back buttons with a single installed chargeable. */
public final class PneumaticTools {
    public static final String CHARGER = "pneumaticcraft:charging_station";
    private static final String PREFIX = "pnc-upgrade-";

    private PneumaticTools() {}

    public static boolean charging(String name) { return name.startsWith(PREFIX); }

    public static boolean sneaking(String item) {
        return item.equals("pneumaticcraft:jackhammer") || item.equals("pneumaticcraft:minigun");
    }

    public static String menu(String name) { return "pneumaticcraft:charging_" + name.substring(PREFIX.length()); }

    public static String item(String name) {
        String device = name.substring(PREFIX.length());
        return "pneumaticcraft:" + switch (device) {
            case "armor" -> "pneumatic_helmet";
            case "amadron" -> "amadron_tablet";
            default -> device;
        };
    }

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, String name, String version,
                               Function<String, Block> block, Function<String, Item> item) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        PneumaticFixture.place(player, level, pos, CHARGER, block);
        var station = level.getBlockEntity(pos);
        try {
            boolean forge = version.equals("1.20.1");
            var type = Class.forName(forge ? "net.minecraftforge.items.IItemHandler" : "net.neoforged.neoforge.items.IItemHandler");
            var handler = station.getClass().getMethod(forge ? "getPrimaryInventory" : "getItemHandler").invoke(station);
            var remainder = type.getMethod("insertItem", int.class, ItemStack.class, boolean.class)
                    .invoke(handler, 0, new ItemStack(item.apply(item(name))), false);
            if (!((ItemStack) remainder).isEmpty()) throw new IllegalStateException("Rejected charging stack " + name);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot equip Charging Station " + name, failure);
        }
    }
}
