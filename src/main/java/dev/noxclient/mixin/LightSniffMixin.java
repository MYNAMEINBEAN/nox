package dev.noxclient.mixin;

import dev.noxclient.util.LightIntel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Passive server-light tap retained as infrastructure for competitor-derived intel modules. */
@Mixin(ClientPacketListener.class)
public abstract class LightSniffMixin {
    @Inject(method = "handleLightUpdatePacket", at = @At("TAIL"))
    private void nox$lightUpdate(ClientboundLightUpdatePacket p, CallbackInfo ci) {
        try {
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null) LightIntel.ingest(p.x(), p.z(), p.lightData(), level);
            dev.noxclient.module.competitor.RelogGuard.noteLightData();
        } catch (Throwable ignored) {}
    }
    @Inject(method = "handleLevelChunkWithLight", at = @At("TAIL"))
    private void nox$chunkWithLight(ClientboundLevelChunkWithLightPacket p, CallbackInfo ci) {
        try {
            ClientLevel level = Minecraft.getInstance().level;
            if (level != null) LightIntel.ingest(p.x(), p.z(), p.lightData(), level);
            dev.noxclient.module.competitor.RelogGuard.noteLightData();
        } catch (Throwable ignored) {}
    }
}
