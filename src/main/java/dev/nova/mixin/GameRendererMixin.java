package dev.nova.mixin;

import dev.nova.module.visual.NoRender;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void nova$noHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        NoRender m = NoRender.active();
        if (m != null && m.hurtCam.get()) ci.cancel();
    }
}
