package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;

/** Use the publisher's module loading and entity spawn logic. The player
 * interacts at the cart as in ordinary gameplay, with no menu injection. */
public final class SteveCartFixture {
    private SteveCartFixture() {}

    public static final String CART = "sc-minecart";
    public static final String FREIGHT = "sc-freight";
    public static final String MENU = "stevescarts:minecart";

    public static boolean grouped(Object cargoMenu) {
        try {
            return (int) cargoMenu.getClass().getMethod("getLayoutType").invoke(cargoMenu) == 1;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect cargo manager layout", error);
        }
    }

    public static void place(ServerPlayer player, Level level, BlockPos pos, Block block) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, block.defaultBlockState());
    }

    public static int vehicle(ServerPlayer player, Level level, BlockPos pos, boolean freight) {
        place(player, level, pos, Blocks.RAIL);
        var modules = new ListTag();
        String[] installed = freight ? new String[] { "creative_hull", "coal_engine", "internal_sctank",
                "front_chest", "top_chest", "smelter", "crafter", "bridge_builder", "railer", "torch_placer",
                "cleaning_machine", "internal_storage", "side_chests" }
                : new String[] { "reinforced_hull", "coal_engine", "side_chests", "internal_sctank" };
        for (var id : installed) {
            var part = new CompoundTag();
            part.putString(Integer.toString(modules.size()), "stevescarts:" + id);
            modules.add(part);
        }
        var data = new CompoundTag();
        data.put("modules", modules);
        try {
            var type = Class.forName("vswe.stevescarts.entities.EntityMinecartModular");
            var entity = (Entity) type.getConstructor(Level.class, double.class, double.class, double.class,
                    CompoundTag.class, Component.class).newInstance(level, pos.getX() + 0.5, pos.getY() + 0.0625,
                    pos.getZ() + 0.5, data, Component.literal("Ore Shuttle"));
            var loaded = (java.util.List<?>) type.getMethod("getModules").invoke(entity);
            if (loaded.size() != modules.size() || !level.addFreshEntity(entity))
                throw new IllegalStateException("Cannot spawn populated cart " + loaded);
            if (freight) {
                var cargo = (net.minecraft.world.Container) entity;
                cargo.setItem(cargo.getContainerSize() - 1, new ItemStack(Items.DIAMOND, 11));
            }
            return entity.getId();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot load modular cart", error);
        }
    }

    public static boolean delivered(Player player) {
        return player.inventoryMenu.slots.stream().map(slot -> slot.getItem())
                .filter(s -> s.is(Items.DIAMOND)).mapToInt(ItemStack::getCount).sum() == 11;
    }

    public static boolean unloaded(Entity vehicle, Player player) {
        var cart = (net.minecraft.world.Container) vehicle;
        for (int i = 0; i < cart.getContainerSize(); i++)
            if (cart.getItem(i).is(Items.DIAMOND)) return false;
        return delivered(player);
    }

    public static void freight(HostedSteps steps, String version, Supplier<Screen> current,
                               Supplier<AbstractContainerMenu> menu, BiFunction<Integer, Integer, double[]> point,
                               Consumer<String> capture, boolean desktop) {
        int[] source = {-1};
        Supplier<Object> cart = () -> WorkshopFixture.member(menu.get(), "cart");
        Supplier<Integer> scroll = () -> (int) WorkshopFixture.read(cart.get(), "getScrollY");
        java.util.function.BiConsumer<Integer, Integer> seek = (from, to) -> {
            var start = point.apply(458, from);
            var end = point.apply(458, to);
            HostedInput.drag(current.get(), version, start[0], start[1], end[0], end[1]);
            // Stock container input may consume the drag. Use the publisher's track click
            // for the original frame, while the desktop must land by drag alone.
            if (!desktop && scroll.get() != (to > from ? 198 : 0))
                HostedInput.click(current.get(), version, end[0], end[1]);
        };
        steps.add("sc-hidden", () -> {
            source[0] = menu.get().slots.stream().filter(slot -> slot.getItem().is(Items.DIAMOND))
                    .findFirst().orElseThrow().index;
            if (!(boolean) WorkshopFixture.member(cart.get(), "canScrollModules"))
                throw new IllegalStateException("Freight cart did not overflow its viewport");
        }, () -> scroll.get() == 0 && menu.get().getSlot(source[0]).y < 0, () -> {}, 5);
        steps.add("sc-wheel", () -> {
            var pos = point.apply(220, 94);
            HostedInput.scroll(current.get(), version, pos[0], pos[1], -1);
        }, () -> scroll.get() > 0, () -> capture.accept("sc-wheel"), 6);
        steps.add("sc-bottom", () -> seek.accept(34, 229),
                () -> scroll.get() == 198 && menu.get().getSlot(source[0]).y > 0, () -> capture.accept("sc-bottom"), 10);
        steps.add("sc-freight-move", () -> {
            var slot = menu.get().getSlot(source[0]);
            var pos = point.apply(slot.x + 8, slot.y + 8);
            HostedInput.shiftClick(current.get(), version, pos[0], pos[1]);
        }, () -> menu.get().getSlot(source[0]).getItem().isEmpty() && delivered(Minecraft.getInstance().player),
                () -> capture.accept("sc-freight-move"), 9);
        steps.add("sc-top", () -> seek.accept(227, 20),
                () -> scroll.get() == 0 && menu.get().getSlot(source[0]).y < 0, () -> capture.accept("sc-top"), 8);
    }

    public static void use(Minecraft mc, Entity entity) {
        try {
            mc.gameMode.getClass().getMethod("interactAt", Player.class, Entity.class, EntityHitResult.class,
                    InteractionHand.class).invoke(mc.gameMode, mc.player, entity, new EntityHitResult(entity), InteractionHand.MAIN_HAND);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot interact with modular cart", error);
        }
    }
}
