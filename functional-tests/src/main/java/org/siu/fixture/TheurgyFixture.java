package org.siu.fixture;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Exercise both generations through the published filter UI and inspect the recreated menu. */
public record TheurgyFixture(boolean list, boolean modern) {
    public static TheurgyFixture of(String name, String version) {
        return new TheurgyFixture(name.equals("theurgy-list_filter"), !version.equals("1.21.1"));
    }

    public int modeX() { return list ? 27 : 74; }
    public int modeY() { return list ? 83 : 70; }
    public int addX() { return modern ? 198 : 191; }
    public int confirmX() { return list ? 190 : 217; }

    public static final String WAND = "theurgy:mercurial_wand";
    public static final String CATALYST = "theurgy:mercury_catalyst";

    public record Hud(Item wand, Block catalyst, boolean snapshots) {
        public void prepare(Player player, Level level, BlockPos pos) {
            level.setBlockAndUpdate(pos, catalyst.defaultBlockState());
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(wand));
            player.inventoryMenu.broadcastFullState();
        }

        public boolean held(Player player) {
            return player.getMainHandItem().is(wand) && player.getMainHandItem().getCount() == 1
                    && player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty();
        }

        public boolean targeted(Minecraft mc, BlockPos pos) {
            return held(mc.player) && mc.level.getBlockState(pos).is(catalyst)
                    && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                    && hit.getBlockPos().equals(pos) && (!snapshots || snapshot(pos));
        }

        public void requireMode(Minecraft mc) {
            var lines = new java.util.ArrayList<Component>();
            try {
                wand.getClass().getMethod("appendHUDText", Player.class, HitResult.class, ItemStack.class,
                        Level.class, List.class).invoke(wand, mc.player, mc.hitResult, mc.player.getMainHandItem(),
                                mc.level, lines);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing Mercurial Wand HUD", failure);
            }
            if (lines.stream().noneMatch(line -> !line.getString().isBlank()))
                throw new IllegalStateException("Missing Mercurial Wand mode");
        }

        public boolean cleared(Minecraft mc, BlockPos pos) {
            return held(mc.player) && !(mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(pos))
                    && (!snapshots || snapshot(null));
        }

        // The title is client-only. Wait for the server's flux line, then require the
        // publisher to drop both the watched position and its snapshot on look-away.
        private static boolean snapshot(BlockPos expected) {
            try {
                var type = Class.forName("com.klikli_dev.theurgy.content.render.inworldhud.InWorldHUD");
                var hud = type.getMethod("get").invoke(null);
                var pos = type.getDeclaredField("currentPos");
                var data = type.getDeclaredField("serverSnapshot");
                pos.setAccessible(true);
                data.setAccessible(true);
                if (!java.util.Objects.equals(expected, pos.get(hud))) return false;
                var snapshot = data.get(hud);
                if (expected == null) return (boolean) snapshot.getClass().getMethod("isEmpty").invoke(snapshot);
                return !((List<?>) snapshot.getClass().getMethod("lines").invoke(snapshot)).isEmpty();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing Theurgy in-world HUD state", failure);
            }
        }
    }

    public static List<String> tabItems(String version) {
        // The 26.x tab emits the book after the repeated filter pair.
        return version.equals("1.21.1") ? List.of("list_filter", "attribute_filter")
            : List.of("list_filter", "attribute_filter", "the_hermetica");
    }

    public static boolean singleEntry(String path) {
        var tab = CreativeSectionsFixture.tab("theurgy");
        return tab.getDisplayItems().stream().filter(stack -> stack.getCount() == 1
            && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("theurgy:" + path)).count() == 1;
    }

    public static void prepare(Player player) {
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
    }

    public static Slot source(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.container instanceof Inventory && slot.getContainerSlot() == 9)
                .findFirst().orElseThrow();
    }

    public static Slot reference(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> !(slot.container instanceof Inventory)).findFirst().orElseThrow();
    }

    public static boolean sampled(AbstractContainerMenu menu) {
        ItemStack sample = reference(menu).getItem();
        return sample.is(Items.COAL) && sample.getCount() == 1;
    }

    private Object read(Object owner, String property) {
        try {
            return modern ? owner.getClass().getMethod(property).invoke(owner)
                          : owner.getClass().getField(property).get(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing filter control " + property, failure);
        }
    }

    public boolean switched(AbstractContainerMenu menu) {
        if (list) return Boolean.TRUE.equals(read(menu, "isDenyList"));
        return ((Enum<?>) read(menu, modern ? "mode" : "filterMode")).name()
                .equals(modern ? "MATCH_ALL" : "ACCEPT_LIST_AND");
    }

    public boolean hasRule(AbstractContainerMenu menu) {
        List<?> rules = (List<?>) (modern ? read(read(menu, "state"), "rules") : read(menu, "selectedAttributes"));
        return rules.size() == 1;
    }

    public boolean saved(AbstractContainerMenu menu, Player player) {
        var stack = player.getInventory().getItem(9);
        return stack.is(Items.COAL) && stack.getCount() == 3 && menu.getCarried().isEmpty()
                && switched(menu) && (list ? sampled(menu) : hasRule(menu));
    }
}
