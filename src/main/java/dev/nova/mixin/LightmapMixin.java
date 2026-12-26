package dev.nova.mixin;

import dev.nova.module.visual.Fullbright;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapTextureManager.class)
public class LightmapMixin {
    @Inject(method = "update", at = @At("HEAD"))
    private void nova$begin(float delta, CallbackInfo ci) {
        Fullbright.updatingLightmap = true;
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void nova$end(float delta, CallbackInfo ci) {
        Fullbright.updatingLightmap = false;
    }
}
