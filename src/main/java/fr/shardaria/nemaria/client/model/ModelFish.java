package fr.shardaria.nemaria.client.model;

import fr.shardaria.nemaria.entities.EntityFishBase;
import fr.shardaria.nemaria.entities.EntityPufferfish;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public class ModelFish extends ModelBase {

    public enum Kind {
        COD, SALMON, PUFFERFISH, TROPICAL
    }

    private final Kind kind;
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer finTop;
    private final ModelRenderer finLeft;
    private final ModelRenderer finRight;
    private final ModelRenderer puffLarge;

    public ModelFish(Kind kind) {
        this.kind = kind;
        this.textureWidth = 32;
        this.textureHeight = 32;

        if (kind == Kind.COD) {
            this.body = new ModelRenderer(this, 0, 0);
            this.body.addBox(-1.0F, -2.0F, 0.0F, 2, 4, 7);
            this.body.setRotationPoint(0.0F, 22.0F, 0.0F);
            this.head = new ModelRenderer(this, 11, 0);
            this.head.addBox(-1.0F, -2.0F, -3.0F, 2, 4, 3);
            this.head.setRotationPoint(0.0F, 22.0F, 0.0F);
            this.tail = new ModelRenderer(this, 22, 3);
            this.tail.addBox(0.0F, -2.0F, 0.0F, 0, 4, 4);
            this.tail.setRotationPoint(0.0F, 22.0F, 7.0F);
            this.finTop = new ModelRenderer(this, 20, -6);
            this.finTop.addBox(0.0F, -1.0F, -1.0F, 0, 1, 6);
            this.finTop.setRotationPoint(0.0F, 20.0F, 0.0F);
            this.finLeft = new ModelRenderer(this, 22, 4);
            this.finLeft.addBox(0.0F, 0.0F, -1.0F, 2, 0, 2);
            this.finLeft.setRotationPoint(1.0F, 23.0F, 0.0F);
            this.finRight = new ModelRenderer(this, 22, 1);
            this.finRight.addBox(-2.0F, 0.0F, -1.0F, 2, 0, 2);
            this.finRight.setRotationPoint(-1.0F, 23.0F, 0.0F);
            this.puffLarge = null;
        } else if (kind == Kind.SALMON) {
            this.body = new ModelRenderer(this, 0, 0);
            this.body.addBox(-1.5F, -2.5F, 0.0F, 3, 5, 8);
            this.body.setRotationPoint(0.0F, 21.5F, -2.0F);
            this.head = new ModelRenderer(this, 22, 0);
            this.head.addBox(-1.0F, -2.0F, -3.0F, 2, 4, 3);
            this.head.setRotationPoint(0.0F, 21.5F, -2.0F);
            this.tail = new ModelRenderer(this, 20, 10);
            this.tail.addBox(0.0F, -2.5F, 0.0F, 0, 5, 6);
            this.tail.setRotationPoint(0.0F, 21.5F, 6.0F);
            this.finTop = new ModelRenderer(this, 2, 1);
            this.finTop.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
            this.finTop.setRotationPoint(0.0F, 17.5F, 1.0F);
            this.finLeft = new ModelRenderer(this, 0, 0);
            this.finLeft.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
            this.finLeft.setRotationPoint(1.5F, 22.5F, -1.0F);
            this.finRight = new ModelRenderer(this, -4, 0);
            this.finRight.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
            this.finRight.setRotationPoint(-1.5F, 22.5F, -1.0F);
            this.puffLarge = null;
        } else if (kind == Kind.PUFFERFISH) {
            this.body = new ModelRenderer(this, 0, 27);
            this.body.addBox(-1.5F, -2.0F, -1.5F, 3, 2, 3);
            this.body.setRotationPoint(0.0F, 24.0F, 0.0F);
            this.puffLarge = new ModelRenderer(this, 0, 0);
            this.puffLarge.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8);
            this.puffLarge.setRotationPoint(0.0F, 24.0F, 0.0F);
            this.head = null;
            this.tail = new ModelRenderer(this, -3, 0);
            this.tail.addBox(-1.5F, 0.0F, 0.0F, 3, 0, 3);
            this.tail.setRotationPoint(0.0F, 23.0F, 1.5F);
            this.finTop = null;
            this.finLeft = new ModelRenderer(this, 24, 3);
            this.finLeft.addBox(0.0F, 0.0F, -1.0F, 2, 0, 2);
            this.finLeft.setRotationPoint(1.5F, 23.0F, -0.5F);
            this.finRight = new ModelRenderer(this, 24, 0);
            this.finRight.addBox(-2.0F, 0.0F, -1.0F, 2, 0, 2);
            this.finRight.setRotationPoint(-1.5F, 23.0F, -0.5F);
        } else {
            this.body = new ModelRenderer(this, 0, 0);
            this.body.addBox(-1.0F, -1.5F, -3.0F, 2, 3, 6);
            this.body.setRotationPoint(0.0F, 22.0F, 0.0F);
            this.head = null;
            this.tail = new ModelRenderer(this, 22, -6);
            this.tail.addBox(0.0F, -1.5F, 0.0F, 0, 3, 6);
            this.tail.setRotationPoint(0.0F, 22.0F, 3.0F);
            this.finTop = new ModelRenderer(this, 10, -5);
            this.finTop.addBox(0.0F, -3.0F, 0.0F, 0, 3, 6);
            this.finTop.setRotationPoint(0.0F, 20.5F, -3.0F);
            this.finLeft = new ModelRenderer(this, 2, 12);
            this.finLeft.addBox(0.0F, 0.0F, 0.0F, 2, 2, 0);
            this.finLeft.setRotationPoint(1.0F, 22.5F, 0.0F);
            this.finRight = new ModelRenderer(this, 2, 16);
            this.finRight.addBox(-2.0F, 0.0F, 0.0F, 2, 2, 0);
            this.finRight.setRotationPoint(-1.0F, 22.5F, 0.0F);
            this.puffLarge = null;
        }
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        if (this.kind == Kind.PUFFERFISH && entity instanceof EntityPufferfish && ((EntityPufferfish) entity).getPuffState() > 0) {
            this.puffLarge.render(scale);
            return;
        }
        this.body.render(scale);
        if (this.head != null) this.head.render(scale);
        if (this.tail != null) this.tail.render(scale);
        if (this.finTop != null) this.finTop.render(scale);
        if (this.finLeft != null) this.finLeft.render(scale);
        if (this.finRight != null) this.finRight.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, Entity entity) {
        float speed = entity instanceof EntityFishBase && entity.isInWater() ? 1.0F : 1.7F;
        if (this.tail != null) {
            this.tail.rotateAngleY = -speed * 0.45F * MathHelper.sin(0.6F * ageInTicks);
        }
    }
}
