package com.hotsteel.finale;

import com.hotsteel.HotSteel;
import com.hotsteel.archive.ArchiveChartPayload;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.entries.LootItem;

public final class WayfarerLedger extends Item {
    public static final Item ITEM=Registry.register(BuiltInRegistries.ITEM,HotSteel.id("wayfarer_ledger"),new WayfarerLedger());
    private WayfarerLedger(){super(new Properties().stacksTo(1).fireResistant());}
    public static void init(){
        LootTableEvents.MODIFY.register((key,table,source,registries)->{
            if(source.isBuiltin()&&key.equals(BuiltInLootTables.RUINED_PORTAL))
                table.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ITEM)));
        });
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player reader,InteractionHand hand){
        if(reader instanceof ServerPlayer p) ArchiveChartPayload.sendBook(p,java.util.List.of(
            LastBell.text("ledger_1"),LastBell.text("ledger_2"),LastBell.text("ledger_3"),
            LastBell.text("ledger_4"),LastBell.text("ledger_5"),LastBell.text("ledger_6")));
        return InteractionResultHolder.success(reader.getItemInHand(hand));
    }
}
