package com.hotsteel.archive;

import com.hotsteel.HotSteel;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public final class ArchiveItems {
    public static final Item CHART=Registry.register(BuiltInRegistries.ITEM,HotSteel.id("archive_chart"),new ArchiveChartItem(false));
    public static final Item LENS=Registry.register(BuiltInRegistries.ITEM,HotSteel.id("archive_lens"),new ArchiveChartItem(true));
    private ArchiveItems() {}
    public static void init() {}
}
