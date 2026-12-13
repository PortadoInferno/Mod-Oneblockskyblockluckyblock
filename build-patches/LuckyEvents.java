package com.afonso.luckyblockoneblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import java.util.Random;

/** Weighted event table for a classic OneBlock Lucky Block challenge. */
public final class LuckyEvents {
    private static final Random RANDOM = new Random();
    private LuckyEvents() {}

    public static void trigger(ServerLevel level, Player player, BlockPos pos) {
        int roll = RANDOM.nextInt(100);
        if (roll < 32) loot(level, pos);
        else if (roll < 56) mobWave(level, pos);
        else if (roll < 80) trap(level, player, pos);
        else if (roll < 95) rareLoot(level, pos);
        else boss(level, pos);
    }

    private static void drop(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, pos.getX() + .5, pos.getY() + 1.0, pos.getZ() + .5, stack);
        level.addFreshEntity(item);
    }

    private static void loot(ServerLevel level, BlockPos pos) {
        ItemStack[] pool = {
            new ItemStack(Items.OAK_PLANKS, 12), new ItemStack(Items.COOKED_BEEF, 8),
            new ItemStack(Items.IRON_INGOT, 6), new ItemStack(Items.ARROW, 24),
            new ItemStack(Items.GOLD_INGOT, 5), new ItemStack(Items.EXPERIENCE_BOTTLE, 8),
            new ItemStack(Items.OBSIDIAN, 6), new ItemStack(Items.EMERALD, 4),
            new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.LAVA_BUCKET),
            new ItemStack(Items.BONE_MEAL, 16), new ItemStack(Items.STRING, 12),
            new ItemStack(Items.BREAD, 12), new ItemStack(Items.COBBLESTONE, 32)
        };
        drop(level, pos, pool[RANDOM.nextInt(pool.length)]);
    }

    private static void rareLoot(ServerLevel level, BlockPos pos) {
        ItemStack[] pool = {
            new ItemStack(Items.DIAMOND, 5), new ItemStack(Items.GOLDEN_APPLE, 3),
            new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), new ItemStack(Items.NETHERITE_INGOT),
            new ItemStack(Items.TOTEM_OF_UNDYING), new ItemStack(Items.DIAMOND_BLOCK, 2),
            new ItemStack(Items.NETHERITE_SCRAP, 4), new ItemStack(Items.TRIDENT),
            new ItemStack(Items.ELYTRA), new ItemStack(Items.SHULKER_BOX)
        };
        drop(level, pos, pool[RANDOM.nextInt(pool.length)]);
    }

    private static void mobWave(ServerLevel level, BlockPos pos) {
        String[] mobs = {
            "zombie", "skeleton", "spider", "creeper", "pillager", "witch",
            "husk", "stray", "cave_spider", "slime", "enderman", "vindicator",
            "evoker", "breeze", "bogged", "phantom"
        };
        int count = 2 + RANDOM.nextInt(5);
        for (int i = 0; i < count; i++) {
            spawn(level, mobs[RANDOM.nextInt(mobs.length)],
                    pos.offset(RANDOM.nextInt(9)-4, 1, RANDOM.nextInt(9)-4));
        }
    }

    private static void trap(ServerLevel level, Player player, BlockPos pos) {
        switch (RANDOM.nextInt(7)) {
            case 0 -> level.explode(null, pos.getX()+.5, pos.getY()+1, pos.getZ()+.5,
                    2.5F, Level.ExplosionInteraction.TNT);
            case 1 -> spawn(level, "creeper", pos.above());
            case 2 -> {
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2,0,-2), pos.offset(2,2,2))) {
                    if (level.getBlockState(p).isAir() && RANDOM.nextFloat() < .28f)
                        level.setBlock(p, Blocks.COBWEB.defaultBlockState(), 3);
                }
            }
            case 3 -> {
                spawn(level, "witch", pos.offset(2,1,0));
                spawn(level, "zombie", pos.offset(-2,1,0));
                spawn(level, "skeleton", pos.offset(0,1,2));
            }
            case 4 -> {
                spawn(level, "tnt", pos.above());
                spawn(level, "creeper", pos.offset(2,1,2));
            }
            case 5 -> {
                for (int i=0;i<4;i++) spawn(level, "silverfish",
                        pos.offset(RANDOM.nextInt(5)-2, 1, RANDOM.nextInt(5)-2));
            }
            default -> {
                spawn(level, "ravager", pos.offset(3,1,0));
                spawn(level, "pillager", pos.offset(-3,1,0));
            }
        }
    }

    private static void boss(ServerLevel level, BlockPos pos) {
        String[] bosses = {"wither", "warden", "ravager", "elder_guardian", "evoker", "ender_dragon"};
        spawn(level, bosses[RANDOM.nextInt(bosses.length)], pos.above());
    }

    private static void spawn(ServerLevel level, String id, BlockPos pos) {
        BuiltInRegistries.ENTITY_TYPE.get(Identifier.withDefaultNamespace(id))
                .ifPresent(reference -> reference.value().spawn(level, pos, EntitySpawnReason.TRIGGERED));
    }
}
