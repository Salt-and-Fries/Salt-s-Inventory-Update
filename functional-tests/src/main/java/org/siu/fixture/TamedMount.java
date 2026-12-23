package org.siu.fixture;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Crouch-use a real owned creature. A dragon can wear a banner, while
 * hippogryphs and hippocampi have separate tack and chest inventories. */
public enum TamedMount {
    DRAGON("FireDragon", "dragonInventory", false),
    HIPPOCAMPUS("Hippocampus", "inventory", false),
    HIPPOGRYPH("Hippogryph", "hippogryphInventory", false),
    HIPPOCAMPUS_CHEST("Hippocampus", "inventory", true),
    HIPPOGRYPH_CHEST("Hippogryph", "hippogryphInventory", true);

    public final String label;
    public final String menu;
    private final String type;
    private final String field;
    public final boolean chest;

    TamedMount(String type, String field, boolean chest) {
        this.label = "iaf-" + name().toLowerCase(Locale.ROOT);
        this.menu = "iceandfire:" + name().toLowerCase(Locale.ROOT).replace("_chest", "");
        this.type = type;
        this.field = field;
        this.chest = chest;
    }

    public Item cargo() {
        if (chest) return Items.DIAMOND;
        var key = this == DRAGON ? "minecraft:white_banner" : "minecraft:saddle";
        var items = BuiltInRegistries.ITEM;
        return items.stream().filter(item -> key.equals(String.valueOf(items.getKey(item)))).findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing mount equipment " + key));
    }

    public int count() { return chest ? 7 : 1; }
    public int slot() { return chest ? 8 : 0; }

    public int spawn(ServerPlayer player, ServerLevel level, BlockPos pos, String version) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        String key = this == DRAGON ? "iceandfire:fire_dragon" : menu;
        var types = BuiltInRegistries.ENTITY_TYPE;
        var registered = types.stream().filter(entry -> key.equals(String.valueOf(types.getKey(entry)))).findFirst()
                .orElseThrow(() -> new IllegalStateException("Unregistered creature " + key));
        String name = version.equals("1.20.1") ? "Entity" + type : type + "Entity";
        try {
            var mob = (TamableAnimal) Class.forName("com.iafenvoy.iceandfire.entity." + name)
                    .getConstructor(EntityType.class, Level.class).newInstance(registered, level);
            mob.setPos(pos.getX() + 0.5, pos.getY() + 0.0625, pos.getZ() + 0.5);
            mob.setNoAi(true);
            mob.tame(player);
            if (this == DRAGON) {
                mob.getClass().getMethod("setAgeInDays", int.class).invoke(mob, 24);
                mob.getClass().getMethod("setHunger", int.class).invoke(mob, 85);
            }
            var source = mob.getClass().getField(field);
            var inventory = (Container) source.get(mob);
            if (chest) {
                inventory.setItem(1, new ItemStack(Items.CHEST));
                mob.getClass().getMethod("setChested", boolean.class).invoke(mob, true);
                if (inventory.getContainerSize() == 3) {
                    // The hippocampus rebuilds its three-slot inventory when
                    // loading a previously chested creature from the world.
                    var rebuild = mob.getClass().getDeclaredMethod("createInventory");
                    rebuild.setAccessible(true);
                    rebuild.invoke(mob);
                    inventory = (Container) source.get(mob);
                }
            }
            inventory.setItem(slot(), new ItemStack(cargo(), count()));
            if (!level.addFreshEntity(mob)) throw new IllegalStateException("Failed to summon " + key);
            return mob.getId();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare " + key, error);
        }
    }

    public boolean open(AbstractContainerMenu view) {
        return menu.equals(String.valueOf(BuiltInRegistries.MENU.getKey(view.getType())))
                && view.getSlot(slot()).getItem().is(cargo()) && view.getSlot(slot()).getItem().getCount() == count()
                && (!chest || view.getSlot(1).getItem().is(Items.CHEST)) && view.getCarried().isEmpty();
    }
}
