package com.kjelbotn.redpower;

import com.kjelbotn.redpower.content.ModContent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(RedPowerMod.MOD_ID)
public final class RedPowerMod {
    public static final String MOD_ID = "redpower";
    public static final Logger LOGGER = LoggerFactory.getLogger("RedPower Reborn");

    public RedPowerMod(IEventBus modEventBus) {
        ModContent.register(modEventBus);
        LOGGER.info("RedPower Reborn Core registries attached.");
    }
}
