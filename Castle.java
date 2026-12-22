package uz.qirollik;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

/** Qadimgi rus ertaklari uslubidagi qasr: oq devor, rangli gumbazlar. */
public class Castle {
    private static void set(ServerLevel level, BlockPos pos, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 3);
    }

    public static void build(ServerLevel level, BlockPos o) {
        // maydonni tozalash va pol
        for (int x = -30; x <= 30; x++) {
            for (int z = -30; z <= 30; z++) {
                set(level, o.offset(x, -1, z), Blocks.GRASS_BLOCK);
                for (int y = 0; y <= 30; y++) set(level, o.offset(x, y, z), Blocks.AIR);
            }
        }
        // tashqi devor, janubda darvoza
        for (int i = -20; i <= 20; i++) {
            for (int y = 0; y < 7; y++) {
                set(level, o.offset(i, y, -20), Blocks.SMOOTH_QUARTZ);
                set(level, o.offset(-20, y, i), Blocks.SMOOTH_QUARTZ);
                set(level, o.offset(20, y, i), Blocks.SMOOTH_QUARTZ);
                if (Math.abs(i) > 2 || y > 4) set(level, o.offset(i, y, 20), Blocks.SMOOTH_QUARTZ);
            }
            if (i % 2 == 0) {
                set(level, o.offset(i, 7, -20), Blocks.BRICKS);
                set(level, o.offset(i, 7, 20), Blocks.BRICKS);
                set(level, o.offset(-20, 7, i), Blocks.BRICKS);
                set(level, o.offset(20, 7, i), Blocks.BRICKS);
            }
        }
        // burchak minoralari
        tower(level, o.offset(-20, 0, -20), 4, 13, Blocks.RED_CONCRETE);
        tower(level, o.offset(20, 0, -20), 4, 13, Blocks.GREEN_CONCRETE);
        tower(level, o.offset(-20, 0, 20), 4, 13, Blocks.BLUE_CONCRETE);
        tower(level, o.offset(20, 0, 20), 4, 13, Blocks.RED_CONCRETE);

        // qirol saroyi
        for (int x = -8; x <= 8; x++) {
            for (int z = -16; z <= -4; z++) {
                set(level, o.offset(x, -1, z), Blocks.SPRUCE_PLANKS);
                set(level, o.offset(x, 7, z), Blocks.DARK_OAK_PLANKS);
                boolean wall = Math.abs(x) == 8 || z == -16 || z == -4;
                if (!wall) continue;
                for (int y = 0; y < 7; y++) {
                    boolean door = z == -4 && Math.abs(x) <= 1 && y < 4;
                    boolean window = y >= 2 && y <= 3 && (x + z) % 4 == 0;
                    if (!door) set(level, o.offset(x, y, z), window ? Blocks.GLASS : Blocks.BRICKS);
                }
            }
        }
        tower(level, o.offset(0, 8, -10), 4, 8, Blocks.GOLD_BLOCK);
        for (int z = -14; z <= -4; z++) set(level, o.offset(0, -1, z), Blocks.RED_WOOL);
        set(level, o.offset(0, 0, -14), Blocks.GOLD_BLOCK);
        set(level, o.offset(-6, 0, -14), Blocks.LANTERN);
        set(level, o.offset(6, 0, -14), Blocks.LANTERN);
        set(level, o.offset(-6, 0, -6), Blocks.LANTERN);
        set(level, o.offset(6, 0, -6), Blocks.LANTERN);

        // uylar va qishloqlilar
        house(level, o.offset(-15, 0, -2), Blocks.COMPOSTER);
        house(level, o.offset(11, 0, -2), Blocks.LECTERN);
        house(level, o.offset(-15, 0, 8), Blocks.SMITHING_TABLE);
        house(level, o.offset(11, 0, 8), Blocks.SMOKER);
        BlockPos[] places = {o.offset(-13, 0, 3), o.offset(13, 0, 3), o.offset(-13, 0, 13),
                o.offset(13, 0, 13), o.offset(-4, 0, 6), o.offset(4, 0, 6)};
        for (BlockPos p : places) villager(level, p, false);
        villager(level, o.offset(0, 0, -11), true);

        // molxona
        BlockPos pen = o.offset(0, 0, 26);
        for (int i = -7; i <= 7; i++) {
            set(level, pen.offset(i, 0, -3), Blocks.OAK_FENCE);
            set(level, pen.offset(i, 0, 3), Blocks.OAK_FENCE);
        }
        for (int i = -3; i <= 3; i++) {
            set(level, pen.offset(-7, 0, i), Blocks.OAK_FENCE);
            set(level, pen.offset(7, 0, i), Blocks.OAK_FENCE);
        }
        for (int i = -1; i <= 1; i++) {
            EntityType.COW.spawn(level, pen.offset(i * 2 - 3, 0, 0), EntitySpawnReason.COMMAND);
            EntityType.SHEEP.spawn(level, pen.offset(i * 2 + 3, 0, 0), EntitySpawnReason.COMMAND);
        }
    }

    private static void tower(ServerLevel level, BlockPos base, int r, int height, Block dome) {
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d <= r + 0.3 && d > r - 1) {
                    for (int y = 0; y < height; y++) set(level, base.offset(x, y, z), Blocks.SMOOTH_QUARTZ);
                }
            }
        }
        // piyoz shaklidagi gumbaz
        int[] radius = {r, r + 1, r + 1, r, r - 1, r - 2, 1, 0, 0};
        for (int y = 0; y < radius.length; y++) {
            int q = Math.max(radius[y], 0);
            for (int x = -q; x <= q; x++) {
                for (int z = -q; z <= q; z++) {
                    if (x * x + z * z <= q * q + 1) set(level, base.offset(x, height + y, z), dome);
                }
            }
        }
        set(level, base.offset(0, height + radius.length, 0), Blocks.GOLD_BLOCK);
    }

    private static void house(ServerLevel level, BlockPos c, Block workplace) {
        for (int x = 0; x <= 4; x++) {
            for (int z = 0; z <= 6; z++) {
                set(level, c.offset(x, -1, z), Blocks.OAK_PLANKS);
                set(level, c.offset(x, 4, z), Blocks.SPRUCE_PLANKS);
                if (x != 0 && x != 4 && z != 0 && z != 6) continue;
                for (int y = 0; y < 4; y++) {
                    boolean door = z == 6 && x == 2 && y < 2;
                    if (!door) set(level, c.offset(x, y, z), y == 2 && x == 2 ? Blocks.GLASS : Blocks.OAK_LOG);
                }
            }
        }
        BlockState bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        level.setBlock(c.offset(1, 0, 2), bed.setValue(BedBlock.PART, BedPart.FOOT), 18);
        level.setBlock(c.offset(1, 0, 1), bed.setValue(BedBlock.PART, BedPart.HEAD), 18);
        set(level, c.offset(3, 0, 1), workplace);
        set(level, c.offset(3, 0, 5), Blocks.LANTERN);
    }

    private static void villager(ServerLevel level, BlockPos pos, boolean king) {
        Entity e = EntityType.VILLAGER.spawn(level, pos, EntitySpawnReason.COMMAND);
        if (!(e instanceof Mob mob)) return;
        String name = king ? "Qirol" : Personality.name(mob.getUUID());
        mob.setCustomName(Component.literal(name));
        mob.setCustomNameVisible(true);
        mob.setPersistenceRequired();
        if (king) {
            mob.addTag("qirol");
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
        }
    }
}
