package com.itlesports.nightmaremode.rendering.entities;

import com.itlesports.nightmaremode.entity.EntityCannonSnowball;
import com.itlesports.nightmaremode.entity.EntityChristmasOrnament;
import com.itlesports.nightmaremode.entity.EntityHolidayProjectile;
import com.itlesports.nightmaremode.entity.EntityJellyBall;
import com.itlesports.nightmaremode.entity.EntitySnowglobe;
import com.itlesports.nightmaremode.entity.EntitySpecialSnowball;
import com.itlesports.nightmaremode.entity.EntitySuperXPBottle;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.christmas.ItemJellyBall;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@Environment(EnvType.CLIENT)
public class RenderChristmasProjectile extends Render {
    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        Icon icon = this.getIconForEntity(entity);
        if (icon == null) return;

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        float scale = (entity instanceof EntityCannonSnowball) ? 1.15F : 0.5F;
        GL11.glScalef(scale, scale, scale);
        this.bindEntityTexture(entity);
        Tessellator tess = Tessellator.instance;

        float minU = icon.getMinU();
        float maxU = icon.getMaxU();
        float minV = icon.getMinV();
        float maxV = icon.getMaxV();

        GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
        tess.startDrawingQuads();
        tess.setNormal(0.0F, 1.0F, 0.0F);
        tess.addVertexWithUV(-0.5D, -0.25D, 0.0D, minU, maxV);
        tess.addVertexWithUV(0.5D, -0.25D, 0.0D, maxU, maxV);
        tess.addVertexWithUV(0.5D, 0.75D, 0.0D, maxU, minV);
        tess.addVertexWithUV(-0.5D, 0.75D, 0.0D, minU, minV);
        tess.draw();

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    private Icon getIconForEntity(Entity entity) {
        if (entity instanceof EntityCannonSnowball) {
            return Item.snowball.getIconFromDamage(0);
        }
        if (entity instanceof EntitySuperXPBottle) {
            return NMItems.superXPBottle.getIconFromDamage(0);
        }
        if (entity instanceof EntityJellyBall jb) {
            int meta = jb.getColorMeta();
            if (meta == ItemJellyBall.COLOR_WATER) return NMItems.waterJellyBall.getIconFromDamage(0);
            if (meta == ItemJellyBall.COLOR_LAVA) return NMItems.lavaJellyBall.getIconFromDamage(0);
            return NMItems.jellyBall.getIconFromDamage(meta);
        }
        if (entity instanceof EntitySnowglobe sg) {
            return NMItems.snowglobe.getIconFromDamage(sg.getVariant());
        }
        if (entity instanceof EntityHolidayProjectile hp) {
            return hp.getProjType() == EntityHolidayProjectile.TYPE_ICICLE
                    ? NMItems.icicleDagger.getIconFromDamage(0)
                    : NMItems.lumpOfCoal.getIconFromDamage(0);
        }
        if (entity instanceof EntityChristmasOrnament orn) {
            return orn.getOrnamentType() == EntityChristmasOrnament.TYPE_FROST
                    ? NMItems.ornamentBlue.getIconFromDamage(0)
                    : NMItems.ornamentGreen.getIconFromDamage(0);
        }
        if (entity instanceof EntitySpecialSnowball sb) {
            return switch (sb.getSnowballType()) {
                case EntitySpecialSnowball.TYPE_TELEPORT -> NMItems.teleportSnowball.getIconFromDamage(0);
                case EntitySpecialSnowball.TYPE_FROSTBITE -> NMItems.frostbiteSnowball.getIconFromDamage(0);
                default -> NMItems.superSnowball.getIconFromDamage(0);
            };
        }
        return null;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TextureMap.locationItemsTexture;
    }
}
