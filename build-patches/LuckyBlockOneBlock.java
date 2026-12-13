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
    private static final String STARTED_TAG = MOD_ID + ".oneblock_started";
    private static final int ISLAND_Y = 100;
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
        if (player.getTags().contains(STARTED_TAG)) return;

        BlockPos center = new BlockPos(0, ISLAND_Y, 0);
        // Classic YouTuber-style start: a tiny grass island suspended over an empty world.
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                level.setBlock(center.offset(x, -1, z), Blocks.DIRT.defaultBlockState(), 3);
                level.setBlock(center.offset(x, 0, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
            }
        }
        level.setBlock(center, LUCKY_BLOCK.get().defaultBlockState(), 3);
        level.setDefaultSpawnPos(center.above(2), 0.0F);
        player.addTag(STARTED_TAG);
        player.teleportTo(center.getX() + 0.5, center.getY() + 1.1, center.getZ() + 0.5);
        player.sendSystemMessage(Component.literal("§6§lLUCKY BLOCK ONEBLOCK §e— Parte o bloco central e descobre o que calha!"));
        LOGGER.info("Initialized OneBlock island for {}", player.getGameProfile().getName());
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("luckyblock")
                .then(net.minecraft.commands.Commands.literal("start").executes(context -> {
                    var source = context.getSource();
                    var level = source.getLevel();
                    var player = source.getPlayerOrException();
                    BlockPos center = new BlockPos(0, ISLAND_Y, 0);
                    for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
                        level.setBlock(center.offset(x, -1, z), Blocks.DIRT.defaultBlockState(), 3);
                        level.setBlock(center.offset(x, 0, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                    }
                    level.setBlock(center, LUCKY_BLOCK.get().defaultBlockState(), 3);
                    player.teleportTo(center.getX() + .5, center.getY() + 1.1, center.getZ() + .5);
                    player.addTag(STARTED_TAG);
                    source.sendSuccess(() -> Component.literal("LuckyBlock OneBlock iniciado! Parte o bloco amarelo no centro."), false);
                    return 1;
                })));
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(LUCKY_BLOCK_ITEM.get());
    }
}
