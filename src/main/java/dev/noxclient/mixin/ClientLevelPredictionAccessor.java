package dev.noxclient.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** T14: the level's prediction handler is package-private — expose it so
 *  PredictionLeak can read the server-verified states queue. */
@Mixin(ClientLevel.class)
public interface ClientLevelPredictionAccessor {
    @Accessor("blockStatePredictionHandler")
    BlockStatePredictionHandler nox$blockStatePredictionHandler();
}
