package com.fogcity.mod.world;

import com.fogcity.mod.FogCityMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Сильное эхо шагов и сырая атмосфера в измерении Fog City. */
public class FogCityAmbience {
    public static final RegistryKey<World> FOG_CITY = RegistryKey.of(
        RegistryKeys.WORLD, Identifier.of(FogCityMod.MOD_ID, "fog_city"));

    private record Echo(ServerWorld world, Vec3d pos, SoundEvent sound, float volume, float pitch, long playAt) {}

    private static final List<Echo> pending = new ArrayList<>();
    private static final Map<ServerPlayerEntity, Vec3d> lastPos = new IdentityHashMap<>();
    private static final Map<ServerPlayerEntity, Double> walked = new IdentityHashMap<>();

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (!world.getRegistryKey().equals(FOG_CITY)) return;
            long now = world.getTime();

            for (ServerPlayerEntity p : world.getPlayers()) {
                Vec3d cur = p.getPos();
                Vec3d prev = lastPos.put(p, cur);
                if (prev != null && p.isOnGround()) {
                    double d = Math.hypot(cur.x - prev.x, cur.z - prev.z);
                    double total = walked.merge(p, d, Double::sum);
                    double stride = p.isSprinting() ? 1.6 : 2.2;
                    if (total >= stride) {
                        walked.put(p, 0.0);
                        // эхо шагов: 3 затухающих повтора
                        pending.add(new Echo(world, cur, SoundEvents.BLOCK_STONE_STEP, 0.7f, 0.6f, now + 8));
                        pending.add(new Echo(world, cur, SoundEvents.BLOCK_STONE_STEP, 0.45f, 0.5f, now + 16));
                        pending.add(new Echo(world, cur, SoundEvents.BLOCK_STONE_STEP, 0.25f, 0.4f, now + 26));
                    }
                }
                // редкие далёкие звуки: капли и гулкий скрежет
                if (world.random.nextInt(260) == 0) {
                    Vec3d at = cur.add(world.random.nextBetween(-20, 20), 0, world.random.nextBetween(-20, 20));
                    pending.add(new Echo(world, at, SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_WATER, 1.2f, 0.7f, now));
                    pending.add(new Echo(world, at, SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_WATER, 0.7f, 0.55f, now + 14));
                    pending.add(new Echo(world, at, SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_WATER, 0.35f, 0.45f, now + 30));
                }
                if (world.random.nextInt(900) == 0) {
                    pending.add(new Echo(world, cur.add(0, 5, 0), SoundEvents.BLOCK_ANVIL_LAND, 0.4f, 0.4f, now + 20));
                }
            }

            pending.removeIf(e -> {
                if (e.world() != world) return false;
                if (now < e.playAt()) return false;
                world.playSound(null, e.pos().x, e.pos().y, e.pos().z,
                    e.sound(), SoundCategory.AMBIENT, e.volume(), e.pitch());
                return true;
            });
        });
        FogCityMod.LOGGER.info("Fog City ambience (echo) registered");
    }
}
