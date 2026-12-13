package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.PathfinderMob;

public final class ReachFaunaRenderer<T extends PathfinderMob> extends MobRenderer<T,ReachFaunaModel<T>> {
    private final ResourceLocation skin;
    public ReachFaunaRenderer(EntityRendererProvider.Context context,boolean coil) {
        super(context,new ReachFaunaModel<>(context.bakeLayer(ReachFaunaModel.key(coil))),.43f);
        skin=HotSteel.id("textures/entity/"+(coil?"reach_skittercoil":"reach_lamplighter")+".png");
    }
    @Override public ResourceLocation getTextureLocation(T mob) { return skin; }
}
