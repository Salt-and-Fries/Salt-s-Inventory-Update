package org.siu.fixture;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Tame a publisher entity, equip it through normal interaction and retain the original cargo. */
public final class LivingThings {
    public static final String ELEPHANT = "livingthings:elephant";
    private volatile int id = -1;

    private static Item item(String name) {
        var registry = BuiltInRegistries.ITEM;
        return registry.stream().filter(value -> name.equals(registry.getKey(value).toString())).findFirst().orElseThrow();
    }

    public void spawn(ServerPlayer player, ServerLevel level) {
        var registry = BuiltInRegistries.ENTITY_TYPE;
        var type = registry.stream().filter(value -> ELEPHANT.equals(registry.getKey(value).toString())).findFirst().orElseThrow();
        try {
            var elephant = (TamableAnimal) Class.forName("com.tristankechlo.livingthings.entity.ElephantEntity")
                    .getConstructor(EntityType.class, Level.class).newInstance(type, level);
            elephant.setPos(player.getX() + 2.75, player.getY(), player.getZ());
            elephant.setNoAi(true);
            elephant.tame(player);
            if (!level.addFreshEntity(elephant)) throw new IllegalStateException("Elephant failed to spawn");
            id = elephant.getId();
            player.getInventory().clearContent();
            player.getInventory().setItem(9, new ItemStack(item("minecraft:emerald"), 7));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item("minecraft:saddle")));
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot spawn elephant", failure);
        }
    }

    public boolean ready(Minecraft mc) {
        return mc.level.getEntity(id) instanceof TamableAnimal animal && animal.isTame()
                && mc.player.getMainHandItem().is(item("minecraft:saddle"));
    }

    public void chest(ServerPlayer player) {
        if (!player.getMainHandItem().isEmpty()) throw new IllegalStateException("Saddle unconsumed");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item("minecraft:chest")));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean holdingChest(Player player) {
        return player.getMainHandItem().is(item("minecraft:chest"));
    }

    public void interact(Minecraft mc, String version) {
        HostedInput.interact(mc, id, version);
    }

    public boolean riding(Player player) {
        return player.getVehicle() != null && player.getVehicle().getId() == id;
    }

    public void openMounted(Minecraft mc) {
        if (!riding(mc.player)) throw new IllegalStateException("Expected mounted inventory");
        try {
            HostedInput.press(mc.options.keyInventory);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot press inventory key", failure);
        }
    }

    public boolean cargo(Player player, AbstractContainerMenu menu, boolean stored) {
        if (!(menu instanceof ChestMenu chest) || menu.getType() != MenuType.GENERIC_9x3
                || menu.slots.size() != 63 || !menu.getCarried().isEmpty()) return false;
        var stack = chest.getContainer().getItem(26);
        var held = player.getInventory().getItem(9);
        var sample = stored ? stack : held;
        return sample.is(item("minecraft:emerald")) && sample.getCount() == 7 && (stored ? held : stack).isEmpty();
    }

    /** Observe the same validity check as the next menu transaction without moving a stack. */
    public boolean distance(ServerPlayer player, ServerLevel level, AbstractContainerMenu menu) {
        if (!cargo(player, menu, true) || !menu.stillValid(player)) throw new IllegalStateException("Missing cargo");
        var elephant = level.getEntity(id);
        var start = elephant.position();
        try {
            elephant.setPos(start.x + 24, start.y, start.z);
            boolean valid = menu.stillValid(player);
            System.out.println("SIU_ELEPHANT distantValid=" + valid);
            return !valid;
        } finally {
            elephant.setPos(start.x, start.y, start.z);
        }
    }

    public boolean death(ServerPlayer player, ServerLevel level, AbstractContainerMenu menu, Consumer<String> command) {
        if (!riding(player) || !cargo(player, menu, true) || !menu.stillValid(player))
            throw new IllegalStateException("Mounted inventory lost its cargo");
        var elephant = level.getEntity(id);
        command.accept("kill " + elephant.getUUID());
        var emerald = item("minecraft:emerald");
        int dropped = level.getEntitiesOfClass(ItemEntity.class, elephant.getBoundingBox().inflate(3)).stream()
                .map(ItemEntity::getItem).filter(stack -> stack.is(emerald)).mapToInt(ItemStack::getCount).sum();
        if (elephant.isAlive() || dropped != 7) throw new IllegalStateException("Expected seven dropped emeralds, saw " + dropped);
        boolean valid = menu.stillValid(player);
        System.out.println("SIU_ELEPHANT deadValid=" + valid + " dropped=" + dropped);
        return !valid;
    }
}
