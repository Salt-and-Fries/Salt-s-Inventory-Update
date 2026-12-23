package org.siu.fixture;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** The same tame Foliot has a different menu when assigned a transport job. */
public enum SpiritFixture {
    FOLIOT("foliot", "spirit"),
    TRANSPORTER("transporter", "spirit_transporter"),
    TIMED_TRANSPORTER("timed", "spirit_transporter");

    private static final String ROOT = "com.klikli_dev.occultism.";
    public final String label, menuId;

    SpiritFixture(String name, String path) {
        label = "spirits-" + name;
        menuId = "occultism:" + path;
    }

    public int slots(String version) {
        return this == FOLIOT ? 37 : version.startsWith("26.") ? 38 : 51;
    }

    public static void interact(net.minecraft.client.Minecraft client, int id, String version) {
        var spirit = client.level.getEntity(id);
        try {
            // Legacy SpiritEntity opens only on the hit-specific interaction.
            var method = client.gameMode.getClass().getMethod(version.startsWith("26.") ? "interact" : "interactAt",
                net.minecraft.world.entity.player.Player.class, net.minecraft.world.entity.Entity.class,
                net.minecraft.world.phys.EntityHitResult.class, net.minecraft.world.InteractionHand.class);
            method.invoke(client.gameMode, client.player, spirit, new net.minecraft.world.phys.EntityHitResult(spirit),
                net.minecraft.world.InteractionHand.MAIN_HAND);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Unable to interact with the spirit", error);
        }
    }

    private static Object registered(String name, String key) throws ReflectiveOperationException {
        return ((Supplier<?>) Class.forName(ROOT + "registry." + name).getField(key).get(null)).get();
    }

    public int spawn(ServerPlayer player, ServerLevel level, BlockPos origin) {
        var spirit = create(player, level, origin);
        if (!level.addFreshEntity(spirit)) throw new IllegalStateException("Could not spawn " + label);
        return spirit.getId();
    }

    public void contain(ServerPlayer player, ServerLevel level, BlockPos origin) {
        var spirit = create(player, level, origin);
        var jar = level.getBlockEntity(origin);
        try {
            boolean stored = (boolean) jar.getClass().getMethod("setEntityData", net.minecraft.world.entity.Entity.class)
                    .invoke(jar, spirit);
            if (!stored) throw new IllegalStateException("Storage jar rejected " + label);
            jar.setChanged();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing spirit jar", failure);
        }
    }

    private TamableAnimal create(ServerPlayer player, ServerLevel level, BlockPos origin) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 3));
        player.getInventory().setItem(10, new ItemStack(Items.EMERALD, 7));
        player.inventoryMenu.broadcastFullState();
        try {
            var type = registered("OccultismEntities", "FOLIOT");
            var cls = Class.forName(ROOT + "common.entity.spirit.FoliotEntity");
            var spirit = (TamableAnimal) cls.getConstructor(EntityType.class, Level.class).newInstance(type, level);
            spirit.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
            spirit.setNoAi(true);
            spirit.tame(player);
            cls.getMethod("setSpiritMaxAge", int.class).invoke(spirit, this == TRANSPORTER ? -1 : 48000);
            if (this != FOLIOT) {
                var factory = registered("OccultismSpiritJobs", "TRANSPORT_ITEMS");
                var job = factory.getClass().getMethod("create", cls.getSuperclass()).invoke(factory, spirit);
                var base = Class.forName(ROOT + "common.entity.job.SpiritJob");
                cls.getMethod("setJob", base).invoke(spirit, job);
            }
            return spirit;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Occultism entity or job", failure);
        }
    }

    public boolean stocked(AbstractContainerMenu menu) {
        var stack = menu.getSlot(36).getItem();
        return stack.is(Items.DIAMOND) && stack.getCount() == 3 && menu.getCarried().isEmpty();
    }
}
