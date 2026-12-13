package com.hotsteel.content.item;

import com.hotsteel.logic.AdvancementHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import com.hotsteel.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 「焦痕残页」— a scorched fragment of the old forge-logs. Reading one recovers
 * the next eligible literary volume. Exploration and survey volumes are not page rewards.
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
        if (next == null) {
            String key = !ChronicleCodexItem.hasChapter(player, "chapter_5") ? "page_final_locked"
                : !ChronicleCodexItem.hasChapter(player, "chapter_7") ? "page_needs_journey"
                : "page_already_complete";
            player.displayClientMessage(
                Component.translatable("message.hotsteel." + key).withStyle(ChatFormatting.GOLD), false);
            return InteractionResultHolder.fail(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.fail(stack);
        AdvancementHelper.award(serverPlayer, next, "unlocked");
        // Resource packs/data packs can override advancements; do not charge unless the award worked.
        if (!ChronicleCodexItem.hasChapter(player, next)) return InteractionResultHolder.fail(stack);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            ModSounds.PAGE_SHAKE, SoundSource.PLAYERS, 1.0f, 0.8f);
        player.displayClientMessage(
            Component.translatable("message.hotsteel.page_recovered",
                Component.translatable("hotsteel.chronicle." + next + ".title"))
                .withStyle(ChatFormatting.GOLD), false);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.success(stack);
    }

    private static String nextLockedChapter(Player player) {
        for (String path : new String[] {"chapter_1", "chapter_2", "chapter_3", "chapter_4"}) {
            if (!ChronicleCodexItem.hasChapter(player,path)) return path;
        }
        if (ChronicleCodexItem.hasChapter(player,"chapter_5") && ChronicleCodexItem.hasChapter(player,"chapter_7")
                && !ChronicleCodexItem.hasChapter(player,"chapter_8")) return "chapter_8";
        return null;
    }
}
