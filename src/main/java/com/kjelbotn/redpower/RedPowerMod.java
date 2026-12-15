package com.kjelbotn.redpower;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(RedPowerMod.MOD_ID)
public final class RedPowerMod {
    public static final String MOD_ID = "redpower";
    public static final Logger LOGGER = LoggerFactory.getLogger("RedPower Reborn");

    public RedPowerMod(IEventBus modBus) {
        LOGGER.info("RedPower Reborn initialized. Gameplay modules are under active development.");
    }
}
