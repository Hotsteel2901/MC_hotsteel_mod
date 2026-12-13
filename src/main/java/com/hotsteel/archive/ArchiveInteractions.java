package com.hotsteel.archive;

import com.hotsteel.frontier.ReachBlocks;
import com.hotsteel.frontier.ReachConsoleEntity;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

/** Vanilla normally sends sneak + a held item past the block's own use handler. */
public final class ArchiveInteractions {
    private ArchiveInteractions() {}
    public static void init() {
        UseBlockCallback.EVENT.register((player,level,hand,hit)->{
            if (player.isSpectator() || !player.isShiftKeyDown() || hand!=InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            var at=hit.getBlockPos();
            if (!level.getBlockState(at).is(ReachBlocks.CONSOLE)) return InteractionResult.PASS;
            if (player instanceof ServerPlayer p && level.getBlockEntity(at) instanceof ReachConsoleEntity c) c.use(p);
            return InteractionResult.SUCCESS;
        });
    }
}
