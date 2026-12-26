package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Only prepare the block entity and stock. Both observers then use the real block. */
public final class EasyVillagerFixture {
    public static final String VILLAGER = "easy_villagers:villager";
    public static final String BARTERER = "villager-barterer";
    public static final String PIGLIN = "easy_piglins:piglin";
    public static final String AUTO = "villager-auto_trader";
    public static final String TRADER = "villager-trader";

    public static List<String> blocks(String version) {
        return version.equals("1.20.1")
                ? List.of("auto_trader", "breeder", "converter", "incubator", "farmer", "iron_farm", "barterer", "trader")
                : List.of("auto_trader", "breeder", "converter", "incubator", "farmer", "iron_farm", "inventory_viewer", "barterer", "trader");
    }

    public static String blockId(String block) {
        return (block.equals("barterer") ? "easy_piglins:" : "easy_villagers:") + block;
    }

    public static String menu(String block) {
        return switch (block) {
            case "trader" -> "minecraft:merchant";
            case "iron_farm", "farmer" -> "easy_villagers:output";
            default -> blockId(block);
        };
    }

    public static int target(String name) {
        return switch (name) {
            case "villager-breeder", "villager-converter" -> 0;
            case "villager-inventory_viewer" -> 8;
            default -> -1;
        };
    }

    public static boolean loaded(AbstractContainerMenu menu, String name, Item villager) {
        var stack = menu.getSlot(target(name)).getItem();
        return switch (name) {
            case "villager-breeder" -> stack.is(Items.BREAD) && stack.getCount() == 4;
            case "villager-inventory_viewer" -> stack.is(Items.IRON_HELMET) && stack.getCount() == 1;
            case "villager-converter" -> stack.is(villager) && stack.getCount() == 1;
            default -> false;
        };
    }

    public static int tradeIndex(AbstractContainerMenu menu) {
        try {
            Object entity = menu.getClass().getMethod("getTrader").invoke(menu);
            return (int) entity.getClass().getMethod("getTradeIndex").invoke(entity);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot read authoritative Auto Trader index", ex);
        }
    }

    private ItemStack firstCost;
    private Object offers;

    public void rememberCost(AbstractContainerMenu menu) {
        firstCost = menu.getSlot(0).getItem().copy();
        if (firstCost.isEmpty()) throw new IllegalStateException("Empty Auto Trader offer");
    }

    public boolean preview(AbstractContainerMenu menu, int expected) {
        var shown = menu.getSlot(0).getItem();
        boolean first = shown.getItem() == firstCost.getItem() && shown.getCount() == firstCost.getCount();
        return !shown.isEmpty() && menu.getSlot(2).hasItem() && first == (expected == 0);
    }

    public void rememberOffers(AbstractContainerMenu menu) {
        var merchant = (MerchantMenu) menu;
        if (merchant.getOffers().isEmpty()) throw new IllegalStateException("Missing villager offers");
        offers = merchant.getOffers();
    }

    public boolean rerolled(AbstractContainerMenu menu) {
        var merchant = (MerchantMenu) menu;
        // Rerolls can legitimately select the same offers. Require a fresh list on the wire.
        return !merchant.getOffers().isEmpty() && merchant.getOffers() != offers;
    }

    /** First offers are randomized. Pay the price the actual novice farmer rolled. */
    public static final class Purchase {
        private ItemStack price;
        private ItemStack reward;

        public void supply(ServerPlayer player, AbstractContainerMenu menu) {
            var merchant = (MerchantMenu) menu;
            var offer = merchant.getOffers().get(0);
            price = offer.getCostA().copy();
            reward = offer.getResult().copy();
            if (price.isEmpty() || reward.isEmpty() || !offer.getCostB().isEmpty() || offer.getUses() != 0
                    || merchant.getTraderXp() != 0 || !player.getInventory().getItem(12).isEmpty())
                throw new IllegalStateException("Unexpected starting offer or occupied reward slot");
            player.getInventory().setItem(9, price.copy());
            player.inventoryMenu.broadcastFullState();
            menu.broadcastChanges();
        }

        private static boolean matches(ItemStack actual, ItemStack expected) {
            return actual.is(expected.getItem()) && actual.getCount() == expected.getCount();
        }

        public boolean stocked(Player player) {
            return price != null && matches(player.getInventory().getItem(9), price);
        }

        public boolean prepared(AbstractContainerMenu menu) {
            return matches(menu.getSlot(0).getItem(), price) && !menu.getSlot(1).hasItem()
                && matches(menu.getSlot(2).getItem(), reward);
        }

        public boolean stored(Player player, AbstractContainerMenu menu) {
            var inventory = player.getInventory();
            return matches(inventory.getItem(12), reward) && inventory.countItem(reward.getItem()) == reward.getCount()
                && inventory.countItem(price.getItem()) == 0 && !menu.getSlot(0).hasItem()
                && !menu.getSlot(1).hasItem() && !menu.getSlot(2).hasItem();
        }

        public boolean completed(ServerPlayer player, AbstractContainerMenu menu) {
            var merchant = (MerchantMenu) menu;
            return stored(player, menu) && merchant.getTraderXp() > 0
                && merchant.getOffers().get(0).getUses() == 1 && menu.getCarried().isEmpty()
                && player.inventoryMenu.getCarried().isEmpty();
        }
    }

    private ItemStack loot;

    public boolean bartered(AbstractContainerMenu menu) {
        loot = menu.getSlot(4).getItem().copy();
        return !menu.getSlot(0).hasItem() && !loot.isEmpty() && !loot.is(Items.GOLD_INGOT);
    }

    public boolean retrieved(ServerPlayer player, AbstractContainerMenu menu) {
        var stack = player.getInventory().getItem(9);
        return loot != null && !loot.isEmpty() && stack.is(loot.getItem()) && stack.getCount() == loot.getCount()
                && player.getInventory().getItem(10).is(Items.STONE) && !menu.getSlot(4).hasItem() && !menu.getSlot(0).hasItem();
    }

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, Item inhabitant, String name) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        boolean barter = name.equals(BARTERER);
        if (barter || name.equals(AUTO) || name.equals(TRADER) || name.equals("villager-inventory_viewer")) {
            var owner = level.getBlockEntity(pos);
            if (owner == null) throw new IllegalStateException("No Easy Villagers block entity at " + pos);
            try {
                if (!barter && !name.equals("villager-inventory_viewer"))
                    owner.getClass().getMethod("setWorkstation", Block.class).invoke(owner, Blocks.COMPOSTER);
                owner.getClass().getMethod(barter ? "setPiglin" : "setVillager", ItemStack.class)
                        .invoke(owner, new ItemStack(inhabitant));
            } catch (ReflectiveOperationException ex) {
                throw new IllegalStateException("Cannot install occupant for " + name, ex);
            }
        }
        if (barter) player.getInventory().setItem(10, new ItemStack(Items.STONE));
        player.getInventory().setItem(9, switch (name) {
            case BARTERER -> new ItemStack(Items.GOLD_INGOT);
            case "villager-breeder" -> new ItemStack(Items.BREAD, 4);
            case "villager-inventory_viewer" -> new ItemStack(Items.IRON_HELMET);
            case "villager-converter" -> new ItemStack(inhabitant);
            default -> new ItemStack(Items.EMERALD, 12);
        });
        player.inventoryMenu.broadcastFullState();
    }
}
