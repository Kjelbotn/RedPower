package com.kjelbotn.redpower.client;

import com.kjelbotn.redpower.RedPowerMod;
import com.kjelbotn.redpower.client.gui.AlloyFurnaceScreen;
import com.kjelbotn.redpower.content.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = RedPowerMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RedPowerClientEvents {
    private RedPowerClientEvents() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ALLOY_FURNACE.get(), AlloyFurnaceScreen::new);
    }
}
