package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Non-container interfaces sharing the same inventory before and after the interaction. */
public final class CampFlow {
    private static final String LONG_NAME = "siu:" + "field/".repeat(40) + "campsite".repeat(2);
    private static final String SAVED = "siu:" + "field/".repeat(14) + "camp";

    private final String version;
    private final boolean fabric;
    private final Supplier<Screen> current;
    private final Consumer<Screen> show;
    private PauseScreen menu;

    public CampFlow(String version, boolean fabric, Supplier<Screen> current, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.current = current;
        this.show = show;
    }

    public void schedule(HostedSteps steps, Supplier<BlockPos> pos, Consumer<Consumer<ServerPlayer>> server,
                         BooleanSupplier done, Function<String, Item> item, Consumer<String> capture,
                         Consumer<String> world) {
        var mc = Minecraft.getInstance();
        steps.add("camp-place", () -> server.accept(p -> {
            p.setGameMode(GameType.CREATIVE);
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            p.inventoryMenu.broadcastFullState();
            p.level().setBlockAndUpdate(pos.get(), Blocks.STRUCTURE_BLOCK.defaultBlockState());
        }), () -> done.getAsBoolean() && mc.player.canUseGameMasterBlocks()
                && mc.level.getBlockEntity(pos.get()) instanceof StructureBlockEntity, () -> {}, 8);
        Runnable use = () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos.get()));
        steps.add("camp-editor", use, this::editor, () -> capture.accept("camp-editor"), 9);
        steps.add("camp-focus", this::focus, () -> field().isFocused(), () -> {}, 4);
        steps.add("camp-boundary", () -> CreativeInput.type(current.get(), LONG_NAME, CreativeInput.classic(version)),
                () -> field().getValue().equals(LONG_NAME.substring(0, 256)),
                () -> capture.accept("camp-boundary"), 8);
        steps.add("camp-cancel", this::escape, this::free, () -> {}, 5);
        steps.add("camp-empty", use, () -> editor() && field().getValue().isEmpty(), () -> {}, 6);
        steps.add("camp-name", () -> {
            focus();
            CreativeInput.type(current.get(), SAVED, CreativeInput.classic(version));
        }, () -> field().getValue().equals(SAVED), () -> capture.accept("camp-name"), 8);
        steps.add("camp-done", () -> {
            var button = BuildingSettings.widgets(current.get()).stream().filter(w -> w.active && w.visible
                    && w.getMessage().getString().equals(CommonComponents.GUI_DONE.getString())).findFirst().orElseThrow();
            HostedInput.click(current.get(), version, button.getX() + 6, button.getY() + 6);
        }, this::free, () -> {}, 8);
        steps.add("camp-server", () -> server.accept(p -> {
            var data = (StructureBlockEntity) p.level().getBlockEntity(pos.get());
            if (!SAVED.equals(data.getStructureName())) throw new IllegalStateException("Structure name did not persist");
        }), done, () -> {}, 6);
        steps.add("camp-restored", use, () -> editor() && field().getValue().equals(SAVED),
                () -> capture.accept("camp-restored"), 9);
        steps.add("camp-close", this::escape, this::free, () -> {}, 7);
        steps.add("camp-reset", () -> server.accept(p -> {
            p.level().setBlockAndUpdate(pos.get(), Blocks.AIR.defaultBlockState());
            p.setGameMode(GameType.SURVIVAL);
        }), () -> done.getAsBoolean() && !mc.player.isCreative() && mc.level.isEmptyBlock(pos.get()), () -> {}, 7);
        if (!version.equals("26.3")) sleep(steps, server, done, item, capture, world);
    }

    private void sleep(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                       Function<String, Item> item, Consumer<String> capture, Consumer<String> world) {
        var mc = Minecraft.getInstance();
        steps.add("camp-pause", () -> {
            menu = new PauseScreen(true);
            show.accept(menu);
        }, () -> current.get() == menu, () -> {}, 6);
        steps.add("camp-comforts", () -> show.accept(BuildingSettings.factory(version, fabric, "comforts", menu)),
                () -> current.get() != null && current.get() != menu && !current.get().children().isEmpty(),
                () -> capture.accept("camp-comforts"), 9);
        steps.add("camp-back", this::escape, () -> current.get() == menu, () -> {}, 6);
        steps.add("camp-resume", () -> menu.onClose(), this::free, () -> {}, 6);
        String bag = "comforts:sleeping_bag_white";
        steps.add("camp-equip", () -> server.accept(p -> {
            var integrated = mc.getSingleplayerServer();
            integrated.getCommands().performPrefixedCommand(integrated.createCommandSourceStack().withSuppressedOutput(),
                    "time set midnight");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item.apply(bag)));
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(item.apply(bag)), () -> {}, 12);
        steps.add("camp-sleep", () -> {
            var feet = mc.player.blockPosition().east();
            HostedInput.aim(mc, Vec3.atBottomCenterOf(feet.east()));
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atBottomCenterOf(feet), Direction.UP, feet.below(), false));
        }, () -> mc.player.isSleeping() && current.get() != null, () -> capture.accept("camp-sleep"), 9);
        steps.add("camp-wake", () -> {
            String stop = net.minecraft.network.chat.Component.translatable("multiplayer.stopSleeping").getString();
            var leave = BuildingSettings.widgets(current.get()).stream()
                    .filter(w -> w.visible && w.active && w.getMessage().getString().equals(stop))
                    .findFirst().orElseThrow(() -> new IllegalStateException("Missing leave bed control"));
            HostedInput.click(current.get(), version, leave.getX() + 8, leave.getY() + 6);
        }, () -> !mc.player.isSleeping() && free(), () -> {}, 7);
        steps.add("camp-released", () -> server.accept(p -> {
            if (p.isSleeping() || p.containerMenu != p.inventoryMenu || !p.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("Sleep retained player state");
        }), done, () -> {}, 5);
        steps.add("camp-awake", () -> {}, this::free, () -> world.accept("camp-awake"), 8);
    }

    private boolean editor() {
        return current.get() != null && current.get().getClass().getSimpleName().equals("StructureBlockEditScreen");
    }

    private EditBox field() {
        return (EditBox) WorkshopFixture.member(current.get(), "nameEdit");
    }

    private void focus() {
        CreativeInput.clickSearch(current.get(), version, field(), false);
    }

    private void escape() {
        CreativeInput.tap(current.get(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    private boolean free() {
        var player = Minecraft.getInstance().player;
        return current.get() == null && player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty();
    }
}
