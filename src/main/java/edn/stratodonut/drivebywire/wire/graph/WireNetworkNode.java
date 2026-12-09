package edn.stratodonut.drivebywire.wire.graph;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class WireNetworkNode {
    private final Map<InputKey, Integer> inputs = new HashMap<>();
    private final long position;
    private final int direction;
    private int cachedSignal;

    public WireNetworkNode(final BlockPos pos, final Direction direction) {
        this(pos.asLong(), direction.get3DDataValue());
    }

    public WireNetworkNode(final long position, final int direction) {
        this.position = position;
        this.direction = direction;
    }

    public boolean setInput(final InputKey key, final int signal) {
        final int previousCachedSignal = cachedSignal;
        if (signal <= 0) {
            final Integer removed = inputs.remove(key);
            if (removed == null) {
                return false;
            }
            if (removed == cachedSignal) {
                recomputeCachedSignal();
            }
            return cachedSignal != previousCachedSignal;
        }

        final Integer previous = inputs.put(key, signal);
        if (previous != null && previous == signal) {
            return false;
        }

        if (signal > cachedSignal) {
            cachedSignal = signal;
        } else if (previous != null && previous == cachedSignal) {
            recomputeCachedSignal();
        }
        return cachedSignal != previousCachedSignal;
    }

    public boolean isEmpty() {
        return inputs.isEmpty();
    }

    public int getSignal() {
        return cachedSignal;
    }

    private void recomputeCachedSignal() {
        int max = 0;
        for (final int value : inputs.values()) {
            if (value > max) {
                max = value;
            }
        }
        cachedSignal = max;
    }

    public long getPosition() {
        return position;
    }

    public int getDirection() {
        return direction;
    }

    public record InputKey(long sourcePos, String channel) {
    }

    public record WireNetworkSink(long position, int direction) {
        public static WireNetworkSink of(final BlockPos pos, final Direction direction) {
            return new WireNetworkSink(pos.asLong(), direction.get3DDataValue());
        }
    }
}
