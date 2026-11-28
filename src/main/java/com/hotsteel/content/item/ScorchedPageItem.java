package com.hotsteel.content.item;

import com.hotsteel.logic.AdvancementHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 「焦痕残页」— a scorched fragment of the old forge-logs. Reading one recovers
 * the next unrecovered chapter of the 8-volume chronicle (all chapters except
 * Volume V, which must be claimed from the Ancient Forgeborn).
 */
public class ScorchedPageItem extends Item {

    public ScorchedPageItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        String next = nextLockedChapter(player);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 0.8f);
        if (next == null) {
            boolean bossChapterLocked = !ChronicleCodexItem.hasChapter(player, "chapter_5");
            player.displayClientMessage(
                Component.translatable(bossChapterLocked
                    ? "message.hotsteel.page_final_locked"
                    : "message.hotsteel.page_already_complete").withStyle(ChatFormatting.GOLD), false);
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            AdvancementHelper.award(serverPlayer, next, "unlocked");
            player.displayClientMessage(
                Component.translatable("message.hotsteel.page_recovered",
                    Component.translatable("hotsteel.chronicle." + next + ".title"))
                    .withStyle(ChatFormatting.GOLD), false);
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.success(stack);
    }

    private static String nextLockedChapter(Player player) {
        for (String path : ChronicleCodexItem.CHAPTER_PATHS) {
            // Volume V is the boss trophy; all other volumes can be recovered from scorched pages.
            if ("chapter_5".equals(path)) {
                continue;
            }
            if (!ChronicleCodexItem.hasChapter(player, path)) {
                return path;
            }
        }
        return null;
    }
}
