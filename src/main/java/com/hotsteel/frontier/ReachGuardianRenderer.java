package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public final class ReachGuardianRenderer extends MobRenderer<ReachGuardian,ReachGuardianModel> {
    private final ResourceLocation skin;
    public ReachGuardianRenderer(EntityRendererProvider.Context context,ReachRoute route) {
        super(context,new ReachGuardianModel(context.bakeLayer(ReachGuardianModel.key(route))),.61f);
        skin=HotSteel.id("textures/entity/reach_"+route.id+"_guardian.png");
    }
    @Override public ResourceLocation getTextureLocation(ReachGuardian entity) { return skin; }
    @Override protected void scale(ReachGuardian entity,PoseStack matrix,float delta) {
        float scale=entity.route==ReachRoute.HEART?1.2f:1.05f;
        matrix.scale(scale,scale,scale);
    }
}
