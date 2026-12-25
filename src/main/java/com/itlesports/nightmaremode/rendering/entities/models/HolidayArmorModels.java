package com.itlesports.nightmaremode.rendering.entities.models;

import btw.entity.model.PlayerArmorModel;
import com.itlesports.nightmaremode.item.NMItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.ModelBiped;
import net.minecraft.src.ModelRenderer;
import net.minecraft.src.Item;

@Environment(EnvType.CLIENT)
public final class HolidayArmorModels {
    private HolidayArmorModels() {}

    public static ModelBiped create(Item item, boolean player) {
        ModelBiped model = player ? new PlayerArmorModel() : new ModelBiped();
        if (item == NMItems.santaHat || item == NMItems.reindeerAntlers) {
            model.bipedHeadwear.isHidden = true;
            model.bipedHead.cubeList.clear();
            if (item == NMItems.santaHat) {
                ModelRenderer hat = ModelChristmasHat.createHat(model);
                hat.setRotationPoint(0, -8, 0);
                model.bipedHead.addChild(hat);
            } else {
                addAntlers(model.bipedHead);
            }
        } else if (item == NMItems.snowmanScarf) {
            model.bipedLeftArm.isHidden = model.bipedRightArm.isHidden = true;
            ModelRenderer scarf = model.bipedBody;
            scarf.cubeList.clear();
            scarf.setTextureOffset(0, 0).addBox(-5, -0.75F, -3.5F, 10, 3, 7);
            scarf.setTextureOffset(0, 10).addBox(1, 1.5F, -3.25F, 3, 9, 1);
            scarf.setTextureOffset(8, 10).addBox(-1, 1.5F, -3.35F, 2, 6, 1);
            scarf.setTextureOffset(14, 10).addBox(0, 0.25F, -4, 4, 3, 2);
        } else {
            boolean slipper = item == NMItems.elfSlippers || item == NMItems.bloodElfShoes;
            addSock(model.bipedRightLeg, slipper);
            addSock(model.bipedLeftLeg, slipper);
        }
        return model;
    }

    private static void addAntlers(ModelRenderer head) {
        head.setTextureOffset(0, 0).addBox(-4.5F, -7.5F, -4.5F, 9, 1, 9, 0.12F);
        for (int side : new int[]{-1, 1}) {
            float root = side * 3.25F;
            head.setTextureOffset(0, 10).addBox(root - 1, -9, -2, 2, 2, 2);
            head.setTextureOffset(8, 10).addBox(root - 0.5F, -12, -1.5F, 1, 4, 1);
            head.setTextureOffset(12, 10).addBox(side * 4.75F - 2, -12.5F, -1.6F, 4, 1, 1);
            head.setTextureOffset(22, 10).addBox(side * 6.25F - 0.5F, -15.5F, -1.6F, 1, 3, 1);
            head.setTextureOffset(26, 10).addBox(side * 4.25F - 0.5F, -16, -1.45F, 1, 4, 1);
            head.setTextureOffset(30, 10).addBox(root - 0.5F, -11, -3, 1, 1, 2);
            head.setTextureOffset(36, 10).addBox(root - 0.5F, -12, -3, 1, 1, 1);
        }
    }

    private static void addSock(ModelRenderer leg, boolean slipper) {
        leg.cubeList.clear();
        leg.setTextureOffset(0, 0).addBox(-2, 6, -2, 4, 6, 4, 0.65F);
        leg.setTextureOffset(16, 0).addBox(-2.5F, 5, -2.5F, 5, 2, 5, 0.35F);
        leg.setTextureOffset(0, 10).addBox(-2.5F, 10, -3.5F, 5, 3, 2);
        if (slipper) {
            leg.setTextureOffset(16, 10).addBox(-1.5F, 9, -4.5F, 3, 3, 2);
            leg.setTextureOffset(26, 10).addBox(-1, 8, -5, 2, 2, 2);
        }
    }
}

