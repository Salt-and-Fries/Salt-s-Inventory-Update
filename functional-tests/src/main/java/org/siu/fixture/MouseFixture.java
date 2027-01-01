package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

/** Runs only on the server thread. The same fixtures and inventory ledgers serve both transports. */
public abstract class MouseFixture {
    public enum Action {
        WORLD, HAND_SEED, HOLDING_STONE, COW, FED, HAND_FINAL,
        DROP_SEED, EMERALDS, LOGS, COLLECT, DEPOSIT, CREATIVE, SURVIVAL,
        FAST_SEED, FAST_FINAL, CHEST, CHEST_FINAL,
        BOUNDARY, SHIELD_UP, SHIELD_DOWN, BOUNDARY_FINAL,
        MT_CHEST, MT_API, MT_TABLE, MT_SEED, MT_SHIFT, MT_COUNTS, MT_RECIPE, MT_CRAFTED
    }

    public record Request(Action action, int selected, int dropped, int remaining, List<Integer> counts) {}
    public record Reply(boolean ok, long target, int cow, List<Integer> counts) {}

    // These operations have different mappings or signatures in the versions compiling this harness.
    protected abstract int selected(Inventory inventory);
    protected abstract Mob cow(ServerPlayer player);
    protected abstract int collectDrops(ServerPlayer player, Item item);
    protected abstract void flush(ServerPlayer player);
    protected abstract AbstractContainerMenu currentMenu();

    private BlockPos target = BlockPos.ZERO;
    private Mob cow;
    private SimpleContainer storage;
    private BlockState previousTarget, previousFront;
    private final ItemStack[] previousItems = new ItemStack[5];
    private boolean creative;
    private int held;

    public Reply execute(ServerPlayer p, Request request) {
        var inv = p.getInventory();
        var level = p.level();
        var menu = p.inventoryMenu;
        List<Integer> counts = List.of();
        boolean ok = switch (request.action()) {
            case WORLD -> {
                target = p.blockPosition().east(2);
                for (int x = -1; x < 9; x++) for (int z = -2; z < 3; z++) {
                    level.setBlock(target.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 3);
                    for (int y = 0; y < 5; y++) level.setBlock(target.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
                }
                inv.clearContent();
                menu.setCarried(ItemStack.EMPTY);
                menu.broadcastFullState();
                yield true;
            }
            case HAND_SEED -> {
                p.setGameMode(GameType.SURVIVAL);
                held = request.selected();
                inv.clearContent();
                inv.setItem(held, new ItemStack(Items.DIAMOND_SWORD));
                inv.setItem(9, new ItemStack(Items.STONE));
                inv.setItem(10, new ItemStack(Items.DIAMOND_PICKAXE));
                inv.setItem(11, new ItemStack(Items.WHEAT, 2));
                inv.setItem(12, new ItemStack(Items.BUCKET));
                menu.broadcastFullState();
                target = BlockPos.containing(p.getEyePosition()).east(2);
                level.setBlock(target, Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(target.east(), Blocks.BEDROCK.defaultBlockState(), 3);
                yield selected(inv) == held;
            }
            case HOLDING_STONE -> p.getMainHandItem().is(Items.STONE) && inv.getItem(held).is(Items.DIAMOND_SWORD);
            case COW -> {
                cow = cow(p);
                var eye = p.getEyePosition();
                cow.setPos(eye.x() + 2, eye.y() - 0.7, eye.z());
                cow.setNoAi(true);
                cow.setNoGravity(true);
                yield level.addFreshEntity(cow) && level.getBlockState(target).isAir() && inv.getItem(10).getDamageValue() == 1;
            }
            case FED -> cow instanceof Animal animal && animal.isInLove();
            case HAND_FINAL -> {
                cow.discard();
                cow = null;
                level.setBlock(target.east(), Blocks.AIR.defaultBlockState(), 3);
                yield selected(inv) == held && p.getMainHandItem().is(Items.DIAMOND_SWORD)
                    && inv.getItem(held).getDamageValue() == 0 && inv.getItem(10).getDamageValue() == 1
                    && stack(inv.getItem(11), Items.WHEAT, 1) && inv.getItem(12).is(Items.MILK_BUCKET)
                    && menu.getCarried().isEmpty();
            }
            case DROP_SEED -> {
                held = request.selected();
                inv.clearContent();
                inv.setItem(held, new ItemStack(Items.DIAMOND_SWORD));
                inv.setItem(9, new ItemStack(Items.EMERALD, 6));
                inv.setItem(10, new ItemStack(Items.DIAMOND, 7));
                menu.broadcastFullState();
                yield true;
            }
            case EMERALDS, LOGS -> {
                var item = request.action() == Action.LOGS ? Items.OAK_LOG : Items.EMERALD;
                var cursor = menu.getCarried();
                yield collectDrops(p, item) == request.dropped() && cursor.getCount() == request.remaining()
                    && (request.remaining() == 0 || cursor.is(item)) && inv.getItem(9).isEmpty()
                    && stack(inv.getItem(10), Items.DIAMOND, 7) && inv.getItem(held).is(Items.DIAMOND_SWORD)
                    && selected(inv) == held;
            }
            case COLLECT -> {
                // The same inventory mutation as a nearby mined drop entering an empty slot.
                boolean collected = inv.add(new ItemStack(Items.COBBLESTONE));
                menu.broadcastChanges();
                yield collected && stack(menu.getCarried(), Items.EMERALD, 4);
            }
            case DEPOSIT -> menu.getCarried().isEmpty() && inv.countItem(Items.COBBLESTONE) == 1
                && stack(inv.getItem(9), Items.EMERALD, 4) && stack(inv.getItem(10), Items.DIAMOND, 7)
                && selected(inv) == held && inv.getItem(held).is(Items.DIAMOND_SWORD);
            case CREATIVE, SURVIVAL -> {
                boolean wantCreative = request.action() == Action.CREATIVE;
                p.setGameMode(wantCreative ? GameType.CREATIVE : GameType.SURVIVAL);
                yield p.isCreative() == wantCreative;
            }
            case FAST_SEED -> {
                inv.clearContent();
                inv.setItem(9, new ItemStack(Items.OAK_LOG, 9));
                inv.setItem(10, new ItemStack(Items.DIAMOND, 6));
                inv.setItem(11, new ItemStack(Items.STONE, 4));
                inv.setItem(12, new ItemStack(Items.OAK_LOG, 63));
                inv.setItem(18, new ItemStack(Items.DIRT, 12));
                inv.setItem(22, new ItemStack(Items.GRAVEL, 9));
                menu.broadcastFullState();
                yield true;
            }
            case FAST_FINAL -> menu.getCarried().isEmpty() && distributed(inv) && split(inv)
                && stack(inv.getItem(11), Items.DIAMOND, 6) && stack(inv.getItem(14), Items.STONE, 4)
                && stack(inv.getItem(15), Items.OAK_LOG, 64) && inv.countItem(Items.OAK_LOG) == 72
                && inv.countItem(Items.DIAMOND) == 6 && inv.countItem(Items.STONE) == 4
                && inv.countItem(Items.DIRT) == 12 && inv.countItem(Items.GRAVEL) == 9;
            case CHEST -> {
                inv.clearContent();
                inv.setItem(9, new ItemStack(Items.DIAMOND, 12));
                inv.setItem(10, new ItemStack(Items.EMERALD, 5));
                menu.broadcastFullState();
                storage = new SimpleContainer(27);
                p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inventory, viewer) ->
                    new ChestMenu(MenuType.GENERIC_9x3, id, inventory, storage, 3),
                    net.minecraft.network.chat.Component.literal("Pointer chest")));
                flush(p);
                yield true;
            }
            case CHEST_FINAL -> storage.getItem(0).isEmpty() && stack(storage.getItem(1), Items.DIAMOND, 4)
                && inv.getItem(9).getCount() == 4 && inv.getItem(11).getCount() == 4
                && stack(inv.getItem(10), Items.EMERALD, 5) && inv.countItem(Items.DIAMOND) == 8
                && storage.countItem(Items.DIAMOND) == 4 && menu.getCarried().isEmpty();
            case MT_CHEST, MT_API, MT_TABLE -> throw new IllegalArgumentException("Open the container in the server driver");
            case MT_SEED -> {
                var chest = currentMenu();
                var seed = request.counts();
                for (int i = 0; i < 27; i++) chest.getSlot(i).set(ItemStack.EMPTY);
                inv.clearContent();
                chest.getSlot(0).set(new ItemStack(Items.STONE, seed.get(0)));
                chest.getSlot(1).set(new ItemStack(Items.STONE, seed.get(1)));
                if (seed.get(2) > 0) inv.setItem(9, new ItemStack(Items.STONE, seed.get(2)));
                menu.setCarried(seed.get(3) == 0 ? ItemStack.EMPTY : new ItemStack(Items.STONE, seed.get(3)));
                chest.setCarried(menu.getCarried());
                chest.broadcastFullState();
                flush(p);
                yield true;
            }
            case MT_SHIFT -> {
                inv.setItem(10, new ItemStack(Items.STONE, 6));
                flush(p);
                yield true;
            }
            case MT_COUNTS -> {
                var chest = currentMenu();
                counts = List.of(chest.getSlot(0).getItem().getCount(), chest.getSlot(1).getItem().getCount(),
                    inv.countItem(Items.STONE), menu.getCarried().getCount());
                yield counts.equals(request.counts());
            }
            case MT_RECIPE -> {
                inv.clearContent();
                menu.setCarried(ItemStack.EMPTY);
                inv.setItem(9, new ItemStack(Items.STONE, 20));
                var table = currentMenu();
                for (int i : List.of(1, 2, 4, 5)) table.getSlot(i).set(new ItemStack(Items.OAK_PLANKS));
                table.broadcastFullState();
                flush(p);
                yield true;
            }
            case MT_CRAFTED -> {
                var table = currentMenu();
                yield List.of(1, 2, 4, 5).stream().allMatch(i -> table.getSlot(i).getItem().isEmpty())
                    && inv.countItem(Items.CRAFTING_TABLE) == 1 && inv.countItem(Items.STONE) == 20 && menu.getCarried().isEmpty();
            }
            case BOUNDARY -> {
                creative = p.isCreative();
                p.setGameMode(GameType.SURVIVAL);
                held = selected(inv);
                previousItems[0] = inv.getItem(held).copy();
                for (int i = 1; i <= 4; i++) previousItems[i] = inv.getItem(8 + i).copy();
                inv.setItem(held, new ItemStack(Items.DIAMOND_SWORD));
                inv.setItem(9, new ItemStack(Items.DIAMOND_PICKAXE));
                inv.setItem(10, new ItemStack(Items.SHIELD));
                inv.setItem(11, new ItemStack(Items.STONE, 6));
                inv.setItem(12, ItemStack.EMPTY);
                menu.broadcastFullState();
                target = BlockPos.containing(p.getEyePosition()).east(3);
                previousTarget = level.getBlockState(target);
                previousFront = level.getBlockState(target.west());
                level.setBlock(target.west(), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(target, Blocks.OBSIDIAN.defaultBlockState(), 3);
                yield true;
            }
            case SHIELD_UP -> p.isUsingItem() && p.getMainHandItem().is(Items.SHIELD);
            case SHIELD_DOWN -> !p.isUsingItem();
            case BOUNDARY_FINAL -> {
                boolean valid = !p.isUsingItem() && menu.getCarried().isEmpty()
                    && selected(inv) == held && inv.getItem(held).is(Items.DIAMOND_SWORD)
                    && inv.getItem(9).is(Items.DIAMOND_PICKAXE) && inv.getItem(9).getDamageValue() == 0
                    && inv.getItem(10).is(Items.SHIELD) && stack(inv.getItem(11), Items.STONE, 5)
                    && stack(inv.getItem(12), Items.STONE, 1)
                    && level.getBlockState(target).is(Blocks.OBSIDIAN) && level.getBlockState(target.west()).isAir();
                level.setBlock(target, previousTarget, 3);
                level.setBlock(target.west(), previousFront, 3);
                inv.setItem(held, previousItems[0]);
                for (int i = 1; i <= 4; i++) inv.setItem(8 + i, previousItems[i]);
                if (creative) p.setGameMode(GameType.CREATIVE);
                menu.broadcastFullState();
                yield valid;
            }
        };
        return new Reply(ok, target.asLong(), cow == null ? -1 : cow.getId(), counts);
    }

    public static boolean stack(ItemStack stack, Item item, int count) {
        return stack.is(item) && stack.getCount() == count;
    }

    public static boolean distributed(Inventory inv) {
        return inv.getItem(18).isEmpty() && stack(inv.getItem(19), Items.DIRT, 4)
            && stack(inv.getItem(20), Items.DIRT, 4) && stack(inv.getItem(21), Items.DIRT, 4);
    }

    public static boolean split(Inventory inv) {
        return stack(inv.getItem(22), Items.GRAVEL, 4) && stack(inv.getItem(23), Items.GRAVEL, 1)
            && stack(inv.getItem(24), Items.GRAVEL, 1) && stack(inv.getItem(25), Items.GRAVEL, 1)
            && stack(inv.getItem(26), Items.GRAVEL, 2);
    }
}
