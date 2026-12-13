package com.hotsteel.frontier;

import com.hotsteel.HotSteel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;

public final class ReachFaunaModel<T extends PathfinderMob> extends HierarchicalModel<T> {
    private final ModelPart root,hip,left,right;
    public ReachFaunaModel(ModelPart root) {
        this.root=root; hip=root.getChild("hip"); left=root.getChild("left"); right=root.getChild("right");
    }
    public static ModelLayerLocation key(boolean coil) {
        return new ModelLayerLocation(HotSteel.id(coil?"reach_skittercoil":"reach_lamplighter"),"reach");
    }
    public static LayerDefinition bake(boolean coil) {
        var m=new MeshDefinition(); var r=m.getRoot();
        var hip=r.addOrReplaceChild("hip",CubeListBuilder.create().texOffs(0,0)
            .addBox(-4,-4,-5,8,7,10),PartPose.offset(0,coil?18:16,0));
        if (coil) {
            hip.addOrReplaceChild("coil",CubeListBuilder.create().texOffs(0,19).addBox(-5,-4,-4,10,2,8)
                .texOffs(26,30).addBox(-2,-7,0,4,4,6),PartPose.offset(0,-3,2));
        } else {
            hip.addOrReplaceChild("lamp",CubeListBuilder.create().texOffs(0,19).addBox(-3,-6,-3,6,7,6)
                .texOffs(26,30).addBox(-1,-9,-1,2,3,2),PartPose.offset(0,-4,0));
        }
        for (int side:new int[]{-1,1}) {
            var feet=CubeListBuilder.create().texOffs(0,43)
                .addBox(-1,0,-1,2,6,2).addBox(-1,0,4,2,6,2);
            r.addOrReplaceChild(side==-1?"left":"right",feet,PartPose.offset(side*3,18,-2));
        }
        return LayerDefinition.create(m,64,64);
    }
    @Override public ModelPart root() { return root; }
    @Override public void setupAnim(T e,float phase,float speed,float age,float yaw,float pitch) {
        left.xRot=Mth.cos(phase*.78f)*speed; right.xRot=-left.xRot;
        hip.xRot=Mth.sin(age*.22f)*.055f;
        hip.yRot=yaw*Mth.DEG_TO_RAD*.35f;
    }
}
