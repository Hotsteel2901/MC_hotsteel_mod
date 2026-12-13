package com.hotsteel.client.render;

import com.hotsteel.HotSteel;
import com.hotsteel.content.entity.FireWraithEntity;

import com.hotsteel.client.model.FoundrySpiritModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renders the Fire Wraith with its animated foundry gyroscope. */
public class FireWraithRenderer extends MobRenderer<FireWraithEntity, FoundrySpiritModel> {

    public static final ResourceLocation TEXTURE = HotSteel.id("textures/entity/fire_wraith.png");

    public FireWraithRenderer(EntityRendererProvider.Context context) {
        super(context, new FoundrySpiritModel(context.bakeLayer(FoundrySpiritModel.LAYER)), 0.5f);
    }

    @Override
    public ResourceLocation getTextureLocation(FireWraithEntity entity) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(FireWraithEntity entity, net.minecraft.core.BlockPos pos) {
        return 15;
    }
}
