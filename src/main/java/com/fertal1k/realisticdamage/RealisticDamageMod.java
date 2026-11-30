package com.fertal1k.realisticdamage;

import com.fertal1k.realisticdamage.events.DamageEvents;
import com.fertal1k.realisticdamage.init.ModItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(RealisticDamageMod.MOD_ID)
public class RealisticDamageMod {

    public static final String MOD_ID = "realisticdamage";
    public static final Logger LOGGER = LogManager.getLogger();

    public RealisticDamageMod() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        ModItems.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
        MinecraftForge.EVENT_BUS.register(new DamageEvents());
    }

    private void setup(final FMLCommonSetupEvent event) {
        LOGGER.info("Realistic Damage Mod загружен!");
    }
}
