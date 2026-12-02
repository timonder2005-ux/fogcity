package com.fogcity.mod.world;

import com.fogcity.mod.FogCityMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;

public class FogCityDimension {
    public static final Feature<DefaultFeatureConfig> MURINO_TOWER = Registry.register(
        Registries.FEATURE, Identifier.of(FogCityMod.MOD_ID, "murino_tower"),
        new MurinoTowerFeature());

    public static void register() {
        FogCityMod.LOGGER.info("Registering Fog City Dimension");
    }
}
