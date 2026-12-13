package com.afonso.luckyblockoneblock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class LuckyBlock extends Block {
    public LuckyBlock(Properties properties) { super(properties); }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              net.minecraft.world.level.block.entity.BlockEntity blockEntity,
                              ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
        if (level.isClientSide() || !(level instanceof ServerLevel server)) return;
        server.setBlock(pos, defaultBlockState(), 3);
        LuckyEvents.trigger(server, player, pos);
    }
}
