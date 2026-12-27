package com.salts_inventory_update.compat.nativewindows.mixin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The 26.1.2 root still names a texture file. ResourceTexture adds textures/ and .png itself. */
@Mixin(ClientAdvancements.class)
abstract class DungeonBackdropMixin {
    @Unique private static final Identifier SIU_DUNGEONS = Identifier.fromNamespaceAndPath("dungeons_arise", "wda_root");
    @Unique private static final Identifier SIU_MANGROVE = Identifier.withDefaultNamespace("textures/block/mangrove_planks.png");

    // Both the vanilla screen and Better Advancements consume this client tree.
    // Never mutate the incoming holder, which may be shared with an integrated server.
    @ModifyArg(method = "update", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/advancements/AdvancementTree;addAll(Ljava/util/Collection;)V"))
    private Collection<AdvancementHolder> siu$dungeonBackdrop(Collection<AdvancementHolder> incoming) {
        int index = 0;
        for (var holder : incoming) {
            if (SIU_DUNGEONS.equals(holder.id())) {
                var entry = holder.value();
                var original = entry.display().orElse(null);
                if (original == null || !entry.isRoot()) return incoming;
                var asset = original.getBackground().orElse(null);
                if (asset == null || !SIU_MANGROVE.equals(asset.id())) return incoming;
                var resources = Minecraft.getInstance().getResourceManager();
                if (resources.getResource(asset.texturePath()).isPresent()
                        || resources.getResource(SIU_MANGROVE).isEmpty()) return incoming;
                var backdrop = new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace("block/mangrove_planks"));
                var display = new DisplayInfo(original.getIcon(), original.getTitle(), original.getDescription(),
                        Optional.of(backdrop), original.getType(), original.shouldShowToast(),
                        original.shouldAnnounceChat(), original.isHidden());
                display.setLocation(original.getX(), original.getY());
                var copy = new Advancement(entry.parent(), Optional.of(display), entry.rewards(), entry.criteria(),
                        entry.requirements(), entry.sendsTelemetryEvent(), entry.name());
                var changed = new ArrayList<>(incoming);
                changed.set(index, new AdvancementHolder(holder.id(), copy));
                return changed;
            }
            index++;
        }
        return incoming;
    }
}
