package edn.stratodonut.drivebywire;

import edn.stratodonut.drivebywire.compat.LinkedControllerWireServerHandler;
import edn.stratodonut.drivebywire.compat.TweakedControllerWireServerHandler;
import edn.stratodonut.drivebywire.wire.WireNetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class WireCommonEvents {
    private WireCommonEvents() {
    }

    public static void onLevelTick(final LevelTickEvent.Post event) {
        final Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }

        WireNetworkManager.get(level).flushPendingGraphRebuild(level);
        LinkedControllerWireServerHandler.tick(level);
        TweakedControllerWireServerHandler.tick(level);
    }

    public static void onNeighborNotify(final BlockEvent.NeighborNotifyEvent event) {
        if (!(event.getLevel() instanceof final ServerLevel level)) {
            return;
        }

        final WireNetworkManager manager = WireNetworkManager.get(level);
        if (!manager.hasAnySinks()) {
            return;
        }

        final BlockPos pos = event.getPos();
        if (manager.hasChannelSinks(pos, WireNetworkManager.WORLD_CHANNEL)) {
            final BlockState state = level.getBlockState(pos);
            if (state.isSignalSource()) {
                int maxSignal = 0;
                for (final Direction direction : Direction.values()) {
                    final int signal = state.getSignal(level, pos, direction);
                    if (signal > maxSignal) {
                        maxSignal = signal;
                        if (maxSignal >= 15) {
                            break;
                        }
                    }
                }
                manager.setSource(level, pos, WireNetworkManager.WORLD_CHANNEL, maxSignal);
            }
        }

        for (final Direction notifiedSide : event.getNotifiedSides()) {
            final BlockPos neighborPos = pos.relative(notifiedSide);
            if (!manager.hasChannelSinks(neighborPos, WireNetworkManager.WORLD_CHANNEL)) {
                continue;
            }
            if (!level.getBlockState(neighborPos).isSignalSource()) {
                manager.setSource(
                    level,
                    neighborPos,
                    WireNetworkManager.WORLD_CHANNEL,
                    level.getBestNeighborSignal(neighborPos)
                );
            }
        }
    }
}
