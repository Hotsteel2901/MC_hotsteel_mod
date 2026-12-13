package com.hotsteel.client.model;

import com.hotsteel.HotSteel;
import com.hotsteel.content.entity.FireWraithEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

/** Fire Wraith: a pierced furnace mask encircled by a broken iron gyroscope. */
public final class FoundrySpiritModel extends HierarchicalModel<FireWraithEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(HotSteel.id("fire_wraith"), "main");
    private final ModelPart root;
    private final ModelPart mask;
    private final ModelPart[] rings = new ModelPart[6];

    public FoundrySpiritModel(ModelPart root) {
        this.root=root;
        this.mask=root.getChild("mask");
        for (int i=0;i<rings.length;i++) rings[i]=root.getChild("ring_"+i);
    }

    public static LayerDefinition createLayer() {
        var mesh=new MeshDefinition();
        var root=mesh.getRoot();
        root.addOrReplaceChild("mask", CubeListBuilder.create().texOffs(0,0)
            .addBox(-4,-5,-3,8,9,6)
            .texOffs(32,0).addBox(-2,-3,-4,4,6,1),PartPose.offset(0,6,0));
        for (int i=0;i<6;i++) {
            root.addOrReplaceChild("ring_"+i,CubeListBuilder.create()
                .texOffs(0,16).addBox(-1.5f,-4,-1.5f,3,8,3)
                .texOffs(16,16).addBox(-2.5f,-5,-.5f,5,2,1),PartPose.ZERO);
        }
        return LayerDefinition.create(mesh,64,64);
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(FireWraithEntity who,float step,float stride,float age,float yaw,float pitch) {
        float charged=who.isOnFire()?1f:0f;
        mask.xRot=pitch*Mth.DEG_TO_RAD;
        mask.yRot=yaw*Mth.DEG_TO_RAD;
        mask.y=6f+Mth.sin(age*.13f)*1.3f;
        for (int i=0;i<rings.length;i++) {
            float theta=age*(.09f+charged*.03f)+(float)Math.PI/3*i;
            float r=7f+charged;
            var p=rings[i];
            p.x=Mth.cos(theta)*r;
            p.z=Mth.sin(theta)*r;
            p.y=12f+Mth.sin(theta*2)*3f-(i%2)*4f;
            p.yRot=-theta;
            p.zRot=.3f+Mth.cos(theta)*.4f;
        }
    }
}
