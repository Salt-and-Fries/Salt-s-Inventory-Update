package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

/** BHC amulets use right click, the blade uses sneak-use and the bow uses a sneaking swing. */
public final class HeartFixture {
    public static final String INSERT = "bhc:red_heart_canister";
    private static final String BOW = "bhc:vigor_bow";

    private HeartFixture() {}

    public static boolean sneak(String item) {
        return item.equals(BOW) || item.equals("bhc:blade_of_vitality");
    }

    public static void open(Minecraft mc, String item) {
        if (item.equals(BOW)) swing(mc);
        else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    private static void swing(Minecraft mc) {
        try {
            var player = net.minecraft.world.entity.LivingEntity.class;
            try {
                player.getMethod("swing", InteractionHand.class).invoke(mc.player, InteractionHand.MAIN_HAND);
            } catch (NoSuchMethodException newAnimation) {
                // Since 26.3 LivingEntity.swing only animates. Let Minecraft handle the attack key
                // so a punch actually reaches the server and BHC's server-side swing callback.
                HostedInput.click(mc.options.keyAttack, () -> {});
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Vigor Bow swing unavailable", failure);
        }
    }

    public static String menu(String item, String version) {
        return item + (version.equals("1.20.1") ? "_container" : "");
    }

    public static int slots(String item) {
        return item.equals("bhc:soul_heart_amulet") ? 5 : 4;
    }

    public static boolean amulet(String id) {
        return id.equals("bhc:heart_amulet") || id.equals("bhc:soul_heart_amulet");
    }

    /** Compare the same weapon before opening its menu and after closing it with one red canister. */
    public static final class Combat {
        private final boolean bow;
        private int targetId;
        private float health;
        private double baseline;

        private Combat(boolean bow) {
            this.bow = bow;
        }

        public static Combat forWeapon(String id, String version) {
            if (!sneak(id) || !(version.equals("1.21.1") || version.equals("26.1.2"))) return null;
            return new Combat(BOW.equals(id));
        }

        public void prepare(MinecraftServer server, ServerPlayer player) {
            if (player.containerMenu != player.inventoryMenu || player.getMainHandItem().isEmpty())
                throw new IllegalStateException("Missing held weapon after menu transition");
            if (bow) {
                player.getInventory().setItem(12, new ItemStack(Items.ARROW));
                player.inventoryMenu.broadcastFullState();
                return;
            }
            // A fresh unarmoured target excludes invulnerability frames from the first swing.
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                    "summon minecraft:iron_golem " + (player.getX() + 2.4) + " " + player.getY() + " "
                            + player.getZ() + " {NoAI:1b,Silent:1b}");
            var target = (LivingEntity) nearby(player, "IronGolem");
            targetId = target.getId();
            health = target.getHealth();
        }

        public boolean ready(Minecraft mc) {
            if (mc.player.isShiftKeyDown() || mc.player.containerMenu != mc.player.inventoryMenu) return false;
            if (bow) return mc.player.getInventory().getItem(12).is(Items.ARROW);
            return mc.level.getEntity(targetId) instanceof LivingEntity target && target.getHealth() == health;
        }

        public void aim(Minecraft mc) {
            if (bow) {
                // Shoot into the stone platform so we can inspect the projectile before pickup or despawn.
                HostedInput.aim(mc, mc.player.position().add(4, 0, 0));
                mc.options.keyUse.setDown(true);
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            } else HostedInput.aim(mc, mc.level.getEntity(targetId).getEyePosition());
        }

        public boolean aimed(Minecraft mc) {
            return bow ? mc.player.isUsingItem()
                    : mc.hitResult instanceof EntityHitResult hit && hit.getEntity().getId() == targetId;
        }

        public void attack(Minecraft mc) {
            if (bow) mc.options.keyUse.setDown(false);
            else try {
                HostedInput.click(mc.options.keyAttack, () -> {});
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot attack with Blade of Vitality", failure);
            }
        }

        public boolean hit(Minecraft mc) {
            if (bow) return !mc.player.isUsingItem() && mc.player.getInventory().getItem(12).isEmpty();
            return mc.level.getEntity(targetId) instanceof LivingEntity target && target.getHealth() < health;
        }

        public void verify(ServerPlayer player, boolean loaded) {
            var target = bow ? nearby(player, "Arrow") : player.level().getEntity(targetId);
            // The bow adds damage before the game's random critical-hit bonus and integer rounding.
            double damage = bow ? arrowDamage(target) : health - ((LivingEntity) target).getHealth();
            target.discard();
            if (damage <= 0 || !player.getInventory().getItem(12).isEmpty())
                throw new IllegalStateException("Expected damage and no remaining ammunition");
            if (!loaded) baseline = damage;
            else if (damage != baseline + (bow ? 0.5 : 1))
                throw new IllegalStateException("Unexpected BHC damage change from " + baseline + " to " + damage);
            System.out.println("BHC damage " + (bow ? "bow" : "blade") + " loaded=" + loaded + " value=" + damage);
        }

        private static Entity nearby(ServerPlayer player, String kind) {
            var found = player.level().getEntitiesOfClass(Entity.class, player.getBoundingBox().inflate(7),
                    e -> e.getClass().getSimpleName().equals(kind));
            if (found.size() != 1) throw new IllegalStateException("Expected one " + kind + ", found " + found.size());
            return found.get(0);
        }

        private static double arrowDamage(Entity arrow) {
            try {
                try {
                    return (double) arrow.getClass().getMethod("getBaseDamage").invoke(arrow);
                } catch (NoSuchMethodException modern) {
                    return arrow.getClass().getField("baseDamage").getDouble(arrow);
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect arrow damage", failure);
            }
        }
    }

    /** Follow one newly socketed amulet through real Curios equip and removal callbacks. */
    public static final class Wear {
        private float baseline;
        private ItemStack amulet;

        public void prepare(ServerPlayer player, Item item) {
            var held = player.getMainHandItem();
            if (!held.is(item) || !player.getInventory().getItem(9).isEmpty() || player.containerMenu != player.inventoryMenu)
                throw new IllegalStateException("Expected the original amulet with its heart inserted");
            baseline = player.getMaxHealth();
            amulet = held.copy();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.getInventory().setItem(9, held);
            player.inventoryMenu.broadcastFullState();
        }

        public boolean ready(Player player) {
            return player.getMainHandItem().isEmpty() && ItemStack.matches(amulet, player.getInventory().getItem(9))
                    && player.getMaxHealth() == baseline;
        }

        public Slot socket(AbstractContainerMenu menu, String version) {
            String group = version.equals("1.20.1") ? "heartamulet" : "heart_amulet";
            try {
                var curio = Class.forName("top.theillusivec4.curios.common.inventory.CurioSlot");
                var identifier = curio.getMethod("getIdentifier");
                var cosmetic = curio.getMethod("isCosmetic");
                for (var slot : menu.slots) {
                    if (curio.isInstance(slot) && group.equals(identifier.invoke(slot))
                            && !(boolean) cosmetic.invoke(slot)) return slot;
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read BHC's Curios group", failure);
            }
            throw new IllegalStateException("Missing Curios socket " + group);
        }

        public boolean verified(Player player, AbstractContainerMenu menu, String version, boolean equipped) {
            var worn = socket(menu, version).getItem();
            if (!menu.getCarried().isEmpty() || !player.getMainHandItem().isEmpty()) return false;
            return equipped ? ItemStack.matches(worn, amulet) && player.getInventory().getItem(9).isEmpty()
                    && player.getMaxHealth() == baseline + 2 : worn.isEmpty() && ready(player);
        }
    }
}
