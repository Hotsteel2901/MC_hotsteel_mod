package com.hotsteel.content.item;

import com.hotsteel.HotSteel;
import com.hotsteel.lore.Chronicle;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/**
 * 「热钢手册」— the in-game ten-volume chronicle of the Molten Age.
 */
public class ChronicleCodexItem extends Item {

    public static final String[] CHAPTER_PATHS = Chronicle.CHAPTER_PATHS;

    public ChronicleCodexItem(Properties properties) {
        super(properties.rarity(Rarity.RARE).stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            Chronicle.openScreen(player);
            return InteractionResultHolder.success(stack);
        }
        int unlocked = 0;
        for (String path : CHAPTER_PATHS) {
            if (hasChapter(player, path)) {
                unlocked++;
            }
        }
        player.displayClientMessage(
            Component.translatable("message.hotsteel.codex_progress", unlocked, CHAPTER_PATHS.length),
            false);
        return InteractionResultHolder.success(stack);
    }

    public static boolean hasChapter(Player player, String path) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        MinecraftServer server = serverPlayer.serverLevel().getServer();
        AdvancementHolder holder = server.getAdvancements().get(HotSteel.id(path));
        return holder != null && serverPlayer.getAdvancements().getOrStartProgress(holder).isDone();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
