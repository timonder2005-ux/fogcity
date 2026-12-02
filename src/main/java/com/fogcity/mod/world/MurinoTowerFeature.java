package com.fogcity.mod.world;

import com.fogcity.mod.entity.FogCityEntities;
import net.minecraft.block.*;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.entity.SpawnReason;
import net.minecraft.loot.LootTables;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * Квартал "Муринская высотка" только из ванильных блоков.
 * Две длинные панельные башни (16 x 48) и улица между ними, всего 48 x 48 блоков
 * (3 x 3 чанка): ставится только на чанках с координатами, кратными 3.
 * Этаж = 4 блока: шов, 2 ряда окон/лоджий, панель.
 */
public class MurinoTowerFeature extends Feature<DefaultFeatureConfig> {
    public static final int FLOORS = 100;   // больше этажей = дольше генерация
    public static final int FH = 4;

    public MurinoTowerFeature() { super(DefaultFeatureConfig.CODEC); }

    private static BlockState s(Block b) { return b.getDefaultState(); }

    private static int hash(int a, int b, int c) {
        int h = a * 73856093 ^ b * 19349663 ^ c * 83492791;
        return Math.floorMod(h ^ (h >>> 13), 100);
    }

    /** Блок фасада по высоте и положению вдоль стены. */
    private static BlockState facade(int y, int along, int side) {
        int r = y % FH, fl = y / FH, col = Math.floorMod(along, 6);
        if (y < FH) {   // первый этаж: глухая стена, местами граффити
            if ((r == 1 || r == 2) && hash(along, side, 5) % 17 == 0) return s(Blocks.BLACK_CONCRETE);
            return s(Blocks.LIGHT_GRAY_CONCRETE);
        }
        if (r == 0) return s(Blocks.GRAY_CONCRETE);          // шов между этажами
        if (r == 3) return s(Blocks.LIGHT_GRAY_CONCRETE);    // панель
        boolean bottom = r == 1;
        if (col == 5 || col == 0) {                          // окна
            int h = hash(fl, Math.floorDiv(along + 1, 6), side);
            if (h < 62) return s(Blocks.TINTED_GLASS);                 // тёмное
            if (h < 78) return s(Blocks.YELLOW_STAINED_GLASS);         // свет в окне
            return h % 2 == 0 ? s(Blocks.AIR) : s(Blocks.GRAY_STAINED_GLASS_PANE);   // разбитое
        }
        if (col == 2 || col == 3)                                      // лоджия
            return s(bottom ? Blocks.POLISHED_ANDESITE : Blocks.LIGHT_GRAY_STAINED_GLASS);
        return s(Blocks.LIGHT_GRAY_CONCRETE);
    }

    private void tower(StructureWorldAccess w, BlockPos o, int sizeX, int sizeZ, int side) {
        int top = (FLOORS + 1) * FH;
        for (int y = 0; y <= top; y++) {
            boolean slab = y % FH == 0 && y != FLOORS * FH;   // верхний этаж без потолка: логово Фога
            for (int x = 0; x < sizeX; x++) {
                for (int z = 0; z < sizeZ; z++) {
                    boolean edgeX = x == 0 || x == sizeX - 1, edgeZ = z == 0 || z == sizeZ - 1;
                    BlockPos p = o.add(x, y, z);
                    if (y == top) { w.setBlockState(p, s(Blocks.GRAY_CONCRETE), 2); continue; }
                    if (edgeX || edgeZ) {
                        BlockState st = facade(y, edgeX ? z : x, side + (edgeX ? 1 : 0));
                        if (!st.isAir()) w.setBlockState(p, st, 2);
                    } else if (slab) {
                        if (x == 1 && z == 1) continue;   // люк для лестницы
                        w.setBlockState(p, s(Blocks.POLISHED_ANDESITE), 2);
                    } else if (y % FH != 0 && z % 8 == 0 && z > 0 && x != sizeX / 2 && x != sizeX / 2 - 1) {
                        w.setBlockState(p, s(Blocks.LIGHT_GRAY_CONCRETE), 2);   // перегородки с проёмом
                    }
                }
            }
            if (y >= 1 && y < top)
                w.setBlockState(o.add(1, y, 1), Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.EAST), 2);
        }
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> ctx) {
        StructureWorldAccess w = ctx.getWorld();
        BlockPos origin = ctx.getOrigin();
        int cx = origin.getX() >> 4, cz = origin.getZ() >> 4;
        if (Math.floorMod(cx, 3) != 0 || Math.floorMod(cz, 3) != 0) return false;
        if (hash(cx, cz, 9) < 25) return false;   // часть кварталов пустые

        int bx = cx * 16 - 16, bz = cz * 16 - 16;
        int y0 = w.getTopY(Heightmap.Type.WORLD_SURFACE_WG, cx * 16 + 8, cz * 16 + 8);

        tower(w, new BlockPos(bx, y0, bz), 16, 48, 0);
        tower(w, new BlockPos(bx + 32, y0, bz), 16, 48, 2);

        // улица: тротуар - дорога - тротуар
        for (int lx = 16; lx < 32; lx++) {
            for (int lz = 0; lz < 48; lz++) {
                int h = hash(lx, lz, 3);
                Block b;
                if (lx < 19 || lx > 28) b = h < 70 ? Blocks.ANDESITE : h < 90 ? Blocks.POLISHED_ANDESITE : Blocks.MOSSY_STONE_BRICKS;
                else if (lx == 23 && lz % 8 < 5) b = Blocks.WHITE_CONCRETE;
                else b = h < 70 ? Blocks.BLACKSTONE : h < 90 ? Blocks.POLISHED_BLACKSTONE : Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS;
                w.setBlockState(new BlockPos(bx + lx, y0 - 1, bz + lz), s(b), 2);
            }
        }
        // фонари
        for (int lz = 6; lz < 48; lz += 12)
            for (int lx : new int[]{17, 30}) {
                for (int h = 0; h < 5; h++) w.setBlockState(new BlockPos(bx + lx, y0 + h, bz + lz), s(Blocks.ANDESITE_WALL), 2);
                w.setBlockState(new BlockPos(bx + lx, y0 + 5, bz + lz), s(Blocks.SOUL_LANTERN), 2);
            }

        // знак МУРИНО: чёрная плита с белой рамкой и табличкой с текстом
        int sx = bx + 27, sz = bz + 14;
        for (int h = 0; h < 2; h++) {
            w.setBlockState(new BlockPos(sx + 1, y0 + h, sz), s(Blocks.ANDESITE_WALL), 2);
            w.setBlockState(new BlockPos(sx + 3, y0 + h, sz), s(Blocks.ANDESITE_WALL), 2);
        }
        for (int dx = 0; dx < 5; dx++)
            for (int dy = 0; dy < 3; dy++) {
                boolean border = dx == 0 || dx == 4 || dy == 0 || dy == 2;
                w.setBlockState(new BlockPos(sx + dx, y0 + 2 + dy, sz),
                    s(border ? Blocks.WHITE_CONCRETE : Blocks.BLACK_CONCRETE), 2);
            }
        BlockPos signPos = new BlockPos(sx + 2, y0 + 3, sz - 1);
        w.setBlockState(signPos, Blocks.OAK_WALL_SIGN.getDefaultState().with(WallSignBlock.FACING, Direction.NORTH), 2);
        if (w.getBlockEntity(signPos) instanceof SignBlockEntity sign) {
            SignText text = new SignText().withMessage(1, Text.literal("МУРИНО"))
                .withColor(DyeColor.WHITE).withGlowing(true);
            sign.setText(text, true);
        }

        // сундуки с лутом на каждом 10-м этаже левой башни
        for (int f = 5; f < FLOORS; f += 10) {
            BlockPos cp = new BlockPos(bx + 4, y0 + f * FH + 1, bz + 4);
            w.setBlockState(cp, Blocks.CHEST.getDefaultState(), 2);
            if (w.getBlockEntity(cp) instanceof LootableContainerBlockEntity)
                LootableContainerBlockEntity.setLootTable(w, ctx.getRandom(), cp, LootTables.SIMPLE_DUNGEON_CHEST);
        }

        // Фог в логове на вершине левой башни
        var fog = FogCityEntities.FOG.create(w.toServerWorld(), null,
            new BlockPos(bx + 8, y0 + FLOORS * FH + 1, bz + 24), SpawnReason.STRUCTURE, true, false);
        if (fog != null) { fog.setPersistent(); w.spawnEntity(fog); }
        return true;
    }
}
