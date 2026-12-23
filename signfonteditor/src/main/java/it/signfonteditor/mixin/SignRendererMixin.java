package it.signfonteditor.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import it.signfonteditor.Config;
import it.signfonteditor.TextStyler;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignText;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SignRenderer.class)
public class SignRendererMixin {
    @Inject(method = "renderSignText", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/blockentity/SignRenderer;translateSignText(Lcom/mojang/blaze3d/vertex/PoseStack;ZLnet/minecraft/world/phys/Vec3;)V"))
    private void signfonteditor$scale(BlockPos pos, SignText text, PoseStack pose, MultiBufferSource buffer,
            int light, int lineHeight, int maxWidth, boolean front, CallbackInfo ci) {
        float s = Config.SCALE.get().floatValue();
        pose.scale(s, s, 1.0F);
    }

    @Redirect(method = "renderSignText", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;drawInBatch(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I"))
    private int signfonteditor$draw(Font font, FormattedCharSequence text, float x, float y, int color, boolean shadow,
            Matrix4f matrix, MultiBufferSource buffer, Font.DisplayMode mode, int background, int light) {
        FormattedCharSequence styled = TextStyler.apply(text);
        return font.drawInBatch(styled, -font.width(styled) / 2.0F, y, color, shadow, matrix, buffer, mode, background, light);
    }

    @Redirect(method = "renderSignText", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Font;drawInBatch8xOutline(Lnet/minecraft/util/FormattedCharSequence;FFIILorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void signfonteditor$outline(Font font, FormattedCharSequence text, float x, float y, int color, int outline,
            Matrix4f matrix, MultiBufferSource buffer, int light) {
        FormattedCharSequence styled = TextStyler.apply(text);
        font.drawInBatch8xOutline(styled, -font.width(styled) / 2.0F, y, color, outline, matrix, buffer, light);
    }
}
