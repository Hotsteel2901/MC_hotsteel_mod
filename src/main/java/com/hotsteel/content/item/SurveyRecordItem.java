package com.hotsteel.content.item;

import com.hotsteel.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** A reusable field record: read it before deciding whether to fuse it into a relay. */
public final class SurveyRecordItem extends Item {
    private final String record;

    public SurveyRecordItem(String record) {
        super(new Item.Properties().fireResistant().rarity(Rarity.RARE));
        this.record = record;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var held = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(held);
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("record.hotsteel."+record),false);
            level.playSound(null,player.blockPosition(),ModSounds.FORGE_LEGACY,SoundSource.PLAYERS,.35f,1.2f);
            player.getCooldowns().addCooldown(this,20);
        }
        return InteractionResultHolder.success(held);
    }
}
