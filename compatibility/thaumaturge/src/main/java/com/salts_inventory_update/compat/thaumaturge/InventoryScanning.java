package com.salts_inventory_update.compat.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.capability.KnowledgeAccess;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanKeys;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanningManager;
import com.leclowndu93150.thaumaturge.client.render.aspect.AspectTagRenderer;
import com.leclowndu93150.thaumaturge.client.screen.TTTooltips;
import com.leclowndu93150.thaumaturge.network.ServerboundScanSlotPayload;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInspection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

/** Thaumaturge's native scan interaction for the desktop, with no synthetic container screen or slot clicks. */
public final class InventoryScanning {
    private @Nullable DesktopInspection focus;
    private AspectList aspects = AspectList.EMPTY;
    private @Nullable Component hint;
    private int ticks;

    private InventoryScanning() {}

    public static void initialize() {
        var scans = new InventoryScanning();
        NeoForge.EVENT_BUS.addListener(scans::tick);
        NeoForge.EVENT_BUS.addListener(scans::render);
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Closing event) -> scans.reset());
    }

    private void reset() {
        ticks = 0;
        focus = null;
        aspects = AspectList.EMPTY;
        hint = null;
    }

    private static @Nullable DesktopInspection at(double x, double y) {
        var desktop = DesktopClientApi.currentWorkspace().orElse(null);
        if (desktop == null || !desktop.isNativeScreenActive()
                || !desktop.carriedStack().is(TTItems.THAUMOMETER.get())) return null;
        return desktop.inspectionAt(x, y).orElse(null);
    }

    private boolean sameTarget(@Nullable DesktopInspection sample) {
        return focus != null && sample != null && focus.sessionId() == sample.sessionId()
            && focus.slotId() == sample.slotId() && ItemStack.matches(focus.target(), sample.target());
    }

    private void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var hit = player == null || mc.screen == null ? null : at(ScanGraphics.mouseX(mc), ScanGraphics.mouseY(mc));
        if (hit == null) {
            if (focus != null) reset();
            return;
        }
        if (!sameTarget(hit)) ticks = 0;
        focus = hit;
        aspects = Thaumometer.aspects(player, hit.target());
        hint = Thaumometer.studyHint(player, aspects);
        if (hint != null || !ScanningManager.isStillScannable(player, Thaumometer.resolve(player, hit.target()))) {
            ticks = 0;
            return;
        }
        if (ticks < ServerboundScanSlotPayload.CHANNEL_TICKS && ++ticks % 2 == 0) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(TTSounds.CAMERA_TICKS.get(),
                0.45F + player.getRandom().nextFloat() * 0.1F, 0.2F));
        }
        if (ticks == ServerboundScanSlotPayload.CHANNEL_TICKS && hit.request()) ticks = 0;
    }

    private void render(ScreenEvent.Render.Post event) {
        if (focus == null) return;
        var mc = Minecraft.getInstance();
        int x = event.getMouseX(), y = event.getMouseY();
        if (mc.player == null || !sameTarget(at(x, y))) {
            reset();
            return;
        }
        var stack = focus.target();
        var graphics = event.getGuiGraphics();
        ScanGraphics.begin(event, mc, stack);
        try {
            if (ticks > 0) {
                ScanGraphics.label(event, mc, TTTooltips.scanning((float) ticks / ServerboundScanSlotPayload.CHANNEL_TICKS), 0xffffaa00);
                return;
            }
            if (!stack.isEmpty() && !aspects.isEmpty()
                    && KnowledgeAccess.of(mc.player).isResearchKnown(ScanKeys.item(stack.getItem()))) {
                int left = x - (aspects.entries().size() * 18 - 2) / 2;
                for (var entry : aspects.entries()) {
                    AspectTagRenderer.render(graphics, mc.font, left, y - 28, entry.aspect(), entry.amount());
                    left += 18;
                }
            }
            if (hint != null) ScanGraphics.label(event, mc, hint, 0xffaa00aa);
        } finally {
            ScanGraphics.end(event);
        }
    }
}
