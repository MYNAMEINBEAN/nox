package dev.noxclient.mixin;

import dev.noxclient.NoxClient;
import dev.noxclient.module.competitor.BrightWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class FullbrightMixin {
    @Inject(method = "nightVisionScale", at = @At("HEAD"), cancellable = true)
    private static void nox$fb(LivingEntity entity, float tickDelta, CallbackInfoReturnable<Float> cir) {
        if (entity == Minecraft.getInstance().player && NoxClient.INSTANCE != null
            && NoxClient.INSTANCE.modules.get("BrightWorld") instanceof BrightWorld b && b.isEnabled())
            cir.setReturnValue(Math.max(.35f, b.scale()));
    }
}
