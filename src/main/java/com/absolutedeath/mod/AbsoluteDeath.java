package com.absolutedeath.mod;

import com.absolutedeath.mod.command.AbsoluteDeathCommand;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(AbsoluteDeath.MOD_ID)
public class AbsoluteDeath {

    public static final String MOD_ID = "absolutedeath";
    private static final Logger LOGGER = LogUtils.getLogger();

    public AbsoluteDeath() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("[AbsoluteDeath] Mod loaded. No mercy for mobs.");
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        AbsoluteDeathCommand.register(event.getDispatcher());
        LOGGER.info("[AbsoluteDeath] Commands registered.");
    }
}
