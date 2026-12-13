package com.afonso.luckyblockoneblock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class LuckyBlock extends Block {
    public LuckyBlock(Properties properties) { super(properties); }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state,
                              BlockEntity blockEntity, ItemStack destroyedWith) {
        // Keep the generator alive even when its own random event explodes at this position.
        LuckyEvents.trigger(level, player, pos);
        level.setBlock(pos, defaultBlockState(), 3);
    }
}
