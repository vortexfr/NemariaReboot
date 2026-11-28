package fr.shardaria.nemaria.client.model;

import fr.shardaria.nemaria.entities.EntityCreaking;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/**
 * Tall asymmetrical tree-like model for The Creaking (64x64 texture).
 */
public class ModelCreaking extends ModelBase {

    private final ModelRenderer head;
    private final ModelRenderer body;
    private final ModelRenderer rightArm;
    private final ModelRenderer leftArm;
    private final ModelRenderer rightLeg;
    private final ModelRenderer leftLeg;

    public ModelCreaking() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.head = new ModelRenderer(this, 0, 0);
        this.head.addBox(-3.0F, -10.0F, -3.0F, 6, 10, 6);
        this.head.setRotationPoint(0.0F, -12.0F, 0.0F);
        this.head.rotateAngleZ = -0.08F;

        this.body = new ModelRenderer(this, 0, 16);
        this.body.addBox(-4.5F, 0.0F, -2.5F, 9, 14, 5);
        this.body.setRotationPoint(0.0F, -12.0F, 0.0F);

        this.rightArm = new ModelRenderer(this, 28, 16);
        this.rightArm.addBox(-3.0F, -2.0F, -1.5F, 3, 20, 3);
        this.rightArm.setRotationPoint(-4.5F, -10.0F, 0.0F);

        this.leftArm = new ModelRenderer(this, 30, 40);
        this.leftArm.addBox(0.0F, -2.0F, -1.5F, 3, 18, 3);
        this.leftArm.setRotationPoint(4.5F, -10.0F, 0.0F);

        this.rightLeg = new ModelRenderer(this, 0, 36);
        this.rightLeg.addBox(-1.5F, 0.0F, -1.5F, 3, 18, 3);
        this.rightLeg.setRotationPoint(-2.5F, 2.0F, 0.0F);

        this.leftLeg = new ModelRenderer(this, 44, 40);
        this.leftLeg.addBox(-1.5F, 0.0F, -1.5F, 3, 18, 3);
        this.leftLeg.setRotationPoint(2.5F, 2.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.head.render(scale);
        this.body.render(scale);
        this.rightArm.render(scale);
        this.leftArm.render(scale);
        this.rightLeg.render(scale);
        this.leftLeg.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, Entity entity) {
        this.head.rotateAngleY = netHeadYaw * 0.017453292F;
        this.head.rotateAngleX = headPitch * 0.017453292F;

        if (entity instanceof EntityCreaking && ((EntityCreaking) entity).isFrozen()) {
            return;
        }

        this.rightArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.leftArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.rightLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
        this.leftLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.2F * limbSwingAmount;
    }
}
