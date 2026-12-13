package com.afonso.luckyblockoneblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import java.util.Random;

/** Weighted event table for the classic Lucky Block experience. */
public final class LuckyEvents {
    private static final Random RANDOM = new Random();
    private LuckyEvents() {}

    public static void trigger(ServerLevel level, Player player, BlockPos pos) {
        int roll = RANDOM.nextInt(100);
        if (roll < 40) loot(level, pos);
        else if (roll < 60) mobWave(level, pos);
        else if (roll < 84) trap(level, player, pos);
        else if (roll < 97) rareLoot(level, pos);
        else boss(level, pos);
    }

    private static void drop(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, pos.getX() + .5, pos.getY() + 1.0, pos.getZ() + .5, stack);
        level.addFreshEntity(item);
    }

    private static void loot(ServerLevel level, BlockPos pos) {
        ItemStack[] pool = {new ItemStack(Items.OAK_PLANKS, 8), new ItemStack(Items.COOKED_BEEF, 6),
                new ItemStack(Items.IRON_INGOT, 4), new ItemStack(Items.ARROW, 16),
                new ItemStack(Items.GOLD_INGOT, 3), new ItemStack(Items.EXPERIENCE_BOTTLE, 5),
                new ItemStack(Items.OBSIDIAN, 4), new ItemStack(Items.EMERALD, 2)};
        drop(level, pos, pool[RANDOM.nextInt(pool.length)]);
    }

    private static void rareLoot(ServerLevel level, BlockPos pos) {
        ItemStack[] pool = {new ItemStack(Items.DIAMOND, 3), new ItemStack(Items.GOLDEN_APPLE, 2),
                new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), new ItemStack(Items.NETHERITE_INGOT),
                new ItemStack(Items.TOTEM_OF_UNDYING), new ItemStack(Items.DIAMOND_BLOCK)};
        drop(level, pos, pool[RANDOM.nextInt(pool.length)]);
    }

    private static EntityType<?> entityType(String id) {
        return BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.withDefaultNamespace(id));
    }

    private static void mobWave(ServerLevel level, BlockPos pos) {
        String[] mobs = {"zombie", "skeleton", "spider", "creeper", "pillager"};
        int count = 2 + RANDOM.nextInt(4);
        for (int i = 0; i < count; i++) {
            spawn(level, mobs[RANDOM.nextInt(mobs.length)],
                    pos.offset(RANDOM.nextInt(7)-3, 1, RANDOM.nextInt(7)-3));
        }
    }

    private static void trap(ServerLevel level, Player player, BlockPos pos) {
        switch (RANDOM.nextInt(4)) {
            case 0 -> level.explode(null, pos.getX()+.5, pos.getY()+1, pos.getZ()+.5,
                    2.0F, Level.ExplosionInteraction.TNT);
            case 1 -> spawn(level, "creeper", pos.above());
            case 2 -> {
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1,0,-1), pos.offset(1,1,1))) {
                    if (level.getBlockState(p).isAir() && RANDOM.nextFloat() < .35f)
                        level.setBlock(p, net.minecraft.world.level.block.Blocks.COBWEB.defaultBlockState(), 3);
                }
            }
            default -> {
                spawn(level, "witch", pos.offset(2,1,0));
                spawn(level, "zombie", pos.offset(-2,1,0));
            }
        }
    }

    private static void boss(ServerLevel level, BlockPos pos) {
        String[] bosses = {"wither", "warden", "ravager", "elder_guardian"};
        spawn(level, bosses[RANDOM.nextInt(bosses.length)], pos.above());
    }

    private static void spawn(ServerLevel level, String id, BlockPos pos) {
        Entity entity = entityType(id).spawn(level, pos, EntitySpawnReason.TRIGGERED);
        // EntityType.spawn performs initialization and insertion into the level.
    }
}
