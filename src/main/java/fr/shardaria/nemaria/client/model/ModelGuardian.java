package fr.shardaria.nemaria.client.model;

import fr.shardaria.nemaria.entities.EntityGuardian;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import fr.shardaria.nemaria.entities.EntityGuardian;

public class ModelGuardian extends ModelBase {

    private final ModelRenderer guardianBody;
    private final ModelRenderer guardianEye;
    private final ModelRenderer[] guardianSpines;
    private final ModelRenderer[] guardianTail;

    public ModelGuardian() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.guardianBody = new ModelRenderer(this);
        this.guardianBody.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.guardianBody.setTextureOffset(0, 0)
            .addBox(-6.0F, 10.0F, -8.0F, 12, 12, 16);
        this.guardianBody.setTextureOffset(0, 28)
            .addBox(-8.0F, 10.0F, -6.0F, 2, 12, 12);
        ModelRenderer rightSide = new ModelRenderer(this, 0, 28);
        rightSide.mirror = true;
        rightSide.addBox(6.0F, 10.0F, -6.0F, 2, 12, 12);
        this.guardianBody.addChild(rightSide);
        this.guardianBody.setTextureOffset(16, 40)
            .addBox(-6.0F, 8.0F, -6.0F, 12, 2, 12);
        this.guardianBody.setTextureOffset(16, 40)
            .addBox(-6.0F, 22.0F, -6.0F, 12, 2, 12);

        this.guardianEye = new ModelRenderer(this, 8, 0);
        this.guardianEye.addBox(-1.0F, 15.0F, 0.0F, 2, 2, 1);
        this.guardianBody.addChild(this.guardianEye);

        this.guardianSpines = new ModelRenderer[12];
        for (int i = 0; i < 12; i++) {
            this.guardianSpines[i] = new ModelRenderer(this, 0, 0);
            this.guardianSpines[i].addBox(-1.0F, -4.5F, -1.0F, 2, 9, 2);
            this.guardianBody.addChild(this.guardianSpines[i]);
        }

        this.guardianTail = new ModelRenderer[3];
        this.guardianTail[0] = new ModelRenderer(this, 40, 0);
        this.guardianTail[0].addBox(-2.0F, 14.0F, 7.0F, 4, 4, 8);
        this.guardianTail[1] = new ModelRenderer(this, 0, 54);
        this.guardianTail[1].addBox(0.0F, 14.0F, 0.0F, 3, 3, 7);
        this.guardianTail[2] = new ModelRenderer(this);
        this.guardianTail[2].setTextureOffset(41, 32)
            .addBox(0.0F, 14.0F, 0.0F, 2, 2, 6);
        this.guardianTail[2].setTextureOffset(25, 19)
            .addBox(1.0F, 10.5F, 3.0F, 1, 9, 9);
        this.guardianBody.addChild(this.guardianTail[0]);
        this.guardianTail[0].addChild(this.guardianTail[1]);
        this.guardianTail[1].addChild(this.guardianTail[2]);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scaleFactor, Entity entity) {
        EntityGuardian guardian = (EntityGuardian) entity;
        float partial = ageInTicks - guardian.ticksExisted;

        this.guardianBody.rotateAngleY = netHeadYaw * 0.017453292F;
        this.guardianBody.rotateAngleX = headPitch * 0.017453292F;

        float[] spineRotX = { 1.75F, 0.25F, 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, 1.25F, 0.75F, 0.0F, 0.0F };
        float[] spineRotY = { 0.0F, 0.0F, 0.0F, 0.0F, 0.25F, 1.75F, 1.25F, 0.75F, 0.0F, 0.0F, 0.0F, 0.0F };
        float[] spineRotZ = { 0.0F, 0.0F, 0.25F, 1.75F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.75F, 1.25F };
        float[] spineOffX = { 0.0F, 0.0F, 8.0F, -8.0F, -8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F, 8.0F, -8.0F };
        float[] spineOffY = { -8.0F, -8.0F, -8.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F };
        float[] spineOffZ = { 8.0F, -8.0F, 0.0F, 0.0F, -8.0F, -8.0F, 8.0F, 8.0F, 8.0F, -8.0F, 0.0F, 0.0F };

        float spikeExt = (1.0F - guardian.getSpikesAnimation(partial)) * 0.55F;
        for (int i = 0; i < 12; i++) {
            this.guardianSpines[i].rotateAngleX = (float) Math.PI * spineRotX[i];
            this.guardianSpines[i].rotateAngleY = (float) Math.PI * spineRotY[i];
            this.guardianSpines[i].rotateAngleZ = (float) Math.PI * spineRotZ[i];
            this.guardianSpines[i].rotationPointX = spineOffX[i]
                * (1.0F + MathHelper.cos(ageInTicks * 1.5F + i) * 0.01F - spikeExt);
            this.guardianSpines[i].rotationPointY = 16.0F
                + spineOffY[i] * (1.0F + MathHelper.cos(ageInTicks * 1.5F + i) * 0.01F - spikeExt);
            this.guardianSpines[i].rotationPointZ = spineOffZ[i]
                * (1.0F + MathHelper.cos(ageInTicks * 1.5F + i) * 0.01F - spikeExt);
        }

        this.guardianEye.rotationPointZ = -8.25F;
        Entity target = guardian.getTargetedEntity();
        if (target == null) {
            target = Minecraft.getMinecraft().renderViewEntity;
        }
        if (target != null) {
            Vec3 targetPos = Vec3.createVectorHelper(target.posX, target.posY + target.getEyeHeight(), target.posZ);
            Vec3 guardPos = Vec3
                .createVectorHelper(guardian.posX, guardian.posY + guardian.getEyeHeight(), guardian.posZ);
            double dy = targetPos.yCoord - guardPos.yCoord;
            this.guardianEye.rotationPointY = dy > 0.0D ? 0.0F : 1.0F;
            Vec3 look = guardian.getLook(0.0F);
            look = Vec3.createVectorHelper(look.xCoord, 0.0D, look.zCoord);
            Vec3 dir = Vec3
                .createVectorHelper(guardPos.xCoord - targetPos.xCoord, 0.0D, guardPos.zCoord - targetPos.zCoord)
                .normalize();
            double side = look.zCoord * dir.xCoord - look.xCoord * dir.zCoord;
            this.guardianEye.rotationPointX = (float) (MathHelper.sqrt_double(Math.abs(side)) * 2.0F
                * Math.signum(side));
        }
        this.guardianEye.showModel = true;

        float tailAnim = guardian.getTailAnimation(partial);
        this.guardianTail[0].rotateAngleY = MathHelper.sin(tailAnim) * (float) Math.PI * 0.05F;
        this.guardianTail[1].rotateAngleY = MathHelper.sin(tailAnim) * (float) Math.PI * 0.1F;
        this.guardianTail[1].rotationPointX = -1.5F;
        this.guardianTail[1].rotationPointY = 0.5F;
        this.guardianTail[1].rotationPointZ = 14.0F;
        this.guardianTail[2].rotateAngleY = MathHelper.sin(tailAnim) * (float) Math.PI * 0.15F;
        this.guardianTail[2].rotationPointX = 0.5F;
        this.guardianTail[2].rotationPointY = 0.5F;
        this.guardianTail[2].rotationPointZ = 6.0F;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
        float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        this.guardianBody.render(scale);
    }
}
