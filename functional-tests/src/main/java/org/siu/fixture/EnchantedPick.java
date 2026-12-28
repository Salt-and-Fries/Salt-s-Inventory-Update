package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A real Efficiency I stack for the enchantment mover and table tests. */
public final class EnchantedPick {
    private EnchantedPick() {}

    public static ItemStack create(ServerPlayer player, String version) {
        var pick = new ItemStack(Items.DIAMOND_PICKAXE);
        try {
            var enchantments = net.minecraft.world.item.enchantment.Enchantments.class;
            var name = version.equals("1.20.1") ? "BLOCK_EFFICIENCY" : "EFFICIENCY";
            var efficiency = enchantments.getField(ObserverNames.field(enchantments, name)).get(null);
            if (version.equals("1.20.1")) {
                ObserverNames.method(ItemStack.class, "enchant", net.minecraft.world.item.enchantment.Enchantment.class, int.class)
                        .invoke(pick, efficiency, 1);
            } else {
                var key = net.minecraft.resources.ResourceKey.class;
                boolean early = version.equals("1.21.1");
                var registry = net.minecraft.core.RegistryAccess.class.getMethod(early ? "registryOrThrow" : "lookupOrThrow", key)
                        .invoke(player.level().registryAccess(), net.minecraft.core.registries.Registries.ENCHANTMENT);
                var holder = net.minecraft.core.Registry.class.getMethod(early ? "getHolderOrThrow" : "getOrThrow", key)
                        .invoke(registry, efficiency);
                ObserverNames.method(ItemStack.class, "enchant", net.minecraft.core.Holder.class, int.class).invoke(pick, holder, 1);
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Seeding Efficiency on a diamond pickaxe", error);
        }
        return pick;
    }
}
