package edn.stratodonut.drivebywire;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class WireConfig {

    public static final WireConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    public static final int DEFAULT_MAX_SOURCES = 64;
    public static final int DEFAULT_MAX_SINKS_PER_SOURCE = 64;

    public final ModConfigSpec.BooleanValue shouldConsumeWires;
    public final ModConfigSpec.IntValue maxSources;
    public final ModConfigSpec.IntValue maxSinksPerSource;

    private WireConfig(ModConfigSpec.Builder builder) {
        shouldConsumeWires = builder.define("shouldConsumeWires", false);
        maxSources = builder
            .comment("Maximum number of wire source blocks per structure (or world). Set to 0 for unlimited.")
            .defineInRange("maxSources", DEFAULT_MAX_SOURCES, 0, Integer.MAX_VALUE);
        maxSinksPerSource = builder
            .comment("Maximum number of wire sinks per source channel. Set to 0 for unlimited.")
            .defineInRange("maxSinksPerSource", DEFAULT_MAX_SINKS_PER_SOURCE, 0, Integer.MAX_VALUE);
    }

    static {
        Pair<WireConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(WireConfig::new);
        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();
    }

}
