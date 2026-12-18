package com.itlesports.nightmaremode.rendering.entities;

import net.minecraft.src.*;

public final class RenderKitStand extends RenderBiped {
    private static final ResourceLocation WOOD = new ResourceLocation("nightmare", "textures/entity/ifhyArmorStand.png");

    public RenderKitStand() {
        super(new StandModel(), 0.25F);
    }

    @Override protected ResourceLocation func_110856_a(EntityLiving entity) { return WOOD; }

    @Override
    protected void func_82421_b() {
        field_82423_g = new StaticArmor(1.0F);
        field_82425_h = new StaticArmor(0.5F);
    }

    private static class StaticArmor extends ModelBiped {
        StaticArmor(float size) { super(size); }

        @Override
        public void setRotationAngles(float swing, float amount, float time, float yaw, float pitch, float scale, Entity entity) {
            bipedRightArm.rotateAngleX = heldItemRight != 0 ? -0.31415927F : 0.0F;
            bipedRightArm.rotateAngleZ = 0.10F;
            bipedLeftArm.rotateAngleX = 0.0F;
            bipedLeftArm.rotateAngleZ = -0.10F;
        }
    }

    private static final class StandModel extends StaticArmor {
        private final ModelRenderer frame = new ModelRenderer(this, 0, 0);

        StandModel() {
            super(0);
            frame.addBox(-1, -7, -1, 2, 7, 2);
            frame.setTextureOffset(0, 10).addBox(-6, 0, -1.5F, 12, 3, 3);
            frame.setTextureOffset(8, 0).addBox(-3, 3, -1, 2, 7, 2);
            frame.setTextureOffset(8, 0).addBox(1, 3, -1, 2, 7, 2);
            frame.setTextureOffset(30, 10).addBox(-4, 10, -1.5F, 8, 2, 3);
            frame.setTextureOffset(52, 0).addBox(-3, 12, -1, 2, 11, 2);
            frame.setTextureOffset(52, 0).addBox(1, 12, -1, 2, 11, 2);
            frame.setTextureOffset(0, 16).addBox(-6, 23, -6, 12, 1, 12);
        }

        @Override
        public void render(Entity entity, float swing, float amount, float time, float yaw, float pitch, float scale) {
            setRotationAngles(swing, amount, time, yaw, pitch, scale, entity);
            frame.render(scale);
        }
    }
}
