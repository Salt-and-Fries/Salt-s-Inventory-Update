package org.siu.fixture;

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
    ROVER("Rover"),
    LANDER("Lander"),
    ROCKET("Rocket");

    private final String type;
    public final String label;
    public final String menu;

    StellarVehicle(String type) {
        this.type = type;
        String name = type.toLowerCase(java.util.Locale.ROOT);
        this.label = "st-" + name;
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
            Container inventory = this == ROVER ? (Container) entity.getClass().getField("inventory").get(entity)
                    : (Container) entity.getClass().getMethod("getInventory").invoke(entity);
            inventory.setItem(8, new ItemStack(Items.DIAMOND, 11));
            if (!level.addFreshEntity(entity)) throw new IllegalStateException("Failed to summon " + key);
            return entity.getId();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare " + key, error);
        }
    }

    public boolean open(AbstractContainerMenu view) {
        return menu.equals(String.valueOf(BuiltInRegistries.MENU.getKey(view.getType())))
                && view.getSlot(8).getItem().is(Items.DIAMOND) && view.getSlot(8).getItem().getCount() == 11
                && view.getCarried().isEmpty();
    }
}
