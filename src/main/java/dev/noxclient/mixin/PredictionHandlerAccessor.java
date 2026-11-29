package dev.noxclient.mixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** T14 (Corz AccessorPendingUpdateManager port): read the client's own
 *  prediction queue — the server-verified states it keeps per position are
 *  the TRUE states the wire sent, including anti-xray reveals. */
@Mixin(BlockStatePredictionHandler.class)
public interface PredictionHandlerAccessor {
    @Accessor("serverVerifiedStates")
    Long2ObjectOpenHashMap<?> nox$serverVerifiedStates();
}
