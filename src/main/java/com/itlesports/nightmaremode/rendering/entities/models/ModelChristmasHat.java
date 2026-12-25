package com.itlesports.nightmaremode.rendering.entities.models;

import com.itlesports.nightmaremode.entity.EntityBloodAltar;
import com.itlesports.nightmaremode.entity.underworld.EntityBlackHole;
import com.itlesports.nightmaremode.entity.underworld.EntityPollenCloud;
import com.itlesports.nightmaremode.entity.underworld.EntityRift;
import com.itlesports.nightmaremode.entity.underworld.EntityRitualPortal;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;

import java.lang.reflect.Field;
import java.util.*;

@Environment(EnvType.CLIENT)
public class ModelChristmasHat extends ModelBase {
    public static final ResourceLocation TEXTURE = new ResourceLocation("nightmare:textures/entity/christmas_hat.png");
    private static ModelChristmasHat INSTANCE;

    private final ModelRenderer hat = createHat(this);

    private static final Map<Class<?>, List<Field>> HEAD_FIELD_CACHE = new HashMap<>();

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

    public static void renderHatsOnModel(EntityLivingBase entity, ModelBase model, float scale) {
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

        if (model.isChild && (model instanceof ModelBiped || model instanceof ModelQuadruped || model instanceof ModelChicken || model instanceof ModelWolf || model instanceof ModelOcelot)) {
            if (model instanceof ModelBiped) {
                GL11.glScalef(0.75F, 0.75F, 0.75F);
                GL11.glTranslatef(0.0F, 16.0F * scale, 0.0F);
            } else {
                GL11.glScalef(0.5F, 0.5F, 0.5F);
                GL11.glTranslatef(0.0F, 24.0F * scale, 0.0F);
            }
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
                renderHatOnPart(head, hat, scale);
            }
        }

        GL11.glPopMatrix();
    }

    public interface HorsePose {
        void nm$applyHorseHeadPose(EntityHorse horse, float scale);
    }

    private static void renderHatOnPart(ModelRenderer part, ModelChristmasHat hat, float scale) {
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

        GL11.glPushMatrix();
        part.postRender(scale);
        GL11.glTranslatef(cx * scale, topY * scale, cz * scale);
        GL11.glScalef(hatScale, hatScale, hatScale);
        hat.renderHat(scale);
        GL11.glPopMatrix();
    }

    private static List<ModelRenderer> resolveHeadRenderers(ModelBase model) {
        List<Field> fields = HEAD_FIELD_CACHE.computeIfAbsent(model.getClass(), ModelChristmasHat::findHeadFields);
        if (fields.isEmpty()) return Collections.emptyList();

        List<ModelRenderer> result = new ArrayList<>(fields.size());
        for (Field f : fields) {
            try {
                Object val = f.get(model);
                if (val instanceof ModelRenderer mr) {
                    result.add(mr);
                } else if (val instanceof ModelRenderer[] arr) {
                    if (model instanceof ModelWither) {
                        for (ModelRenderer mr : arr) {
                            if (mr != null) result.add(mr);
                        }
                    } else if (arr.length > 0 && arr[0] != null) {
                        result.add(arr[0]);
                    }
                }
            } catch (IllegalAccessException ignored) {
            }
        }
        return result;
    }

    private static List<Field> findHeadFields(Class<?> clazz) {
        List<Field> found = new ArrayList<>();

        // special multi-headed / body-as-head vanilla models
        if (ModelWither.class.isAssignableFrom(clazz)) {
            addFieldByName(clazz, "field_82904_b", found);
            if (!found.isEmpty()) return found;
        }
        if (ModelGhast.class.isAssignableFrom(clazz)) {
            addFieldByName(clazz, "body", found);
            if (!found.isEmpty()) return found;
        }
        if (ModelSquid.class.isAssignableFrom(clazz)) {
            addFieldByName(clazz, "squidBody", found);
            if (!found.isEmpty()) return found;
        }
        if (ModelMagmaCube.class.isAssignableFrom(clazz)) {
            addFieldByName(clazz, "field_78109_a", found);
            if (!found.isEmpty()) return found;
        }
        if (ModelSilverfish.class.isAssignableFrom(clazz)) {
            addFieldByName(clazz, "silverfishBodyParts", found);
            if (!found.isEmpty()) return found;
        }

        // generic search for head ModelRenderer fields up the hierarchy
        Class<?> cur = clazz;
        while (cur != null && cur != ModelBase.class && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                Class<?> type = f.getType();
                if (type != ModelRenderer.class && type != ModelRenderer[].class) continue;
                String lower = f.getName().toLowerCase(java.util.Locale.ROOT);
                if (lower.contains("head")
                        && !lower.contains("wear")
                        && !lower.contains("saddle")
                        && !lower.contains("parts")
                        && !lower.contains("ear")
                        && !lower.contains("horn")) {
                    f.setAccessible(true);
                    found.add(f);
                    // for standard single-headed models, prefer first direct head field
                    if (type == ModelRenderer.class) {
                        return found;
                    }
                }
            }
            cur = cur.getSuperclass();
        }
        return found;
    }

    private static void addFieldByName(Class<?> clazz, String name, List<Field> out) {
        Class<?> cur = clazz;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                out.add(f);
                return;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
    }
}
