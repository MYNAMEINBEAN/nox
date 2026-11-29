package dev.noxclient.mixin;

import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** T14 (Corz AccessorPendingUpdate port): the verified state's true
 *  BlockState — what the server actually told us sits at that position. */
@Mixin(targets = "net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler$ServerVerifiedState")
public interface VerifiedStateAccessor {
    @Accessor("blockState")
    BlockState nox$blockState();
}
