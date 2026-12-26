package org.siu.fixture;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Server-owned conditions for visible heart, armour and hunger overlays. */
public enum HostEffects {
    UNDERGARDEN("undergarden:virulence", "undergarden:brittleness"),
    DELIGHT("farmersdelight:comfort", "farmersdelight:nourishment");

    private final String[] effects;
    HostEffects(String... effects) { this.effects = effects; }

    public void configure(ServerPlayer player, Consumer<String> command, boolean active) {
        if (active) command.accept("gamemode survival @a");
        for (String effect : effects)
            command.accept(active ? "effect give @a " + effect + " 60" : "effect clear @a " + effect);
        if (this == UNDERGARDEN) {
            player.setItemSlot(EquipmentSlot.HEAD, active ? new ItemStack(Items.IRON_HELMET) : ItemStack.EMPTY);
        } else {
            // Both disposable worlds start on Peaceful, which refills hunger every ten ticks.
            command.accept(active ? "difficulty easy" : "difficulty peaceful");
            // Comfort only paints when injured with no saturation. A partially
            // depleted food bar also reveals which icons Nourishment redraws.
            player.setHealth(active ? 12 : player.getMaxHealth());
            player.getFoodData().setFoodLevel(active ? 14 : 20);
            player.getFoodData().setSaturation(active ? 0 : 5);
        }
        player.inventoryMenu.broadcastFullState();
    }

    public boolean matches(Player player, boolean active) {
        if (player.isCreative() || !player.inventoryMenu.getCarried().isEmpty()
                || player.containerMenu != player.inventoryMenu) return false;
        var ids = player.getActiveEffects().stream().map(effect -> effect.getDescriptionId()).toList();
        for (String effect : effects)
            if (ids.contains("effect." + effect.replace(':', '.')) != active) return false;
        if (this == UNDERGARDEN) {
            var helmet = player.getItemBySlot(EquipmentSlot.HEAD);
            return active ? helmet.is(Items.IRON_HELMET) : helmet.isEmpty();
        }
        return active ? player.getHealth() < player.getMaxHealth()
                && player.getFoodData().getFoodLevel() == 14 && player.getFoodData().getSaturationLevel() == 0
                : player.getHealth() == player.getMaxHealth() && player.getFoodData().getFoodLevel() == 20;
    }
}
