package com.itlesports.nightmaremode.rendering.entities.models;

import btw.entity.model.DireWolfModel;
import com.itlesports.nightmaremode.entity.EntityBloodAltar;
import com.itlesports.nightmaremode.entity.underworld.EntityBlackHole;
import com.itlesports.nightmaremode.entity.underworld.EntityPollenCloud;
import com.itlesports.nightmaremode.entity.underworld.EntityRift;
import com.itlesports.nightmaremode.entity.underworld.EntityRitualPortal;
import com.itlesports.nightmaremode.mixin.render.ModernBatModelAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;

import java.util.*;

@Environment(EnvType.CLIENT)
public class ModelChristmasHat extends ModelBase {
    public static final ResourceLocation TEXTURE = new ResourceLocation("nightmare:textures/entity/christmas_hat.png");
    private static ModelChristmasHat INSTANCE;

    private final ModelRenderer hat = createHat(this);

    static ModelRenderer createHat(ModelBase model) {
        ModelRenderer hat = new ModelRenderer(model, 0, 0);
        hat.addBox(-4.5F, -0.75F, -4.5F, 9, 2, 9, 0.15F);
        hat.setTextureOffset(0, 11).addBox(-4, -2.75F, -4, 8, 2, 8);
        hat.setTextureOffset(0, 21).addBox(-2.5F, -4.75F, -3, 6, 2, 6);
        hat.setTextureOffset(36, 0).addBox(-0.5F, -6.25F, -2, 4, 2, 4);
        hat.setTextureOffset(36, 6).addBox(3, -5.75F, -1.5F, 3, 2, 3);
        hat.setTextureOffset(36, 11).addBox(4.25F, -3.75F, -1, 2, 2, 2);
        hat.setTextureOffset(36, 15).addBox(3.9F, -2.25F, -1.5F, 3, 3, 3);
        return hat;
    }

    public static ModelChristmasHat getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ModelChristmasHat();
        }
        return INSTANCE;
    }

    public void renderHat(float scale) {
        this.hat.render(scale);
    }

    public static boolean shouldWearHat(EntityLivingBase entity) {
        if (entity == null || entity instanceof EntityPlayer || entity.getCurrentItemOrArmor(4) != null) return false;
        if (entity instanceof EntityBlackHole
                || entity instanceof EntityBloodAltar
                || entity instanceof EntityRitualPortal
                || entity instanceof EntityRift
                || entity instanceof EntityPollenCloud) {
            return false;
        }
        return !entity.isInvisible();
    }

    public static void renderHatsOnModel(EntityLivingBase entity, ModelBase model, float scale, float partialTicks) {
        if (model == null || !shouldWearHat(entity)) return;

        boolean horse = model instanceof HorsePose && entity instanceof EntityHorse;
        boolean slime = model instanceof ModelSlime;
        List<ModelRenderer> heads = horse || slime ? Collections.emptyList() : resolveHeadRenderers(model);
        if (!horse && !slime && heads.isEmpty()) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.getTextureManager() == null) return;

        mc.getTextureManager().bindTexture(TEXTURE);
        GL11.glPushMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        // baby heads use different transforms from their bodies
        if (model.isChild) {
            if (model instanceof ModelBiped) {
                GL11.glScalef(0.75F, 0.75F, 0.75F);
                GL11.glTranslatef(0, 16 * scale, 0);
            } else if (model instanceof ModelQuadruped animal) {
                GL11.glTranslatef(0, animal.field_78145_g * scale, animal.field_78151_h * scale);
            } else if (model instanceof ModelChicken || model instanceof ModelWolf) {
                GL11.glTranslatef(0, 5 * scale, 2 * scale);
            } else if (model instanceof ModelOcelot) {
                GL11.glScalef(0.75F, 0.75F, 0.75F);
                GL11.glTranslatef(0, 10 * scale, 4 * scale);
            }
        }

        // these models pop their local transforms before the equipment pass
        if (model instanceof ModelGhast) {
            GL11.glTranslatef(0, 0.6F, 0);
        } else if (model instanceof ModelDragon && entity instanceof EntityDragon dragon) {
            float phase = dragon.prevAnimTime + (dragon.animTime - dragon.prevAnimTime) * partialTicks;
            float wave = (float) Math.sin(phase * (float) Math.PI * 2 - 1) + 1;
            float bob = (wave * wave + 2 * wave) * 0.05F;
            GL11.glTranslatef(0, bob - 2, -3);
            GL11.glRotatef(bob * 2, 1, 0, 0);
        }

        ModelChristmasHat hat = getInstance();
        if (horse) {
            ((HorsePose) model).nm$applyHorseHeadPose((EntityHorse) entity, scale);
            GL11.glTranslatef(0, -11 * scale, 1.5F * scale);
            GL11.glScalef(0.85F, 0.85F, 0.85F);
            hat.renderHat(scale);
        } else if (slime) {
            // use the eight-pixel shell, not the smaller opaque core. squish is already applied
            GL11.glTranslatef(0, 16 * scale, 0);
            hat.renderHat(scale);
        } else {
            for (ModelRenderer head : heads) {
                if (head == null || !head.showModel || head.isHidden) continue;
                renderHatOnPart(head, hat, scale, model instanceof ModelSnowMan);
            }
        }

        GL11.glPopMatrix();
    }

    public interface HorsePose {
        void nm$applyHorseHeadPose(EntityHorse horse, float scale);
    }

    private static void renderHatOnPart(ModelRenderer part, ModelChristmasHat hat, float scale, boolean pumpkin) {
        // pick the largest-volume box in cubeList so horns/ears (like on cows) don't push the hat too high!
        ModelBox mainBox = null;
        float bestVol = -1.0F;

        if (part.cubeList != null && !part.cubeList.isEmpty()) {
            for (Object obj : part.cubeList) {
                if (obj instanceof ModelBox box) {
                    float dx = Math.abs(box.posX2 - box.posX1);
                    float dy = Math.abs(box.posY2 - box.posY1);
                    float dz = Math.abs(box.posZ2 - box.posZ1);
                    float vol = dx * dy * dz;
                    if (vol > bestVol) {
                        bestVol = vol;
                        mainBox = box;
                    }
                }
            }
        }

        float cx = 0.0F;
        float cz = 0.0F;
        float topY = -8.0F;
        float hatScale = 1.0F;

        if (mainBox != null) {
            topY = Math.min(mainBox.posY1, mainBox.posY2);
            cx = (mainBox.posX1 + mainBox.posX2) * 0.5F;
            cz = (mainBox.posZ1 + mainBox.posZ2) * 0.5F;
            float span = Math.max(Math.abs(mainBox.posX2 - mainBox.posX1), Math.abs(mainBox.posZ2 - mainBox.posZ1));
            if (span > 0.5F) {
                hatScale = Math.max(0.45F, Math.min(2.4F, span / 8.0F));
            }
        }

        // the pumpkin is ten pixels tall, centered 5.5 pixels above the pivot
        if (pumpkin) topY = -11.5F;

        GL11.glPushMatrix();
        part.postRender(scale);
        GL11.glTranslatef(cx * scale, topY * scale, cz * scale);
        GL11.glScalef(hatScale, hatScale, hatScale);
        hat.renderHat(scale);
        GL11.glPopMatrix();
    }

    // direct references follow loom remapping in packaged clients
    private static List<ModelRenderer> resolveHeadRenderers(ModelBase model) {
        if (model instanceof ModelWither m) return Arrays.asList(m.field_82904_b);
        if (model instanceof ModelChicken m) return Collections.singletonList(m.head);
        if (model instanceof ModelQuadruped m) return Collections.singletonList(m.head);
        if (model instanceof ModelBiped m) return Collections.singletonList(m.bipedHead);
        if (model instanceof ModelCreeper m) return Collections.singletonList(m.head);
        if (model instanceof ModelSpider m) return Collections.singletonList(m.spiderHead);
        if (model instanceof ModelWolf m) return Collections.singletonList(m.wolfHeadMain);
        if (model instanceof ModelVillager m) return Collections.singletonList(m.villagerHead);
        if (model instanceof ModelIronGolem m) return Collections.singletonList(m.ironGolemHead);
        if (model instanceof ModelSnowMan m) return Collections.singletonList(m.head);
        if (model instanceof ModelSquid m) return Collections.singletonList(m.squidBody);
        if (model instanceof ModelSkeletonHead m) return Collections.singletonList(m.skeletonHead);
        if (model instanceof DireWolfModel m) return Collections.singletonList(m.modelHeadMain);
        if (model instanceof ModernBatModelAccessor bat) return Collections.singletonList(bat.nm$getBatHead());
        if (model instanceof ModelBat m) return Collections.singletonList(m.batHead);
        if (model instanceof ModelBlaze m) return Collections.singletonList(m.blazeHead);
        if (model instanceof ModelDragon m) return Collections.singletonList(m.head);
        if (model instanceof ModelGhast m) return Collections.singletonList(m.body);
        if (model instanceof ModelOcelot m) return Collections.singletonList(m.ocelotHead);
        if (model instanceof ModelSilverfish m) return Collections.singletonList(m.silverfishBodyParts[0]);
        if (model instanceof ModelMagmaCube m) return Collections.singletonList(m.field_78109_a[0]);
        return Collections.emptyList();
    }
}
