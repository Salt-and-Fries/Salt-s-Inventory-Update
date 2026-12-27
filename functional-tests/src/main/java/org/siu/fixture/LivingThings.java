package org.siu.fixture;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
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
    public static final String LEXICON = "livingthings:lexicon";
    private volatile int id = -1;
    private volatile int blazeId = -1;
    private java.util.UUID barId;
    private String barName;
    private Item lexicon, saddle, chest, emerald;
    private Object previous;

    private static Item item(String name) {
        var registry = BuiltInRegistries.ITEM;
        return registry.stream().filter(value -> name.equals(registry.getKey(value).toString())).findFirst().orElseThrow();
    }

    private static Mob creature(String typeName, String className, ServerLevel level) {
        var registry = BuiltInRegistries.ENTITY_TYPE;
        var type = registry.stream().filter(value -> typeName.equals(registry.getKey(value).toString())).findFirst().orElseThrow();
        try {
            return (Mob) Class.forName("com.tristankechlo.livingthings.entity." + className)
                    .getConstructor(EntityType.class, Level.class).newInstance(type, level);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot spawn " + typeName, failure);
        }
    }

    public void encounter(ServerPlayer player, ServerLevel level, Consumer<String> command) {
        command.accept("difficulty easy");
        var boss = creature("livingthings:ancient_blaze", "AncientBlazeEntity", level);
        // Keep AI active. The mod updates bar progress in customServerAiStep.
        boss.setPos(player.getX() + 24, player.getY() + 3, player.getZ());
        boss.setHealth(boss.getMaxHealth() * 0.75f);
        try {
            var field = boss.getClass().getDeclaredField("bossInfo");
            field.setAccessible(true);
            var event = (ServerBossEvent) field.get(boss);
            barId = event.getId();
            barName = event.getName().getString();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Ancient Blaze boss bar", failure);
        }
        if (!level.addFreshEntity(boss)) throw new IllegalStateException("Ancient Blaze failed to spawn");
        blazeId = boss.getId();
    }

    public boolean visible(Minecraft mc, String version) {
        return mc.level.getEntity(blazeId) instanceof Mob blaze && blaze.isAlive()
                && HudEvidence.events(HudEvidence.hud(mc, version)).get(barId) instanceof BossEvent event
                && event.getColor() == BossEvent.BossBarColor.YELLOW && barName.equals(event.getName().getString())
                && Math.abs(event.getProgress() - 0.75f) < 0.01f;
    }

    public void end(ServerLevel level, Consumer<String> command) {
        level.getEntity(blazeId).discard();
        command.accept("difficulty peaceful");
    }

    public boolean gone(Minecraft mc, String version) {
        return mc.level.getEntity(blazeId) == null && !HudEvidence.events(HudEvidence.hud(mc, version)).containsKey(barId);
    }

    public void spawn(ServerPlayer player, ServerLevel level) {
        var elephant = (TamableAnimal) creature(ELEPHANT, "ElephantEntity", level);
        elephant.setPos(player.getX() + 2.75, player.getY(), player.getZ());
        elephant.setNoAi(true);
        elephant.tame(player);
        if (!level.addFreshEntity(elephant)) throw new IllegalStateException("Elephant failed to spawn");
        saddle = item("minecraft:saddle");
        chest = item("minecraft:chest");
        emerald = item("minecraft:emerald");
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(emerald, 7));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(saddle));
        player.inventoryMenu.broadcastFullState();
        id = elephant.getId();
    }

    public boolean ready(Minecraft mc) {
        return mc.level.getEntity(id) instanceof TamableAnimal animal && animal.isTame()
                && mc.player.getMainHandItem().is(saddle);
    }

    public void chest(ServerPlayer player) {
        if (!player.getMainHandItem().isEmpty()) throw new IllegalStateException("Saddle unconsumed");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(chest));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean holdingChest(Player player) {
        return player.getMainHandItem().is(chest);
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
        return sample.is(emerald) && sample.getCount() == 7 && (stored ? held : stack).isEmpty();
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
        int dropped = level.getEntitiesOfClass(ItemEntity.class, elephant.getBoundingBox().inflate(3)).stream()
                .map(ItemEntity::getItem).filter(stack -> stack.is(emerald)).mapToInt(ItemStack::getCount).sum();
        if (elephant.isAlive() || dropped != 7) throw new IllegalStateException("Expected seven dropped emeralds, saw " + dropped);
        boolean valid = menu.stillValid(player);
        System.out.println("SIU_ELEPHANT deadValid=" + valid + " dropped=" + dropped);
        return !valid;
    }

    public void equipBook(ServerPlayer player) {
        lexicon = item(LEXICON);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(lexicon));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean holdingBook(Player player) {
        return player.getMainHandItem().is(lexicon) && player.getMainHandItem().getCount() == 1;
    }

    public void useBook(Minecraft mc, String version) {
        previous = HudEvidence.latest(HudEvidence.hud(mc, version));
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    public boolean read(Minecraft mc, String version, Object screen, boolean patchouli) {
        if (!holdingBook(mc.player)) return false;
        if (patchouli) return PatchouliFixture.opened(screen, LEXICON, false);
        String expected = CreativeInput.classic(version)
                ? Component.translatable("messages.livingthings.nopatchouli.wiki",
                    "https://github.com/tristankechlo/Living-Things/wiki").getString()
                : "The lexicon is currently disabled.";
        return screen == null && HudEvidence.received(HudEvidence.hud(mc, version), previous, expected);
    }
}
