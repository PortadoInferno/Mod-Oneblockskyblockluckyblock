package com.afonso.luckyblockoneblock;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(LuckyBlockOneBlock.MOD_ID)
public final class LuckyBlockOneBlock {
    public static final String MOD_ID = "luckyblockoneblock";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredBlock<Block> LUCKY_BLOCK = BLOCKS.register("lucky_block",
            () -> new LuckyBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.8F).lightLevel(state -> 3)));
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
        // Do not dereference DeferredRegister holders here: registry binding happens later.
        LOGGER.info("LuckyBlock OneBlock initialization registered.");
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(net.minecraft.commands.Commands.literal("luckyblock")
                .then(net.minecraft.commands.Commands.literal("start").executes(context -> {
                    var source = context.getSource();
                    var level = source.getLevel();
                    var player = source.getPlayerOrException();
                    var playerBlock = net.minecraft.core.BlockPos.containing(player.position());
                    var center = new net.minecraft.core.BlockPos(playerBlock.getX(), 180, playerBlock.getZ());
                    for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
                        level.setBlock(center.offset(x, -1, z), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 3);
                        if (Math.abs(x) == 3 || Math.abs(z) == 3)
                            level.setBlock(center.offset(x, -2, z), net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState(), 3);
                    }
                    level.setBlock(center, LUCKY_BLOCK.get().defaultBlockState(), 3);
                    player.teleportTo(center.getX() + .5, center.getY() + 2, center.getZ() + .5);
                    source.sendSuccess(() -> Component.literal("LuckyBlock OneBlock iniciado! Parte o bloco amarelo para receber eventos."), false);
                    return 1;
                })));
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(LUCKY_BLOCK_ITEM.get());
    }
}
