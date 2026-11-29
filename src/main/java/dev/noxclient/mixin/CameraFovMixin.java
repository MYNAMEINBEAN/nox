package dev.noxclient.mixin;

import dev.noxclient.NoxClient;
import dev.noxclient.module.competitor.OpticZoom;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraFovMixin {
    private static float smoothFactor = 1f;
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void nox$zoom(CallbackInfoReturnable<Float> cir) {
        if (NoxClient.INSTANCE == null) return;
        if (!(NoxClient.INSTANCE.modules.get("OpticZoom") instanceof OpticZoom z) || !z.isEnabled()) {
            smoothFactor += (1f - smoothFactor) * .25f;
            return;
        }
        float target = Math.max(1f, z.factor.floatVal());
        if (z.smooth.on()) smoothFactor += (target - smoothFactor) * .3f;
        else smoothFactor = target;
        cir.setReturnValue(cir.getReturnValue() / Math.max(1f, smoothFactor));
    }
}
