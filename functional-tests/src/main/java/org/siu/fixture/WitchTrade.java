package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Exercise entity interactions and the actual, randomly ordered Witchery offers. */
public final class WitchTrade {
    private static final String MOD = "dev.sterner.witchery.";
    private static final String CHARM = "witchery:devils_tongue_charm";
    public final String label;
    public final String menuId;
    public final int output;
    private final String entity;
    private final String menuClass;
    private ItemStack price = ItemStack.EMPTY;
    private ItemStack reward;
    private volatile int id = -1;

    private WitchTrade(String name, String menuId, String menuClass, int output) {
        this.label = "deal-" + name;
        this.entity = name;
        this.menuId = "witchery:" + menuId;
        this.menuClass = MOD + "content.menu." + menuClass;
        this.output = output;
    }

    /** Control purchase through Core's ordinary, non-template merchant route. */
    public WitchTrade() {
        this.label = "deal-villager";
        this.entity = "villager";
        this.menuId = "minecraft:merchant";
        this.menuClass = MerchantMenu.class.getName();
        this.output = 2;
    }

    public boolean vanilla() { return entity.equals("villager"); }

    public static List<WitchTrade> routes(String version) {
        var hob = new WitchTrade("hobgoblin", "hobgoblin_menu", "HobgoblinTradingMenu", 2);
        if (version.equals("1.21.1")) return List.of(hob);
        return List.of(hob, new WitchTrade("imp", "imp_trade", "ImpTradeMenu", 1),
                new WitchTrade("demon", "demon_contract", "DemonContractMenu", -1));
    }

    private static ItemStack stack(Object offer, String getter) throws ReflectiveOperationException {
        var template = offer.getClass().getMethod(getter).invoke(offer);
        return (ItemStack) template.getClass().getMethod("create").invoke(template);
    }

    private void villager(ServerPlayer player, ServerLevel level, BlockPos pos) {
        var server = level.getServer();
        String summon = "summon minecraft:villager " + (pos.getX() + .5) + " " + pos.getY() + " " + (pos.getZ() + .5)
                + " {NoAI:1b,PersistenceRequired:1b,VillagerData:{type:'minecraft:plains',profession:'minecraft:librarian',level:4},"
                + "Xp:200,Offers:{Recipes:[{buy:{id:'minecraft:emerald',count:9},buyB:{id:'minecraft:gold_ingot',count:1},"
                + "sell:{id:'minecraft:diamond',count:1},maxUses:5,uses:0,xp:2,priceMultiplier:0f}]}}";
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), summon);
        var villagers = level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(pos),
                mob -> "minecraft:villager".equals(String.valueOf(
                        net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()))));
        if (villagers.size() != 1) throw new IllegalStateException("Expected one villager at " + pos);
        price = new ItemStack(Items.EMERALD, 9);
        reward = new ItemStack(Items.DIAMOND);
        var inventory = player.getInventory();
        inventory.clearContent();
        inventory.setItem(9, price.copy());
        inventory.setItem(10, new ItemStack(Items.GOLD_INGOT));
        player.inventoryMenu.broadcastFullState();
        id = villagers.get(0).getId();
    }

    public void spawn(ServerPlayer player, ServerLevel level, BlockPos pos, Function<String, Item> item) {
        if (vanilla()) {
            villager(player, level, pos);
            return;
        }
        try {
            if (output < 0) {
                // This entity is a Monster. Peaceful removes it before the first interaction.
                var server = level.getServer();
                server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                        "difficulty normal");
            }
            var registry = Class.forName(MOD + "core.registry.WitcheryEntityTypes");
            var key = entity.toUpperCase(java.util.Locale.ROOT);
            var type = (Supplier<?>) registry.getMethod("get" + key).invoke(registry.getField("INSTANCE").get(null));
            String name = switch (entity) {
                case "hobgoblin" -> "HobgoblinEntity";
                case "imp" -> "ImpEntity";
                default -> "demon.DemonEntity";
            };
            var mob = (Mob) Class.forName(MOD + "content.entity." + name)
                    .getConstructor(EntityType.class, Level.class).newInstance(type.get(), level);
            mob.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            mob.setNoAi(true);
            mob.setPersistenceRequired();
            if (!level.addFreshEntity(mob)) throw new IllegalStateException("Unable to spawn " + entity);
            var inventory = player.getInventory();
            inventory.clearContent();
            if (output == 2) {
                price = new ItemStack(item.apply("witchery:koboldite_dust"), 9);
                reward = new ItemStack(item.apply("witchery:koboldite_nugget"));
                inventory.setItem(10, new ItemStack(Items.GOLD_INGOT));
            } else {
                inventory.setItem(11, new ItemStack(item.apply(CHARM)));
                if (output == 1) {
                    // Offers depend on this particular Imp's persistent seed.
                    var trades = Class.forName(MOD + "feature.imp.ImpTrades");
                    var offers = (List<?>) trades.getMethod("offers", mob.getClass())
                            .invoke(trades.getField("INSTANCE").get(null), mob);
                    var first = offers.get(0);
                    price = stack(first, "getCost");
                    reward = stack(first, "getResult");
                } else reward = new ItemStack(item.apply("witchery:demonic_contract"));
            }
            inventory.setItem(9, price.copy());
            player.inventoryMenu.broadcastFullState();
            id = mob.getId();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot seed " + label, failure);
        }
    }

    public int id() { return id; }

    public boolean opened(AbstractContainerMenu menu) {
        return menu != null && menu.getClass().getName().equals(menuClass)
                && menu.slots.size() == 37 + output && (output != 2 || !((MerchantMenu) menu).getOffers().isEmpty());
    }

    public int buttonX() {
        return output == 2 ? 36 : output == 1 ? 29 : 84; // Second card, Flame Breath.
    }

    public int buttonY(AbstractContainerMenu menu) {
        return output == 2 ? 26 + row(menu) * 20 : output == 1 ? 24 : 34;
    }

    private int row(AbstractContainerMenu menu) {
        var offers = ((MerchantMenu) menu).getOffers();
        for (int i = 0; i < offers.size(); ++i)
            if (offers.get(i).getResult().is(reward.getItem())) return i;
        throw new IllegalStateException("Missing koboldite exchange");
    }

    public boolean prepared(Player player, AbstractContainerMenu menu) {
        if (output < 0) return completed(player);
        return menu.getSlot(0).getItem().is(price.getItem()) && menu.getSlot(0).getItem().getCount() == price.getCount()
                && (output != 2 || menu.getSlot(1).getItem().is(Items.GOLD_INGOT))
                && menu.getSlot(output).getItem().is(reward.getItem())
                && menu.getSlot(output).getItem().getCount() == reward.getCount();
    }

    public boolean completed(Player player) {
        var inventory = player.getInventory();
        return inventory.countItem(reward.getItem()) == reward.getCount()
                && (output < 0 ? player.getMaxHealth() < 20
                        : inventory.countItem(price.getItem()) == 0 && inventory.countItem(Items.GOLD_INGOT) == 0);
    }

    public void finish(ServerPlayer player, ServerLevel level) {
        var mob = level.getEntity(id);
        if (mob == null || !completed(player) || !player.inventoryMenu.getCarried().isEmpty())
            throw new IllegalStateException("Failed transaction " + label);
        if (vanilla() && ((net.minecraft.world.item.trading.Merchant) mob).getOffers().get(0).getUses() != 1)
            throw new IllegalStateException("Expected exactly one completed villager trade");
        try {
            if (mob.getClass().getMethod("getTradingPlayer").invoke(mob) != null)
                throw new IllegalStateException("Trading player retained after closing " + label);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect trader " + label, failure);
        }
        mob.discard();
    }
}
