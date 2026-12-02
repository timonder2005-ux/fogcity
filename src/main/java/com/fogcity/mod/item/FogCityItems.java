package com.fogcity.mod.item;

import com.fogcity.mod.FogCityMod;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class FogCityItems {
    public static final Item FOG_SHARD = register("fog_shard",
        new FogShardItem(new FabricItemSettings().maxCount(1)));
    public static final Item FOG_ESSENCE = register("fog_essence",
        new Item(new FabricItemSettings().maxCount(64)));
    public static final Item SHADOW_BLADE = register("shadow_blade",
        new SwordItem(ToolMaterials.NETHERITE, new FabricItemSettings().maxCount(1).maxDamage(2000)));

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(FogCityMod.MOD_ID, name), item);
    }

    public static void register() {
        Registry.register(Registries.ITEM_GROUP, Identifier.of(FogCityMod.MOD_ID, "fog_city"),
            FabricItemGroup.builder()
                .displayName(Text.literal("Fog City"))
                .icon(() -> new ItemStack(FOG_SHARD))
                .entries((ctx, entries) -> {
                    entries.add(FOG_SHARD);
                    entries.add(FOG_ESSENCE);
                    entries.add(SHADOW_BLADE);
                })
                .build());
        FogCityMod.LOGGER.info("Registering Fog City Items");
    }
}
