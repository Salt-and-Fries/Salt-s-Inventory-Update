package org.siu.fixture;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Spawn the registered vehicle with ordinary cargo before the player interacts. */
public enum StellarVehicle {
    ROVER("Rover", false),
    LANDER("Lander", false),
    ROCKET("Rocket", false),
    ROVER_CARGO("Rover", true),
    ROCKET_CARGO("Rocket", true);

    private final String type;
    public final String label;
    public final String menu;
    public final int slot;
    private final boolean expanded;

    public static List<StellarVehicle> variants(String version) {
        return version.equals("26.1.2") ? List.of(values()) : List.of(ROVER, LANDER, ROCKET);
    }

    StellarVehicle(String type, boolean expanded) {
        this.type = type;
        this.expanded = expanded;
        slot = expanded ? 28 : 8;
        String name = type.toLowerCase(java.util.Locale.ROOT);
        this.label = "st-" + name + (expanded ? "-cargo" : "");
        this.menu = "stellaris:" + name + "_menu";
    }

    public int spawn(ServerPlayer player, ServerLevel level, BlockPos pos, String version) {
        boolean modern = version.equals("26.1.2");
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        String key = this == ROCKET && !modern ? "stellaris:normal_rocket" : menu.replace("_menu", "");
        var types = BuiltInRegistries.ENTITY_TYPE;
        var registered = types.stream().filter(entry -> key.equals(String.valueOf(types.getKey(entry)))).findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing vehicle type " + key));
        String root = modern ? "org.exodusstudio." : "com.st0x0ef.";
        try {
            var entity = (Entity) Class.forName(root + "stellaris.common.entities.vehicles." + type + "Entity")
                    .getConstructor(EntityType.class, Level.class).newInstance(registered, level);
            entity.setPos(pos.getX() + 0.5, pos.getY() + 0.0625, pos.getZ() + 0.5);
            if (expanded) addCargo(entity);
            Container inventory = type.equals("Rover") ? (Container) entity.getClass().getField("inventory").get(entity)
                    : (Container) entity.getClass().getMethod("getInventory").invoke(entity);
            inventory.setItem(slot, new ItemStack(Items.DIAMOND, 11));
            if (!level.addFreshEntity(entity)) throw new IllegalStateException("Failed to summon " + key);
            return entity.getId();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare " + key, error);
        }
    }

    /** Both vehicles use Cargo in the rocket module set, including the rover's composite upgrade record. */
    private void addCargo(Entity entity) throws ReflectiveOperationException {
        String root = "org.exodusstudio.stellaris.common.";
        var modules = Class.forName(root + "modules.Modules");
        var item = ((Supplier<?>) Class.forName(root + "registries.ModulesRegistry").getField("CARGO").get(null)).get();
        var cargo = Class.forName(root + "modules.rocket.RocketModules").getConstructor(List.class)
                .newInstance(List.of(item));
        if (this == ROCKET_CARGO) {
            entity.getClass().getMethod("setRocketModules", modules).invoke(entity, cargo);
        } else {
            var upgrades = entity.getClass().getMethod("getUpgrades").invoke(entity);
            var equipped = upgrades.getClass().getMethod("withRocketModules", modules).invoke(upgrades, cargo);
            entity.getClass().getMethod("setUpgrades", upgrades.getClass()).invoke(entity, equipped);
        }
        if (!entity.getClass().getMethod("getInventoryRows").invoke(entity).equals(3))
            throw new IllegalStateException("Missing expanded rows for " + label);
    }

    public boolean open(AbstractContainerMenu view) {
        return menu.equals(String.valueOf(BuiltInRegistries.MENU.getKey(view.getType())))
                && (!expanded || view.slots.size() == 65)
                && view.getSlot(slot).getItem().is(Items.DIAMOND) && view.getSlot(slot).getItem().getCount() == 11
                && view.getCarried().isEmpty();
    }
}
