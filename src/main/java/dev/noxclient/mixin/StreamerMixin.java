package dev.noxclient.mixin;

import dev.noxclient.module.competitor.ClipPrivacy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class StreamerMixin {
    private boolean nox$mask() {
        Player self = (Player)(Object)this;
        if (!(self instanceof AbstractClientPlayer acp) || !ClipPrivacy.active()) return false;
        ClipPrivacy c = ClipPrivacy.get();
        boolean own = acp == Minecraft.getInstance().player;
        return own || !c.selfOnly.on();
    }
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void nox$name(CallbackInfoReturnable<Component> cir) {
        if (nox$mask()) cir.setReturnValue(Component.literal(ClipPrivacy.replacement((Object)this == Minecraft.getInstance().player)));
    }
    @Inject(method = "getDisplayName", at = @At("HEAD"), cancellable = true)
    private void nox$display(CallbackInfoReturnable<Component> cir) {
        if (nox$mask()) cir.setReturnValue(Component.literal(ClipPrivacy.replacement((Object)this == Minecraft.getInstance().player)));
    }
}
