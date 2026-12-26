package dev.nova.mixin;

import dev.nova.NovaClient;
import dev.nova.module.ModuleManager;
import dev.nova.module.visual.Fullbright;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleOption.class)
public class SimpleOptionMixin {
    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private void nova$fullbright(CallbackInfoReturnable<Object> cir) {
        if (!Fullbright.updatingLightmap || !ModuleManager.enabled(Fullbright.class)) return;
        if ((Object) this == MinecraftClient.getInstance().options.getGamma()) {
            cir.setReturnValue((double) NovaClient.modules().get(Fullbright.class).strength.get());
        }
    }
}
