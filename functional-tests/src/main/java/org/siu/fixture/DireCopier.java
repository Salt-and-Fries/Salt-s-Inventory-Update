package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/** Just Dire Things opens this selector directly from the held copier, without a container. */
public record DireCopier(String version, Supplier<Object> active, Consumer<Consumer<ServerPlayer>> server,
                         BooleanSupplier done, BiConsumer<String, String> capture, HostedSteps steps) {
    public static final String ITEM = DireFixture.MOD + "machinesettingscopier";
    private static final String SCREEN = "com.direwolf20.justdirethings.client.screens.MachineSettingsCopierScreen";
    private static final List<String> OPTIONS = List.of("Area", "Offset", "Filter", "Redstone");

    public void schedule() {
        var mc = Minecraft.getInstance();
        var items = BuiltInRegistries.ITEM;
        var copier = items.stream().filter(i -> ITEM.equals(String.valueOf(items.getKey(i)))).findFirst().orElseThrow();
        var blocks = BuiltInRegistries.BLOCK;
        var machine = blocks.stream().filter(b -> (DireFixture.MOD + "blockbreakert2").equals(
                String.valueOf(blocks.getKey(b)))).findFirst().orElseThrow();
        var hand = InteractionHand.MAIN_HAND;
        var source = new AtomicReference<BlockPos>();
        var before = new AtomicReference<ItemStack>();
        steps.add("dire-copier-place", () -> server.accept(p -> {
            var level = p.level();
            var pos = p.blockPosition().north(2);
            source.set(pos);
            if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.east()))
                throw new IllegalStateException("Occupied copier fixture");
            for (var at : List.of(pos, pos.east())) {
                level.setBlockAndUpdate(at, machine.defaultBlockState());
                machine.setPlacedBy(level, at, level.getBlockState(at), p, new ItemStack(machine.asItem()));
                configure(level.getBlockEntity(at), at.equals(pos));
            }
            p.setItemInHand(hand, new ItemStack(copier));
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(copier)
                && mc.level.getBlockEntity(source.get().east()) != null, () -> {}, 6);
        open("dire-copier", 15);
        // Exercise every toggle, then keep only area and redstone for the actual copy.
        toggle(0, 14);
        toggle(1, 12);
        toggle(2, 8);
        toggle(3, 0);
        toggle(0, 1);
        toggle(3, 9);
        close("dire-copier-save");
        open("dire-copier-reopen", 9);
        close("dire-copier-dismiss");
        steps.add("dire-copier-source", () -> {
            before.set(mc.player.getMainHandItem().copy());
            HostedInput.aim(mc, Vec3.atCenterOf(source.get()));
            mc.options.keyShift.setDown(true);
        }, () -> mc.player.isShiftKeyDown(), () -> {}, 6);
        steps.add("dire-copier-copy", () -> mc.gameMode.useItemOn(mc.player, hand, HostedInput.hit(mc, source.get())),
                () -> mc.player.getMainHandItem().is(copier) && !ItemStack.matches(before.get(), mc.player.getMainHandItem()),
                () -> mc.options.keyShift.setDown(false), 6);
        steps.add("dire-copier-target", () -> HostedInput.aim(mc, Vec3.atCenterOf(source.get().east())),
                () -> !mc.player.isShiftKeyDown(), () -> {}, 6);
        steps.add("dire-copier-paste", () -> mc.gameMode.useItemOn(mc.player, hand, HostedInput.hit(mc, source.get().east())),
                () -> matches(mc.level.getBlockEntity(source.get().east()), 2, -1, 1), () -> {}, 6);
        steps.add("dire-copier-verify", () -> server.accept(p -> {
            var level = p.level();
            var pos = source.get();
            if (p.containerMenu != p.inventoryMenu || !p.inventoryMenu.getCarried().isEmpty()
                    || !p.getMainHandItem().is(copier) || settings(p.getMainHandItem()) != 9
                    || !matches(level.getBlockEntity(pos), 2, 1, 1)
                    || !matches(level.getBlockEntity(pos.east()), 2, -1, 1))
                throw new IllegalStateException("Unexpected selected machine settings");
            level.removeBlock(pos, false);
            level.removeBlock(pos.east(), false);
            p.setItemInHand(hand, ItemStack.EMPTY);
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().isEmpty() && mc.level.isEmptyBlock(source.get()),
                () -> {}, 6);
    }

    private void open(String name, int flags) {
        var mc = Minecraft.getInstance();
        steps.add(name + "-sneak", () -> mc.options.keyShift.setDown(true), () -> mc.player.isShiftKeyDown(), () -> {}, 6);
        steps.add(name, () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> active.get() != null && active.get().getClass().getName().equals(SCREEN)
                        && mc.player.containerMenu == mc.player.inventoryMenu && settings(mc.player.getMainHandItem()) == flags,
                () -> {
                    mc.options.keyShift.setDown(false);
                    capture.accept(name, ITEM);
                }, 8);
    }

    private void toggle(int index, int flags) {
        var mc = Minecraft.getInstance();
        steps.add("dire-copier-mask-" + flags, () -> {
            var screen = (Screen) active.get();
            var buttons = screen.children().stream().filter(w -> w.getClass().getSimpleName().equals("GrayscaleButton")).toList();
            if (buttons.size() != OPTIONS.size()) throw new IllegalStateException("Unexpected copier controls " + buttons);
            var button = (AbstractWidget) buttons.get(index);
            HostedInput.click(screen, version, button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        }, () -> settings(mc.player.getMainHandItem()) == flags, () -> {
            if (flags == 9) capture.accept("dire-copier-selected", ITEM);
        }, 5);
    }

    private void close(String name) {
        steps.add(name, () -> CreativeInput.tap((Screen) active.get(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version)),
                () -> active.get() == null && !Minecraft.getInstance().player.isShiftKeyDown(), () -> {}, 5);
    }

    private static int settings(ItemStack stack) {
        int flags = 0;
        try {
            for (int i = 0; i < OPTIONS.size(); i++) {
                var read = stack.getItem().getClass().getMethod("getCopy" + OPTIONS.get(i), ItemStack.class);
                if ((boolean) read.invoke(null, stack)) flags |= 1 << i;
            }
            return flags;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing copier settings", e);
        }
    }

    private static void configure(BlockEntity tile, boolean origin) {
        try {
            tile.getClass().getMethod("setAreaSettings", double.class, double.class, double.class,
                    int.class, int.class, int.class, boolean.class)
                    .invoke(tile, origin ? 2.0 : 0.0, 0.0, 0.0, origin ? 1 : -1, 0, 0, false);
            tile.getClass().getMethod("setRedstoneSettings", int.class).invoke(tile, origin ? 1 : 0);
            if (!matches(tile, origin ? 2 : 0, origin ? 1 : -1, origin ? 1 : 0))
                throw new IllegalStateException("Unexpected initial machine settings");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot configure the copier source", e);
        }
    }

    private static boolean matches(BlockEntity tile, double radius, int offset, int mode) {
        try {
            var area = tile.getClass().getMethod("getAreaAffectingData").invoke(tile);
            var redstone = tile.getClass().getMethod("getRedstoneControlData").invoke(tile);
            return area.getClass().getField("xRadius").getDouble(area) == radius
                    && area.getClass().getField("xOffset").getInt(area) == offset
                    && ((Enum<?>) redstone.getClass().getField("redstoneMode").get(redstone)).ordinal() == mode;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect the pasted settings", e);
        }
    }
}
