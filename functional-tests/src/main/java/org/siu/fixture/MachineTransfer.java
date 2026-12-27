package org.siu.fixture;

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** What a real click in a device's menu must do on each side of the connection. */
public record MachineTransfer(int slot, Supplier<Item> source, int count, Effect effect) {
    public enum Effect { INSERT, SAMPLE_ONE, SAMPLE_STACK, GENERATE_ENERGY, RANGE_UPGRADE, CHARGE }

    // NativeReference schedules its steps in the mod constructor, before
    // optional items are registered. Only resolve them during play.
    private MachineTransfer(int slot, Supplier<Item> item) {
        this(slot, item, 1, Effect.INSERT);
    }

    public static MachineTransfer forMenu(String name, String id, Function<String, Item> items) {
        return name.equals(OwnedDeviceFixture.STOCK) || name.equals(OwnedDeviceFixture.WALLS)
                ? OwnedDeviceFixture.storageTransfer(name, items) : forDevice(id, items);
    }

    public static MachineTransfer forDevice(String id, Function<String, Item> items) {
        return switch (id) {
            case "securitycraft:alarm", OwnedDeviceFixture.BOAT ->
                    new MachineTransfer(36, () -> items.apply("securitycraft:smart_module"));
            case "securitycraft:inventory_scanner" -> new MachineTransfer(0, () -> Items.DIAMOND, 3, Effect.SAMPLE_ONE);
            case "securitycraft:secure_trading_station" -> new MachineTransfer(0, () -> Items.EMERALD, 3, Effect.SAMPLE_STACK);
            case "securitycraft:projector" -> new MachineTransfer(0, () -> Items.OAK_STAIRS);
            case "securitycraft:security_camera" -> new MachineTransfer(0, () -> items.apply("securitycraft:lens"));
            case "securitycraft:keycard_reader" -> new MachineTransfer(36, () -> items.apply("securitycraft:keycard_lv1"));
            case "witchery:copper_witches_oven" -> new MachineTransfer(0, () -> Items.BIRCH_SAPLING);
            case "witchery:spinning_wheel" -> new MachineTransfer(0, () -> items.apply("witchery:dream_weaver"));
            case "witchery:distillery" -> new MachineTransfer(2, () -> items.apply("witchery:jar"));
            case EquipmentFixture.CHEST -> new MachineTransfer(53, () -> Items.EMERALD);
            case EquipmentFixture.TABLET -> new MachineTransfer(52, () -> Items.DIAMOND, 2, Effect.INSERT);
            case EquipmentFixture.TACKLE -> new MachineTransfer(0, () -> items.apply(EquipmentFixture.ROD));
            case GadgetCharge.STATION -> new MachineTransfer(0, () -> Items.COAL, 1, Effect.CHARGE);
            case "agritechevolved:basic_planter", "agritechevolved:advanced_planter" ->
                    new MachineTransfer(36, () -> Items.WHEAT_SEEDS);
            case "agritechevolved:composter" ->
                    new MachineTransfer(36, () -> Items.WHEAT_SEEDS, 24, Effect.INSERT);
            case "agritechevolved:biomass_burner" -> new MachineTransfer(36,
                    () -> items.apply("agritechevolved:compacted_biomass"), 1, Effect.GENERATE_ENERGY);
            case "agritechevolved:silo" -> new MachineTransfer(99,
                    () -> items.apply("agritechevolved:rm_mk1"), 1, Effect.RANGE_UPGRADE);
            case "agritechevolved:fertilizer_spreader" -> new MachineTransfer(36, () -> Items.BONE_MEAL, 16, Effect.INSERT);
            default -> null;
        };
    }

    public Item item() { return source.get(); }
    public boolean sample() { return effect == Effect.SAMPLE_ONE || effect == Effect.SAMPLE_STACK; }

    public boolean delivered(AbstractContainerMenu menu) {
        if (effect == Effect.GENERATE_ENERGY || effect == Effect.CHARGE) {
            try {
                var method = effect == Effect.CHARGE ? "getEnergy" : "getEnergyStored";
                return (int) menu.getClass().getMethod(method).invoke(menu) > 0;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read the burner's energy", failure);
            }
        }
        var result = menu.getSlot(slot).getItem();
        return result.is(item()) && result.getCount() == (effect == Effect.SAMPLE_ONE ? 1 : count);
    }

    public boolean linked(AbstractContainerMenu menu) {
        return delivered(menu) && !ItemStack.matches(menu.getSlot(slot).getItem(), new ItemStack(item()));
    }

    public boolean complete(AbstractContainerMenu menu, Player player) {
        var stack = player.getInventory().getItem(9);
        return delivered(menu) && menu.getCarried().isEmpty()
                && (effect != Effect.RANGE_UPGRADE || !menu.getSlot(98).hasItem())
                && (sample() ? stack.is(item()) && stack.getCount() == count : stack.isEmpty());
    }

    static void clearStation(ServerPlayer player, Level level, BlockPos pos) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        // Reusing the station must not add the previous machine's contents to the next input.
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(pos).inflate(1)).forEach(net.minecraft.world.entity.Entity::discard);
    }

    public static void placeStation(ServerPlayer player, Level level, BlockPos pos, String id,
                                     Block block, Function<String, Item> items) {
        clearStation(player, level, pos);
        level.setBlock(pos, block.defaultBlockState(), 3);
        if (!id.startsWith("agritechevolved:"))
            block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
        if (id.equals("agritechevolved:basic_planter") || id.equals("agritechevolved:advanced_planter")) {
            player.getInventory().setItem(10, new ItemStack(items.apply(AgritechCycle.SOIL)));
            player.getInventory().setItem(11, new ItemStack(items.apply(AgritechCapacitor.FUEL)));
        }
        if (id.equals("witchery:copper_witches_oven")) {
            player.getInventory().setItem(10, new ItemStack(items.apply("witchery:jar")));
            player.getInventory().setItem(11, new ItemStack(Items.COAL));
        }
        var process = WitcheryProcess.forBlock(id);
        if (process != null) process.prepare(player, level, pos, items);
        if (id.equals(EquipmentFixture.TACKLE)) {
            var hook = items.apply(EquipmentFixture.HOOK);
            player.getInventory().setItem(10, new ItemStack(hook));
            player.getInventory().setItem(11, new ItemStack(hook));
            for (var part : EquipmentFixture.Accessory.values())
                player.getInventory().setItem(part.source, new ItemStack(items.apply(part.item)));
        }
        if (id.equals(GadgetCharge.STATION)) {
            player.getInventory().setItem(10, new ItemStack(items.apply(GadgetFixture.LASER)));
        }
        if (id.equals(EquipmentFixture.TANK)) {
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        }
        var transfer = forDevice(id, items);
        if (transfer != null) player.getInventory().setItem(9, new ItemStack(transfer.item(), transfer.count()));
        player.inventoryMenu.broadcastFullState();
    }
}
