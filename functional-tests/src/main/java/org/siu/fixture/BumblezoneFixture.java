package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Start with a real world bee. The case's own capture, care and release
 * code writes its stored data on all releases, including the old NBT format. */
public final class BumblezoneFixture {
    public static final String FLOWER = "the_bumblezone:crystalline_flower";
    public static final String COCOON = "the_bumblezone:honey_cocoon";
    public static final String STORAGE = "the_bumblezone:strict_9x2";
    public static final String CASE = "the_bumblezone:buzzing_briefcase";
    public static final String DRINK = "the_bumblezone:essence_of_the_bees";
    public static final String CALM = "the_bumblezone:essence_calming";
    private static final String STINGER = "the_bumblezone:bee_stinger";
    private static final String PUFF = "the_bumblezone:pollen_puff";

    private BumblezoneFixture() {}

    public static void essence(ServerPlayer player, Function<String, Item> items) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(items.apply(DRINK)));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(items.apply(CALM)));
        player.inventoryMenu.broadcastFullState();
    }

    public static void drink(Minecraft client) {
        client.options.keyUse.setDown(true);
        client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
    }

    public static boolean active(ItemStack stack, String version) {
        try {
            if (version.equals("1.20.1")) {
                var ability = Class.forName("com.telepathicgrunt.the_bumblezone.items.essence.AbilityEssenceItem");
                return (boolean) ability.getMethod("getIsActive", ItemStack.class).invoke(null, stack);
            }
            var entry = Class.forName("com.telepathicgrunt.the_bumblezone.modinit.BzDataComponents")
                    .getField("ABILITY_ESSENCE_ACTIVITY_DATA");
            var component = entry.getType().getMethod("get").invoke(entry.get(null));
            var data = ItemStack.class.getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                    .invoke(stack, component);
            return (boolean) data.getClass().getMethod("isActive").invoke(data);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing essence activity", failure);
        }
    }

    public static void swap() {
        KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.getKey("key.keyboard.f"));
    }

    /** Both classic releases use ReceivingLevelScreen. Exercise the two distinct
     * loading implementations on the actual pack loaders, once per client. */
    public static boolean travel(String version, boolean fabric) {
        return !fabric && (version.equals("1.21.1") || version.equals("26.1.2"));
    }

    public static void teleport(ServerPlayer player, ServerLevel level, boolean enter) {
        try {
            var hook = Class.forName("com.telepathicgrunt.the_bumblezone.entities.teleportation.EntityTeleportationHookup");
            if (enter) {
                var hive = player.blockPosition().east(2);
                level.setBlockAndUpdate(hive, Blocks.BEEHIVE.defaultBlockState());
                if (!(boolean) hook.getMethod("runGenericTeleport", net.minecraft.world.entity.player.Player.class, BlockPos.class)
                        .invoke(null, player, hive)) throw new IllegalStateException("Publisher rejected the beehive");
            } else {
                hook.getMethod("teleportOutOfBz", net.minecraft.world.entity.LivingEntity.class).invoke(null, player);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Bumblezone teleport failed", failure);
        }
    }

    public static boolean arrived(Minecraft client, boolean entered) {
        if (client.player == null || client.level == null) return false;
        if (!entered) return Level.OVERWORLD.equals(client.level.dimension());
        try {
            return client.level.dimension().equals(Class.forName("com.telepathicgrunt.the_bumblezone.modinit.BzDimension")
                    .getField("BZ_WORLD_KEY").get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Bumblezone dimension key", failure);
        }
    }

    /** Tick callbacks read the previous rendered frame. Observe the real loading
     * screen first, then capture once on the following tick. */
    public static final class Loading {
        private String observed;
        private boolean saved;

        public void observe(Object screen, java.util.function.Consumer<String> save) {
            if (saved) return;
            if (observed != null) {
                save.accept(observed);
                saved = true;
            } else if (screen != null) {
                var type = screen.getClass().getName();
                if (type.endsWith(".ReceivingLevelScreen") || type.endsWith(".LevelLoadingScreen")) observed = type;
            }
        }

        public boolean saved() { return saved; }
    }

    public record Catalog(java.util.List<?> rows, String query, Enum<?> order) {
        public boolean filtered() {
            return "aqua".equals(query) && rows.size() == 1 && "minecraft:aqua_affinity".equals(rows.get(0).toString());
        }
    }

    public static Catalog catalog() {
        try {
            var screen = Class.forName("com.telepathicgrunt.the_bumblezone.client.screens.CrystallineFlowerScreen");
            return new Catalog((java.util.List<?>) screen.getField("enchantmentsAvailableSortedList").get(null),
                    (String) screen.getField("searchQuery").get(null), (Enum<?>) screen.getField("sortState").get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Flower catalog", failure);
        }
    }

    private static EntityType<?> beeType() {
        var types = BuiltInRegistries.ENTITY_TYPE;
        return types.stream().filter(type -> "minecraft:bee".equals(String.valueOf(types.getKey(type))))
                .findFirst().orElseThrow();
    }

    public static void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, String id) {
        player.getInventory().clearContent();
        if (FLOWER.equals(id)) {
            level.setBlockAndUpdate(pos.below(), Blocks.AMETHYST_BLOCK.defaultBlockState());
            player.giveExperienceLevels(100 - player.experienceLevel);
            player.getInventory().setItem(9, new ItemStack(Items.BOOK));
        } else {
            player.getInventory().setItem(9, new ItemStack(Items.HONEY_BOTTLE, 8));
        }
        player.inventoryMenu.broadcastFullState();
    }

    public static int tier(AbstractContainerMenu menu) {
        try {
            return ((DataSlot) menu.getClass().getField("xpTier").get(menu)).get();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Crystalline Flower tier", failure);
        }
    }

    public static boolean stored(AbstractContainerMenu menu, ServerPlayer player, boolean loaded) {
        var cell = menu.getSlot(0).getItem();
        var held = player.getInventory().getItem(9);
        var stack = loaded ? cell : held;
        return (loaded ? held : cell).isEmpty() && stack.is(Items.HONEY_BOTTLE) && stack.getCount() == 8
                && player.getInventory().countItem(Items.HONEY_BOTTLE) == (loaded ? 0 : 8)
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static boolean enchanted(AbstractContainerMenu menu, ServerPlayer player) {
        return player.getInventory().getItem(9).is(Items.ENCHANTED_BOOK)
                && player.getInventory().countItem(Items.ENCHANTED_BOOK) == 1
                && player.getInventory().countItem(Items.BOOK) == 0 && player.experienceLevel < 100
                && menu.getSlot(1).getItem().isEmpty() && menu.getSlot(2).getItem().isEmpty()
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static int spawn(ServerPlayer player, ServerLevel level, BlockPos pos, String version,
                            Function<String, Item> items) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(items.apply(CASE)));
        player.inventoryMenu.broadcastFullState();
        for (int i = 0; i < 8; i++) level.setBlockAndUpdate(pos.above(i), Blocks.AIR.defaultBlockState());
        try {
            String beeClass = "net.minecraft.world.entity.animal." + (version.startsWith("26.") ? "bee.Bee" : "Bee");
            var bee = (AgeableMob) Class.forName(beeClass).getConstructor(EntityType.class, Level.class)
                    .newInstance(beeType(), level);
            bee.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            bee.setNoAi(true);
            bee.setNoGravity(true);
            bee.setAge(-12000);
            bee.setHealth(4);
            bee.getClass().getMethod("bumblezone$callSetHasStung", boolean.class).invoke(bee, true);
            if (!level.addFreshEntity(bee)) throw new IllegalStateException("Bee spawn failed");
            return bee.getId();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create Bumblezone care fixture", failure);
        }
    }

    public static void supply(ServerPlayer player, Function<String, Item> items) {
        player.getInventory().setItem(9, new ItemStack(Items.HONEY_BOTTLE, 6));
        player.getInventory().setItem(10, new ItemStack(items.apply(STINGER), 3));
        player.getInventory().setItem(11, new ItemStack(items.apply(PUFF), 3));
        player.inventoryMenu.broadcastFullState();
    }

    public static int count(ItemStack stack) {
        try {
            return (int) stack.getItem().getClass().getMethod("getNumberOfBees", ItemStack.class).invoke(null, stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Not a Buzzing Briefcase", failure);
        }
    }

    public enum Care {
        REFUSED(-6, 73, 4, 0), HEAL(-6, 73, 6, 1), AGAIN(-6, 73, 8, 2), FULL(-6, 73, 10, 3),
        STING(5, 73, 10, 3), GROW(-6, 84, 10, 4), POLLEN(5, 84, 10, 4), REPEAT(5, 84, 10, 4);

        public final int x, y;
        private final int health, spent;

        Care(int x, int y, int health, int spent) {
            this.x = x;
            this.y = y;
            this.health = health;
            this.spent = spent;
        }

        private boolean state(AgeableMob bee) {
            try {
                return bee.getHealth() == health && bee.isBaby() == (spent < 4)
                        && (boolean) bee.getClass().getMethod("hasStung").invoke(bee) == (ordinal() < STING.ordinal())
                        && (boolean) bee.getClass().getMethod("hasNectar").invoke(bee) == (this == POLLEN || this == REPEAT);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect bee", failure);
            }
        }

        public boolean matches(ServerPlayer player, Function<String, Item> items) {
            var stack = player.getMainHandItem();
            if (!stack.is(items.apply(CASE)) || count(stack) != 1 || !player.inventoryMenu.getCarried().isEmpty())
                return false;
            var inventory = player.getInventory();
            if (inventory.countItem(Items.HONEY_BOTTLE) != (this == REFUSED ? 0 : 6 - spent)
                    || inventory.countItem(Items.GLASS_BOTTLE) != spent
                    || inventory.countItem(items.apply(STINGER)) != (this == REFUSED ? 0 : ordinal() < STING.ordinal() ? 3 : 2)
                    || inventory.countItem(items.apply(PUFF)) != (this == REFUSED ? 0 : ordinal() < POLLEN.ordinal() ? 3 : 2))
                return false;
            try {
                Object stored = stack.getItem().getClass()
                        .getMethod("getSpecificBeesStored", Level.class, ItemStack.class, int.class, boolean.class)
                        .invoke(null, player.level(), stack.copy(), 0, false);
                return stored instanceof AgeableMob bee && state(bee);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect Buzzing Briefcase", failure);
            }
        }
    }

    public static boolean released(ServerPlayer player, ServerLevel level, BlockPos pos) {
        var type = beeType();
        var bees = level.getEntitiesOfClass(AgeableMob.class, new AABB(pos).inflate(8), bee -> bee.getType() == type);
        return count(player.getMainHandItem()) == 0 && bees.size() == 1 && Care.REPEAT.state(bees.get(0));
    }
}
