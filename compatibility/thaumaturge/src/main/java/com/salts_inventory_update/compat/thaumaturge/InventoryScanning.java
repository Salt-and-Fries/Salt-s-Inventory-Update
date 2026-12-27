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
    // A catalog request may close over a live window. Keep only the identity
    // and the stack snapshot between samples.
    private @Nullable ItemStack focus;
    private int sessionId;
    private int slotId;
    private long entrySerial;
    private AspectList aspects = AspectList.EMPTY;
    private @Nullable Component hint;
    private int ticks;

    private InventoryScanning() {}

    public static void initialize() {
        ThaumWindow.install();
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
        return focus != null && sample != null && sessionId == sample.sessionId() && slotId == sample.slotId()
            && entrySerial == sample.entrySerial() && ItemStack.matches(focus, sample.target());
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
        focus = hit.target();
        sessionId = hit.sessionId();
        slotId = hit.slotId();
        entrySerial = hit.entrySerial();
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
        var sample = at(x, y);
        if (mc.player == null || sample == null || !sameTarget(sample)) {
            reset();
            return;
        }
        var stack = sample.target();
        var graphics = event.getGuiGraphics();
        ScanGraphics.begin(event, mc, stack);
        try {
            if (ticks > 0) {
                label(event, mc, sample, TTTooltips.scanning((float) ticks / ServerboundScanSlotPayload.CHANNEL_TICKS), 0xffffaa00);
                return;
            }
            if (!stack.isEmpty() && !aspects.isEmpty()
                    && KnowledgeAccess.of(mc.player).isResearchKnown(ScanKeys.item(stack.getItem()))) {
                int left = left(mc, x, aspects.entries().size() * 18 - 2);
                int top = top(y, sample, 16);
                for (var entry : aspects.entries()) {
                    AspectTagRenderer.render(graphics, mc.font, left, top, entry.aspect(), entry.amount());
                    left += 18;
                }
            }
            if (hint != null) label(event, mc, sample, hint, 0xffaa00aa);
        } finally {
            ScanGraphics.end(event);
        }
    }

    private static void label(ScreenEvent.Render.Post event, Minecraft mc, DesktopInspection sample, Component text, int color) {
        ScanGraphics.label(event, mc, text, color,
            left(mc, event.getMouseX(), mc.font.width(text)), top(event.getMouseY(), sample, 8));
    }

    private static int left(Minecraft mc, int pointer, int width) {
        return Math.max(2, Math.min(pointer - width / 2, mc.getWindow().getGuiScaledWidth() - width - 2));
    }

    private static int top(int pointer, DesktopInspection sample, int height) {
        // The upstream offset lands on the desktop title and controls in the first row.
        int top = pointer - height - 12;
        if (top < sample.ownerTop() + 20) top = sample.ownerTop() - height - 3;
        return top >= 2 ? top : pointer + 12;
    }
}
