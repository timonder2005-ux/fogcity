package com.fogcity.mod.entity;

import com.fogcity.mod.FogCityMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class FogCityEntities {
    public static final EntityType<FogEntity> FOG = Registry.register(
        Registries.ENTITY_TYPE, Identifier.of(FogCityMod.MOD_ID, "fog"),
        FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, FogEntity::new)
            .dimensions(EntityDimensions.fixed(1.2f, 3.6f))
            .fireImmune()
            .build());

    public static void register() {
        FabricDefaultAttributeRegistry.register(FOG, FogEntity.createAttributes());
        FogCityMod.LOGGER.info("Registering Fog City Entities");
    }
}
