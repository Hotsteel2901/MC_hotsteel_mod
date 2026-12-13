package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ReachBlocks {
    private ReachBlocks() {}
    public static final Block WAYSTONE=decor("reach_waystone",2.4f,9);
    public static final Block REED_TILE=decor("reed_tile",1.8f,0);
    public static final Block GLASS_TILE=decor("glass_tile",2.2f,4);
    public static final Block FROST_TILE=decor("frost_tile",2,1);
    public static final Block IRON_TILE=decor("iron_tile",3.3f,0);
    public static final Block HEART_TILE=decor("heart_tile",4.2f,7);
    public static final Block CHANNEL_LAMP=decor("channel_lamp",1.3f,13);
    public static final Block CONSOLE=Registry.register(BuiltInRegistries.BLOCK,HotSteel.id("reach_console"),
        new ReachConsoleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN)
            .strength(-1,3600000).lightLevel(s->7).noOcclusion()));
    public static final BlockEntityType<ReachConsoleEntity> CONSOLE_ENTITY=Registry.register(
        BuiltInRegistries.BLOCK_ENTITY_TYPE,HotSteel.id("reach_console"),
        BlockEntityType.Builder.of(ReachConsoleEntity::new,CONSOLE).build(null));

    private static Block decor(String id,float strength,int light) {
        var loc=HotSteel.id(id);
        var block=Registry.register(BuiltInRegistries.BLOCK,loc,new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_DEEPSLATE)
            .strength(strength,7).lightLevel(p->light)));
        Registry.register(BuiltInRegistries.ITEM,loc,new BlockItem(block,new Item.Properties().fireResistant()));
        return block;
    }
    public static Block surface(ReachRoute route) {
        return switch(route) {
            case REED -> REED_TILE; case GLASS -> GLASS_TILE; case FROST -> FROST_TILE;
            case IRON -> IRON_TILE; case HEART -> HEART_TILE;
        };
    }
    public static void init() {}
}
