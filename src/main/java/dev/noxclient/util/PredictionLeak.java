package dev.noxclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * PredictionLeak (T14, corz AccessorPendingUpdate* port) — read the client's
 * own prediction queue instead of blind-probing.
 *
 * BlockStatePredictionHandler keeps `serverVerifiedStates`: per position the
 * last state the SERVER told us. Whenever the wire reveals the true state —
 * an anti-xray confirm after a probe, a block update, an interaction echo —
 * it lands here. If that verified state differs from what the client world
 * currently shows, the server hid the real block — that IS the leak.
 *
 * Free intel: zero packets, zero risk. The queue is populated by gameplay
 * the player (or RevealProbe) already performs; we just read it.
 */
public final class PredictionLeak {
    private PredictionLeak() {}

    /** A verified server state that disagrees with what the client shows. */
    public record Leak(BlockPos pos, BlockState clientState, BlockState serverState) {}

    /** Scan the prediction queue for client/server state mismatches.
     *  Bounded — queue is small (recent interactions only). */
    public static List<Leak> scan(Minecraft mc) {
        if (mc.level == null) return List.of();
        BlockStatePredictionHandler h = ((dev.noxclient.mixin.ClientLevelPredictionAccessor)
            mc.level).nox$blockStatePredictionHandler();
        if (h == null) return List.of();
        var map = ((dev.noxclient.mixin.PredictionHandlerAccessor) h).nox$serverVerifiedStates();
        if (map == null || map.isEmpty()) return List.of();
        List<Leak> out = null;
        var p = new BlockPos.MutableBlockPos();
        for (var e : map.long2ObjectEntrySet()) {
            long key = e.getLongKey();
            p.set(BlockPos.getX(key), BlockPos.getY(key), BlockPos.getZ(key));
            Object v = e.getValue();
            if (!(v instanceof dev.noxclient.mixin.VerifiedStateAccessor vs)) continue;
            BlockState server = vs.nox$blockState();
            if (server == null) continue;
            BlockState client = mc.level.getBlockState(p);
            if (client == server) continue;              // consistent — nothing hidden
            if (server.isAir() && !client.isAir()) continue; // stale removal echo, not a reveal
            if (out == null) out = new ArrayList<>();
            out.add(new Leak(p.immutable(), client, server));
        }
        return out == null ? List.of() : out;
    }
}
