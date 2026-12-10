package dev.kanha.ezswim;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EzSwim implements ModInitializer {
    public static final String MOD_ID = "ezswim";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        EzSwimConfig.load();
        LOG.info("[EZSwim] loaded — sticky={} band={} grace={}",
                EzSwimConfig.stickyTicks,
                EzSwimConfig.blocksAboveWater,
                EzSwimConfig.exitGraceTicks);
    }
}
