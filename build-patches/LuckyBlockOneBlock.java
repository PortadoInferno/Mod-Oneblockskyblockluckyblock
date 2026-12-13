package com.afonso.luckyblockoneblock;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(LuckyBlockOneBlock.MOD_ID)
public final class LuckyBlockOneBlock {
    public static final String MOD_ID = "luckyblockoneblock";
    private static final BlockPos ONEBLOCK_POS = new BlockPos(0, 100, 0);
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredBlock<Block> LUCKY_BLOCK = BLOCKS.registerBlock("lucky_block", LuckyBlock::new,
            properties -> properties.mapColor(MapColor.COLOR_YELLOW).strength(0.8F).lightLevel(state -> 3));
    public static final DeferredItem<BlockItem> LUCKY_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("lucky_block", LUCKY_BLOCK);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.luckyblockoneblock"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> LUCKY_BLOCK_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> output.accept(LUCKY_BLOCK_ITEM.get()))
            .build());

    public LuckyBlockOneBlock(IEventBus modBus, ModContainer container) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(this::addCreative);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLogin);
        LOGGER.info("LuckyBlock OneBlock initialized.");
    }

    private void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level)) return;

        // Only one block exists at the start: no dirt, grass platform, or surrounding island.
        // This runs only when the OneBlock position has not already been initialized.
        if (level.getBlockState(ONEBLOCK_POS).isAir()) {
            level.setBlock(ONEBLOCK_POS, LUCKY_BLOCK.get().defaultBlockState(), 3);
            LOGGER.info("Placed the initial single Lucky Block at {}.", ONEBLOCK_POS);
        }
        player.teleportTo(ONEBLOCK_POS.getX() + 0.5, ONEBLOCK_POS.getY() + 1.15, ONEBLOCK_POS.getZ() + 0.5);
        player.fallDistance = 0;
        player.sendSystemMessage(Component.literal("§6§lLUCKY BLOCK ONEBLOCK §e— Parte o único bloco e enfrenta o que sair!"));
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("luckyblock")
                .then(net.minecraft.commands.Commands.literal("start").executes(context -> {
                    var source = context.getSource();
                    var level = source.getLevel();
                    var player = source.getPlayerOrException();
                    if (level.getBlockState(ONEBLOCK_POS).isAir()) {
                        level.setBlock(ONEBLOCK_POS, LUCKY_BLOCK.get().defaultBlockState(), 3);
                    }
                    player.teleportTo(ONEBLOCK_POS.getX() + .5, ONEBLOCK_POS.getY() + 1.15, ONEBLOCK_POS.getZ() + .5);
                    player.fallDistance = 0;
                    source.sendSuccess(() -> Component.literal("OneBlock iniciado: existe apenas um Lucky Block."), false);
                    return 1;
                })));
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(LUCKY_BLOCK_ITEM.get());
    }
}
