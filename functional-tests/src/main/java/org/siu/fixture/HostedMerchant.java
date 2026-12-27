package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Select the same real transaction in the seven-row original and four-row desktop. */
public final class HostedMerchant {
    public static HostedMerchant red() {
        return new HostedMerchant("red-merchant", "supplementaries:red_merchant",
                "net.mehvahdjukaar.supplementaries.common.inventories.RedMerchantMenu");
    }

    public static HostedMerchant vagabond() {
        return new HostedMerchant("vagabond", "minecraft:villager", MerchantMenu.class.getName());
    }

    public static HostedMerchant gatekeeper() {
        return new HostedMerchant("gatekeeper", "eternal_starlight:the_gatekeeper", MerchantMenu.class.getName());
    }

    public static final int ROW = 4;
    public final String label;
    private final String type;
    private final String menuType;

    private HostedMerchant(String label, String type, String menuType) {
        this.label = label;
        this.type = type;
        this.menuType = menuType;
    }
    private volatile int id = -1;
    private int uses;
    private int rows;
    private ItemStack price;
    private ItemStack extra;
    private ItemStack result;
    private boolean rewardDue;

    public void spawn(ServerPlayer player, ServerLevel level, BlockPos pos) {
        var server = level.getServer();
        if (dialogue()) {
            // The Gatekeeper is a Monster. Peaceful discards it even with NoAI and PersistenceRequired.
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                    "difficulty easy");
        }
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        boolean template = type.equals("minecraft:villager");
        var command = template
                ? "place template structory:entities/villager/vagabond " + pos.getX() + " " + pos.getY() + " " + pos.getZ()
                : "summon " + type + " " + (pos.getX() + .5) + " " + pos.getY() + " " + (pos.getZ() + .5)
                + " {NoAI:1b,PersistenceRequired:1b}";
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
        // Structure placement normally replaces the entity's jigsaw marker with air.
        if (template) level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        var traders = level.getEntities((Entity) null, new AABB(pos),
                mob -> type.equals(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()))));
        if (traders.size() != 1) throw new IllegalStateException("Expected one " + type + " at " + pos);
        if (template) ((net.minecraft.world.entity.Mob) traders.get(0)).setNoAi(true);
        var offers = ((Merchant) traders.get(0)).getOffers();
        rows = offers.size();
        if (rows <= ROW) throw new IllegalStateException("Expected a scrollable list, got " + rows + " offers");
        var offer = offers.get(ROW);
        price = offer.getCostA().copy();
        extra = offer.getCostB().copy();
        result = offer.getResult().copy();
        uses = offer.getUses();
        if (template && (rows != 6 || !offers.get(0).getCostA().is(Items.CAMPFIRE)
                || !offers.get(0).getResult().is(Items.WRITABLE_BOOK) || !price.is(Items.END_CRYSTAL)
                || !extra.isEmpty() || !result.is(Items.SEA_LANTERN)))
            throw new IllegalStateException("Unexpected Structory offers in the publisher template");
        if (price.isEmpty() || result.isEmpty() || offer.isOutOfStock())
            throw new IllegalStateException("Fresh merchant lacks a payable fifth offer");
        var inventory = player.getInventory();
        inventory.clearContent();
        inventory.setItem(9, price.copy());
        inventory.setItem(10, extra.copy());
        player.inventoryMenu.broadcastFullState();
        id = traders.get(0).getId();
    }

    public int id() { return id; }
    public boolean dialogue() { return type.equals("eternal_starlight:the_gatekeeper"); }
    public boolean vanilla() { return menuType.equals(MerchantMenu.class.getName()); }

    void expectReward() { rewardDue = true; }

    private boolean rewarded(Player player) {
        var stack = player.getMainHandItem();
        return stack.getCount() == 1 && "eternal_starlight:loot_bag".equals(
                String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())))
                && player.getInventory().countItem(stack.getItem()) == 1;
    }

    public boolean funded(Player player) {
        var inv = player.getInventory();
        return (rewardDue ? rewarded(player) : player.getMainHandItem().isEmpty()) && ItemStack.matches(inv.getItem(9), price)
                && ItemStack.matches(inv.getItem(10), extra);
    }

    public boolean opened(AbstractContainerMenu menu) {
        if (menu == null || !menu.getClass().getName().equals(menuType) || menu.slots.size() != 39) return false;
        try {
            var offers = menu instanceof MerchantMenu merchant ? merchant.getOffers()
                    : (MerchantOffers) menu.getClass().getMethod("getOffers").invoke(menu);
            if (offers.size() != rows) return false;
            var offer = offers.get(ROW);
            return offer.getUses() == uses && ItemStack.matches(offer.getCostA(), price)
                    && ItemStack.matches(offer.getCostB(), extra) && ItemStack.matches(offer.getResult(), result);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the merchant offers", failure);
        }
    }

    public boolean prepared(AbstractContainerMenu menu) {
        return ItemStack.matches(menu.getSlot(0).getItem(), price) && ItemStack.matches(menu.getSlot(1).getItem(), extra)
                && ItemStack.matches(menu.getSlot(2).getItem(), result) && menu.getCarried().isEmpty();
    }

    public boolean paid(Player player) {
        var inv = player.getInventory();
        return (!dialogue() || rewarded(player))
                && inv.getItem(9).isEmpty() && inv.getItem(10).isEmpty() && ItemStack.matches(inv.getItem(12), result)
                && inv.countItem(result.getItem()) == result.getCount() && player.containerMenu.getCarried().isEmpty();
    }

    public void finish(ServerPlayer player, ServerLevel level) {
        var entity = level.getEntity(id);
        if (!(entity instanceof Merchant owner) || owner.getTradingPlayer() != null || !paid(player)
                || player.containerMenu != player.inventoryMenu || owner.getOffers().get(ROW).getUses() != uses + 1)
            throw new IllegalStateException("Merchant payment, uses or ownership changed on close");
        entity.discard();
        if (dialogue()) level.getServer().getCommands().performPrefixedCommand(
                level.getServer().createCommandSourceStack().withSuppressedOutput(), "difficulty peaceful");
    }
}
