package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Install the same publisher storage item in both clients' disposable vehicles. */
public final class MovingStorageFixture {
    private MovingStorageFixture() {}

    public enum Vehicle {
        CART, DONKEY, LLAMA;

        public static Vehicle forProbe(String label) {
            if (label.startsWith("horse-")) return DONKEY;
            if (label.startsWith("llama-")) return LLAMA;
            return CART;
        }

        public Item equipment(Function<String, Item> items) {
            return switch (this) {
                case DONKEY -> Items.SADDLE;
                case LLAMA -> items.apply("minecraft:red_carpet");
                case CART -> throw new IllegalStateException("Minecart has no equipment slot");
            };
        }
    }

    public static void seedBarrel(ServerPlayer player) {
        var inventory = player.getInventory();
        if (!inventory.getItem(11).isEmpty()) throw new IllegalStateException("Barrel input slot was occupied");
        inventory.setItem(11, new ItemStack(Items.COBBLESTONE, 64));
        player.inventoryMenu.broadcastChanges();
    }

    public static boolean sample(ItemStack stack) {
        return stack.is(Items.COBBLESTONE) && stack.getCount() == 64;
    }

    public static boolean loaded(AbstractContainerMenu menu) {
        return sample(menu.getSlot(0).getItem()) && menu.getCarried().isEmpty();
    }

    public static int spawn(ServerLevel level, ServerPlayer player, BlockPos origin, Item storage,
                            Vehicle kind, String minecraft, Function<String, Item> items) {
        // Keep the previous tank in place. Replacing it drops the tank and its
        // installed pump into the player's inventory as they approach the cart.
        BlockPos position = origin.north();
        if (!level.isEmptyBlock(position)) throw new IllegalStateException("Occupied mobile storage fixture");
        double x = position.getX() + 0.5, y = position.getY(), z = position.getZ() + 0.5;
        try {
            Entity vehicle;
            boolean riding = kind != Vehicle.CART;
            if (riding) {
                String folder = minecraft.equals("1.21.1") || minecraft.equals("1.20.1") ? "horse" : "equine";
                String animal = kind == Vehicle.LLAMA ? "Llama" : "Donkey";
                Class<?> type = Class.forName("net.minecraft.world.entity.animal." + folder + "." + animal);
                Class<?> types = switch (minecraft) {
                    case "26.2", "26.3" -> Class.forName("net.minecraft.world.entity.EntityTypes");
                    default -> EntityType.class;
                };
                var mount = (Mob) type.getConstructor(EntityType.class, Level.class)
                        .newInstance(types.getField(kind.name()).get(null), level);
                mount.setPos(x, y, z);
                mount.setNoAi(true);
                type.getMethod("setTamed", boolean.class).invoke(mount, true);
                player.getInventory().setItem(10, new ItemStack(kind.equipment(items)));
                player.inventoryMenu.broadcastChanges();
                vehicle = mount;
            } else {
                var type = Class.forName("net.p3pp3rf1y.sophisticatedstorageinmotion.entity.StorageMinecart");
                vehicle = (Entity) type.getConstructor(Level.class, double.class, double.class, double.class)
                        .newInstance(level, x, y, z);
            }
            var holder = vehicle.getClass().getMethod("getStorageHolder").invoke(vehicle);
            holder.getClass().getMethod("setStorageItemFrom", ItemStack.class, boolean.class)
                    .invoke(holder, new ItemStack(storage), true);
            if (!level.addFreshEntity(vehicle) || riding && !player.startRiding(vehicle))
                throw new IllegalStateException("Could not ready moving storage");
            return vehicle.getId();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot install moving storage", failure);
        }
    }

    public static boolean ready(Entity vehicle, Item storage) {
        if (vehicle == null) return false;
        try {
            return ((ItemStack) vehicle.getClass().getMethod("getStorageItem").invoke(vehicle)).is(storage);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read moving storage", failure);
        }
    }

    public static Slot equipmentSlot(AbstractContainerMenu menu) {
        try {
            List<?> extra = (List<?>) menu.getClass().getMethod("getExtraSlots").invoke(menu);
            int index = menu.getClass().getSimpleName().equals("MovingTankEntityContainerMenu") ? 4 : 0;
            if (extra.size() != index + 1 || !((Slot) extra.get(index)).isActive())
                throw new IllegalStateException("Missing active mount equipment slot");
            return (Slot) extra.get(index);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate mount equipment slot", failure);
        }
    }
}
