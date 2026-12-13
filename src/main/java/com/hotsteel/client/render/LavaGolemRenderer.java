package com.hotsteel.client.render;

import com.hotsteel.HotSteel;
import com.hotsteel.content.entity.LavaGolemEntity;

import com.hotsteel.client.model.CrucibleGolemModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders the Lava Golem as a molten crucible on walking struts. */
public class LavaGolemRenderer extends MobRenderer<LavaGolemEntity, CrucibleGolemModel> {

    public static final ResourceLocation TEXTURE = HotSteel.id("textures/entity/lava_golem.png");

    public LavaGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new CrucibleGolemModel(context.bakeLayer(CrucibleGolemModel.LAYER)), 0.7f);
    }

    @Override
    public ResourceLocation getTextureLocation(LavaGolemEntity entity) {
        return TEXTURE;
    }
}
