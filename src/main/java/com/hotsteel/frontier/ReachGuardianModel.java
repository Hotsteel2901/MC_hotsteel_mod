package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public final class ReachGuardianModel extends HierarchicalModel<ReachGuardian> {
    private final ModelPart root, torso, eye, left, right;
    public ReachGuardianModel(ModelPart root) {
        this.root=root; torso=root.getChild("torso"); eye=torso.getChild("mask");
        left=root.getChild("left"); right=root.getChild("right");
    }
    public static ModelLayerLocation key(ReachRoute route) {
        return new ModelLayerLocation(HotSteel.id(route.id+"_guardian"),"reach");
    }
    public static LayerDefinition bake(ReachRoute route) {
        var m=new MeshDefinition(); var r=m.getRoot();
        var body=r.addOrReplaceChild("torso",CubeListBuilder.create().texOffs(0,0)
            .addBox(-5,-13,-4,10,14,8)
            .texOffs(40,0).addBox(-2.5f,-9,-5,5,5,2),PartPose.offset(0,12,0));
        body.addOrReplaceChild("mask",CubeListBuilder.create().texOffs(0,25)
            .addBox(-3.5f,-6,-3.5f,7,7,7),PartPose.offset(0,-12,-1));
        r.addOrReplaceChild("left",CubeListBuilder.create().texOffs(0,42)
            .addBox(-1.5f,0,-1.5f,3,12,3),PartPose.offset(3,12,0));
        r.addOrReplaceChild("right",CubeListBuilder.create().texOffs(0,42)
            .addBox(-1.5f,0,-1.5f,3,12,3),PartPose.offset(-3,12,0));
        for (int i:new int[]{-1,1}) switch(route) {
            case REED -> body.addOrReplaceChild("reed"+i,CubeListBuilder.create().texOffs(30,25)
                    .addBox(0,-14,-1,2,21,2)
                    .texOffs(45,25).addBox(-1,-15,-2,4,4,4),PartPose.offsetAndRotation(i*6,-4,1,0,0,i*.37f));
            case GLASS -> body.addOrReplaceChild("glass"+i,CubeListBuilder.create().texOffs(30,25)
                    .addBox(-2,-6,-4,4,12,8),PartPose.offsetAndRotation(i*7,-5,1,0,i*.4f,i*.24f));
            case FROST -> body.addOrReplaceChild("frost"+i,CubeListBuilder.create().texOffs(30,25)
                    .addBox(-3,-3,-4,6,7,8)
                    .texOffs(0,58).addBox(-1,-8,-1,2,8,2),PartPose.offset(i*6,-7,0));
            case IRON -> body.addOrReplaceChild("iron"+i,CubeListBuilder.create().texOffs(30,25)
                    .addBox(-4,-4,-4,8,17,8)
                    .texOffs(8,58).addBox(-3,11,-5,6,4,8),PartPose.offset(i*8,-9,0));
            case HEART -> body.addOrReplaceChild("heart"+i,CubeListBuilder.create().texOffs(30,25)
                    .addBox(-2,-13,-2,4,20,4)
                    .texOffs(0,58).addBox(-1,-15,-6,2,3,12),PartPose.offsetAndRotation(i*8,-5,0,0,0,i*.38f));
        }
        return LayerDefinition.create(m,96,96);
    }
    @Override public ModelPart root() {return root;}

    @Override public void setupAnim(ReachGuardian who,float step,float stride,float age,float yaw,float pitch) {
        eye.yRot=yaw*Mth.DEG_TO_RAD; eye.xRot=pitch*Mth.DEG_TO_RAD;
        float warning=who.warning()>0?1f:0f;
        left.xRot=Mth.cos(step*.61f)*stride*.75f;
        right.xRot=-left.xRot;
        torso.zRot=Mth.sin(step*.61f)*stride*.10f;
        torso.xRot=warning*.24f;
        torso.y=12f + warning*Mth.sin(age*.66f)*.75f;
    }
}
