package dev.nova.mixin;

import dev.nova.module.visual.NoRender;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addEmitter(Lnet/minecraft/entity/Entity;Lnet/minecraft/particle/ParticleEffect;I)V",
            at = @At("HEAD"), cancellable = true)
    private void nova$noTotem(Entity entity, ParticleEffect effect, int maxAge, CallbackInfo ci) {
        NoRender m = NoRender.active();
        if (m != null && m.totem.get() && effect.getType() == ParticleTypes.TOTEM_OF_UNDYING) ci.cancel();
    }
}
