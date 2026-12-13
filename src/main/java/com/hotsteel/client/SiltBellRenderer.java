package com.hotsteel.client;

import com.hotsteel.HotSteel;
import com.hotsteel.kiln.SiltBell;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class SiltBellRenderer extends MobRenderer<SiltBell,SiltBellRenderer.Model> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(HotSteel.id("silt_bell"),"kiln");
    public SiltBellRenderer(EntityRendererProvider.Context context) {
        super(context,new Model(context.bakeLayer(LAYER)),1.2f);
    }
    @Override public ResourceLocation getTextureLocation(SiltBell entity) {
        return HotSteel.id("textures/entity/silt_bell_"+entity.stage()+".png");
    }
    public static LayerDefinition bake(){
        var mesh=new MeshDefinition();
        var r=mesh.getRoot();
        var foot=r.addOrReplaceChild("foot",CubeListBuilder.create().texOffs(0,0)
            .addBox(-16,-5,-16,32,5,32)
            .texOffs(0,38).addBox(-11,-13,-11,22,8,22),PartPose.offset(0,24,0));
        var torso=r.addOrReplaceChild("bell",CubeListBuilder.create().texOffs(0,72)
            .addBox(-16,-12,-16,32,11,32)
            .texOffs(0,117).addBox(-12,-26,-12,24,14,24)
            .texOffs(0,159).addBox(-7,-35,-7,14,9,14)
            .texOffs(62,159).addBox(-3.5f,-39,-3.5f,7,4,7),PartPose.offset(0,10,0));
        for(int side:new int[]{-1,1}) {
            torso.addOrReplaceChild("cheek"+side,CubeListBuilder.create().texOffs(0,197)
                .addBox(-5,-25,-5,10,25,10).texOffs(46,197).addBox(-4,-28,-4,8,3,8),
                PartPose.offsetAndRotation(side*14,-2,-12,0,0,side*.23f));
            foot.addOrReplaceChild("anchor"+side,CubeListBuilder.create().texOffs(60,197).addBox(-3,-11,-14,6,11,28),
                PartPose.offset(side*14,0,0));
        }
        r.addOrReplaceChild("clapper",CubeListBuilder.create().texOffs(0,235).addBox(-2,-8,-2,4,17,4)
            .texOffs(25,235).addBox(-5,3,-5,10,7,10),PartPose.offset(0,4,0));
        return LayerDefinition.create(mesh,128,256);
    }
    static final class Model extends HierarchicalModel<SiltBell> {
        private final ModelPart root,bell,clapper,left,right;
        Model(ModelPart root) {
            this.root=root;bell=root.getChild("bell");clapper=root.getChild("clapper");
            left=bell.getChild("cheek-1");right=bell.getChild("cheek1");
        }
        @Override public ModelPart root(){return root;}
        @Override public void setupAnim(SiltBell entity,float swing,float amount,float age,float headYaw,float pitch){
            float wind=entity.warning()>0?1f:0f, stage=entity.stage()-1;
            float shake=Mth.sin(age*(.11f+wind*.49f));
            bell.y=8-stage*.85f+shake*(.45f+wind*.72f);bell.zRot=shake*(.02f+wind*.095f);
            clapper.zRot=-shake*(.1f+wind*.32f);clapper.y=4-stage*.6f;
            left.zRot=-.23f-.12f*stage-wind*.22f;right.zRot=-left.zRot;
        }
    }
}
