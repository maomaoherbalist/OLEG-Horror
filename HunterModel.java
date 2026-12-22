package dev.oleg.mod.client;

import dev.oleg.mod.OlegMod;
import dev.oleg.mod.entity.HunterEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Tall, hunched, horned, with arms that almost reach the ground. */
public class HunterModel extends HierarchicalModel<HunterEntity> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(OlegMod.MOD_ID, "hunter"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public HunterModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3, -8, -3, 6, 8, 6), PartPose.offset(0, -5, -3));
        head.addOrReplaceChild("right_horn",
                CubeListBuilder.create().texOffs(24, 0).addBox(-0.5F, -5, -0.5F, 1, 5, 1),
                PartPose.offsetAndRotation(-2.5F, -7, 0, 0, 0, -0.5F));
        head.addOrReplaceChild("left_horn",
                CubeListBuilder.create().texOffs(24, 0).addBox(-0.5F, -5, -0.5F, 1, 5, 1),
                PartPose.offsetAndRotation(2.5F, -7, 0, 0, 0, 0.5F));
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 16).addBox(-4, 0, -2, 8, 14, 4),
                PartPose.offsetAndRotation(0, -5, -2, 0.25F, 0, 0));
        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(32, 16).addBox(-2, -1, -1, 2, 22, 2), PartPose.offset(-4, -3, -2));
        root.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(32, 16).mirror().addBox(0, -1, -1, 2, 22, 2), PartPose.offset(4, -3, -2));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(44, 16).addBox(-1.5F, 0, -1.5F, 3, 16, 3), PartPose.offset(-2, 8, 1));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(44, 16).mirror().addBox(-1.5F, 0, -1.5F, 3, 16, 3), PartPose.offset(2, 8, 1));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(HunterEntity entity, float limbSwing, float limbSwingAmount,
                          float age, float headYaw, float headPitch) {
        head.yRot = headYaw * Mth.DEG_TO_RAD;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        // Sudden head twitch every few seconds.
        head.zRot = age % 70 < 6 ? Mth.sin(age * 2.5F) * 0.5F : 0;

        float step = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
        rightLeg.xRot = step * 1.3F;
        leftLeg.xRot = -step * 1.3F;

        // Arms hang while idle and reach forward when chasing.
        float reach = entity.isAggressive() ? -1.3F : 0;
        float sway = Mth.sin(age * 0.08F) * 0.08F;
        float swipe = Mth.sin(attackTime * Mth.PI) * 1.2F;
        rightArm.xRot = reach - step * 0.6F + sway - swipe;
        leftArm.xRot = reach + step * 0.6F - sway - swipe;
    }
}
