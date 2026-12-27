package com.salts_inventory_update.compat.ae2.nativeview;

import static com.salts_inventory_update.compat.ae2.menu.CardSelectionRules.HOTBAR;
import static com.salts_inventory_update.compat.ae2.menu.CardSelectionRules.INVENTORY;
import static com.salts_inventory_update.compat.ae2.nativeview.AddonFields.field;

import appeng.client.gui.AEBaseScreen;
import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import com.salts_inventory_update.compat.ae2.menu.CardSelectionPackets;
import com.salts_inventory_update.compat.ae2.menu.CardSelectionRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * The card edits player *positions*. Its original slot wells remain a map of
 * numbered destinations, while real stacks and transactions stay in SIU's
 * inventory. Nothing here owns an ItemStack or changes an inventory slot.
 */
final class CardSelection {
    private static final String LABEL = "gui.ae2.DesktopCard.";
    private static final EquipmentSlot[] ARMOR = { EquipmentSlot.FEET, EquipmentSlot.LEGS,
            EquipmentSlot.CHEST, EquipmentSlot.HEAD };
    private static final String[] ARMOR_NAMES = { "feet", "legs", "chest", "head" };
    private final AEBaseScreen<?> screen;
    private final int[] values;
    private final boolean legacy;
    private final boolean export;
    private final Object checkmark, xmark, mass;
    private final Map<?, ?> armorSprites;
    private final Object curios;
    private final java.lang.reflect.Method panelRenderer;
    private final String[] numbers;
    private int rows;
    private int pressed = -1;
    private int button;

    static CardSelection create(AEBaseScreen<?> screen) {
        return switch (screen.getClass().getName()) {
            case "com.ultramega.ae2importexportcard.screen.UpgradeScreen" -> new CardSelection(screen, false);
            case "com.ultramega.ae2insertexportcard.screen.UpgradeScreen" -> new CardSelection(screen, true);
            default -> null;
        };
    }

    private CardSelection(AEBaseScreen<?> screen, boolean legacy) {
        this.screen = screen;
        this.legacy = legacy;
        this.values = (int[]) field(screen, "selectedInventorySlots");
        this.export = ((Enum<?>) field(screen, "type")).name().equals("EXPORT");
        this.checkmark = field(screen, "CHECKMARK");
        this.xmark = field(screen, "XMARK");
        this.mass = field(screen, "MASS_SELECT");
        this.armorSprites = legacy ? Map.of() : (Map<?, ?>) field(screen.getMenu(), "TEXTURE_EMPTY_SLOTS");
        this.curios = legacy ? null : AddonFields.optionalField(screen, "curiosPanel");
        this.panelRenderer = curios == null ? null : java.util.Arrays.stream(curios.getClass().getMethods())
                .filter(method -> method.getName().equals("render") && method.getParameterCount() == 6)
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing Curios panel renderer"));
        this.numbers = new String[46];
        for (int n = 1; n < numbers.length; n++) numbers[n] = Integer.toString(n);
    }

    void layout() {
        if (legacy) return;
        int count = (int) field(screen, "displayedCapacityCardCount");
        if (count != rows) {
            if (export && count < rows) CardSelectionRules.discardRemovedFilters(values, 18 + 9 * count);
            rows = count;
            cancel();
            screen.requestDesktopSize(191, height());
        }
    }

    int height() { return 163 + rows * 18; }
    int gridX() { return legacy ? 8 : 23; }
    int gridY() { return (legacy ? 81 : 79) + rows * 18; }

    int hit(double x, double y) {
        int px = (int) Math.floor(x) - screen.getGuiLeft();
        int py = (int) Math.floor(y) - screen.getGuiTop();
        int dx = px - gridX() + 1, dy = py - gridY() + 1;
        if (!legacy && px >= 1 && px < 19 && dy >= -9 && dy < 63) return 39 - (dy + 9) / 18;
        if (dx >= 0 && dx < 162) {
            if (dy >= 0 && dy < 54) return 9 + dy / 18 * 9 + dx / 18;
            if (dy >= 58 && dy < 76) return dx / 18;
        }
        if (dx >= 162 && dx < 169) {
            int massY = py - (76 + 18 * rows);
            if (massY >= 0 && massY < 10) return INVENTORY;
            if (massY >= 58 && massY < 68) return HOTBAR;
        }
        return -1;
    }

    boolean press(double x, double y, int button) {
        int id = hit(x, y);
        if (id == -1) return false;
        this.pressed = id;
        this.button = button;
        if (!screen.getMenu().getCarried().isEmpty()) this.button = -1;
        return true;
    }

    boolean drag() {
        if (pressed < 0) return false;
        button = -1;
        return true;
    }

    void cancel() { pressed = -1; }

    boolean release(DesktopInputContext<AEBaseMenu, ?> context, double x, double y, int button) {
        int id = pressed;
        cancel();
        if (id < 0) return hit(x, y) >= 0;
        if (id != hit(x, y) || button != this.button || button < 0 || button > 1
                || !context.model().getCarried().isEmpty()) return true;
        var menu = context.model();
        int capacity = CardSelectionPackets.capacity(menu);
        if (context.sendPayload(BuiltInRegistries.MENU.getKey(menu.getType()), new byte[] { (byte) id, (byte) button })) {
            CardSelectionRules.apply(values, id, button, export, capacity);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        }
        return true;
    }

    boolean tooltip(DesktopRenderContext<AEBaseMenu, ?> context, int x, int y) {
        int id = hit(x, y);
        if (id < 0) return false;
        var lines = new ArrayList<Component>();
        lines.add(position(id));
        if (id < values.length) {
            var stack = context.model().getPlayerInventory().getItem(id);
            if (!stack.isEmpty()) lines.add(stack.getHoverName());
            if (export && values[id] > 0) lines.add(Component.translatable(LABEL + "filter", values[id]));
        }
        lines.add(Component.translatable(LABEL + (export ? "cycle" : "toggle")));
        context.tooltip(lines, x, y);
        return true;
    }

    private static Component position(int id) {
        if (id == INVENTORY || id == HOTBAR) return Component.translatable(LABEL + (id == INVENTORY ? "all" : "bar"));
        if (id >= 36) return Component.translatable(LABEL + ARMOR_NAMES[id - 36]);
        return Component.translatable(LABEL + (id < 9 ? "hotbar" : "inventory"), id < 9 ? id + 1 : id - 8);
    }

    void render(DesktopRenderContext<AEBaseMenu, ?> context, int mx, int my) {
        int left = screen.getGuiLeft(), top = screen.getGuiTop();
        int hovered = hit(mx, my);
        int origin = left + gridX(), first = top + gridY();
        var font = Minecraft.getInstance().font;
        var ids = BuiltInRegistries.MENU.getKey(context.model().getType()).getClass();
        context.text(Component.translatable(LABEL + "title"), origin, first - 11, 0xff404040, false);
        for (int id = 0; id < values.length; id++) {
            int x = id >= 36 ? left + 2 : origin + id % 9 * 18;
            int y = id >= 36 ? first - 9 + (39 - id) * 18 : id < 9 ? first + 58 : first + (id / 9 - 1) * 18;
            if (id >= 36) {
                AEWindow.armorIcon(context, ids.cast(armorSprites.get(ARMOR[id - 36])), x, y);
            } else {
                String text = numbers[id < 9 ? id + 1 : id - 8];
                context.text(text, x + (16 - font.width(text)) / 2, y + 6, 0xff404040, false);
            }
            if (hovered == id || hovered == INVENTORY && id >= 9 && id < 36 || hovered == HOTBAR && id < 9)
                context.fill(x, y, x + 16, y + 16, 0x60ffffff);
            if (export && values[id] > 0) {
                drawFilter(context, values[id], x, y);
            } else {
                context.texture(ids.cast(values[id] > 0 ? checkmark : xmark), x, y, 0, 0, 16, 16, 16, 16, 16, 16);
            }
        }
        for (int n = 0; n < 2; n++)
            context.texture(ids.cast(mass), origin + 160, top + 76 + 18 * rows + n * 58, 0, 0, 16, 16, 16, 16, 16, 16);
        if (export) {
            for (int n = 0; n < 18 + 9 * rows; n++)
                drawFilter(context, n + 1, origin + n % 9 * 18, top + (legacy ? 20 : 29) + n / 9 * 18);
        }
        if (curios != null && (boolean) field(curios, "open")) {
            // The panel computes the available column count from the left
            // edge and clamps the page to the viewport. Keep its own metrics.
            try {
                panelRenderer.invoke(curios, context.nativeGraphics(), font, left, top + 112, mx, my);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot render the export card's Curios panel", failure);
            }
        }
    }

    void addExternalRegion(List<DesktopWindowRegion> regions) {
        if (curios == null || !(boolean) field(curios, "open") || ((List<?>) field(curios, "slots")).isEmpty()) return;
        int width = (int) field(curios, "panelWidth");
        int height = (int) field(curios, "panelHeight");
        if (width <= 0 || height <= 0) return;
        var origin = screen.desktopFrame();
        int y = Math.max(2, Math.min(screen.getGuiTop() + 112,
                Minecraft.getInstance().getWindow().getGuiScaledHeight() - height - 2));
        int left = screen.getGuiLeft() - 1 - width - origin.getX();
        int top = y - origin.getY();
        regions.add(DesktopWindowRegion.visualAndInteractive(left, top, width, height));
        // The two 11px page arrows overhang a one-column (20px) last page.
        // Only the header extends left. Leave the area below it to the world.
        int header = (int) field(curios, "slotTop");
        if (header > 0 && width < 22)
            regions.add(DesktopWindowRegion.visualAndInteractive(left + width - 22, top, 22 - width, header));
    }

    private void drawFilter(DesktopRenderContext<AEBaseMenu, ?> context, int index, int x, int y) {
        var number = index < numbers.length ? numbers[index] : Integer.toString(index);
        context.scaledText(number, (x + 16) * 2 - Minecraft.getInstance().font.width(number), y * 2, 0xff00ff00, true, .5f);
    }
}
