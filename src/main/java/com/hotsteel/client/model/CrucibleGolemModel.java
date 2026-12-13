package com.hotsteel.client.model;

import com.hotsteel.HotSteel;
import com.hotsteel.content.entity.LavaGolemEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

/** Lava Golem: a mobile crucible with bellows, stilt legs and cast-metal hands. */
public final class CrucibleGolemModel extends HierarchicalModel<LavaGolemEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(HotSteel.id("lava_golem"), "main");
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart[] arms = new ModelPart[2];
    private final ModelPart[] legs = new ModelPart[2];

    public CrucibleGolemModel(ModelPart root) {
        this.root=root;
        this.body=root.getChild("crucible");
        this.head=body.getChild("mask");
        for (int i=0;i<2;i++) {
            arms[i]=body.getChild("piston_"+i);
            legs[i]=root.getChild("strut_"+i);
        }
    }

    public static LayerDefinition createLayer() {
        var mesh=new MeshDefinition();
        var root=mesh.getRoot();
        var body=root.addOrReplaceChild("crucible",CubeListBuilder.create()
            .texOffs(0,0).addBox(-8,-11,-5,16,12,10)
            .texOffs(0,24).addBox(-10,-13,-6,20,3,12)
            .texOffs(64,0).addBox(-4,-9,-6,8,8,2),PartPose.offset(0,2,0));
        body.addOrReplaceChild("mask",CubeListBuilder.create()
            .texOffs(0,44).addBox(-4,-6,-4,8,7,8)
            .texOffs(60,29).addBox(-3,-3,-5,6,2,1),PartPose.offset(0,-12,-3));
        for (int i=0;i<2;i++) {
            int s=i==0?-1:1;
            body.addOrReplaceChild("piston_"+i,CubeListBuilder.create()
                .texOffs(40,45).addBox(-3,-3,-3,6,5,6)
                .texOffs(67,45).addBox(-2,2,-2,4,12,4)
                .texOffs(89,45).addBox(-3,11,-4,6,7,8),PartPose.offset(s*10,-7,0));
            root.addOrReplaceChild("strut_"+i,CubeListBuilder.create()
                .texOffs(0,66).addBox(-2,0,-2,4,18,4)
                .texOffs(25,66).addBox(-3,17,-5,6,4,8),PartPose.offset(s*5,3,0));
        }
        return LayerDefinition.create(mesh,128,128);
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(LavaGolemEntity who,float step,float stride,float age,float yaw,float pitch) {
        head.xRot=pitch*Mth.DEG_TO_RAD;
        head.yRot=yaw*Mth.DEG_TO_RAD;
        float leg=Mth.cos(step*.68f)*1.06f*stride;
        body.zRot=leg*.12f;
        legs[0].xRot=leg;
        legs[1].xRot=-leg;
        int attack=who.getAttackAnimationTick();
        float swing=attack>0?-Mth.sin(attack*(float)Math.PI/10f)*1.9f:0f;
        arms[0].xRot=attack>0?swing:-leg*.5f;
        arms[1].xRot=attack>0?swing:leg*.5f;
    }
}
