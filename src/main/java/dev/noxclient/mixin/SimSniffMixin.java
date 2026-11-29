package dev.noxclient.mixin;

import dev.noxclient.util.SimSignals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Entity-packet radar tap — passive infrastructure for RemotePresenceRadar. */
@Mixin(ClientPacketListener.class)
public abstract class SimSniffMixin {
    @Inject(method = "handleAddEntity", at = @At("TAIL"))
    private void nox$addEntity(ClientboundAddEntityPacket p, CallbackInfo ci) {
        try { SimSignals.onSpawn(p.getId(), p.getX(), p.getY(), p.getZ(), Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
    @Inject(method = "handleMoveEntity", at = @At("TAIL"))
    private void nox$moveEntity(ClientboundMoveEntityPacket p, CallbackInfo ci) {
        try { var e=p.getEntity(Minecraft.getInstance().level); SimSignals.onMove(e!=null?e.getId():-1,Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
    @Inject(method = "handleTeleportEntity", at = @At("TAIL"))
    private void nox$teleport(ClientboundTeleportEntityPacket p, CallbackInfo ci) {
        try { var pos=p.change().position(); SimSignals.onTeleport(p.id(),pos.x,pos.y,pos.z,Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
    @Inject(method = "handleRotateMob", at = @At("TAIL"))
    private void nox$rotateMob(ClientboundRotateHeadPacket p, CallbackInfo ci) {
        try { var e=p.getEntity(Minecraft.getInstance().level); SimSignals.onHead(e!=null?e.getId():-1,Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
    @Inject(method = "handleSetEntityData", at = @At("TAIL"))
    private void nox$entityData(ClientboundSetEntityDataPacket p, CallbackInfo ci) {
        try { SimSignals.onData(p.id(),Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void nox$entityEvent(ClientboundEntityEventPacket p, CallbackInfo ci) {
        try { var e=p.getEntity(Minecraft.getInstance().level); SimSignals.onEvent(e!=null?e.getId():-1,Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
    @Inject(method = "handleSetEquipment", at = @At("TAIL"))
    private void nox$equipment(ClientboundSetEquipmentPacket p, CallbackInfo ci) {
        try { SimSignals.onEquip(p.getEntity(),Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
    @Inject(method = "handleRemoveEntities", at = @At("TAIL"))
    private void nox$remove(ClientboundRemoveEntitiesPacket p, CallbackInfo ci) {
        try { SimSignals.onRemove(p.entityIds().toIntArray(),Minecraft.getInstance()); } catch (Throwable ignored) {}
    }
}
