package it.hurts.shatterbyte.clavis.common.mixin;

import it.hurts.shatterbyte.clavis.common.octolib.OctoLibClient;
import it.hurts.shatterbyte.clavis.common.octolib.client.animation.TweenSystem;
import it.hurts.shatterbyte.clavis.common.octolib.client.particle.ParticleSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Backport of OctoLib 0.6.x {@code MinecraftMixin}: frame delta time, tween callbacks and UI particle ticking.
 */
@Mixin(Minecraft.class)
public class OctoMinecraftMixin {
    @Unique
    private long clavis$startNanos;

    @Inject(method = "runTick", at = @At("HEAD"))
    private void clavis$startNanos(boolean renderLevel, CallbackInfo ci) {
        clavis$startNanos = Util.getNanos();
    }

    @Inject(method = "runTick", at = @At("TAIL"))
    private void clavis$deltaNanos(boolean renderLevel, CallbackInfo ci) {
        TweenSystem.RenderThreadExecutor.executeAll();
        OctoLibClient.DELTA_NANOS = Util.getNanos() - clavis$startNanos;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void clavis$tickParticles(CallbackInfo ci) {
        ParticleSystem.tick();
    }
}
