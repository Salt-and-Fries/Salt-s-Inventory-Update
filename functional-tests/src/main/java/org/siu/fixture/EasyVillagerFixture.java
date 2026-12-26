package org.siu.fixture;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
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

    /** Exhaust and restock only the unused starter offer, before any payment is offered. */
    public static boolean stockLock(AbstractContainerMenu menu, boolean locked) {
        try {
            Object trader = menu.getClass().getMethod("getTrader").invoke(menu);
            var offer = (net.minecraft.world.item.trading.MerchantOffer) trader.getClass().getMethod("getOffer").invoke(trader);
            if (offer == null || tradeIndex(menu) != 0 || (locked ? offer.getUses() != 0 : !offer.isOutOfStock()))
                throw new IllegalStateException("Unexpected starting stock at Auto Trader");
            if (locked) offer.setToOutOfStock();
            else offer.resetUses();
            menu.broadcastChanges();
            return offer.isOutOfStock() == locked && menu.getCarried().isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare Auto Trader stock", failure);
        }
    }

    /** The two offers can have identical prices, even when the output changes. */
    public static final class AutoTrade {
        private final int index;
        private ItemStack price, secondPrice, reward;

        public AutoTrade(int index) {
            this.index = index;
        }

        /** Run on the server after clicking. Wait for the publisher's selection packet. */
        public boolean read(AbstractContainerMenu menu) {
            if (tradeIndex(menu) != index) return false;
            try {
                var trader = menu.getClass().getMethod("getTrader").invoke(menu);
                var offer = (net.minecraft.world.item.trading.MerchantOffer) trader.getClass().getMethod("getOffer").invoke(trader);
                if (offer == null) throw new IllegalStateException("No Auto Trader offer at index " + index);
                // The machine caps demand-adjusted prices at the base cost.
                price = ((ItemStack) trader.getClass().getMethod("getAutoTradeInputA").invoke(trader)).copy();
                secondPrice = offer.getCostB().copy();
                reward = offer.getResult().copy();
                if (price.isEmpty() || reward.isEmpty() || !shown(menu))
                    throw new IllegalStateException("Auto Trader server preview disagrees with offer " + index);
                return true;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read Auto Trader offer " + index, failure);
            }
        }

        public boolean selected() {
            return reward != null;
        }

        public boolean shown(AbstractContainerMenu menu) {
            return ItemStack.matches(menu.getSlot(0).getItem(), price)
                    && ItemStack.matches(menu.getSlot(1).getItem(), secondPrice)
                    && ItemStack.matches(menu.getSlot(2).getItem(), reward);
        }

        public boolean authoritative(AbstractContainerMenu menu) {
            return tradeIndex(menu) == index && shown(menu);
        }
    }

    private Object offers;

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

    private static boolean matches(ItemStack actual, ItemStack expected) {
        return actual.is(expected.getItem()) && actual.getCount() == expected.getCount();
    }

    public static final class Production {
        public final int input;
        public final int output;
        private final String label;
        private ItemStack payment;
        private ItemStack product;

        private Production(String label, int input, int output) {
            this.label = label;
            this.input = input;
            this.output = output;
        }

        public static Production forBlock(String label) {
            return switch (label) {
                case AUTO -> new Production(label, 3, 7);
                case "villager-incubator" -> new Production(label, 0, 4);
                case "villager-farmer", "villager-iron_farm" -> new Production(label, -1, 3);
                default -> null;
            };
        }

        public void stock(ServerPlayer player, AbstractContainerMenu menu) {
            if (menu.getSlot(output).hasItem()) throw new IllegalStateException("Occupied machine output");
            if (input < 0) {
                // The plan is built before 26.x binds item components. Seed the last output only in-world.
                product = label.equals("villager-farmer") ? new ItemStack(Items.WHEAT, 8) : new ItemStack(Items.IRON_INGOT, 5);
                menu.getSlot(output).set(product.copy());
                payment = ItemStack.EMPTY;
            } else if (input == 0) {
                // The incubator accepts adult villagers too and releases them after 20 ticks.
                payment = player.getInventory().getItem(9).copy();
                product = payment.copy();
            } else {
                payment = menu.getSlot(0).getItem().copy();
                product = menu.getSlot(2).getItem().copy();
                if (menu.getSlot(1).hasItem()) throw new IllegalStateException("Unexpected second trade price");
            }
            if (product.isEmpty() || input >= 0 && payment.isEmpty()) throw new IllegalStateException("Missing production stock");
            player.getInventory().setItem(9, payment.copy());
            player.inventoryMenu.broadcastFullState();
            menu.broadcastChanges();
        }

        public boolean ready(Player player, AbstractContainerMenu menu) {
            return input < 0 ? produced(menu) && player.getInventory().getItem(9).isEmpty()
                : matches(player.getInventory().getItem(9), payment);
        }

        public boolean produced(AbstractContainerMenu menu) {
            return (input < 0 || !menu.getSlot(input).hasItem()) && matches(menu.getSlot(output).getItem(), product);
        }

        public boolean stored(Player player) {
            return matches(player.getInventory().getItem(9), product);
        }

        public boolean completed(ServerPlayer player, AbstractContainerMenu menu) {
            if (!stored(player) || !menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()
                    || menu.getSlot(output).mayPlace(product)) return false;
            for (int i = input < 0 ? 0 : input; i < menu.slots.size() - 36; i++)
                if (menu.getSlot(i).hasItem()) return false;
            return (payment.isEmpty() || product.is(payment.getItem()) || player.getInventory().countItem(payment.getItem()) == 0)
                && player.getInventory().countItem(product.getItem()) == product.getCount();
        }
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

    public static boolean trader(String name) { return name.equals(AUTO) || name.equals(TRADER); }

    public static void equip(ServerPlayer player, Item item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.inventoryMenu.broadcastFullState();
    }

    public static void install(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    public static boolean installed(Level level, BlockPos pos, boolean workstation) {
        var trader = level.getBlockEntity(pos);
        if (trader == null) return false;
        try {
            return (boolean) trader.getClass().getMethod("hasVillager").invoke(trader)
                && (boolean) trader.getClass().getMethod("hasWorkstation").invoke(trader) == workstation
                && (!workstation || trader.getClass().getMethod("getWorkstation").invoke(trader) == Blocks.COMPOSTER);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to inspect trader after item use", failure);
        }
    }

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, Item inhabitant, String name) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        boolean barter = name.equals(BARTERER);
        if (barter || name.equals("villager-inventory_viewer")) {
            var owner = level.getBlockEntity(pos);
            if (owner == null) throw new IllegalStateException("No Easy Villagers block entity at " + pos);
            try {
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
            case "villager-converter", "villager-incubator" -> new ItemStack(inhabitant);
            default -> new ItemStack(Items.EMERALD, 12);
        });
        player.inventoryMenu.broadcastFullState();
    }
}
