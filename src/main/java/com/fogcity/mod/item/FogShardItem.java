package com.fogcity.mod.item;

import com.fogcity.mod.FogCityMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSettings;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;

public class FogShardItem extends Item {

    public static final Identifier FOG_CITY_ID = Identifier.of(FogCityMod.MOD_ID, "fog_city");

    public FogShardItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient()) {
            MinecraftServer server = world.getServer();
            if (server == null) return TypedActionResult.fail(user.getStackInHand(hand));

            ServerWorld fogWorld = server.getWorld(RegistryKey.of(
                net.minecraft.registry.RegistryKeys.WORLD, FOG_CITY_ID));

            if (fogWorld != null && user instanceof ServerPlayerEntity serverPlayer) {
                // Телепорт в измерение Fog City
                serverPlayer.sendMessage(Text.literal("§8§lТьма поглощает тебя..."), false);
                serverPlayer.teleportTo(new TeleportTarget(
                    fogWorld,
                    serverPlayer.getPos(),
                    serverPlayer.getVelocity(),
                    serverPlayer.getYaw(),
                    serverPlayer.getPitch(),
                    TeleportTarget.NO_OP
                ));
                return TypedActionResult.success(user.getStackInHand(hand));
            } else {
                user.sendMessage(Text.literal("§cИзмерение недоступно"), false);
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}
