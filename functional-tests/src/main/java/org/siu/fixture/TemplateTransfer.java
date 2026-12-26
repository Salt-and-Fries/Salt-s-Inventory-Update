package org.siu.fixture;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Both clients move the same saved two-block design through the manager's real clipboard controls. */
public abstract class TemplateTransfer {
    private static final String ROOT = "com.direwolf20.buildinggadgets2.";
    private final String version;

    protected TemplateTransfer(String version) { this.version = version; }
    protected abstract Object manager();
    protected abstract Screen inputScreen();
    protected abstract double[] pointerAt(int x, int y);
    protected abstract AbstractContainerMenu menu();
    protected abstract void inventory(int index);
    protected abstract void device(int slot);
    protected abstract void button(int y);
    protected abstract void schedule(String label, Runnable start, BooleanSupplier done, boolean capture);

    public final void addSteps() {
        step("populated", () -> {}, () -> preview(menu()), true);
        // The older perspective camera starts inside a design just one block deep.
        step("zoomed", this::zoom, () -> value("zoom") == -3, true);
        camera("rotated", 0, () -> value("rotX") < 0 && value("rotY") > 0);
        camera("panned", 1, () -> value("panX") > 0 && value("panY") > 0);
        camera("reset", 2, () -> value("rotX") == 0 && value("rotY") == 0
                && value("panX") == 0 && value("panY") == 0 && value("zoom") == 1);
        step("copy", () -> {
            HostedInput.requireHostedDisplay();
            Minecraft.getInstance().keyboardHandler.setClipboard("");
            button(57);
        }, TemplateTransfer::copied, false);
        withdraw(1, 10);
        step("vacant", () -> {}, () -> !menu().getSlot(1).hasItem(), true);
        insert(1, 11);
        step("paste", () -> button(74), () -> preview(menu()), true);
        withdraw(0, 9);
        insert(0, 12);
        step("load", () -> {
            Minecraft.getInstance().keyboardHandler.setClipboard("");
            button(39);
        }, () -> hasCopy(menu().getSlot(0).getItem()) && menu().getCarried().isEmpty(), true);
    }

    private float value(String name) { return (float) GadgetFixture.field(manager(), name); }
    private boolean held() { return (boolean) GadgetFixture.field(manager(), "panelClicked"); }

    private void camera(String action, int button, BooleanSupplier changed) {
        // The manager reads the physical pointer in renderLabels, once per frame while held.
        step(action + "-press", () -> press(button, true), this::held, false);
        step(action, () -> move(button), () -> held() && changed.getAsBoolean(), true);
        step(action + "-release", () -> press(button, false), () -> !held() && changed.getAsBoolean(), false);
    }

    private double[] move(int button) { return button == 1 ? pointerAt(58, 38) : pointerAt(66, 48); }

    private void press(int button, boolean down) {
        var p = down ? pointerAt(55, 36) : move(button);
        try {
            HostedInput.transition(inputScreen(), version, p[0], p[1], button, 0, down);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot control template viewport", failure);
        }
    }

    private void zoom() {
        var p = pointerAt(55, 36);
        var screen = inputScreen();
        try {
            if (version.equals("1.20.1"))
                Screen.class.getMethod("mouseScrolled", double.class, double.class, double.class).invoke(screen, p[0], p[1], -2D);
            else Screen.class.getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                    .invoke(screen, p[0], p[1], 0D, -2D);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot zoom the template preview", failure);
        }
    }

    private void step(String name, Runnable start, BooleanSupplier done, boolean shot) {
        schedule(GadgetFixture.TEMPLATE + "-" + name, start, done, shot);
    }

    private void withdraw(int slot, int target) {
        step("remove-" + slot, () -> device(slot), () -> menu().getCarried().getCount() == 1, false);
        step("keep-" + slot, () -> inventory(target), () -> menu().getCarried().isEmpty()
                && !menu().getSlot(slot).hasItem() && hasCopy(Minecraft.getInstance().player.getInventory().getItem(target)), false);
    }

    private void insert(int slot, int source) {
        step("take-blank-" + slot, () -> inventory(source), () -> menu().getCarried().getCount() == 1, false);
        step("install-blank-" + slot, () -> device(slot), () -> menu().getCarried().isEmpty()
                && menu().getSlot(slot).hasItem() && !hasCopy(menu().getSlot(slot).getItem()), false);
    }

    private static boolean copied() {
        var text = Minecraft.getInstance().keyboardHandler.getClipboard();
        if (text.isBlank()) return false;
        try {
            var type = Class.forName(ROOT + "util.datatypes.Template");
            var template = type.getConstructor(String.class).newInstance(text);
            return !((String) type.getField("statePosArrayList").get(template)).isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Publisher could not read its exported template", failure);
        }
    }

    private static boolean hasCopy(ItemStack stack) {
        try {
            return !stack.isEmpty() && (boolean) Class.forName(ROOT + "util.GadgetNBT")
                    .getMethod("hasCopyUUID", ItemStack.class).invoke(null, stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read template revision", failure);
        }
    }

    private static UUID identity(ItemStack stack) throws ReflectiveOperationException {
        return (UUID) Class.forName(ROOT + "util.GadgetNBT").getMethod("getUUID", ItemStack.class).invoke(null, stack);
    }

    public static boolean preview(AbstractContainerMenu menu) {
        return preview(menu, Blocks.STONE, Blocks.OAK_PLANKS);
    }

    public static boolean neighborPreview(AbstractContainerMenu menu) {
        return preview(menu, Blocks.GOLD_BLOCK, Blocks.DIAMOND_BLOCK);
    }

    private static boolean preview(AbstractContainerMenu menu, Block bottom, Block top) {
        var stack = menu.getSlot(1).getItem();
        if (!hasCopy(stack)) return false;
        try {
            return shape((List<?>) Class.forName(ROOT + "common.worlddata.BG2DataClient")
                    .getMethod("getLookupFromUUID", UUID.class).invoke(null, identity(stack)), bottom, top);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect client template data", failure);
        }
    }

    private static boolean shape(List<?> shape, Block bottom, Block top) throws ReflectiveOperationException {
        if (shape == null || shape.size() != 2) return false;
        var state = shape.get(0).getClass().getField("state");
        var position = shape.get(0).getClass().getField("pos");
        boolean base = false, above = false;
        for (var entry : shape) {
            base |= state.get(entry) == bottom.defaultBlockState() && BlockPos.ZERO.equals(position.get(entry));
            above |= state.get(entry) == top.defaultBlockState() && BlockPos.ZERO.above().equals(position.get(entry));
        }
        return base && above;
    }

    public static boolean conserved(AbstractContainerMenu menu, ServerPlayer player, ServerLevel level) {
        return conserved(menu, player, level, null);
    }

    public static boolean conserved(AbstractContainerMenu menu, ServerPlayer player, ServerLevel level,
                                    AbstractContainerMenu neighbor) {
        var inventory = player.getInventory();
        if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()
                || !inventory.getItem(11).isEmpty() || !inventory.getItem(12).isEmpty()) return false;
        try {
            var ids = new HashSet<UUID>();
            var storage = Class.forName(ROOT + "common.worlddata.BG2Data");
            var data = storage.getMethod("get", ServerLevel.class).invoke(null, level.getServer().overworld());
            var blocks = storage.getMethod("getCopyPasteList", UUID.class, boolean.class);
            for (int slot = 0; slot <= 1; slot++) {
                var original = inventory.getItem(9 + slot);
                var imported = menu.getSlot(slot).getItem();
                if (!imported.is(original.getItem()) || inventory.countItem(original.getItem()) != 1) return false;
                for (var stack : List.of(original, imported)) {
                    if (stack.getCount() != 1 || !hasCopy(stack)) return false;
                    var id = identity(stack);
                    if (!ids.add(id) || !shape((List<?>) blocks.invoke(data, id, false), Blocks.STONE, Blocks.OAK_PLANKS))
                        return false;
                }
            }
            if (neighbor != null) {
                var template = neighbor.getSlot(1).getItem();
                if (neighbor.getSlot(0).hasItem() || !neighbor.getCarried().isEmpty() || !inventory.getItem(13).isEmpty()
                        || template.getCount() != 1 || !template.is(menu.getSlot(1).getItem().getItem()) || !hasCopy(template))
                    return false;
                var id = identity(template);
                return ids.add(id) && shape((List<?>) blocks.invoke(data, id, false), Blocks.GOLD_BLOCK, Blocks.DIAMOND_BLOCK);
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect server template data", failure);
        }
    }
}
