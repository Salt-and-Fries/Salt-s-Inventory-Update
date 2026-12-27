package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Exercise each publisher's placement code, including its own variants and vanilla entity types. */
public enum ChestVessel {
    ECHO("deeperdarker", "echo_chest_boat"),
    BAOBAB("regions_unexplored", "baobab_chest_boat"),
    CANOPY("twilightforest", "canopy_chest_boat"),
    GRONGLE("undergarden", "grongle_chest_boat"),
    AURUM("forbidden_arcanus", "aurum_chest_boat"),
    EDELWOOD("forbidden_arcanus", "edelwood_chest_boat"),
    ALDER("witchery", "alder_chest_boat"),
    BANYIN("eternal_starlight", "banyin_chest_boat"),
    JINGLESTEM("eternal_starlight", "jinglestem_chest_raft"),
    OTHERPLANKS("occultism", "otherplanks_chest_boat"),
    LUNAR("stellaris", "lunar_chest_boat"),
    WITCHWOOD("arsmagicalegacy", "witchwood_chest_boat"),
    SKYROOT("aether", "skyroot_chest_boat");

    public final String mod;
    public final String prefix;
    private final String wood;
    private final String item;

    ChestVessel(String mod, String path) {
        this.mod = mod;
        this.item = mod + ":" + path;
        this.wood = path.substring(0, path.indexOf('_'));
        this.prefix = "boats-" + wood + "-";
    }

    public List<InheritedMenus.Sign> signs(String version) {
        // Forbidden & Arcanus ships sign artwork without corresponding blocks.
        if (this == AURUM || this == EDELWOOD) return List.of();
        if (this == ECHO) return java.util.stream.Stream.of("echo", "bloom")
                .flatMap(name -> InheritedMenus.Sign.wood(mod, name, false).stream()).toList();
        return InheritedMenus.Sign.wood(mod, wood, version.equals("26.3"));
    }

    public boolean plainOnly(String version) {
        return this == ALDER && version.equals("1.21.1");
    }

    public boolean checkName(String version) {
        return (this == AURUM || this == EDELWOOD) && version.equals("26.3");
    }

    public boolean matchesName(String title, ItemStack sample, boolean reference) {
        String key = item.replace(':', '.');
        String label = sample.getHoverName().getString();
        return item.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(sample.getItem())))
                && !label.isBlank() && !label.equals("item." + key)
                && title.equals(reference ? "entity." + key : label);
    }

    public int spawn(ServerPlayer player, ServerLevel level, BlockPos origin, Function<String, Item> items,
                     String version, boolean reference) {
        var dock = origin.north(3);
        level.setBlock(dock.below(), Blocks.STONE.defaultBlockState(), 3);
        player.teleportTo(dock.getX() + 0.5, dock.getY(), dock.getZ() + 0.5);
        player.setYRot(0);
        player.setXRot(30);
        player.getInventory().clearContent();
        var pool = origin.below();
        for (var pos : BlockPos.betweenClosed(pool.offset(-1, 0, -1), pool.offset(1, 0, 1))) {
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
        }
        boolean regionsBeta = this == BAOBAB && version.equals("26.1.2");
        if (regionsBeta) {
            var plain = place(player, level, origin, items, "regions_unexplored:baobab_boat");
            requirePlain(plain, "regions_unexplored:baobab_boat");
            plain.discard();
        }
        Entity boat = place(player, level, origin, items, item);
        if (regionsBeta && reference) {
            // The original beta item selects the plain boat. After proving that
            // outcome, open the distinct registered chest entity as a baseline.
            requirePlain(boat, "regions_unexplored:baobab_boat");
            boat.discard();
            boat = registeredChest(level, origin);
        }
        if (regionsBeta && !item.equals(key(boat))) throw new IllegalStateException("Wrong baobab type " + key(boat));
        // Stop drifting before testing the same inventory from shore and aboard.
        for (var pos : BlockPos.betweenClosed(pool.offset(-1, 0, -1), pool.offset(1, 0, 1)))
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
        boat.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
        if (plainOnly(version)) {
            requirePlain(boat, "witchery:custom_chest_boat");
            player.getInventory().clearContent();
            player.inventoryMenu.broadcastFullState();
        } else {
            if (!(boat instanceof Container storage) || storage.getContainerSize() != 27)
                throw new IllegalStateException("Expected 27 storage slots from " + item + ", got " + key(boat));
            FireproofBoat.load(player, boat);
            if (checkName(version)) {
                player.getInventory().setItem(11, new ItemStack(items.apply(item)));
                player.inventoryMenu.broadcastFullState();
            }
        }
        return boat.getId();
    }

    private static Entity place(ServerPlayer player, ServerLevel level, BlockPos origin,
                                Function<String, Item> items, String id) {
        var item = items.apply(id);
        if (!id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(item))))
            throw new IllegalStateException("Missing vessel item " + id);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.gameMode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND);
        var vessels = level.getEntities((Entity) null, new AABB(origin).inflate(1),
            entity -> !entity.isRemoved() && (entity instanceof Container || key(entity).endsWith("_boat")));
        if (vessels.size() != 1) throw new IllegalStateException(id + " spawned " + vessels.size() + " vessels");
        var entity = vessels.get(0);
        System.out.println("SIU_VESSEL item=" + id + " entity=" + key(entity) + " storage=" + (entity instanceof Container));
        return entity;
    }

    private static String key(Entity entity) {
        return String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
    }

    private static void requirePlain(Entity boat, String expected) {
        if (!key(boat).equals(expected) || boat instanceof Container || boat instanceof HasCustomInventoryScreen)
            throw new IllegalStateException("Expected plain " + expected + ", got " + key(boat));
    }

    private Entity registeredChest(ServerLevel level, BlockPos origin) {
        var type = BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(t -> item.equals(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(t)))).findFirst().orElseThrow();
        try {
            var reason = Class.forName("net.minecraft.world.entity.EntitySpawnReason");
            var boat = (Entity) EntityType.class.getMethod("create", Level.class, reason)
                .invoke(type, level, reason.getField("COMMAND").get(null));
            boat.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
            if (!level.addFreshEntity(boat)) throw new IllegalStateException("Failed to summon " + item);
            return boat;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create registered " + item, failure);
        }
    }
}
