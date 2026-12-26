package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The quill selector is a held-item overlay. The four other routes own the whole screen. */
public enum WitchMagic {
    ABILITIES("abilities", "AbilitySelectionScreen", "OPEN_ABILITY_SELECTION", ""),
    HUD("hud", "HudEditorScreen", "EDIT_HUD", ""),
    TWIG("twig", "SymbologyDrawScreen", "", "witchery:ent_twig"),
    QUILL("quill", "SigilVariantScreen", "", "witchery:palevine_quill"),
    TAROT("tarot", "TarotReadingScreen", "", "witchery:tarot_deck");

    private static final String ROOT = "dev.sterner.witchery.";
    private static final String REGISTRY = ROOT + "core.registry.";
    public final String label, item;
    private final String screen, mapping;

    WitchMagic(String name, String screen, String mapping, String item) {
        this.label = "magic-" + name;
        this.screen = screen;
        this.mapping = mapping;
        this.item = item;
    }

    private static Object get(Object target, String name) throws ReflectiveOperationException {
        return target.getClass().getMethod(name).invoke(target);
    }

    private static Object registry(String name) throws ReflectiveOperationException {
        return Class.forName(REGISTRY + name).getField("INSTANCE").get(null);
    }

    public void prepare(ServerPlayer player, Function<String, Item> items) {
        if (this == QUILL) try {
            var knowledge = Class.forName(ROOT + "feature.sigil.SigilKnowledgeAttachment");
            for (String spell : List.of("WIND", "CURSE_WARD")) {
                var key = get(get(registry("WitcherySigils"), "get" + spell), "getId");
                knowledge.getMethod("learnSigil", Player.class, key.getClass())
                        .invoke(knowledge.getField("INSTANCE").get(null), player, key);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot teach quill sigils", failure);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, item.isEmpty() ? ItemStack.EMPTY : new ItemStack(items.apply(item)));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean ready(Player player, Function<String, Item> items) {
        if (item.isEmpty()) return player.getMainHandItem().isEmpty();
        if (!player.getMainHandItem().is(items.apply(item))) return false;
        if (this != QUILL) return true;
        try {
            var overlay = get(handler(), "getSelectionScreen");
            return overlay != null && get(overlay, "getSelectedSigilId") != null;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    private static Object handler() throws ReflectiveOperationException {
        return get(Class.forName(ROOT + "client.SigilVariantHandler").getField("Companion").get(null), "getINSTANCE");
    }

    private static void focus(Object handler, boolean down) throws ReflectiveOperationException {
        handler.getClass().getMethod("onKeyInput", int.class, boolean.class).invoke(handler, 342, down);
    }

    public void open(Minecraft mc) {
        try {
            if (!mapping.isEmpty()) {
                var key = (KeyMapping) get(registry("WitcheryKeyMappings"), "get" + mapping);
                HostedInput.click(key, () -> {});
            } else if (this == QUILL) {
                var handler = handler();
                var selector = get(handler, "getSelectionScreen");
                var initial = get(selector, "getSelectedSigilId");
                focus(handler, true);
                if (!(boolean) handler.getClass().getMethod("mouseScrolled", double.class).invoke(handler, 1.0)
                        || initial.equals(get(selector, "getSelectedSigilId")))
                    throw new IllegalStateException("Quill selection did not move");
            } else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public Object view(Screen page) {
        if (this != QUILL || page != null) return page;
        try {
            var overlay = get(handler(), "getSelectionScreen");
            return overlay != null && (boolean) get(overlay, "getFocus") ? overlay : null;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public boolean shown(Screen page) {
        var view = view(page);
        return view != null && view.getClass().getSimpleName().equals(screen);
    }

    public static void draw(Screen page, BiConsumer<Double, Double> click) {
        try {
            var field = page.getClass().getDeclaredField("deckCard");
            field.setAccessible(true);
            var deck = field.get(page);
            click.accept(((Number) get(deck, "getScreenX")).doubleValue() + 23,
                    ((Number) get(deck, "getScreenY")).doubleValue() + 40);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean drawn(Screen page) {
        try {
            var field = page.getClass().getDeclaredField("hasDrawn");
            field.setAccessible(true);
            return field.getBoolean(page);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public String close(Screen page) {
        if (this != QUILL) {
            page.onClose();
            return "";
        }
        try {
            var selected = get(view(page), "getSelectedSigilId").toString();
            focus(handler(), false);
            return selected;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public boolean saved(Player player, String expected) {
        if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()) return false;
        try {
            if (this == QUILL) {
                var component = (Supplier<?>) get(registry("WitcheryDataComponents"), "getSELECTED_SIGIL_VARIANT");
                var type = Class.forName("net.minecraft.core.component.DataComponentType");
                var selected = ItemStack.class.getMethod("get", type).invoke(player.getMainHandItem(), component.get());
                return selected != null && expected.equals(selected.toString());
            }
            if (this == TAROT && player instanceof ServerPlayer) {
                var tarot = Class.forName(ROOT + "content.tarot.TarotPlayerAttachment");
                var data = tarot.getMethod("getData", Player.class).invoke(null, player);
                return ((List<?>) get(data, "getDrawnCards")).size() == 3;
            }
            return true;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }
}
