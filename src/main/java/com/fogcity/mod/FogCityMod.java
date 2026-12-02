package com.fogcity.mod;

import com.fogcity.mod.item.FogCityItems;
import com.fogcity.mod.entity.FogCityEntities;
import com.fogcity.mod.world.FogCityDimension;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FogCityMod implements ModInitializer {
    public static final String MOD_ID = "fogcity";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Fog City Mod loading...");
        FogCityItems.register();
        FogCityEntities.register();
        FogCityDimension.register();
        com.fogcity.mod.world.FogCityAmbience.register();
        LOGGER.info("Fog City Mod loaded! Enter if you dare...");
    }
}
