package com.itlesports.nightmaremode.rendering.entities;

import com.itlesports.nightmaremode.entity.EntityGrapplingHook;
import com.itlesports.nightmaremode.item.NMItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@Environment(EnvType.CLIENT)
public class RenderGrapplingHook extends Render {
    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityGrapplingHook hook = (EntityGrapplingHook) entity;
        Icon icon = NMItems.grapplingHook.getIconFromDamage(0);

        if (icon != null) {
            GL11.glPushMatrix();
            GL11.glTranslatef((float) x, (float) y, (float) z);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.bindEntityTexture(hook);
            Tessellator tess = Tessellator.instance;
            GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
            tess.startDrawingQuads();
            tess.setNormal(0.0F, 1.0F, 0.0F);
            tess.addVertexWithUV(-0.5D, -0.25D, 0.0D, icon.getMinU(), icon.getMaxV());
            tess.addVertexWithUV(0.5D, -0.25D, 0.0D, icon.getMaxU(), icon.getMaxV());
            tess.addVertexWithUV(0.5D, 0.75D, 0.0D, icon.getMaxU(), icon.getMinV());
            tess.addVertexWithUV(-0.5D, 0.75D, 0.0D, icon.getMinU(), icon.getMinV());
            tess.draw();
            GL11.glDisable(GL12.GL_RESCALE_NORMAL);
            GL11.glPopMatrix();
        }

        // draw taut rope line from player to hook
        EntityPlayer owner = hook.getOwnerPlayer();
        if (owner != null) {
            // use the same interpolation as rendermanager, including the hook's first frame
            double ox = owner.lastTickPosX + (owner.posX - owner.lastTickPosX) * partialTicks;
            double oy = owner.lastTickPosY + (owner.posY - owner.lastTickPosY) * partialTicks;
            double oz = owner.lastTickPosZ + (owner.posZ - owner.lastTickPosZ) * partialTicks;

            boolean local = owner == Minecraft.getMinecraft().thePlayer;
            if (local && this.renderManager.options.thirdPersonView == 0) {
                Vec3 hand = owner.worldObj.getWorldVec3Pool().getVecFromPool(-0.34D, -0.24D, 0.55D);
                hand.rotateAroundX(-(owner.prevRotationPitch + (owner.rotationPitch - owner.prevRotationPitch) * partialTicks) * (float) Math.PI / 180F);
                hand.rotateAroundY(-(owner.prevRotationYaw + (owner.rotationYaw - owner.prevRotationYaw) * partialTicks) * (float) Math.PI / 180F);
                ox += hand.xCoord;
                oy += hand.yCoord;
                oz += hand.zCoord;
            } else {
                // match renderplayer's feet origin for both the local player and other players
                float bodyYaw = (owner.prevRenderYawOffset + MathHelper.wrapAngleTo180_float(owner.renderYawOffset - owner.prevRenderYawOffset) * partialTicks) * (float) Math.PI / 180F;
                ox -= MathHelper.cos(bodyYaw) * 0.35D + MathHelper.sin(bodyYaw) * 0.32D;
                oz += MathHelper.cos(bodyYaw) * 0.32D - MathHelper.sin(bodyYaw) * 0.35D;
                oy += 1.05D - owner.yOffset;
                if (!local && owner.isSneaking()) oy -= 0.125D;
            }

            double hx = hook.lastTickPosX + (hook.posX - hook.lastTickPosX) * partialTicks;
            double hy = hook.lastTickPosY + (hook.posY - hook.lastTickPosY) * partialTicks;
            double hz = hook.lastTickPosZ + (hook.posZ - hook.lastTickPosZ) * partialTicks;

            double dx = ox - hx;
            double dy = oy - hy;
            double dz = oz - hz;

            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glPushAttrib(GL11.GL_LINE_BIT);
            GL11.glLineWidth(2.0F);
            Tessellator tess = Tessellator.instance;
            tess.startDrawing(GL11.GL_LINE_STRIP);
            tess.setColorOpaque_I(0xD9C29C);
            for (int i = 0; i <= 12; i++) {
                float t = i / 12.0F;
                tess.addVertex(x + dx * t, y + dy * t, z + dz * t);
            }
            tess.draw();
            GL11.glPopAttrib();
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TextureMap.locationItemsTexture;
    }
}
