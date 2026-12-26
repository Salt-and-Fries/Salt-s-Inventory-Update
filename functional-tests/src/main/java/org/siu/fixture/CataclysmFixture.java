package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Real Cataclysm containers. Only setup touches the inventories directly. */
public final class CataclysmFixture {
    public static final String PET = "ministrosity";
    public static final String ANVIL = "fusion-anvil";
    public static final String MENU = "cataclysm:weapon_fusion";
    public static final int CARGO = 11;

    private CataclysmFixture() {}

    private static Item item(String key) {
        var items = BuiltInRegistries.ITEM;
        return items.stream().filter(i -> key.equals(String.valueOf(items.getKey(i)))).findFirst().orElseThrow();
    }

    /** Keep the publisher in charge of tracking and removing the boss bar. */
    public static final class Encounter {
        private volatile int id = -1;

        public void start(ServerPlayer player, ServerLevel level, java.util.function.Consumer<String> command) {
            command.accept("difficulty easy");
            var types = BuiltInRegistries.ENTITY_TYPE;
            var type = types.stream().filter(t -> "cataclysm:ignis".equals(String.valueOf(types.getKey(t))))
                    .findFirst().orElseThrow();
            try {
                var boss = (Mob) Class.forName("com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity")
                        .getConstructor(EntityType.class, Level.class).newInstance(type, level);
                boss.setPos(player.getX() + 6, player.getY(), player.getZ());
                boss.setNoAi(true);
                boss.setHealth(boss.getMaxHealth() * 0.75f);
                player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(item("cataclysm:ignitium_helmet")));
                if (!level.addFreshEntity(boss)) throw new IllegalStateException("Could not summon Ignis");
                id = boss.getId();
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot prepare Ignis", error);
            }
        }

        public boolean visible(Player player, Level level) {
            return level.getEntity(id) instanceof Mob boss && boss.isAlive() && boss.getHealth() < boss.getMaxHealth()
                    && "cataclysm:ignitium_helmet".equals(String.valueOf(BuiltInRegistries.ITEM.getKey(
                            player.getItemBySlot(EquipmentSlot.HEAD).getItem())));
        }

        public void end(ServerPlayer player, ServerLevel level, java.util.function.Consumer<String> command) {
            var boss = level.getEntity(id);
            if (boss == null) throw new IllegalStateException("Lost Ignis before cleanup");
            boss.discard();
            player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            command.accept("difficulty peaceful");
        }

        public boolean gone(Player player, Level level) {
            return level.getEntity(id) == null && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
        }
    }

    public static int spawn(ServerPlayer player, ServerLevel level, BlockPos pos) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        var types = BuiltInRegistries.ENTITY_TYPE;
        var type = types.stream().filter(t -> "cataclysm:netherite_ministrosity".equals(String.valueOf(types.getKey(t))))
                .findFirst().orElseThrow();
        try {
            var pet = (TamableAnimal) Class.forName("com.github.L_Ender.cataclysm.entity.Pet.Netherite_Ministrosity_Entity")
                    .getConstructor(EntityType.class, Level.class).newInstance(type, level);
            pet.setPos(pos.getX() + 0.5, pos.getY() + 0.0625, pos.getZ() + 0.5);
            pet.setNoAi(true);
            pet.tame(player);
            var inventory = (Container) pet.getClass().getField("miniInventory").get(pet);
            if (inventory.getContainerSize() != 17) throw new IllegalStateException("Unexpected companion capacity");
            // Two hidden cells precede the fifteen visible cells. Exercise the last one.
            inventory.setItem(16, new ItemStack(Items.DIAMOND, CARGO));
            if (!level.addFreshEntity(pet)) throw new IllegalStateException("Could not summon Ministrosity");
            return pet.getId();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare Ministrosity", error);
        }
    }

    public static boolean companion(AbstractContainerMenu menu) {
        return menu.getClass().getName().equals("com.github.L_Ender.cataclysm.inventory.MinistrostiyMenu")
                && menu.slots.size() == 51 && menu.getSlot(14).getItem().is(Items.DIAMOND)
                && menu.getSlot(14).getItem().getCount() == CARGO;
    }

    public static void stock(ServerPlayer player) {
        var inventory = player.getInventory();
        inventory.clearContent();
        inventory.setItem(12, new ItemStack(item("cataclysm:infernal_forge")));
        inventory.setItem(13, new ItemStack(item("cataclysm:void_core")));
        inventory.setItem(14, new ItemStack(Items.ELYTRA));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean paid(Player player, AbstractContainerMenu menu) {
        var inventory = player.getInventory();
        return menu.getCarried().isEmpty() && !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem()
                && !menu.getSlot(2).hasItem() && inventory.getItem(12).is(item("cataclysm:void_forge"))
                && inventory.getItem(13).isEmpty() && inventory.getItem(14).is(Items.ELYTRA)
                && inventory.countItem(item("cataclysm:infernal_forge")) == 0
                && inventory.countItem(item("cataclysm:void_core")) == 0
                && inventory.countItem(item("cataclysm:void_forge")) == 1;
    }

    /** Elytra is a valid addition to another recipe. It must not fuse with Infernal Forge. */
    public enum Move {
        BASE(12, true), LOAD(0, false), ELYTRA(14, true), INVALID(1, false),
        REMOVE(1, false), RETURN(14, true), CORE(13, true), READY(1, false),
        OUTPUT(2, false), TAKEN(12, true);

        public final int index;
        public final boolean playerCell;

        Move(int index, boolean playerCell) {
            this.index = index;
            this.playerCell = playerCell;
        }

        public String label() { return "fusion-" + name().toLowerCase(java.util.Locale.ROOT); }

        public boolean capture() { return this == INVALID || this == READY || this == TAKEN; }

        public boolean done(Player player, AbstractContainerMenu menu, ItemStack carried) {
            return switch (this) {
                case BASE -> carried.is(item("cataclysm:infernal_forge"));
                case LOAD -> carried.isEmpty() && menu.getSlot(0).getItem().is(item("cataclysm:infernal_forge"));
                case ELYTRA, REMOVE -> carried.is(Items.ELYTRA);
                case INVALID -> carried.isEmpty() && menu.getSlot(1).getItem().is(Items.ELYTRA) && !menu.getSlot(2).hasItem();
                case RETURN -> carried.isEmpty() && player.getInventory().getItem(14).is(Items.ELYTRA);
                case CORE -> carried.is(item("cataclysm:void_core"));
                case READY -> carried.isEmpty() && menu.getSlot(2).getItem().is(item("cataclysm:void_forge"));
                case OUTPUT -> carried.is(item("cataclysm:void_forge"));
                case TAKEN -> carried.isEmpty() && paid(player, menu);
            };
        }
    }
}
