package com.dhanantry.scapeandrunparasites.client.model.entity.deterrent;

import com.dhanantry.scapeandrunparasites.client.model.ModelSRP;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

public class ModelLeemB extends ModelSRP {
   public ModelRenderer joint;
   public ModelRenderer jd;
   public ModelRenderer mainbody;
   public ModelRenderer b;
   public ModelRenderer b_1;
   public ModelRenderer b_2;
   public ModelRenderer b_3;
   public ModelRenderer b_4;

   public ModelLeemB() {
      this.textureWidth = 64;
      this.textureHeight = 32;
      this.b = new ModelRenderer(this, 0, 0);
      this.b.setRotationPoint(-13.0F, -5.0F, 0.0F);
      this.b.addBox(-5.5F, -1.5F, -4.5F, 9, 12, 11, 0.0F);
      this.setRotateAngle(this.b, 0.0F, 0.0F, -0.81681406F);
      this.b_3 = new ModelRenderer(this, 0, 0);
      this.b_3.setRotationPoint(-2.0F, -10.0F, -3.0F);
      this.b_3.addBox(-5.5F, -1.5F, -4.5F, 14, 19, 14, 0.0F);
      this.joint = new ModelRenderer(this, 0, 0);
      this.joint.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.joint.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
      this.mainbody = new ModelRenderer(this, 0, 0);
      this.mainbody.setRotationPoint(0.0F, 22.0F, 0.0F);
      this.mainbody.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
      this.b_2 = new ModelRenderer(this, 0, 0);
      this.b_2.setRotationPoint(2.0F, -5.0F, 13.0F);
      this.b_2.addBox(-5.5F, -1.5F, -4.5F, 9, 12, 11, 0.0F);
      this.setRotateAngle(this.b_2, -1.0681415F, 0.0F, 0.0F);
      this.b_4 = new ModelRenderer(this, 0, 0);
      this.b_4.setRotationPoint(0.0F, -5.0F, 0.0F);
      this.b_4.addBox(-1.7F, -1.5F, -0.5F, 7, 6, 6, 0.0F);
      this.b_1 = new ModelRenderer(this, 0, 0);
      this.b_1.setRotationPoint(11.0F, -4.0F, -10.0F);
      this.b_1.addBox(-5.5F, -1.5F, -4.5F, 10, 14, 14, 0.0F);
      this.setRotateAngle(this.b_1, 0.43982297F, 0.37699112F, 1.0681415F);
      this.jd = new ModelRenderer(this, 0, 0);
      this.jd.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.jd.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
      this.mainbody.addChild(this.b);
      this.mainbody.addChild(this.b_3);
      this.mainbody.addChild(this.b_2);
      this.b_3.addChild(this.b_4);
      this.mainbody.addChild(this.b_1);
   }

   public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
      super.render(entityIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
      this.mainbody.render(scale);
   }

   public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn) {
   }
}
