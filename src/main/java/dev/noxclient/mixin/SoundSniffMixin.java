package dev.noxclient.mixin;

import dev.noxclient.util.SimSignals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Minimal passive pickup/damage taps needed by RemotePresenceRadar. */
@Mixin(ClientPacketListener.class)
public abstract class SoundSniffMixin {
    @Inject(method = "handleTakeItemEntity", at = @At("TAIL"))
    private void nox$takeItem(ClientboundTakeItemEntityPacket p, CallbackInfo ci) {
        try { SimSignals.onTakeItem(p.getPlayerId(), p.getItemId(), Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void nox$damageEvent(ClientboundDamageEventPacket p, CallbackInfo ci) {
        try { SimSignals.onDamage(p.entityId(), p.sourceDirectId() >= 0 ? p.sourceDirectId() : p.sourceCauseId(), Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
}
