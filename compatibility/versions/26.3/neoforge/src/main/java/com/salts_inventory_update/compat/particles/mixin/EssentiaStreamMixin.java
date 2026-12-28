package com.salts_inventory_update.compat.particles.mixin;

import com.google.common.hash.Hashing;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Magic Particles Lib 1.11.0 shipped one pipeline without the explicit locations required by Vulkan. */
@Mixin(ShaderManager.class)
abstract class EssentiaStreamMixin {
    @ModifyExpressionValue(method = "loadShader", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/packs/resources/Resource;readAllAsString()Ljava/lang/String;"))
    private static String siu$streamLocations(String source, @Local(argsOnly = true) Identifier file) {
        if (!file.getNamespace().equals("magicparticleslib")) return source;
        // Match each published source exactly. Leave resource packs and later fixes alone.
        String expected = switch (file.getPath()) {
            case "shaders/core/essentia_stream.vsh" -> "65670c70d01bb760f10c8faca17ce3d31a497a55f3739f1db66a4845a842b651";
            case "shaders/core/essentia_stream.fsh" -> "6c5f06c35dad8c3eb516b9ef9ff4698258eb9e00c37bce8e8a3ba7320943c493";
            default -> null;
        };
        if (expected == null || !Hashing.sha256().hashString(source, StandardCharsets.UTF_8).toString().equals(expected))
            return source;

        // ENTITY starts with Position, Color, UV0. Both stages declare the same four varyings in order.
        int input = 0, output = 0;
        var result = new StringBuilder(source.length() + 240);
        for (var line : source.lines().toList()) {
            if (line.startsWith("in ")) result.append("layout(location = ").append(input++).append(") ");
            if (line.startsWith("out ")) result.append("layout(location = ").append(output++).append(") ");
            result.append(line).append('\n');
            if (line.startsWith("#version ")) result.append("#extension GL_ARB_separate_shader_objects : require\n");
        }
        return result.toString();
    }
}
