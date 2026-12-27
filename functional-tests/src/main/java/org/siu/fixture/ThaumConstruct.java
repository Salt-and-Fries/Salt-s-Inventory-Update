package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Deploy both Bore forms through the actual item. Only the domesticated Pech is summoned. */
public enum ThaumConstruct {
    TURRET("turret", "turret_basic", "turret_crossbow", "arrow"),
    ADVANCED("advanced", "turret_advanced", "turret_crossbow_advanced", "arrow"),
    BORE("block", "arcane_bore", null, "iron_pickaxe"),
    RAIL("rail", "arcane_bore", "arcane_bore", "iron_pickaxe"),
    PECH("pech", "pech", "pech", "ender_pearl");

    private static final String TT = "com.leclowndu93150.thaumaturge.";
    public final String label, menu, sample;
    private final String entity;

    ThaumConstruct(String label, String menu, String entity, String sample) {
        this.label = "construct-" + label;
        this.menu = "thaumaturge:" + menu;
        this.entity = entity == null ? null : "thaumaturge:" + entity;
        this.sample = "minecraft:" + sample;
    }

    private static String key(Entity mob) {
        return String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()));
    }

    private void seed(ServerPlayer player, ServerLevel level, BlockPos pos, Function<String, Item> items) {
        if (this == TURRET) ThaumFixture.unlock(player);
        player.getInventory().clearContent();
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, (this == RAIL ? Blocks.RAIL : Blocks.AIR).defaultBlockState(), 3);
        if (this != PECH) player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(items.apply(menu)));
        else {
            if (level.getDifficulty() == Difficulty.PEACEFUL) level.getServer().setDifficulty(Difficulty.EASY, true);
            try {
                var registry = Class.forName(TT + "registry.TTEntities");
                var type = (Supplier<?>) registry.getField("PECH").get(null);
                var pech = (Mob) Class.forName(TT + "content.entity.EntityPech")
                        .getConstructor(EntityType.class, Level.class).newInstance(type.get(), level);
                pech.setPos(pos.getX() + .5, pos.getY(), pos.getZ() + .5);
                pech.setNoAi(true);
                pech.setPersistenceRequired();
                pech.getClass().getMethod("setDomesticated", boolean.class).invoke(pech, true);
                if (!level.addFreshEntity(pech)) throw new IllegalStateException("Cannot summon Pech");
            } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot domesticate Pech", e); }
        }
        player.getInventory().setItem(9, new ItemStack(items.apply(sample)));
        player.inventoryMenu.broadcastFullState();
    }

    private Entity find(Level level, BlockPos pos) {
        var matches = level.getEntities((Entity) null, new AABB(pos).inflate(2), e -> entity.equals(key(e)));
        if (matches.size() > 1) throw new IllegalStateException("Duplicate " + label);
        return matches.isEmpty() ? null : matches.get(0);
    }

    public void place(Supplier<BlockPos> location, ThaumControls.Steps steps, Function<String, Item> items,
                      Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done) {
        var mc = Minecraft.getInstance();
        steps.add(label + "-seed", () -> server.accept(p -> seed(p, (ServerLevel) p.level(), location.get(), items)),
                () -> done.getAsBoolean() && mc.player.getInventory().getItem(9).is(items.apply(sample))
                        && (this == PECH ? find(mc.level, location.get()) != null : mc.player.getMainHandItem().is(items.apply(menu))),
                () -> {}, 11);
        if (this != PECH) steps.add(label + "-deploy", () -> {
            var pos = location.get();
            var base = this == RAIL ? pos : pos.below();
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(base).add(0, .5, 0), Direction.UP, base, false));
        }, () -> mc.player.getMainHandItem().isEmpty() && (this == BORE ? mc.level.getBlockEntity(location.get()) != null
                : find(mc.level, location.get()) != null), () -> {}, 12);
    }

    public void open(String version, BlockPos pos) {
        var mc = Minecraft.getInstance();
        if (this == BORE) ThaumFixture.use(mc, pos);
        else HostedInput.interact(mc, find(mc.level, pos).getId(), version);
    }

    public boolean exact(Player player, AbstractContainerMenu active, BlockPos pos, boolean inserted,
                         Function<String, Item> items) {
        try {
            var method = switch (this) {
                case TURRET, ADVANCED -> "turret";
                case BORE, RAIL -> "bore";
                case PECH -> "pech";
            };
            var host = active.getClass().getMethod(method).invoke(active);
            var slot = active.getSlot(0).getItem();
            var input = items.apply(sample);
            return host != null && host == (this == BORE ? player.level().getBlockEntity(pos) : find(player.level(), pos))
                    && active.slots.size() == (this == PECH ? 41 : 37) && active.getCarried().isEmpty()
                    && player.inventoryMenu.getCarried().isEmpty() && player.getInventory().countItem(input) == (inserted ? 0 : 1)
                    && (inserted ? slot.is(input) && slot.getCount() == 1 : slot.isEmpty())
                    && (this != PECH || (boolean) active.getClass().getMethod("canTrade").invoke(active) == inserted);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot locate " + label, e); }
    }

    private static int filters(AbstractContainerMenu menu, String version) {
        try {
            var turret = menu.getClass().getMethod("advancedTurret").invoke(menu);
            int bits = 0;
            if (CreativeInput.classic(version)) {
                for (var key : List.of("Animal", "Mob", "Player", "Friendly"))
                    bits = bits * 2 + ((boolean) turret.getClass().getMethod("getTarget" + key).invoke(turret) ? 1 : 0);
            } else {
                var type = Class.forName(TT + "content.entity.construct.TurretFilter");
                var enabled = turret.getClass().getMethod("isFilterOn", type);
                for (var key : List.of("ANIMALS", "MOBS", "PLAYERS", "FRIENDLY"))
                    bits = bits * 2 + ((boolean) enabled.invoke(turret, type.getField(key).get(null)) ? 1 : 0);
            }
            return bits;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read turret targets", e); }
    }

    public static void edit(String version, ThaumControls.Steps steps, Supplier<AbstractContainerMenu> active,
                            Consumer<Consumer<AbstractContainerMenu>> server, BooleanSupplier done,
                            BiConsumer<Integer, Integer> click, Consumer<String> capture) {
        int[] before = new int[1];
        for (int i = 0; i < 4; ++i) {
            int row = i, bit = 8 >> i;
            var label = "construct-target-" + row;
            steps.add(label, () -> {
                before[0] = filters(active.get(), version);
                click.accept(94, 17 + row * 14);
            }, () -> filters(active.get(), version) == (before[0] ^ bit), () -> capture.accept(label), 8);
            steps.add(label + "-server", () -> server.accept(menu -> {
                if (filters(menu, version) != (before[0] ^ bit)) throw new IllegalStateException("Wrong target row " + row);
            }), done, () -> {}, 5);
        }
    }

    public void retire(ServerLevel level, BlockPos pos) {
        if (this == BORE) level.removeBlock(pos, false);
        else {
            var mob = find(level, pos);
            if (this == PECH) try {
                if (mob.getClass().getField("atTradeTable").getBoolean(mob))
                    throw new IllegalStateException("Pech still trading after close");
            } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Pech state", e); }
            mob.discard();
        }
    }
}
